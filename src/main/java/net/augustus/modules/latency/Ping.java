package net.augustus.modules.latency;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.augustus.ClientManagers;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMotion;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventRenderEntity;
import net.augustus.events.listeners.AsyncTickListener;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.RenderEntityListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.render.Projectiles;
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
import net.augustus.settings.options.PingFlushConditionOption;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.network.PacketFlushMarker;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.CloseInventoryMenuC2SPacket;
import net.minecraft.network.packet.c2s.play.InventoryMenuClickSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.SelectSlotC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.Action;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class Ping
   extends Module
   implements PacketDelayListener,
   LoadWorldListener,
   AttackEntityListener,
   RenderListener,
   RenderEntityListener,
   TickListener,
   MotionListener,
   ClickListener,
   AsyncTickListener {
   private final SettingGroup incomingGroup = new SettingGroup(this, "IncomingGroup");
   private final PingDelayController incomingController = new PingDelayController(this, "Incoming", this.incomingGroup);
   private final SettingGroup outgoingGroup = new SettingGroup(this, "OutgoingGroup");
   private final PingDelayController outgoingController = new PingDelayController(this, "Outgoing", this.outgoingGroup);
   private final BooleanValue combatMode = new BooleanValue(this, "CombatMode", false, this.outgoingGroup);
   private final RandomizedRangeSettings pingStartDelay;
   private final DoubleValue resetPingAtDistanceToTarget;
   private final BooleanValue failRate;
   private final RandomizedRangeSettings failInterval;
   private final BooleanValue limitDistanceToTarget;
   private final DoubleValue maxDistanceToTarget;
   public final TargetSelectionSettings combatTargetSelection;
   private final SettingGroup flushConditionsGroup;
   private final MultiOptionSetting flushConditions;
   private final SettingGroup targetESPs;
   public final StringValue targetESP;
   private final ColorSetting classicColor;
   private final DoubleValue lineWidthTarget;
   private final BooleanValue smoothRendering;
   public final BlurShadowSettings target;
   public final TargetSelectionSettings render;
   private final SettingGroup playerESPs;
   public final StringValue playerESP;
   private final ColorSetting classicColor2;
   private final DoubleValue lineWidthMe;
   public final BlurShadowSettings player;
   private final BooleanValue onlyInThirdPerson;
   private final TimeHelper flushMarkerTimer;
   private final List renderedTargets;
   private final AtomicBoolean combatPaused;
   private final TimeHelper combatStartTimer;
   private final AtomicBoolean outgoingDelayedSinceAttack;
   private int failHitCounter;
   private volatile LivingEntity lastAttackedTarget;
   private final TimeHelper targetTimeoutTimer;
   private final AtomicLong lastOutgoingDelayTimeMs;
   private final AtomicBoolean hurtTimeCounted;
   private volatile boolean targetMovedAway;
   private volatile boolean incomingProjectileDetected;

   public Ping() {
      super("Ping", "Verzögerung", new Color(235, 64, 52), Categorys.LATENCY);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "PingStartDelay", 100.0, 150.0, 0.0, 1000.0, 0, this.outgoingGroup)
         .withoutNotInARow();
      BooleanValue combatMode2 = this.combatMode;
      BooleanValue booleanValue = combatMode2;
      this.pingStartDelay = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> booleanValue.getValue());
      DoubleValue resetPingAtDistanceToTarget2 = new DoubleValue(this, "ResetPingAtDistanceToTarget", 3.05, 3.0, 4.0, 2, this.outgoingGroup);
      combatMode2 = this.combatMode;
      BooleanValue booleanValue2 = combatMode2;
      this.resetPingAtDistanceToTarget = resetPingAtDistanceToTarget2.visibleWhen(() -> booleanValue2.getValue());
      BooleanValue booleanValue3 = new BooleanValue(this, "FailRate", false, this.outgoingGroup);
      combatMode2 = this.combatMode;
      BooleanValue booleanValue4 = combatMode2;
      this.failRate = (BooleanValue)booleanValue3.withVisibility(() -> booleanValue4.getValue());
      this.failInterval = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "FailInterval", 3.0, 4.0, 0.0, 10.0, 0, this.outgoingGroup)
         .withoutNotInARow()
         .withVisibility(() -> this.isFailIntervalVisible());
      this.limitDistanceToTarget = new BooleanValue(this, "LimitDistanceToTarget", false, this.outgoingGroup);
      this.maxDistanceToTarget = new DoubleValue(this, "MaxDistanceToTarget", 6.0, 3.0, 15.0, 1, this.outgoingGroup);
      TargetSelectionSettings targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter(), this.outgoingGroup);
      combatMode2 = this.combatMode;
      BooleanValue booleanValue5 = combatMode2;
      this.combatTargetSelection = targetSelectionSettings.withVisibility(() -> booleanValue5.getValue());
      this.flushConditionsGroup = (SettingGroup)new SettingGroup(this, "FlushConditionsGroup").withDisplayName("FlushConditions");
      this.flushConditions = new MultiOptionSetting(this, "FlushConditions", PingFlushConditionOption.values(), this.flushConditionsGroup);
      this.targetESPs = new SettingGroup(this, "TargetESPs");
      this.targetESP = new StringValue(this, "TargetESP", "Classic", new String[]{"None", "Classic", "PlayerModel", "PlayerModelArmor"}, this.targetESPs);
      Color color2 = new Color(0, 255, 0, 255);
      SettingGroup targetESPs2 = this.targetESPs;
      Color color3 = color2;
      String str2 = "ClassicColorTarget";
      this.classicColor = (ColorSetting)((ColorSetting)new ColorSetting(this, str2, color3, targetESPs2).withDisplayName("ClassicColor"))
         .withVisibility(() -> this.isTargetClassicColorVisible());
      this.lineWidthTarget = new DoubleValue(this, "LineWidthTarget", 3.0, 0.0, 10.0, 0, this.targetESPs)
         .named("LineWidth")
         .visibleWhen(() -> this.isTargetLineWidthVisible());
      combatMode2 = new BooleanValue(this, "SmoothRendering", false, this.targetESPs);
      this.smoothRendering = (BooleanValue)combatMode2.withVisibility(() -> this.isSmoothRenderingVisible());
      this.target = ((BlurShadowSettings)new BlurShadowSettings(this, "Target", this.targetESPs).withVisibility(() -> this.isTargetBlurShadowVisible()))
         .disableBlurByDefault();
      TargetSelectionSettings targetSelectionSettings2 = new TargetSelectionSettings(this, "Render", TargetFilterPresets.createRenderFilter(), this.targetESPs);
      SettingVisibilityCondition condition10 = () -> !this.targetESP.getSelectedValue().equals("None");
      this.render = targetSelectionSettings2.withVisibility(condition10);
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
      this.player = ((BlurShadowSettings)new BlurShadowSettings(this, "Player", this.playerESPs).withVisibility(() -> this.isPlayerBlurShadowVisible()))
         .disableBlurByDefault();
      this.onlyInThirdPerson = new BooleanValue(this, "OnlyInThirdPerson", true, this.playerESPs);
      this.flushMarkerTimer = new TimeHelper();
      this.renderedTargets = new ArrayList();
      this.combatPaused = new AtomicBoolean(false);
      this.combatStartTimer = new TimeHelper();
      this.outgoingDelayedSinceAttack = new AtomicBoolean(false);
      this.failHitCounter = 0;
      this.lastAttackedTarget = null;
      this.targetTimeoutTimer = new TimeHelper();
      this.lastOutgoingDelayTimeMs = new AtomicLong(System.currentTimeMillis());
      this.hurtTimeCounted = new AtomicBoolean(false);
      this.targetMovedAway = false;
      this.incomingProjectileDetected = false;

      for (PingFlushConditionOption pingFlushConditionOption : PingFlushConditionOption.values()) {
         SettingGroup settingGroup = new SettingGroup(this, "Group" + pingFlushConditionOption.getName(), this.flushConditionsGroup);
         settingGroup = (SettingGroup)settingGroup.withDisplayName(pingFlushConditionOption.getName());
         SettingGroup settingGroup2 = settingGroup.visibleWhen(pingFlushConditionOption::isSelected);
         PingFlushConditionOption.setFlushDurationSetting(
            pingFlushConditionOption,
            new DoubleValue(this, "FlushDuration" + pingFlushConditionOption.getName(), 200.0, 20.0, 1000.0, 0, settingGroup2).named("FlushCondition")
         );
      }
   }

   @Override
   public void onEnable() {
      this.sendChatMessage("Ping");
      this.combatPaused.set(false);
      this.outgoingController.resetAccelerationState();
      this.incomingController.resetAccelerationState();
   }

   @Override
   public void onDisable() {
      this.sendChatMessage("Pong");
      this.renderedTargets.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(31);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(61);
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      this.handleIncomingFlushTriggers(event.getPacket());
      if (this.isAnyFlushConditionActive()) {
         event.setIncomingDelayMs(this.incomingController.stepDecelerationAndGetDelay());
      } else {
         int n2 = this.incomingController.resumeAndGetDelay();
         if (n2 > 0) {
            event.setIncomingDelayMs(n2);
         }
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      this.handleOutgoingFlushTriggers(event.getPacket());
      boolean canDelay = !this.combatMode.getValue() || !this.combatPaused.get() && this.combatStartTimer.reached(this.pingStartDelay.getLastIntValue());
      if (canDelay && !this.isAnyFlushConditionActive()) {
         int n = this.outgoingController.resumeAndGetDelay();
         if (n > 0) {
            this.lastOutgoingDelayTimeMs.set(System.currentTimeMillis());
            this.hurtTimeCounted.set(false);
            this.targetMovedAway = false;
            event.setOutgoingDelayMs(n);
            this.outgoingDelayedSinceAttack.set(true);
         }
      } else {
         event.setOutgoingDelayMs(this.outgoingController.stepDecelerationAndGetDelay());
      }
   }

   @Override
   public void onAsyncTick() {
      this.incomingController.updateAsync();
      this.outgoingController.updateAsync();
   }

   @Override
   public void onClick(EventClick event) {
      if (PingFlushConditionOption.HOLDING_BLOCKS.isSelected()
         && mc.player != null
         && mc.player.getItemInHand() != null
         && mc.player.getItemInHand().getItem() instanceof BlockItem) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.HOLDING_BLOCKS).reset();
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (mc.player != null) {
         if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.SPRINT_RESET) && mc.player.isSprinting() != mc.player.isServerSprintState()) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.SPRINT_RESET).reset();
         }

         if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.SPLASH_POTION)) {
            ((java.util.List<net.minecraft.entity.Entity>)(java.util.List)mc.world.entities).stream().filter(obj -> obj instanceof PotionEntity).forEach(obj2 -> {
               double distanceToEntity = mc.player.distanceTo((Entity)obj2);
               double distance2DToEntity = mc.player.getDistance2DToEntity((Entity)obj2);
               if (distanceToEntity < 2.0 && distance2DToEntity < 1.0) {
                  PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.SPLASH_POTION).reset();
               }
            });
         }

         if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.OPEN_GUI) && !mc.isNotInGui()) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.OPEN_GUI).reset();
         }

         if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.STANDING_STILL) && !MoveUtil.isMoving()) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.STANDING_STILL).reset();
         }

         if (BlockUtil.isScaffoldActiveAndValid() && PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.SCAFFOLD_TOGGLED)) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.SCAFFOLD_TOGGLED).reset();
         }

         if (PingFlushConditionOption.USE_ITEM.isSelected() && mc.player.hasItemInUse()) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.USE_ITEM).reset();
         }

         if (mc.getNetworkHandler() != null && mc.getNetworkHandler().getConnection() != null) {
            mc.getNetworkHandler().getConnection().receivePacketAsync(new PacketFlushMarker());
            mc.getNetworkHandler().getConnection().send(new PacketFlushMarker());
         }
      }
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (mc.world != null && this.combatMode.getValue() && this.outgoingController.getConfiguredMaxDelay() > 0.0 && event.getTarget() instanceof LivingEntity) {
         this.lastAttackedTarget = (LivingEntity)event.getTarget();
         this.targetTimeoutTimer.reset();
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.lastAttackedTarget = null;
   }

   @Override
   public void onTick() {
      this.renderedTargets.clear();
      boolean flag = false;
      if (this.targetTimeoutTimer.reached(2000L)) {
         this.lastAttackedTarget = null;
      }

      LivingEntity lastAttackedTarget2 = this.lastAttackedTarget;
      if (this.failRate.getValue() && lastAttackedTarget2 != null) {
         if (mc.player.distanceTo(lastAttackedTarget2) > 4.5 && this.failHitCounter >= this.failInterval.getLastIntValue()) {
            this.targetMovedAway = true;
         }

         if (lastAttackedTarget2.damagedTimer == 10
            && (
               System.currentTimeMillis() - this.lastOutgoingDelayTimeMs.get() <= 200L && !this.hurtTimeCounted.get()
                  || this.failHitCounter >= this.failInterval.getLastIntValue() && this.targetMovedAway
            )) {
            this.failHitCounter++;
            this.hurtTimeCounted.set(true);
         }
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.PROJECTILE)) {
         this.incomingProjectileDetected = this.isProjectileHeadingTowardsPlayer();
      }

      boolean flag2 = true;

      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (this.isRenderTarget(entity)) {
            this.renderedTargets.add((LivingEntity)entity);
         }

         if (this.isCombatTarget(entity)) {
            LivingEntity entity2 = (LivingEntity)entity;
            if (this.outgoingController.getConfiguredMaxDelay() > 0.0 && this.combatMode.getValue()) {
               double distanceToEntityBox = mc.player.getDistanceToEntityBox(entity2);
               if (distanceToEntityBox < this.resetPingAtDistanceToTarget.getValue()) {
                  if (!this.combatPaused.get()) {
                     this.pingStartDelay.nextInt();
                  }

                  this.combatPaused.set(true);
                  mc.getNetworkHandler().getConnection().send(new PacketFlushMarker());
                  this.combatStartTimer.reset();
                  flag = true;
               } else if (mc.player.getDistanceToEntityBox(entity2) < 15.0F) {
                  Vec3d vec = new Vec3d(mc.player.prevX, mc.player.prevY + mc.player.getEyeHeight(), mc.player.prevZ);
                  float collisionBorderSize = entity2.getPickRadius();
                  boolean flag3 = distanceToEntityBox
                     > vec.distanceTo(
                        RotationUtil.clampPointToBox(vec, entity2.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize))
                     );
                  float f = mc.player.width / 2.0F;
                  float collisionBorderSize2 = mc.player.getPickRadius();
                  Box box2 = new Box(
                        mc.player.getServerPos().x - f,
                        mc.player.getServerPos().y,
                        mc.player.getServerPos().z - f,
                        mc.player.getServerPos().x + f,
                        mc.player.getServerPos().y + mc.player.height,
                        mc.player.getServerPos().z + f
                     )
                     .grown(collisionBorderSize2, collisionBorderSize2, collisionBorderSize2);
                  Vec3d vec3 = new Vec3d(entity2.realPosX, entity2.realPosY, entity2.realPosZ);
                  Vec3d vec4 = RotationUtil.clampPointToBox(vec3, box2);
                  if (flag3 && vec3.distanceTo(vec4) < 5.0) {
                     this.combatPaused.set(true);
                     mc.getNetworkHandler().getConnection().send(new PacketFlushMarker());
                     flag = true;
                  }
               }
            }

            if (flag2) {
               flag2 = this.isTargetOutsideMaxDistance(entity2);
            }
         }
      }

      if (!flag) {
         if (this.failRate.getValue()) {
            if (this.failHitCounter == this.failInterval.getLastIntValue()) {
               this.combatPaused.set(true);
               return;
            }

            if (this.failHitCounter > this.failInterval.getLastIntValue()) {
               this.failHitCounter = 0;
               this.failInterval.nextValue();
            }
         }

         this.combatPaused.set(flag2);
      }
   }

   private boolean isTargetOutsideMaxDistance(LivingEntity entity) {
      return this.limitDistanceToTarget.getValue() ? mc.player.getDistanceToEntityBox(entity) >= this.maxDistanceToTarget.getValue() : false;
   }

   private boolean isProjectileHeadingTowardsPlayer() {
      if (this.outgoingController.getCurrentDelayMs() > 0) {
         ArrayList list = new ArrayList();
         LocalClientPlayerEntity thePlayer = mc.player;
         Vec3d serverPos = thePlayer.getServerPos();
         if (serverPos == null) {
            return false;
         }

         Projectiles.simulateLoadedProjectiles(list, Math.min(serverPos.y, thePlayer.y));
         if (!list.isEmpty()) {
            float collisionBorderSize = thePlayer.getPickRadius();
            Box box2 = thePlayer.getShape()
               .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize)
               .union(EntityBoundsUtil.createPlayerBoundingBox(serverPos, true));

            for (int i = 0; i < list.size(); i++) {
               ArrayList list2 = (ArrayList)list.get(i);

               for (int j = 0; j < list2.size(); j++) {
                  if (box2.contains((Vec3d)list2.get(j))) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.flushMarkerTimer.reached(3L)) {
         this.flushMarkerTimer.reset();
         mc.getNetworkHandler().getConnection().receivePacketAsync(new PacketFlushMarker());
         mc.getNetworkHandler().getConnection().send(new PacketFlushMarker());
      }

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
      if (ClientManagers.moduleManager.packetHandler.isDelayingIncoming() && this.isRenderTarget(entity) && this.isPlayerModelEspMode(this.targetESP)) {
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

   private void handleOutgoingFlushTriggers(Packet packet) {
      if (this.combatMode.getValue()
         && packet instanceof PlayerInteractEntityC2SPacket
         && ((PlayerInteractEntityC2SPacket)packet).getAction() == Action.ATTACK
         && this.outgoingDelayedSinceAttack.compareAndSet(true, false)) {
         this.combatStartTimer.reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.ATTACK)
         && packet instanceof PlayerInteractEntityC2SPacket
         && ((PlayerInteractEntityC2SPacket)packet).getAction() == Action.ATTACK) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.ATTACK).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.INVENTORY_ACTIONS)
         && (packet instanceof InventoryMenuClickSlotC2SPacket || packet instanceof CloseInventoryMenuC2SPacket)) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.INVENTORY_ACTIONS).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.BREAK_BLOCKS) && packet instanceof PlayerHandActionC2SPacket) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.BREAK_BLOCKS).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.PROJECTILE)
         && packet instanceof PlayerMoveC2SPacket
         && this.incomingProjectileDetected) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.PROJECTILE).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.SLOT_SWITCH) && packet instanceof SelectSlotC2SPacket) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.SLOT_SWITCH).reset();
      }

      if (packet instanceof PlayerUseC2SPacket && PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.PLACE_BLOCK)) {
         PlayerUseC2SPacket packet2 = (PlayerUseC2SPacket)packet;
         if (packet2.getFaceX() != 0.0F && packet2.getFaceY() != 0.0F && packet2.getFaceZ() != 0.0F && packet2.getFace() != 255) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.PLACE_BLOCK).reset();
         }
      }
   }

   private void handleIncomingFlushTriggers(Packet packet) {
      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.VELOCITY) && packet instanceof EntityVelocityS2CPacket) {
         EntityVelocityS2CPacket packet2 = (EntityVelocityS2CPacket)packet;
         LocalClientPlayerEntity thePlayer = mc.player;
         if (thePlayer != null && packet2.getId() == thePlayer.getNetworkId()) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.VELOCITY).reset();
         }
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.EXPLOSION) && packet instanceof ExplosionS2CPacket) {
         ExplosionS2CPacket packet3 = (ExplosionS2CPacket)packet;
         if (packet3.getMotionX() != 0.0F || packet3.getMotionY() != 0.0F || packet3.getMotionZ() != 0.0F) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.EXPLOSION).reset();
         }
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.TELEPORT) && packet instanceof PlayerMoveS2CPacket) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.TELEPORT).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.WORLD_CHANGE) && packet instanceof PlayerRespawnS2CPacket) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.WORLD_CHANGE).reset();
      }
   }

   private boolean isAnyFlushConditionActive() {
      for (PingFlushConditionOption pingFlushConditionOption : PingFlushConditionOption.values()) {
         if (!PingFlushConditionOption.getFlushTimer(pingFlushConditionOption)
            .reached(PingFlushConditionOption.getFlushDurationSetting(pingFlushConditionOption).getValue())) {
            return true;
         }
      }

      return false;
   }

   private boolean isCombatTarget(Entity entity) {
      return this.combatTargetSelection.getTargetFilter().matches(entity);
   }

   private boolean isRenderTarget(Entity entity) {
      return this.render.getTargetFilter().matches(entity);
   }

   private boolean isPlayerModelEspMode(StringValue booleansSetting) {
      return booleansSetting.getSelectedValue().equals("PlayerModel") || booleansSetting.getSelectedValue().equals("PlayerModelArmor");
   }

   public void renderTargetModel(EventRenderEntity event, LivingEntity entity, boolean flag) {
      double d;
      double d2;
      double d3;
      if (this.smoothRendering.getValue() && entity.interpolatedServerPos != null && entity.prevInterpolatedServerPos != null) {
         d = entity.prevInterpolatedServerPos.x + (entity.interpolatedServerPos.x - entity.prevInterpolatedServerPos.x) * mc.getTimer().partialTick;
         d2 = entity.prevInterpolatedServerPos.y + (entity.interpolatedServerPos.y - entity.prevInterpolatedServerPos.y) * mc.getTimer().partialTick;
         d3 = entity.prevInterpolatedServerPos.z + (entity.interpolatedServerPos.z - entity.prevInterpolatedServerPos.z) * mc.getTimer().partialTick;
      } else {
         d = entity.prevRawServerPos.x + (entity.rawServerPos.x - entity.prevRawServerPos.x) * mc.getTimer().partialTick;
         d2 = entity.prevRawServerPos.y + (entity.rawServerPos.y - entity.prevRawServerPos.y) * mc.getTimer().partialTick;
         d3 = entity.prevRawServerPos.z + (entity.rawServerPos.z - entity.prevRawServerPos.z) * mc.getTimer().partialTick;
      }

      BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
      LivingEntityRenderer renderer = event.getRenderer();
      double d4 = d3;
      double d5 = d2;
      double d6 = d;
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderTargetModelPass(event, entity, renderer, d6, d5, d4, flag, shaderRenderPass));
   }

   public void renderPlayerModel(EventRenderEntity event, Vec3d vec, boolean flag) {
      BlurShadowManager.enableOneShotPass(this.player.isBlurActive(), this.player.isShadowActive());
      LivingEntityRenderer renderer = event.getRenderer();
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderPlayerModelPass(event, renderer, vec, flag, shaderRenderPass));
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
      RenderUtil.drawEntityEspBox(mc.player, this.classicColor2, (float)this.lineWidthMe.getValue(), 255, true);
   }

   private void renderClassicTargetBoxes(ShaderRenderPass shaderRenderPass) {
      for (LivingEntity entity : (Iterable<LivingEntity>)(Iterable)this.renderedTargets) {
         if (!(entity instanceof LocalClientPlayerEntity)) {
            RenderUtil.drawEntityEspBox(entity, this.classicColor, (float)this.lineWidthTarget.getValue(), 255, this.smoothRendering.getValue());
            BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
         }
      }
   }

   private boolean isPlayerBlurShadowVisible() {
      return !this.playerESP.getSelectedValue().equals("None");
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

   private boolean isTargetLineWidthVisible() {
      return this.targetESP.getSelectedValue().equals("Classic");
   }

   private boolean isTargetClassicColorVisible() {
      return this.targetESP.getSelectedValue().equals("Classic");
   }

   private boolean isFailIntervalVisible() {
      return this.failRate.getValue() && this.failRate.isVisible();
   }
}
