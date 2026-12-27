package net.augustus.modules.latency;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventRenderEntity;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderEntityListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.settings.options.PulseBlinkFlushConditionOption;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.network.PacketFlushMarker;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class PulseBlink extends Module implements PacketDelayListener, RenderListener, RenderEntityListener, TickListener, PacketListener, MotionListener {
   public final StringValue packetDirection = new StringValue(this, "PacketDirection", "OnlyOutgoing", new String[]{"OnlyIncoming", "OnlyOutgoing", "Both"});
   private final RandomizedRangeSettings lagBreakTicks = ((RandomizedRangeSettings)new RandomizedRangeSettings(this, "LagBreakTicks", 0.0, 0.0, 0.0, 20.0, 0)
         .withDisplayNamePrefix("TickDelayBetweenLags"))
      .withoutNotInARow();
   private final RandomizedRangeSettings lagTicks = new RandomizedRangeSettings(this, "LagTicks", 5.0, 6.0, 1.0, 50.0, 0).withoutNotInARow();
   private final StringValue modes = (StringValue)new StringValue(this, "Modes", "DefaultCombat", new String[]{"Default", "DefaultCombat", "CombatOnly"})
      .withVisibility(() -> this.isCombatModesVisible());
   private final MultiOptionSetting flushConditions = new MultiOptionSetting(this, "FlushConditions", PulseBlinkFlushConditionOption.values());
   private final SettingGroup targetESPs = new SettingGroup(this, "TargetESPs");
   public final StringValue targetESP = new StringValue(
      this, "TargetESP", "Classic", new String[]{"None", "Classic", "PlayerModel", "PlayerModelArmor"}, this.targetESPs
   );
   private final ColorSetting classicColor;
   private final DoubleValue lineWidthTarget;
   private final BooleanValue smoothRendering;
   public final BlurShadowSettings target;
   public final TargetSelectionSettings targetSelection;
   private final SettingGroup playerESPs;
   public final StringValue playerESP;
   private final ColorSetting classicColor2;
   private final DoubleValue lineWidthMe;
   private final BooleanValue onlyInThirdPerson;
   public final BlurShadowSettings player;
   private final ArrayList renderedTargets;
   private int movePacketCounter;
   private boolean delayingPackets;

   public PulseBlink() {
      super("PulseBlink", "Vodafone", Color.black, Categorys.LATENCY);
      Color color2 = new Color(0, 255, 0, 255);
      SettingGroup targetESPs2 = this.targetESPs;
      Color color3 = color2;
      String str2 = "ClassicColorTarget";
      this.classicColor = (ColorSetting)((ColorSetting)new ColorSetting(this, str2, color3, targetESPs2).withDisplayName("ClassicColor"))
         .withVisibility(() -> this.isTargetClassicColorVisible());
      DoubleValue lineWidthTargetSetting = new DoubleValue(this, "LineWidthTarget", 3.0, 0.0, 10.0, 0, this.targetESPs).named("LineWidth");
      SettingVisibilityCondition condition3 = () -> this.targetESP.getSelectedValue().equals("Classic");
      this.lineWidthTarget = lineWidthTargetSetting.visibleWhen(condition3);
      this.smoothRendering = (BooleanValue)new BooleanValue(this, "SmoothRendering", false, this.targetESPs)
         .withVisibility(() -> this.isSmoothRenderingVisible());
      this.target = ((BlurShadowSettings)new BlurShadowSettings(this, "Target", this.targetESPs).withVisibility(() -> this.isTargetBlurShadowVisible()))
         .disableBlurByDefault();
      TargetSelectionSettings targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createRenderFilter(), this.targetESPs);
      SettingVisibilityCondition condition6 = () -> !this.targetESP.getSelectedValue().equals("None");
      this.targetSelection = targetSelectionSettings.withVisibility(condition6);
      this.playerESPs = new SettingGroup(this, "PlayerESPs");
      this.playerESP = new StringValue(this, "PlayerESP", "Classic", new String[]{"None", "Classic", "PlayerModel", "PlayerModelArmor"}, this.playerESPs);
      color2 = new Color(0, 255, 0, 255);
      targetESPs2 = this.playerESPs;
      color3 = color2;
      str2 = "ClassicColorMe";
      this.classicColor2 = (ColorSetting)((ColorSetting)new ColorSetting(this, str2, color3, targetESPs2).withDisplayName("ClassicColor"))
         .withVisibility(() -> this.isPlayerClassicColorVisible());
      this.lineWidthMe = new DoubleValue(this, "LineWidthMe", 3.0, 0.0, 10.0, 0, this.playerESPs)
         .named("LineWidth")
         .visibleWhen(() -> this.isPlayerLineWidthVisible());
      this.onlyInThirdPerson = new BooleanValue(this, "OnlyInThirdPerson", true, this.playerESPs);
      BlurShadowSettings blurShadowSettings2 = new BlurShadowSettings(this, "Player", this.playerESPs);
      SettingVisibilityCondition condition9 = () -> !this.playerESP.getSelectedValue().equals("None");
      this.player = ((BlurShadowSettings)blurShadowSettings2.withVisibility(condition9)).disableBlurByDefault();
      this.renderedTargets = new ArrayList();
      this.movePacketCounter = 0;
      this.delayingPackets = true;
   }

   @Override
   public void onEnable() {
      this.rerollLagDurations();
      this.delayingPackets = false;
   }

   public static void noopHook() {
   }

   @Override
   public void onDisable() {
      this.renderedTargets.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(31);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(18);
   }

   @Override
   public void onTick() {
      this.renderedTargets.clear();
      EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.world.entities);
      entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelection.getTargetFilter());
      entityTargetSelector.forEach(obj -> this.renderedTargets.add((LivingEntity)obj));
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (mc.player != null) {
         if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.SPRINT_RESET)
            && mc.player.isSprinting() != mc.player.isServerSprintState()) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.SPLASH_POTION)) {
            ((java.util.List<net.minecraft.entity.Entity>)(java.util.List)mc.world.entities).stream().filter(obj -> obj instanceof PotionEntity).forEach(obj2 -> this.checkNearbySplashPotion((Entity)obj2));
         }
      }
   }

   @Override
   public void onPreTick() {
      if (mc.player != null
         && (!PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.STANDING_STILL) || MoveUtil.isMoving())
         && (!BlockUtil.isScaffoldActiveAndValid() || !PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.SCAFFOLD_TOGGLED))) {
         if (this.delayingPackets) {
            if (this.movePacketCounter >= this.lagTicks.getLastIntValue()) {
               this.delayingPackets = false;
               if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection() != null) {
                  mc.getNetworkHandler().getConnection().receivePacketAsync(new PacketFlushMarker());
               }

               this.rerollLagDurations();
            }
         } else if (this.movePacketCounter >= this.lagBreakTicks.getLastIntValue()) {
            this.delayingPackets = true;
            this.rerollLagDurations();
         }

         if (this.packetDirection.getSelectedValue().equals("OnlyOutgoing") && this.shouldFlushForCombatMode()) {
            if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection() != null) {
               mc.getNetworkHandler().getConnection().receivePacketAsync(new PacketFlushMarker());
            }

            this.flushAndResetPulse();
         }
      } else {
         this.delayingPackets = false;
         this.movePacketCounter = 0;
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      if (event.getPacket() instanceof PlayerMoveC2SPacket) {
         this.movePacketCounter++;
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      LocalClientPlayerEntity thePlayer = mc.player;
      if (!this.packetDirection.getSelectedValue().equals("OnlyIncoming") && thePlayer != null && mc.world != null) {
         Packet packet = event.getPacket();
         if (packet instanceof PlayerInteractEntityC2SPacket
            && !this.modes.getSelectedValue().equals("Default")
            && this.packetDirection.getSelectedValue().equals("OnlyOutgoing")
            && this.delayingPackets) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.INVENTORY_ACTIONS)
            && (packet instanceof InventoryMenuClickSlotC2SPacket || packet instanceof CloseInventoryMenuC2SPacket)) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.BREAK_BLOCKS) && packet instanceof PlayerHandActionC2SPacket) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.USE_ITEM.isSelected() && thePlayer.hasItemInUse()) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.OPEN_GUI.isSelected() && !mc.isNotInGui()) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.SLOT_SWITCH.isSelected() && packet instanceof SelectSlotC2SPacket) {
            this.flushAndResetPulse();
         }

         if (packet instanceof PlayerUseC2SPacket && PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.PLACE_BLOCK)) {
            PlayerUseC2SPacket packet2 = (PlayerUseC2SPacket)packet;
            if (packet2.getFaceX() != 0.0F && packet2.getFaceY() != 0.0F && packet2.getFaceZ() != 0.0F && packet2.getFace() != 255) {
               this.flushAndResetPulse();
            }
         }

         if (this.delayingPackets) {
            event.setDelayed(true);
         }
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      Packet packet = event.getPacket();
      LocalClientPlayerEntity thePlayer = mc.player;
      if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.VELOCITY) && packet instanceof EntityVelocityS2CPacket) {
         EntityVelocityS2CPacket packet2 = (EntityVelocityS2CPacket)packet;
         if (thePlayer != null && packet2.getId() == thePlayer.getNetworkId()) {
            this.flushAndResetPulse();
         }
      }

      if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.EXPLOSION) && packet instanceof ExplosionS2CPacket) {
         ExplosionS2CPacket packet3 = (ExplosionS2CPacket)packet;
         if (packet3.getMotionX() != 0.0F || packet3.getMotionY() != 0.0F || packet3.getMotionZ() != 0.0F) {
            this.flushAndResetPulse();
         }
      }

      if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.TELEPORT) && packet instanceof PlayerMoveS2CPacket) {
         this.flushAndResetPulse();
      }

      if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.WORLD_CHANGE) && packet instanceof PlayerRespawnS2CPacket) {
         this.flushAndResetPulse();
      }

      if (!this.packetDirection.getSelectedValue().equals("OnlyOutgoing") && thePlayer != null && mc.world != null && this.delayingPackets) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      if (ClientManagers.moduleManager.packetHandler.isDelayingIncoming() || ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets()) {
         if (this.targetESP.getSelectedValue().equals("Classic") && ClientManagers.moduleManager.packetHandler.isDelayingIncoming()) {
            BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderClassicTargetBoxes(shaderRenderPass));
         }

         if (ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets()
            && this.playerESP.getSelectedValue().equals("Classic")
            && mc.player != null
            && (mc.options.perspective != 0 || !this.onlyInThirdPerson.getValue())) {
            BlurShadowManager.enableOneShotPass(this.player.isBlurActive(), this.player.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> this.renderClassicPlayerBox(shaderRenderPass2));
         }
      }

      RenderUtil.end3DRender();
   }

   @Override
   public void onRenderEntity(EventRenderEntity event) {
      LivingEntity entity = event.getEntity();
      if (ClientManagers.moduleManager.packetHandler.isDelayingIncoming() && this.isValidEspTarget(entity) && this.isPlayerModelEspMode(this.targetESP)) {
         this.renderTargetModel(event, entity, this.targetESP.getSelectedValue().equals("PlayerModelArmor"));
      }

      if (mc.player != null
         && ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets()
         && mc.player.equals(event.getEntity())
         && this.isPlayerModelEspMode(this.playerESP)
         && (mc.options.perspective != 0 || !this.onlyInThirdPerson.getValue())) {
         this.renderPlayerModel(event, mc.player.getServerPos(), this.playerESP.getSelectedValue().equals("PlayerModelArmor"));
      }
   }

   private boolean shouldFlushForCombatMode() {
      LivingEntity currentCombatTarget = this.getCurrentCombatTarget();
      boolean flag;
      if (this.modes.getSelectedValue().equals("DefaultCombat")) {
         flag = this.shouldFlushDefaultCombat(currentCombatTarget);
      } else {
         if (this.modes.getSelectedValue().equals("CombatOnly") && this.shouldFlushCombatOnly(currentCombatTarget)) {
            return true;
         }

         flag = false;
      }

      return flag;
   }

   private boolean shouldFlushDefaultCombat(LivingEntity entity) {
      if (entity instanceof PlayerEntity && !EntityMovementPredictor.hasInvalidPositionHistory(entity)) {
         PlayerEntity player2 = (PlayerEntity)entity;
         float collisionBorderSize = player2.getPickRadius();
         Box box = player2.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
         Vec3d vec = new Vec3d(mc.player.x, mc.player.y, mc.player.z);
         Vec3d nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(player2);
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.player);
         Vec3d vec2 = new Vec3d(doubles[0], doubles[1] + mc.player.getEyeHeight(), doubles[2]);
         if (vec2.distanceTo(RotationUtil.clampPointToBox(vec2, box)) < vec.distanceTo(nearestPointOnEntity)
            && mc.player.getDistanceToEntityBox(player2) > 3.0F
            && !EntityMovementPredictor.hasInvalidPositionHistory(player2)) {
            for (int i = this.lagTicks.getLastIntValue(); i > 0; i--) {
               double[] doubles2 = PlayerUtil.predictPlayerPosition(i - 1, mc.player);
               Vec3d vec4 = EntityMovementPredictor.predictConstantHorizontalPosition(player2, i);
               Vec3d vec5 = new Vec3d(doubles2[0], doubles2[1] + mc.player.getEyeHeight(), doubles2[2]);
               float f = player2.width / 2.0F;
               Box box2 = new Box(vec4.x - f, vec4.y, vec4.z - f, vec4.x + f, vec4.y + player2.height, vec4.z + f)
                  .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
               if (vec5.distanceTo(RotationUtil.clampPointToBox(vec5, box2)) < 3.0) {
                  return false;
               }
            }
         }

         return true;
      } else {
         for (Entity entity2 : (Iterable<Entity>)(Iterable)mc.world.entities) {
            if (entity2 instanceof PlayerEntity) {
               PlayerEntity player3 = (PlayerEntity)entity2;
               if (!(player3 instanceof LocalClientPlayerEntity)
                  && !ClientManagers.moduleManager.midClick.isFriend(player3)
                  && !ClientManagers.moduleManager.antiBot.isBot(player3)
                  && !ClientManagers.moduleManager.teams.isTeammate(player3)
                  && mc.player.getPrevServerPos().distanceTo(player3.x, player3.y, player3.z) < 6.1) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private boolean shouldFlushCombatOnly(LivingEntity entity) {
      if (entity instanceof PlayerEntity && !EntityMovementPredictor.hasInvalidPositionHistory(entity)) {
         PlayerEntity player2 = (PlayerEntity)entity;
         float collisionBorderSize = player2.getPickRadius();
         Box box = player2.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
         Vec3d vec = new Vec3d(mc.player.x, mc.player.y, mc.player.z);
         Vec3d nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(player2);
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.player);
         Vec3d vec2 = new Vec3d(doubles[0], doubles[1] + mc.player.getEyeHeight(), doubles[2]);
         if (vec2.distanceTo(RotationUtil.clampPointToBox(vec2, box)) < vec.distanceTo(nearestPointOnEntity)
            && mc.player.getDistanceToEntityBox(player2) > 3.0F) {
            for (int i = this.lagTicks.getLastIntValue(); i > 0; i--) {
               double[] doubles2 = PlayerUtil.predictPlayerPosition(i - 1, mc.player);
               Vec3d vec4 = EntityMovementPredictor.predictConstantHorizontalPosition(player2, i);
               Vec3d vec5 = new Vec3d(doubles2[0], doubles2[1] + mc.player.getEyeHeight(), doubles2[2]);
               float f = player2.width / 2.0F;
               Box box2 = new Box(vec4.x - f, vec4.y, vec4.z - f, vec4.x + f, vec4.y + player2.height, vec4.z + f)
                  .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
               if (vec5.distanceTo(RotationUtil.clampPointToBox(vec5, box2)) < 3.0) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return true;
      }
   }

   private LivingEntity getCurrentCombatTarget() {
      return CombatTargetUtil.getActiveTarget();
   }

   private boolean isValidEspTarget(Entity entity) {
      return this.targetSelection.getTargetFilter().matches(entity);
   }

   private boolean isPlayerModelEspMode(StringValue booleansSetting) {
      return booleansSetting.getSelectedValue().equals("PlayerModel") || booleansSetting.getSelectedValue().equals("PlayerModelArmor");
   }

   public void renderTargetModel(EventRenderEntity event, LivingEntity entity, boolean flag) {
      double d = entity.prevInterpolatedServerPos.x + (entity.interpolatedServerPos.x - entity.prevInterpolatedServerPos.x) * mc.getTimer().partialTick;
      double d2 = entity.prevInterpolatedServerPos.y + (entity.interpolatedServerPos.y - entity.prevInterpolatedServerPos.y) * mc.getTimer().partialTick;
      double d3 = entity.prevInterpolatedServerPos.z + (entity.interpolatedServerPos.z - entity.prevInterpolatedServerPos.z) * mc.getTimer().partialTick;
      BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
      LivingEntityRenderer renderer = event.getRenderer();
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderTargetModelPass(event, entity, renderer, d, d2, d3, flag, shaderRenderPass));
   }

   public void renderPlayerModel(EventRenderEntity event, Vec3d vec, boolean flag) {
      BlurShadowManager.enableOneShotPass(this.player.isBlurActive(), this.player.isShadowActive());
      LivingEntityRenderer renderer = event.getRenderer();
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderPlayerModelPass(event, renderer, vec, flag, shaderRenderPass));
   }

   private void rerollLagDurations() {
      this.lagTicks.nextValue();
      this.lagBreakTicks.nextValue();
      this.movePacketCounter = 0;
   }

   private void flushAndResetPulse() {
      this.delayingPackets = false;
      this.movePacketCounter = 0;
      this.rerollLagDurations();
   }

   private static void renderPlayerModelPass(
      EventRenderEntity event, LivingEntityRenderer rendererLivingEntity, Vec3d vec, boolean flag, ShaderRenderPass shaderRenderPass
   ) {
      double zCoord = vec.z;
      double yCoord = vec.y;
      double xCoord = vec.x;
      event.renderEntityModel(mc.player, rendererLivingEntity, xCoord, yCoord, zCoord, flag);
   }

   private static void renderTargetModelPass(
      EventRenderEntity event,
      LivingEntity entity,
      LivingEntityRenderer rendererLivingEntity,
      double d,
      double d2,
      double d3,
      boolean flag,
      ShaderRenderPass shaderRenderPass
   ) {
      event.renderEntityModel(entity, rendererLivingEntity, d, d2, d3, flag);
   }

   private void renderClassicPlayerBox(ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawEntityEspBox(mc.player, this.classicColor2, (float)this.lineWidthMe.getValue(), 255, false);
   }

   private void renderClassicTargetBoxes(ShaderRenderPass shaderRenderPass) {
      for (LivingEntity entity : (Iterable<LivingEntity>)(Iterable)this.renderedTargets) {
         if (!(entity instanceof LocalClientPlayerEntity)) {
            RenderUtil.drawEntityEspBox(entity, this.classicColor, (float)this.lineWidthTarget.getValue(), 255, this.smoothRendering.getValue());
            BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
         }
      }
   }

   private void checkNearbySplashPotion(Entity entity) {
      double distanceToEntity = mc.player.distanceTo(entity);
      double distance2DToEntity = mc.player.getDistance2DToEntity(entity);
      if (distanceToEntity < 2.0 && distance2DToEntity < 1.0) {
         this.flushAndResetPulse();
      }
   }

   private boolean isPlayerLineWidthVisible() {
      return this.playerESP.getSelectedValue().equals("Classic");
   }

   private boolean isPlayerClassicColorVisible() {
      return this.playerESP.getSelectedValue().equals("Classic");
   }

   private boolean isTargetBlurShadowVisible() {
      return !this.targetESP.getSelectedValue().equals("None");
   }

   private boolean isSmoothRenderingVisible() {
      return !this.targetESP.getSelectedValue().equals("None");
   }

   private boolean isTargetClassicColorVisible() {
      return this.targetESP.getSelectedValue().equals("Classic");
   }

   private boolean isCombatModesVisible() {
      return this.packetDirection.getSelectedValue().equals("OnlyOutgoing");
   }
}
