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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_07273679;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_21412062;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45955098;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88033048;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_94816707.C_11587539;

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
   private final List<C_74425583> renderedTargets;
   private final AtomicBoolean combatPaused;
   private final TimeHelper combatStartTimer;
   private final AtomicBoolean outgoingDelayedSinceAttack;
   private int failHitCounter;
   private volatile C_74425583 lastAttackedTarget;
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
      final BooleanValue combatMode3 = this.combatMode;
      this.combatTargetSelection = targetSelectionSettings.withVisibility(() -> combatMode3.getValue());
      this.flushConditionsGroup = (SettingGroup)new SettingGroup(this, "FlushConditionsGroup").withDisplayName("FlushConditions");
      this.flushConditions = new MultiOptionSetting(this, "FlushConditions", PingFlushConditionOption.values(), this.flushConditionsGroup);
      this.targetESPs = new SettingGroup(this, "TargetESPs");
      this.targetESP = new StringValue(this, "TargetESP", "Classic", new String[]{"None", "Classic", "PlayerModel", "PlayerModelArmor"}, this.targetESPs);
      Color color2 = new Color(0, 255, 0, 255);
      SettingGroup targetESPs2 = this.targetESPs;
      String str2 = "ClassicColorTarget";
      this.classicColor = (ColorSetting)((ColorSetting)new ColorSetting(this, str2, color2, targetESPs2).withDisplayName("ClassicColor"))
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
      str2 = "ClassicColorMe";
      this.classicColor2 = (ColorSetting)((ColorSetting)new ColorSetting(this, str2, color2, targetESPs2).withDisplayName("ClassicColor"))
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
      boolean canDelay = !this.combatMode.getValue() || !this.combatPaused.get() && this.combatStartTimer.reached((long)this.pingStartDelay.getLastIntValue());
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
         && mc.f_28396371 != null
         && mc.f_28396371.m_01577449() != null
         && mc.f_28396371.m_01577449().m_23235460() instanceof C_71827890) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.HOLDING_BLOCKS).reset();
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (mc.f_28396371 != null) {
         if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.SPRINT_RESET)
            && mc.f_28396371.m_27780286() != mc.f_28396371.isServerSprintState()) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.SPRINT_RESET).reset();
         }

         if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.SPLASH_POTION)) {
            mc.f_26407825.f_97717459.stream().filter(obj -> obj instanceof C_45955098).forEach(obj2 -> {
               double distanceToEntity = mc.f_28396371.m_22973163(obj2);
               double distance2DToEntity = mc.f_28396371.getDistance2DToEntity(obj2);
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

         if (PingFlushConditionOption.USE_ITEM.isSelected() && mc.f_28396371.m_14571956()) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.USE_ITEM).reset();
         }

         if (mc.m_55181026() != null && mc.m_55181026().m_35397109() != null) {
            mc.m_55181026().m_35397109().receivePacketAsync(new PacketFlushMarker());
            mc.m_55181026().m_35397109().m_48086380(new PacketFlushMarker());
         }
      }
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      if (mc.f_26407825 != null
         && this.combatMode.getValue()
         && this.outgoingController.getConfiguredMaxDelay() > 0.0
         && event.getTarget() instanceof C_74425583) {
         this.lastAttackedTarget = (C_74425583)event.getTarget();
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

      C_74425583 lastAttackedTarget2 = this.lastAttackedTarget;
      if (this.failRate.getValue() && lastAttackedTarget2 != null) {
         if (mc.f_28396371.m_22973163(lastAttackedTarget2) > 4.5 && this.failHitCounter >= this.failInterval.getLastIntValue()) {
            this.targetMovedAway = true;
         }

         if (lastAttackedTarget2.f_51635995 == 10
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

      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         if (this.isRenderTarget(entity)) {
            this.renderedTargets.add((C_74425583)entity);
         }

         if (this.isCombatTarget(entity)) {
            C_74425583 entity2 = (C_74425583)entity;
            if (this.outgoingController.getConfiguredMaxDelay() > 0.0 && this.combatMode.getValue()) {
               double distanceToEntityBox = mc.f_28396371.getDistanceToEntityBox(entity2);
               if (distanceToEntityBox < this.resetPingAtDistanceToTarget.getValue()) {
                  if (!this.combatPaused.get()) {
                     this.pingStartDelay.nextInt();
                  }

                  this.combatPaused.set(true);
                  mc.m_55181026().m_35397109().m_48086380(new PacketFlushMarker());
                  this.combatStartTimer.reset();
                  flag = true;
               } else if (mc.f_28396371.getDistanceToEntityBox(entity2) < 15.0F) {
                  C_94584382 vec = new C_94584382(mc.f_28396371.f_09368719, mc.f_28396371.f_93723721 + mc.f_28396371.m_75246573(), mc.f_28396371.f_84066837);
                  float collisionBorderSize = entity2.m_27118460();
                  boolean flag3 = distanceToEntityBox
                     > vec.m_74339345(
                        RotationUtil.clampPointToBox(vec, entity2.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize))
                     );
                  float f = mc.f_28396371.f_89295741 / 2.0F;
                  float collisionBorderSize2 = mc.f_28396371.m_27118460();
                  C_82690114 box2 = new C_82690114(
                        mc.f_28396371.getServerPos().f_96140729 - f,
                        mc.f_28396371.getServerPos().f_95060918,
                        mc.f_28396371.getServerPos().f_88390642 - f,
                        mc.f_28396371.getServerPos().f_96140729 + f,
                        mc.f_28396371.getServerPos().f_95060918 + mc.f_28396371.f_80245663,
                        mc.f_28396371.getServerPos().f_88390642 + f
                     )
                     .m_76425512(collisionBorderSize2, collisionBorderSize2, collisionBorderSize2);
                  C_94584382 vec3 = new C_94584382(entity2.realPosX, entity2.realPosY, entity2.realPosZ);
                  C_94584382 vec4 = RotationUtil.clampPointToBox(vec3, box2);
                  if (flag3 && vec3.m_74339345(vec4) < 5.0) {
                     this.combatPaused.set(true);
                     mc.m_55181026().m_35397109().m_48086380(new PacketFlushMarker());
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

   private boolean isTargetOutsideMaxDistance(C_74425583 entity) {
      return this.limitDistanceToTarget.getValue() ? mc.f_28396371.getDistanceToEntityBox(entity) >= this.maxDistanceToTarget.getValue() : false;
   }

   private boolean isProjectileHeadingTowardsPlayer() {
      if (this.outgoingController.getCurrentDelayMs() > 0) {
         ArrayList list = new ArrayList();
         C_57778754 thePlayer = mc.f_28396371;
         C_94584382 serverPos = thePlayer.getServerPos();
         if (serverPos == null) {
            return false;
         }

         Projectiles.simulateLoadedProjectiles(list, Math.min(serverPos.f_95060918, thePlayer.f_31030949));
         if (!list.isEmpty()) {
            float collisionBorderSize = thePlayer.m_27118460();
            C_82690114 box2 = thePlayer.m_41837471()
               .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize)
               .m_15856033(EntityBoundsUtil.createPlayerBoundingBox(serverPos, true));

            for (int i = 0; i < list.size(); i++) {
               ArrayList list2 = (ArrayList)list.get(i);

               for (int j = 0; j < list2.size(); j++) {
                  if (box2.m_95858943((C_94584382)list2.get(j))) {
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
         mc.m_55181026().m_35397109().receivePacketAsync(new PacketFlushMarker());
         mc.m_55181026().m_35397109().m_48086380(new PacketFlushMarker());
      }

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
      if (ClientManagers.moduleManager.packetHandler.isDelayingIncoming() && this.isRenderTarget(entity) && this.isPlayerModelEspMode(this.targetESP)) {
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

   private void handleOutgoingFlushTriggers(C_03562565 packet) {
      if (this.combatMode.getValue()
         && packet instanceof C_94816707
         && ((C_94816707)packet).m_62746061() == C_11587539.f_13181237
         && this.outgoingDelayedSinceAttack.compareAndSet(true, false)) {
         this.combatStartTimer.reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.ATTACK)
         && packet instanceof C_94816707
         && ((C_94816707)packet).m_62746061() == C_11587539.f_13181237) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.ATTACK).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.INVENTORY_ACTIONS)
         && (packet instanceof C_88033048 || packet instanceof C_07273679)) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.INVENTORY_ACTIONS).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.BREAK_BLOCKS) && packet instanceof C_98608386) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.BREAK_BLOCKS).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.PROJECTILE) && packet instanceof C_20099658 && this.incomingProjectileDetected) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.PROJECTILE).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.SLOT_SWITCH) && packet instanceof C_21412062) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.SLOT_SWITCH).reset();
      }

      if (packet instanceof C_18902094 && PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.PLACE_BLOCK)) {
         C_18902094 packet2 = (C_18902094)packet;
         if (packet2.m_67084381() != 0.0F && packet2.m_65351486() != 0.0F && packet2.m_62926051() != 0.0F && packet2.m_16292275() != 255) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.PLACE_BLOCK).reset();
         }
      }
   }

   private void handleIncomingFlushTriggers(C_03562565 packet) {
      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.VELOCITY) && packet instanceof C_27971442) {
         C_27971442 packet2 = (C_27971442)packet;
         C_57778754 thePlayer = mc.f_28396371;
         if (thePlayer != null && packet2.m_74342766() == thePlayer.m_27036738()) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.VELOCITY).reset();
         }
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.EXPLOSION) && packet instanceof C_04411667) {
         C_04411667 packet3 = (C_04411667)packet;
         if (packet3.getMotionX() != 0.0F || packet3.getMotionY() != 0.0F || packet3.getMotionZ() != 0.0F) {
            PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.EXPLOSION).reset();
         }
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.TELEPORT) && packet instanceof C_24866764) {
         PingFlushConditionOption.getFlushTimer(PingFlushConditionOption.TELEPORT).reset();
      }

      if (PingFlushConditionOption.isOptionSelected(PingFlushConditionOption.WORLD_CHANGE) && packet instanceof C_04694721) {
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

   private boolean isCombatTarget(C_42232651 entity) {
      return this.combatTargetSelection.getTargetFilter().matches(entity);
   }

   private boolean isRenderTarget(C_42232651 entity) {
      return this.render.getTargetFilter().matches(entity);
   }

   private boolean isPlayerModelEspMode(StringValue booleansSetting) {
      return booleansSetting.getSelectedValue().equals("PlayerModel") || booleansSetting.getSelectedValue().equals("PlayerModelArmor");
   }

   public void renderTargetModel(EventRenderEntity event, C_74425583 entity, boolean flag) {
      double d;
      double d2;
      double d3;
      if (this.smoothRendering.getValue() && entity.interpolatedServerPos != null && entity.prevInterpolatedServerPos != null) {
         d = entity.prevInterpolatedServerPos.f_96140729
            + (entity.interpolatedServerPos.f_96140729 - entity.prevInterpolatedServerPos.f_96140729) * mc.getTimer().f_09102819;
         d2 = entity.prevInterpolatedServerPos.f_95060918
            + (entity.interpolatedServerPos.f_95060918 - entity.prevInterpolatedServerPos.f_95060918) * mc.getTimer().f_09102819;
         d3 = entity.prevInterpolatedServerPos.f_88390642
            + (entity.interpolatedServerPos.f_88390642 - entity.prevInterpolatedServerPos.f_88390642) * mc.getTimer().f_09102819;
      } else {
         d = entity.prevRawServerPos.f_96140729 + (entity.rawServerPos.f_96140729 - entity.prevRawServerPos.f_96140729) * mc.getTimer().f_09102819;
         d2 = entity.prevRawServerPos.f_95060918 + (entity.rawServerPos.f_95060918 - entity.prevRawServerPos.f_95060918) * mc.getTimer().f_09102819;
         d3 = entity.prevRawServerPos.f_88390642 + (entity.rawServerPos.f_88390642 - entity.prevRawServerPos.f_88390642) * mc.getTimer().f_09102819;
      }

      BlurShadowManager.enableOneShotPass(this.target.isBlurActive(), this.target.isShadowActive());
      C_71252617 renderer = event.getRenderer();
      double d4 = d3;
      double d5 = d2;
      double d6 = d;
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderTargetModelPass(event, entity, renderer, d6, d5, d4, flag, shaderRenderPass));
   }

   public void renderPlayerModel(EventRenderEntity event, C_94584382 vec, boolean flag) {
      BlurShadowManager.enableOneShotPass(this.player.isBlurActive(), this.player.isShadowActive());
      C_71252617 renderer = event.getRenderer();
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderPlayerModelPass(event, renderer, vec, flag, shaderRenderPass));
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
      RenderUtil.drawEntityEspBox(mc.f_28396371, this.classicColor2, (float)this.lineWidthMe.getValue(), 255, true);
   }

   private void renderClassicTargetBoxes(ShaderRenderPass shaderRenderPass) {
      for (C_74425583 entity : this.renderedTargets) {
         if (!(entity instanceof C_57778754)) {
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
