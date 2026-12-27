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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_21412062;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45955098;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88033048;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_98608386;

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
   private final ArrayList<C_74425583> renderedTargets;
   private int movePacketCounter;
   private boolean delayingPackets;

   public PulseBlink() {
      super("PulseBlink", "Vodafone", Color.black, Categorys.LATENCY);
      Color color2 = new Color(0, 255, 0, 255);
      SettingGroup targetESPs2 = this.targetESPs;
      String str2 = "ClassicColorTarget";
      this.classicColor = (ColorSetting)((ColorSetting)new ColorSetting(this, str2, color2, targetESPs2).withDisplayName("ClassicColor"))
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
      str2 = "ClassicColorMe";
      this.classicColor2 = (ColorSetting)((ColorSetting)new ColorSetting(this, str2, color2, targetESPs2).withDisplayName("ClassicColor"))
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
      EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.f_26407825.f_97717459);
      entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelection.getTargetFilter());
      entityTargetSelector.forEach(obj -> this.renderedTargets.add((C_74425583)obj));
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (mc.f_28396371 != null) {
         if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.SPRINT_RESET)
            && mc.f_28396371.m_27780286() != mc.f_28396371.isServerSprintState()) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.SPLASH_POTION)) {
            mc.f_26407825.f_97717459.stream().filter(obj -> obj instanceof C_45955098).forEach(obj2 -> this.checkNearbySplashPotion(obj2));
         }
      }
   }

   @Override
   public void onPreTick() {
      if (mc.f_28396371 != null
         && (!PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.STANDING_STILL) || MoveUtil.isMoving())
         && (!BlockUtil.isScaffoldActiveAndValid() || !PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.SCAFFOLD_TOGGLED))) {
         if (this.delayingPackets) {
            if (this.movePacketCounter >= this.lagTicks.getLastIntValue()) {
               this.delayingPackets = false;
               if (mc.m_55181026() != null && mc.m_55181026().m_35397109() != null) {
                  mc.m_55181026().m_35397109().receivePacketAsync(new PacketFlushMarker());
               }

               this.rerollLagDurations();
            }
         } else if (this.movePacketCounter >= this.lagBreakTicks.getLastIntValue()) {
            this.delayingPackets = true;
            this.rerollLagDurations();
         }

         if (this.packetDirection.getSelectedValue().equals("OnlyOutgoing") && this.shouldFlushForCombatMode()) {
            if (mc.m_55181026() != null && mc.m_55181026().m_35397109() != null) {
               mc.m_55181026().m_35397109().receivePacketAsync(new PacketFlushMarker());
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
      if (event.getPacket() instanceof C_20099658) {
         this.movePacketCounter++;
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      C_57778754 thePlayer = mc.f_28396371;
      if (!this.packetDirection.getSelectedValue().equals("OnlyIncoming") && thePlayer != null && mc.f_26407825 != null) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_94816707
            && !this.modes.getSelectedValue().equals("Default")
            && this.packetDirection.getSelectedValue().equals("OnlyOutgoing")
            && this.delayingPackets) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.INVENTORY_ACTIONS)
            && (packet instanceof C_88033048 || packet instanceof C_07273679)) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.BREAK_BLOCKS) && packet instanceof C_98608386) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.USE_ITEM.isSelected() && thePlayer.m_14571956()) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.OPEN_GUI.isSelected() && !mc.isNotInGui()) {
            this.flushAndResetPulse();
         }

         if (PulseBlinkFlushConditionOption.SLOT_SWITCH.isSelected() && packet instanceof C_21412062) {
            this.flushAndResetPulse();
         }

         if (packet instanceof C_18902094 && PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.PLACE_BLOCK)) {
            C_18902094 packet2 = (C_18902094)packet;
            if (packet2.m_67084381() != 0.0F && packet2.m_65351486() != 0.0F && packet2.m_62926051() != 0.0F && packet2.m_16292275() != 255) {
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
      C_03562565 packet = event.getPacket();
      C_57778754 thePlayer = mc.f_28396371;
      if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.VELOCITY) && packet instanceof C_27971442) {
         C_27971442 packet2 = (C_27971442)packet;
         if (thePlayer != null && packet2.m_74342766() == thePlayer.m_27036738()) {
            this.flushAndResetPulse();
         }
      }

      if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.EXPLOSION) && packet instanceof C_04411667) {
         C_04411667 packet3 = (C_04411667)packet;
         if (packet3.getMotionX() != 0.0F || packet3.getMotionY() != 0.0F || packet3.getMotionZ() != 0.0F) {
            this.flushAndResetPulse();
         }
      }

      if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.TELEPORT) && packet instanceof C_24866764) {
         this.flushAndResetPulse();
      }

      if (PulseBlinkFlushConditionOption.isOptionSelected(PulseBlinkFlushConditionOption.WORLD_CHANGE) && packet instanceof C_04694721) {
         this.flushAndResetPulse();
      }

      if (!this.packetDirection.getSelectedValue().equals("OnlyOutgoing") && thePlayer != null && mc.f_26407825 != null && this.delayingPackets) {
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
            && mc.f_28396371 != null
            && (mc.f_58088711.f_33865429 != 0 || !this.onlyInThirdPerson.getValue())) {
            BlurShadowManager.enableOneShotPass(this.player.isBlurActive(), this.player.isShadowActive());
            BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> this.renderClassicPlayerBox(shaderRenderPass2));
         }
      }

      RenderUtil.end3DRender();
   }

   @Override
   public void onRenderEntity(EventRenderEntity event) {
      C_74425583 entity = event.getEntity();
      if (ClientManagers.moduleManager.packetHandler.isDelayingIncoming() && this.isValidEspTarget(entity) && this.isPlayerModelEspMode(this.targetESP)) {
         this.renderTargetModel(event, entity, this.targetESP.getSelectedValue().equals("PlayerModelArmor"));
      }

      if (mc.f_28396371 != null
         && ClientManagers.moduleManager.packetHandler.hasQueuedOutgoingPackets()
         && mc.f_28396371.equals(event.getEntity())
         && this.isPlayerModelEspMode(this.playerESP)
         && (mc.f_58088711.f_33865429 != 0 || !this.onlyInThirdPerson.getValue())) {
         this.renderPlayerModel(event, mc.f_28396371.getServerPos(), this.playerESP.getSelectedValue().equals("PlayerModelArmor"));
      }
   }

   private boolean shouldFlushForCombatMode() {
      C_74425583 currentCombatTarget = this.getCurrentCombatTarget();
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

   private boolean shouldFlushDefaultCombat(C_74425583 entity) {
      if (entity instanceof C_40996800 && !EntityMovementPredictor.hasInvalidPositionHistory(entity)) {
         C_40996800 player2 = (C_40996800)entity;
         float collisionBorderSize = player2.m_27118460();
         C_82690114 box = player2.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
         C_94584382 vec = new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941);
         C_94584382 nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(player2);
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
         C_94584382 vec2 = new C_94584382(doubles[0], doubles[1] + mc.f_28396371.m_75246573(), doubles[2]);
         if (vec2.m_74339345(RotationUtil.clampPointToBox(vec2, box)) < vec.m_74339345(nearestPointOnEntity)
            && mc.f_28396371.getDistanceToEntityBox(player2) > 3.0F
            && !EntityMovementPredictor.hasInvalidPositionHistory(player2)) {
            for (int i = this.lagTicks.getLastIntValue(); i > 0; i--) {
               double[] doubles2 = PlayerUtil.predictPlayerPosition(i - 1, mc.f_28396371);
               C_94584382 vec4 = EntityMovementPredictor.predictConstantHorizontalPosition(player2, i);
               C_94584382 vec5 = new C_94584382(doubles2[0], doubles2[1] + mc.f_28396371.m_75246573(), doubles2[2]);
               float f = player2.f_89295741 / 2.0F;
               C_82690114 box2 = new C_82690114(
                     vec4.f_96140729 - f, vec4.f_95060918, vec4.f_88390642 - f, vec4.f_96140729 + f, vec4.f_95060918 + player2.f_80245663, vec4.f_88390642 + f
                  )
                  .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
               if (vec5.m_74339345(RotationUtil.clampPointToBox(vec5, box2)) < 3.0) {
                  return false;
               }
            }
         }

         return true;
      } else {
         for (C_42232651 entity2 : mc.f_26407825.f_97717459) {
            if (entity2 instanceof C_40996800) {
               C_40996800 player3 = (C_40996800)entity2;
               if (!(player3 instanceof C_57778754)
                  && !ClientManagers.moduleManager.midClick.isFriend(player3)
                  && !ClientManagers.moduleManager.antiBot.isBot(player3)
                  && !ClientManagers.moduleManager.teams.isTeammate(player3)
                  && mc.f_28396371.getPrevServerPos().distanceTo(player3.f_78826675, player3.f_31030949, player3.f_97691941) < 6.1) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   private boolean shouldFlushCombatOnly(C_74425583 entity) {
      if (entity instanceof C_40996800 && !EntityMovementPredictor.hasInvalidPositionHistory(entity)) {
         C_40996800 player2 = (C_40996800)entity;
         float collisionBorderSize = player2.m_27118460();
         C_82690114 box = player2.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
         C_94584382 vec = new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941);
         C_94584382 nearestPointOnEntity = RotationUtil.getNearestPointOnEntity(player2);
         double[] doubles = PlayerUtil.predictPlayerPosition(0, mc.f_28396371);
         C_94584382 vec2 = new C_94584382(doubles[0], doubles[1] + mc.f_28396371.m_75246573(), doubles[2]);
         if (vec2.m_74339345(RotationUtil.clampPointToBox(vec2, box)) < vec.m_74339345(nearestPointOnEntity)
            && mc.f_28396371.getDistanceToEntityBox(player2) > 3.0F) {
            for (int i = this.lagTicks.getLastIntValue(); i > 0; i--) {
               double[] doubles2 = PlayerUtil.predictPlayerPosition(i - 1, mc.f_28396371);
               C_94584382 vec4 = EntityMovementPredictor.predictConstantHorizontalPosition(player2, i);
               C_94584382 vec5 = new C_94584382(doubles2[0], doubles2[1] + mc.f_28396371.m_75246573(), doubles2[2]);
               float f = player2.f_89295741 / 2.0F;
               C_82690114 box2 = new C_82690114(
                     vec4.f_96140729 - f, vec4.f_95060918, vec4.f_88390642 - f, vec4.f_96140729 + f, vec4.f_95060918 + player2.f_80245663, vec4.f_88390642 + f
                  )
                  .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
               if (vec5.m_74339345(RotationUtil.clampPointToBox(vec5, box2)) < 3.0) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return true;
      }
   }

   private C_74425583 getCurrentCombatTarget() {
      return CombatTargetUtil.getActiveTarget();
   }

   private boolean isValidEspTarget(C_42232651 entity) {
      return this.targetSelection.getTargetFilter().matches(entity);
   }

   private boolean isPlayerModelEspMode(StringValue booleansSetting) {
      return booleansSetting.getSelectedValue().equals("PlayerModel") || booleansSetting.getSelectedValue().equals("PlayerModelArmor");
   }

   public void renderTargetModel(EventRenderEntity event, C_74425583 entity, boolean flag) {
      double d = entity.prevInterpolatedServerPos.f_96140729
         + (entity.interpolatedServerPos.f_96140729 - entity.prevInterpolatedServerPos.f_96140729) * mc.getTimer().f_09102819;
      double d2 = entity.prevInterpolatedServerPos.f_95060918
         + (entity.interpolatedServerPos.f_95060918 - entity.prevInterpolatedServerPos.f_95060918) * mc.getTimer().f_09102819;
      double d3 = entity.prevInterpolatedServerPos.f_88390642
         + (entity.interpolatedServerPos.f_88390642 - entity.prevInterpolatedServerPos.f_88390642) * mc.getTimer().f_09102819;
      BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
      C_71252617 renderer = event.getRenderer();
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderTargetModelPass(event, entity, renderer, d, d2, d3, flag, shaderRenderPass));
   }

   public void renderPlayerModel(EventRenderEntity event, C_94584382 vec, boolean flag) {
      BlurShadowManager.enableOneShotPass(this.player.isBlurActive(), this.player.isShadowActive());
      C_71252617 renderer = event.getRenderer();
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
      EventRenderEntity event, C_71252617 rendererLivingEntity, C_94584382 vec, boolean flag, ShaderRenderPass shaderRenderPass
   ) {
      double zCoord = vec.f_88390642;
      double yCoord = vec.f_95060918;
      double xCoord = vec.f_96140729;
      event.renderEntityModel(mc.f_28396371, rendererLivingEntity, xCoord, yCoord, zCoord, flag);
   }

   private static void renderTargetModelPass(
      EventRenderEntity event,
      C_74425583 entity,
      C_71252617 rendererLivingEntity,
      double d,
      double d2,
      double d3,
      boolean flag,
      ShaderRenderPass shaderRenderPass
   ) {
      event.renderEntityModel(entity, rendererLivingEntity, d, d2, d3, flag);
   }

   private void renderClassicPlayerBox(ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawEntityEspBox(mc.f_28396371, this.classicColor2, (float)this.lineWidthMe.getValue(), 255, false);
   }

   private void renderClassicTargetBoxes(ShaderRenderPass shaderRenderPass) {
      for (C_74425583 entity : this.renderedTargets) {
         if (!(entity instanceof C_57778754)) {
            RenderUtil.drawEntityEspBox(entity, this.classicColor, (float)this.lineWidthTarget.getValue(), 255, this.smoothRendering.getValue());
            BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
         }
      }
   }

   private void checkNearbySplashPotion(C_42232651 entity) {
      double distanceToEntity = mc.f_28396371.m_22973163(entity);
      double distance2DToEntity = mc.f_28396371.getDistance2DToEntity(entity);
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
