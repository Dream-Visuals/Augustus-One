package net.augustus.modules.latency;

import fr.augustusfabric.compat.Ctors;
import java.awt.Color;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import net.augustus.ClientManagers;
import net.augustus.events.EventGameLoop;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.GameLoopListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.math.NumberFormatUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;

public class TimerRangeV2 extends Module implements GameLoopListener, PacketDelayListener, LoadWorldListener {
   private final BooleanValue dynamicLagTicks = new BooleanValue(this, "DynamicLagTicks", true);
   private final DoubleValue lagTickDiff;
   private final DoubleValue lagTicks;
   private final DoubleValue timerTicks;
   private final DoubleValue maxTargetHurttime;
   public final DoubleValue delay;
   private final BooleanValue correct;
   private final BooleanValue dynamic;
   private final BooleanValue accurate;
   private final BooleanValue debug;
   private final BooleanValue onlyOnGround;
   private final BooleanValue notInLiquid;
   private final StringValue fixMode;
   private final BooleanValue extreme;
   private final SettingGroup targets;
   private final BooleanValue onlyWhileKillAura;
   private final TargetSelectionSettings targetSelection;
   private final DoubleValue preAimRange;
   public final TimeHelper lastPhaseChangeTimer;
   private final TimeHelper cooldownTimer;
   private boolean delayingIncoming;
   private boolean canTimerTarget;
   private boolean preStopCompleted;
   public int stage;
   private int plannedTimerTicks;
   private int unusedCounter;
   private int configuredLagTicks;
   private int initialPlannedTicks;
   private int elapsedStageTicks;
   private C_82690114 predictedTargetBox;
   private boolean extremeDelayActive;

   public TimerRangeV2() {
      super("TimerRangeV2", "ZeitDistanzV2", new Color(23, 233, 123), Categorys.LATENCY);
      DoubleValue lagTickDiffSetting = new DoubleValue(this, "LagTickDiff", 3.0, 0.0, 10.0, 0);
      BooleanValue dynamicLagTicks2 = this.dynamicLagTicks;
      this.lagTickDiff = lagTickDiffSetting.visibleWhen(() -> dynamicLagTicks2.getValue());
      DoubleValue lagTicksSetting = new DoubleValue(this, "LagTicks", 1.0, 0.0, 10.0, 0);
      SettingVisibilityCondition condition2 = () -> !this.dynamicLagTicks.getValue();
      this.lagTicks = lagTicksSetting.visibleWhen(condition2);
      this.timerTicks = new DoubleValue(this, "TimerTicks", 5.0, 0.0, 10.0, 0);
      this.maxTargetHurttime = new DoubleValue(this, "MaxTargetHurttime", 3.0, 0.0, 10.0, 0);
      this.delay = new DoubleValue(this, "Delay", 500.0, 0.0, 4000.0, 0);
      this.correct = new BooleanValue(this, "Correct", false);
      this.dynamic = new BooleanValue(this, "Dynamic", true);
      this.accurate = new BooleanValue(this, "Accurate", false);
      this.debug = new BooleanValue(this, "Debug", false);
      this.onlyOnGround = new BooleanValue(this, "OnlyOnGround", false);
      this.notInLiquid = new BooleanValue(this, "NotInLiquid", false);
      this.fixMode = new StringValue(this, "FixMode", "None", new String[]{"None", "Fix1", "Fix2"});
      this.extreme = new BooleanValue(this, "Extreme", false);
      this.targets = new SettingGroup(this, "Targets");
      this.onlyWhileKillAura = new BooleanValue(this, "OnlyWhileKillAura", true, this.targets);
      TargetSelectionSettings targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter(), this.targets).withSorting();
      SettingVisibilityCondition condition3 = () -> !this.onlyWhileKillAura.getValue();
      this.targetSelection = targetSelectionSettings.withVisibility(condition3);
      DoubleValue preAimRangeSetting = new DoubleValue(this, "PreAimRange", 4.0, 0.0, 15.0, 1, this.targets);
      SettingVisibilityCondition condition4 = () -> !this.onlyWhileKillAura.getValue();
      this.preAimRange = preAimRangeSetting.visibleWhen(condition4);
      this.lastPhaseChangeTimer = new TimeHelper();
      this.cooldownTimer = new TimeHelper();
      this.delayingIncoming = false;
      this.canTimerTarget = false;
      this.preStopCompleted = false;
      this.stage = 0;
      this.plannedTimerTicks = 0;
      this.unusedCounter = 0;
      this.configuredLagTicks = 0;
      this.initialPlannedTicks = 0;
      this.elapsedStageTicks = 0;
      this.predictedTargetBox = null;
      this.extremeDelayActive = false;
   }

   @Override
   public void onEnable() {
      this.canTimerTarget = false;
      this.delayingIncoming = false;
      this.preStopCompleted = false;
      this.elapsedStageTicks = 0;
      this.resetStageAndCooldown();
      this.plannedTimerTicks = 0;
      this.configuredLagTicks = 0;
      this.initialPlannedTicks = 0;
   }

   @Override
   public void onDisable() {
      this.targetSelection.setCurrentTarget((C_42232651)null);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(16);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      C_57778754 thePlayer = mc.f_28396371;
      if (!this.fixMode.getSelectedValue().equals("None") && thePlayer != null && thePlayer.f_41909716 > 10) {
         event.setDelayed(this.delayingIncoming);
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      C_03562565 packet = event.getPacket();
      if (!this.extreme.getValue() || this.stage != 3) {
         this.extremeDelayActive = false;
      } else if (packet instanceof C_94816707 && !this.extremeDelayActive) {
         this.extremeDelayActive = true;
      } else if (this.extremeDelayActive) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.targetSelection.setCurrentTarget((C_42232651)null);
   }

   @Override
   public void onGameLoop(EventGameLoop event) {
      C_74425583 entity = this.findTarget();
      event.setAllowSkipRender(this.correct.getValue());
      int value2 = (int)this.timerTicks.getValue();
      this.preStopCompleted = this.lagTicks.getValue() <= 0.0 && !this.dynamicLagTicks.getValue() || this.preStopCompleted;
      if (!this.dynamicLagTicks.getValue()) {
         this.configuredLagTicks = (int)this.lagTicks.getValue();
      }

      if (event.getElapsedTicks() >= 1) {
         if (!this.preStopCompleted) {
            if (this.stage == 0) {
               if (!this.cooldownTimer.reached(this.delay.getValue())) {
                  return;
               }

               int n = (int)(this.dynamicLagTicks.getValue() ? value2 - this.lagTickDiff.getValue() : this.lagTicks.getValue());
               if (entity == null) {
                  this.canTimerTarget = false;
               } else {
                  for (int i = value2; i > Math.max(1, n); i--) {
                     if (this.simulateTimerAdvantage(entity, i, Math.max(0, n))) {
                        this.canTimerTarget = true;
                        this.plannedTimerTicks = i;
                        this.initialPlannedTicks = i;
                        break;
                     }

                     this.canTimerTarget = false;
                     if (!this.dynamic.getValue()) {
                        this.canTimerTarget = false;
                        break;
                     }
                  }
               }

               if (this.canTimerTarget) {
                  this.stage = n > 0 ? 1 : 2;
                  this.elapsedStageTicks = 0;
                  if (this.debug.getValue()) {
                     short s = 13673;
                     this.sendChatMessage("PreStop");
                  }
               }
            }
         } else {
            if (!this.cooldownTimer.reached(this.delay.getValue())) {
               return;
            }

            int n3 = (int)(this.dynamicLagTicks.getValue() ? this.plannedTimerTicks - this.lagTickDiff.getValue() : this.lagTicks.getValue());
            if (this.elapsedStageTicks >= n3 && this.stage != 3) {
               if (entity == null) {
                  this.canTimerTarget = false;
               } else {
                  int n4 = this.dynamicLagTicks.getValue() ? (int)Math.max((double)this.plannedTimerTicks, this.lagTickDiff.getValue()) : value2;

                  for (int j = n4; j > Math.max(1, n3); j--) {
                     if (this.simulateTimerAdvantage(entity, j, 0)) {
                        this.canTimerTarget = true;
                        this.plannedTimerTicks = j;
                        break;
                     }

                     this.canTimerTarget = false;
                     if (!this.dynamic.getValue()) {
                        this.canTimerTarget = false;
                        break;
                     }
                  }
               }

               this.stage = 2;
            }
         }
      }

      if (this.stage == 1) {
         if (this.canTimerTarget) {
            this.predictedTargetBox = null;
            event.setElapsedTicks(0);
            event.setRenderPartialTicks(0.0F);
            event.setSkipRender(true);
            this.preStopCompleted = true;
            this.delayingIncoming = true;
            this.lastPhaseChangeTimer.reset();
         }
      } else if (this.stage == 2) {
         if (this.canTimerTarget) {
            event.setElapsedTicks(this.plannedTimerTicks);
            this.stage = 3;
            this.elapsedStageTicks = 0;
            this.initialPlannedTicks = 0;
            if (this.debug.getValue()) {
               this.sendChatMessage("TimerSuccessful " + this.plannedTimerTicks);
            }

            this.lastPhaseChangeTimer.reset();
            if (this.fixMode.getSelectedValue().equals("Fix2")) {
               this.delayingIncoming = true;
            }
         } else if (this.dynamicLagTicks.getValue()) {
            if ((int)(this.plannedTimerTicks - this.lagTickDiff.getValue()) > 0) {
               event.setElapsedTicks((int)this.lagTicks.getValue());
               this.resetStageAndCooldown();
               this.preStopCompleted = false;
               this.initialPlannedTicks = 0;
               if (this.debug.getValue()) {
                  this.sendChatMessage("TimerAbort");
               }

               this.lastPhaseChangeTimer.reset();
               this.delayingIncoming = false;
            }
         } else if (this.lagTicks.getValue() > 0.0) {
            event.setElapsedTicks((int)this.lagTicks.getValue());
            this.resetStageAndCooldown();
            this.preStopCompleted = false;
            this.initialPlannedTicks = 0;
            if (this.debug.getValue()) {
               this.sendChatMessage("TimerAbort");
            }

            this.lastPhaseChangeTimer.reset();
            this.delayingIncoming = false;
         }
      } else if (this.stage == 3) {
         int n6 = this.dynamicLagTicks.getValue()
            ? (int)(this.plannedTimerTicks - Math.max(0.0, this.plannedTimerTicks - this.lagTickDiff.getValue()))
            : (int)(this.plannedTimerTicks - this.lagTicks.getValue());
         if (this.elapsedStageTicks <= n6) {
            this.predictedTargetBox = null;
            event.setElapsedTicks(0);
            event.setRenderPartialTicks(0.0F);
            event.setSkipRender(true);
            this.preStopCompleted = false;
            this.lastPhaseChangeTimer.reset();
            this.delayingIncoming = true;
         } else {
            this.resetStageAndCooldown();
            if (this.debug.getValue()) {
               this.sendChatMessage("LastTimerStop");
            }

            this.delayingIncoming = false;
         }
      }

      this.elapsedStageTicks = this.elapsedStageTicks + mc.getTimer().f_92994442;
      this.targetSelection.setCurrentTarget(entity);
   }

   private C_74425583 findTarget() {
      C_74425583 activeTarget = CombatTargetUtil.getActiveTarget();
      if (!this.onlyWhileKillAura.getValue() && activeTarget == null) {
         EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.f_26407825.f_97717459);
         entityTargetSelector = entityTargetSelector.withTargetFilter(this.targetSelection.getTargetFilter()).filterFocus();
         entityTargetSelector = entityTargetSelector.maxDistance(this.preAimRange.getValue());
         ToDoubleFunction toDoubleFunction = this.targetSelection
            .createTargetComparatorKey(
               ClientManagers.rotationController.getPreviousRotation(),
               ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0
            );
         Optional optional = entityTargetSelector.sortBy(toDoubleFunction).findBest();
         return optional.isPresent() && optional.get() instanceof C_74425583 ? (C_74425583)optional.get() : null;
      } else {
         return activeTarget;
      }
   }

   private boolean simulateTimerAdvantage(C_74425583 entity, int n, int n2) {
      if ((!this.onlyOnGround.getValue() || mc.f_28396371.f_47825615)
         && (!this.notInLiquid.getValue() || !mc.f_28396371.m_26067036() && !mc.f_28396371.m_16897760())
         && (
            !ClientManagers.moduleManager.killAura.isToggled()
               || !ClientManagers.moduleManager.killAura.rangeMode.getSelectedValue().equals("Grim")
               || !ClientManagers.moduleManager.killAura.grimRangeActive
         )
         && entity.f_41909716 >= 20) {
         C_94584382 vec = new C_94584382(entity.f_78826675, entity.f_31030949, entity.f_97691941);
         C_94584382 vec2;
         if (n2 <= 0) {
            vec2 = new C_94584382(entity.realPosX, entity.realPosY, entity.realPosZ);
         } else {
            C_94584382 vec3 = EntityMovementPredictor.predictConstantHorizontalPosition(entity, n2);
            vec2 = Ctors.new_Vec3d(vec3);
         }

         double xCoord = vec.f_96140729;
         double yCoord = vec.f_95060918;
         double zCoord = vec.f_88390642;
         int realPosRotationIncrements = entity.realPosRotationIncrements;

         for (int i = 0; i < n - 1; i++) {
            xCoord += (vec2.f_96140729 - xCoord) / Math.max(1, realPosRotationIncrements);
            yCoord += (vec2.f_95060918 - yCoord) / Math.max(1, realPosRotationIncrements);
            zCoord += (vec2.f_88390642 - zCoord) / Math.max(1, realPosRotationIncrements);
            realPosRotationIncrements--;
         }

         float f = entity.f_89295741 / 2.0F;
         float collisionBorderSize = entity.m_27118460();
         C_82690114 box = new C_82690114(xCoord - f, yCoord, zCoord - f, xCoord + f, yCoord + entity.f_80245663, zCoord + f)
            .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
         C_94584382 serverPos = mc.f_28396371.getServerPos();
         C_94584382 prevServerPos = mc.f_28396371.getPrevServerPos();
         C_94584382 vec4 = new C_94584382(
            prevServerPos.f_96140729 + (serverPos.f_96140729 - prevServerPos.f_96140729) / 2.0,
            prevServerPos.f_95060918 + (serverPos.f_95060918 - prevServerPos.f_95060918) / 2.0,
            prevServerPos.f_88390642 + (serverPos.f_88390642 - prevServerPos.f_88390642) / 2.0
         );
         if (this.initialPlannedTicks > 0 || n2 > 0) {
            vec4 = new C_94584382(serverPos.f_96140729, serverPos.f_95060918, serverPos.f_88390642);
         }

         double[] doubles = PlayerUtil.predictPlayerTowardsTarget(n - 1, mc.f_28396371, entity);
         C_94584382 vec5 = new C_94584382(doubles[0], doubles[1], doubles[2]);
         double xCoord2 = vec4.f_96140729;
         double yCoord2 = vec4.f_95060918;
         double zCoord2 = vec4.f_88390642;
         int n4 = 3;

         do {
            xCoord2 += (vec5.f_96140729 - xCoord2) / n4;
            yCoord2 += (vec5.f_95060918 - yCoord2) / n4;
            zCoord2 += (vec5.f_88390642 - zCoord2) / n4;
         } while (--n4 >= 2);

         C_94584382 vec6 = new C_94584382(xCoord2, yCoord2, zCoord2);
         C_94584382 vec7 = new C_94584382(
            vec4.f_96140729 + (vec5.f_96140729 - vec4.f_96140729) / 3.0,
            vec4.f_95060918 + (vec5.f_95060918 - vec4.f_95060918) / 3.0,
            vec4.f_88390642 + (vec5.f_88390642 - vec4.f_88390642) / 3.0
         );
         float f2 = mc.f_28396371.f_89295741 / 2.0F;
         float collisionBorderSize2 = mc.f_28396371.m_27118460();
         C_82690114 box2 = new C_82690114(
               vec6.f_96140729 - f2,
               vec6.f_95060918,
               vec6.f_88390642 - f2,
               vec6.f_96140729 + f2,
               vec6.f_95060918 + mc.f_28396371.f_80245663,
               vec6.f_88390642 + f2
            )
            .m_76425512(collisionBorderSize2, collisionBorderSize2, collisionBorderSize2);
         C_82690114 box3 = new C_82690114(
               vec7.f_96140729 - f2,
               vec7.f_95060918,
               vec7.f_88390642 - f2,
               vec7.f_96140729 + f2,
               vec7.f_95060918 + mc.f_28396371.f_80245663,
               vec7.f_88390642 + f2
            )
            .m_76425512(collisionBorderSize2, collisionBorderSize2, collisionBorderSize2);
         C_94584382 vec8 = EntityMovementPredictor.predictConstantHorizontalPosition(entity, n2 + 1);
         C_94584382 vec9 = EntityMovementPredictor.predictConstantHorizontalPosition(entity, n2);
         boolean flag = EntityMovementPredictor.predictFullState(entity, n2 + 1)[9] == 1.0;
         C_94584382 vec10 = Ctors.new_Vec3d(vec8);
         C_94584382 vec11 = Ctors.new_Vec3d(vec9);
         float f3 = 0.91F;
         if (flag) {
            f3 = entity.f_94306729
                  .m_77852500(
                     new C_32594356(
                        C_45510667.m_80489169(vec10.f_96140729), C_45510667.m_80489169(vec10.f_95060918) - 1, C_45510667.m_80489169(vec10.f_88390642)
                     )
                  )
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d = vec10.f_96140729 - vec11.f_96140729;
         double d2 = vec10.f_95060918 - vec11.f_95060918;
         double d3 = vec10.f_88390642 - vec11.f_88390642;
         if (mc.f_26407825.f_50876584
            && (
               !mc.f_26407825.m_09893682(new C_32594356((int)vec10.f_96140729, 0, (int)vec10.f_88390642))
                  || !mc.f_26407825.m_41814513(new C_32594356((int)vec10.f_96140729, 0, (int)vec10.f_88390642)).m_78175674()
            )) {
            if (vec10.f_95060918 > 0.0) {
               d2 = -0.1;
            } else {
               d2 = 0.0;
            }
         } else {
            d2 -= 0.08;
         }

         d2 *= 0.98F;
         d *= f3;
         d3 *= f3;
         double d4 = mc.f_28396371.f_78826675 - vec11.f_96140729;
         double d5 = mc.f_28396371.f_97691941 - vec11.f_88390642;
         float f4 = C_45510667.m_14578936(d4 * d4 + d5 * d5);
         float f5 = 0.4F;
         d /= 2.0;
         d2 /= 2.0;
         d3 /= 2.0;
         d -= d4 / f4 * f5;
         d2 += f5;
         d3 -= d5 / f4 * f5;
         if (d2 > 0.4F) {
            d2 = 0.4F;
         }

         C_94584382 vec12 = new C_94584382(d, d2, d3);
         C_94584382 vec13 = new C_94584382(doubles[3], doubles[4] + mc.f_28396371.m_75246573(), doubles[5]);
         double d6 = C_45510667.m_07556073(vec13.f_96140729, box.f_87518512, box.f_89130367);
         double d7 = C_45510667.m_07556073(vec13.f_88390642, box.f_85940458, box.f_24562106);
         double d8 = d6 - doubles[3];
         float f6 = (float)(C_45510667.m_25598974(d7 - doubles[5], d8) * 180.0 / Math.PI - 90.0);
         int n8 = 1 + C_47465897.m_81396724(mc.f_28396371);
         vec12 = vec12.m_88858529(
            -C_45510667.m_61414107(f6 * (float) Math.PI / 180.0F) * n8 * 0.5F, 0.1, C_45510667.m_64246150(f6 * (float) Math.PI / 180.0F) * n8 * 0.5F
         );
         f3 = 0.91F;
         if (flag) {
            f3 = entity.f_94306729
                  .m_77852500(
                     new C_32594356(
                        C_45510667.m_80489169(vec10.f_96140729), C_45510667.m_80489169(vec10.f_95060918) - 1, C_45510667.m_80489169(vec10.f_88390642)
                     )
                  )
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f7 = 0.16277136F / (f3 * f3 * f3);
         float f8;
         if (flag) {
            f8 = entity.m_77759738() * f7;
         } else {
            f8 = entity.f_12506421;
         }

         float f9 = 0.0F;
         float f10 = 0.98F;
         float f11 = f9 * f9 + f10 * f10;
         if (f11 >= 1.0E-4F) {
            f11 = C_45510667.m_51290972(f11);
            if (f11 < 1.0F) {
               f11 = 1.0F;
            }

            f11 = f8 / f11;
            f9 *= f11;
            f10 *= f11;
            C_94584382 vec14 = new C_94584382(vec10.f_96140729, vec10.f_95060918 + entity.m_75246573(), vec10.f_88390642);
            new C_94584382(
               C_45510667.m_07556073(vec14.f_96140729, box2.f_87518512, box2.f_89130367),
               C_45510667.m_07556073(vec14.f_95060918, box2.f_80314167, box2.f_98553650),
               C_45510667.m_07556073(vec14.f_88390642, box2.f_85940458, box2.f_24562106)
            );
            double d10 = vec12.f_96140729 * -1.0;
            float f12 = (float)(C_45510667.m_25598974(vec12.f_88390642 * -1.0, d10) * 180.0 / Math.PI - 90.0);
            float f13 = C_45510667.m_61414107(f12 * (float) Math.PI / 180.0F);
            float f14 = C_45510667.m_64246150(f12 * (float) Math.PI / 180.0F);
            vec12 = vec12.m_88858529(f9 * f14 - f10 * f13, 0.0, f10 * f14 + f9 * f13);
         }

         C_94584382 vec15 = vec10.m_88217972(vec12);
         C_94584382 vec16 = new C_94584382(vec15.f_96140729, vec15.f_95060918 + entity.m_75246573(), vec15.f_88390642);
         C_94584382 vec17 = new C_94584382(
            C_45510667.m_07556073(vec16.f_96140729, box2.f_87518512, box2.f_89130367),
            C_45510667.m_07556073(vec16.f_95060918, box2.f_80314167, box2.f_98553650),
            C_45510667.m_07556073(vec16.f_88390642, box2.f_85940458, box2.f_24562106)
         );
         C_94584382 vec18 = new C_94584382(vec10.f_96140729, vec10.f_95060918 + entity.m_75246573(), vec10.f_88390642);
         C_94584382 vec19 = new C_94584382(
            C_45510667.m_07556073(vec18.f_96140729, box3.f_87518512, box3.f_89130367),
            C_45510667.m_07556073(vec18.f_95060918, box3.f_80314167, box3.f_98553650),
            C_45510667.m_07556073(vec18.f_88390642, box3.f_85940458, box3.f_24562106)
         );
         C_94584382 vec20 = new C_94584382(doubles[3], doubles[4], doubles[5]);
         C_94584382 vec21 = new C_94584382(vec20.f_96140729, vec20.f_95060918 + mc.f_28396371.m_75246573(), vec20.f_88390642);
         C_94584382 vec22 = new C_94584382(
            C_45510667.m_07556073(vec21.f_96140729, box.f_87518512, box.f_89130367),
            C_45510667.m_07556073(vec21.f_95060918, box.f_80314167, box.f_98553650),
            C_45510667.m_07556073(vec21.f_88390642, box.f_85940458, box.f_24562106)
         );
         double d12 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
            ? ClientManagers.moduleManager.killAura.currentRange
            : (ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0);
         if (this.debug.getValue()
            && entity.f_51635995 <= this.maxTargetHurttime.getValue()
            && (vec18.m_74339345(vec19) > 3.0 || !this.accurate.getValue())
            && vec16.m_74339345(vec17) > 3.0
            && vec21.m_74339345(vec22) < d12
            && mc.f_28396371.getDistanceToEntityBox(entity) > 3.0F) {
            String str = NumberFormatUtil.formatDecimal(vec18.m_74339345(vec19), 4)
               + "  "
               + NumberFormatUtil.formatDecimal(vec16.m_74339345(vec17), 4)
               + "  "
               + NumberFormatUtil.formatDecimal(vec21.m_74339345(vec22), 4);
            this.sendChatMessage(str);
         }

         boolean flag2 = entity.f_51635995 <= this.maxTargetHurttime.getValue()
            && (vec18.m_74339345(vec19) > 3.0 || !this.accurate.getValue())
            && vec16.m_74339345(vec17) > 3.0
            && vec21.m_74339345(vec22) < d12
            && mc.f_28396371.getDistanceToEntityBox(entity) > 3.0F;
         this.predictedTargetBox = flag2 ? box : null;
         return flag2;
      } else {
         return false;
      }
   }

   private void resetStageAndCooldown() {
      this.stage = 0;
      this.cooldownTimer.reset();
   }

   public boolean hasPredictedTargetBox() {
      return this.isToggled() && this.predictedTargetBox != null;
   }

   public C_82690114 getPredictedTargetBox() {
      return this.predictedTargetBox;
   }
}
