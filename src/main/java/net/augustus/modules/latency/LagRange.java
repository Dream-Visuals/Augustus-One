package net.augustus.modules.latency;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import net.augustus.ClientManagers;
import net.augustus.events.EventGameLoop;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.GameLoopListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.latency.helper.LagRangeState;
import net.augustus.modules.misc.Debug;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.rotation.EntityBoundsUtil;
import net.augustus.utils.rotation.RotationUtil;
import net.augustus.utils.simulation.TrajectoryPredictionUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94816707;
import org.lwjgl.opengl.GL11;

public class LagRange extends Module implements GameLoopListener, PacketListener, MoveInputListener, RenderListener, TickListener, LoadWorldListener {
   public final DoubleValue predictTicks = new DoubleValue(this, "PredictTicks", 5.0, 1.0, 7.0, 0);
   public final DoubleValue ticks = new DoubleValue(this, "Ticks", 3.0, 1.0, 7.0, 0);
   private final BooleanValue correct = new BooleanValue(this, "Correct", false);
   private final BooleanValue onlyOnGround = new BooleanValue(this, "OnlyOnGround", false);
   private final BooleanValue notInLiquid = new BooleanValue(this, "NotInLiquid", false);
   private final BooleanValue stop = new BooleanValue(this, "Stop", false);
   private final BooleanValue sTap;
   private final DoubleValue delayAfterAttack;
   private final DoubleValue delayBetweenLags;
   private final DoubleValue stopEarly;
   private final SettingGroup targets;
   private final BooleanValue onlyWhileKillAura;
   private final TargetSelectionSettings targetSelection;
   private final DoubleValue preAimRange;
   private final SettingGroup debug;
   private final BooleanValue debugEnabled;
   private final BooleanValue onlyInThirdPerson;
   private final DoubleValue timeDebugGetsDisplayed;
   private long debugDisplayStartMs;
   private C_82690114 debugStartBounds;
   private C_82690114 debugEndBounds;
   private C_94584382 debugStartPos;
   private C_94584382 debugEndPos;
   private int debugTotalTicks;
   private int debugElapsedTicks;
   private int charge1Ticks;
   private boolean velocityReceived;
   private boolean inHitRangeAfterCharge;
   private LagRangeState lagRangeState;
   private int unusedTickCounter;
   private int charge2Ticks;
   private C_94584382 cachedTargetPos;
   private long lastAttackTimeMs;
   private long lastLagTimeMs;

   public LagRange() {
      super("LagRange", "LagDistanz", new Color(23, 233, 123), Categorys.LATENCY);
      BooleanValue booleanValue = new BooleanValue(this, "STap", false);
      BooleanValue stop2 = this.stop;
      BooleanValue booleanValue2 = stop2;
      this.sTap = (BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue());
      this.delayAfterAttack = new DoubleValue(this, "Delay after attack", 0.0, 0.0, 10000.0, 0);
      this.delayBetweenLags = new DoubleValue(this, "Delay between lags", 0.0, 0.0, 10000.0, 0);
      this.stopEarly = new DoubleValue(this, "Stop early", 0.0, 0.0, 3.0, 0);
      this.targets = new SettingGroup(this, "Targets");
      this.onlyWhileKillAura = new BooleanValue(this, "OnlyWhileKillAura", true, this.targets);
      TargetSelectionSettings targetSelectionSettings = new TargetSelectionSettings(this, TargetFilterPresets.createCombatFilter(), this.targets).withSorting();
      SettingVisibilityCondition condition2 = () -> !this.onlyWhileKillAura.getValue();
      this.targetSelection = targetSelectionSettings.withVisibility(condition2);
      this.preAimRange = new DoubleValue(this, "PreAimRange", 4.0, 0.0, 15.0, 1, this.targets).visibleWhen(() -> this.isPreAimRangeVisible());
      this.debug = new SettingGroup(this, "Debug");
      this.debugEnabled = new BooleanValue(this, "Debug", false, this.debug);
      BooleanValue booleanValue3 = new BooleanValue(this, "OnlyInThirdPerson", true, this.debug);
      final BooleanValue debugEnabled2 = this.debugEnabled;
      this.onlyInThirdPerson = (BooleanValue)booleanValue3.withVisibility(() -> debugEnabled2.getValue());
      DoubleValue timeDebugGetsDisplayed2 = new DoubleValue(this, "Time debug gets displayed", 1.0, 0.1, 10.0, 1, this.debug);
      final BooleanValue debugEnabled3 = this.debugEnabled;
      this.timeDebugGetsDisplayed = timeDebugGetsDisplayed2.visibleWhen(() -> debugEnabled3.getValue());
      this.debugDisplayStartMs = 0L;
      this.debugTotalTicks = 0;
      this.debugElapsedTicks = 0;
      this.charge1Ticks = 0;
      this.velocityReceived = true;
      this.inHitRangeAfterCharge = false;
      this.lagRangeState = LagRangeState.NOTHING;
      this.unusedTickCounter = 0;
      this.cachedTargetPos = null;
      this.lastAttackTimeMs = 0L;
      this.lastLagTimeMs = 0L;
   }

   @Override
   public void onEnable() {
      this.lagRangeState = LagRangeState.NOTHING;
      this.charge1Ticks = 0;
      this.charge2Ticks = 0;
      this.unusedTickCounter = 0;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(16);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.lagRangeState == LagRangeState.NOTHING && this.inHitRangeAfterCharge && this.stop.getValue() && !this.velocityReceived && this.sTap.getValue()) {
         event.setMoveForward(-1.0F);
         event.setMoveStrafe(0.0F);
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      if (event.getPacket() instanceof C_94816707) {
         this.lastAttackTimeMs = System.currentTimeMillis();
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_27971442) {
         C_27971442 packet2 = (C_27971442)packet;
         if (mc.f_28396371 != null && packet2.m_74342766() == mc.f_28396371.m_27036738()) {
            this.velocityReceived = true;
         }
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.targetSelection.setCurrentTarget((C_42232651)null);
   }

   @Override
   public void onLateTick() {
      if (this.debugEnabled.getValue()) {
         if (this.debugTotalTicks > 0) {
            this.debugElapsedTicks++;
            if (this.debugTotalTicks == this.debugElapsedTicks) {
               this.debugDisplayStartMs = System.currentTimeMillis();
               this.debugEndBounds = mc.f_28396371.m_41837471();
               this.debugEndPos = mc.f_28396371.getInterpolatedPos(1.0F);
               this.sendChatMessage(
                  "Teleported "
                     + MathStatisticsUtil.roundToDecimalPlaces(this.debugStartPos.m_74339345(this.debugEndPos), 3)
                     + " blocks in "
                     + this.debugTotalTicks
                     + " ticks"
               );
               this.debugTotalTicks = 0;
               this.debugElapsedTicks = 0;
            }
         }
      } else {
         this.debugTotalTicks = 0;
         this.debugElapsedTicks = 0;
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.debugEnabled.getValue()
         && System.currentTimeMillis() - this.debugDisplayStartMs < this.timeDebugGetsDisplayed.getValue() * 1000.0
         && (mc.f_58088711.f_33865429 != 0 || !this.onlyInThirdPerson.getValue())) {
         C_32232284 renderManager = mc.m_64046137();
         GL11.glPushMatrix();
         RenderUtil.begin3DRender();
         GL11.glTranslated(-renderManager.getRenderPosX(), -renderManager.getRenderPosY(), -renderManager.getRenderPosZ());
         C_37925375.m_64365553(1.0F, 0.0F, 0.0F, 1.0F);
         RenderUtil.drawOutlinedBoundingBox(this.debugStartBounds);
         C_37925375.m_64365553(0.0F, 0.0F, 1.0F, 1.0F);
         RenderUtil.drawOutlinedBoundingBox(this.debugEndBounds);
         RenderUtil.end3DRender();
         GL11.glPopMatrix();
      }
   }

   @Override
   public void onGameLoop(EventGameLoop event) {
      event.setAllowSkipRender(this.correct.getValue());
      int elapsedTicks = event.getElapsedTicks();
      C_74425583 entity = this.findTarget();
      if (this.lagRangeState == LagRangeState.CHARGE2) {
         event.setElapsedTicks(0);
         event.setRenderPartialTicks(0.0F);
         event.setSkipRender(true);
         this.lastLagTimeMs = System.currentTimeMillis();
      }

      boolean flag2 = false;
      if (elapsedTicks >= 1) {
         if (this.lagRangeState == LagRangeState.NOTHING) {
            if (this.inHitRangeAfterCharge) {
               this.inHitRangeAfterCharge = false;
            }

            if (elapsedTicks == 1
               && System.currentTimeMillis() - this.lastLagTimeMs > this.delayBetweenLags.getValue()
               && this.shouldStartCharge((int)this.predictTicks.getValue(), entity)) {
               this.charge1Ticks = 0;
               this.lagRangeState = LagRangeState.CHARGE1;
               this.velocityReceived = false;
            }
         }

         if (this.lagRangeState == LagRangeState.CHARGE1) {
            this.charge1Ticks += elapsedTicks;
            boolean shouldReleaseEarly = this.shouldReleaseEarly(this.charge1Ticks, entity);
            if (this.charge1Ticks >= this.ticks.getValue() || shouldReleaseEarly || this.velocityReceived) {
               this.inHitRangeAfterCharge = false;
               if (this.charge1Ticks >= 1 && !this.velocityReceived) {
                  this.inHitRangeAfterCharge = this.canHitTargetAfterTicks(entity, this.charge1Ticks);
               }

               this.lagRangeState = LagRangeState.TIMER1;
            }
         }

         if (this.lagRangeState == LagRangeState.CHARGE2) {
            this.charge2Ticks += elapsedTicks;
            if (this.charge2Ticks >= this.charge1Ticks || this.velocityReceived) {
               if (this.velocityReceived && ClientManagers.moduleManager.debug.isToggled() && ClientManagers.moduleManager.debug.lagRangeDebug.getValue()) {
                  String str = "Abort " + this.charge2Ticks;
                  ClientManagers.moduleManager.debug.sendChatMessage(str);
               }

               this.lagRangeState = LagRangeState.TIMER2;
            }
         }

         if (this.lagRangeState == LagRangeState.TIMER2) {
            event.setElapsedTicks(this.charge2Ticks);
            this.charge2Ticks = 0;
            this.lagRangeState = LagRangeState.NOTHING;
            this.charge1Ticks = 0;
            flag2 = true;
         }

         if (this.lagRangeState == LagRangeState.TIMER1) {
            event.setElapsedTicks(this.charge1Ticks);
            if (this.inHitRangeAfterCharge && this.stop.getValue()) {
               this.lagRangeState = LagRangeState.CHARGE2;
               if (ClientManagers.moduleManager.debug.isToggled() && ClientManagers.moduleManager.debug.lagRangeDebug.getValue()) {
                  String str2 = "TimerRange " + mc.f_28396371.f_41909716;
                  ClientManagers.moduleManager.debug.sendChatMessage(str2);
               }

               this.charge2Ticks = 0;
            } else {
               this.lagRangeState = LagRangeState.NOTHING;
               this.charge1Ticks = 0;
            }

            flag2 = true;
         }
      }

      if (this.lagRangeState == LagRangeState.CHARGE1) {
         event.setElapsedTicks(0);
         event.setRenderPartialTicks(0.0F);
         event.setSkipRender(true);
         this.lastLagTimeMs = System.currentTimeMillis();
      }

      if (flag2 && event.getElapsedTicks() > 1 && this.debugEnabled.getValue()) {
         this.debugTotalTicks = event.getElapsedTicks();
         this.debugStartBounds = mc.f_28396371.m_41837471();
         this.debugStartPos = mc.f_28396371.getInterpolatedPos(1.0F);
      }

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

   private boolean shouldReleaseEarly(int n, C_74425583 entity) {
      if (entity != null
         && (
            !ClientManagers.moduleManager.killAura.isToggled()
               || !ClientManagers.moduleManager.killAura.rangeMode.getSelectedValue().equals("Grim")
               || !ClientManagers.moduleManager.killAura.grimRangeActive
         )
         && entity.f_41909716 >= 20) {
         n += (int)this.stopEarly.getValue();
         double[] doubles = PlayerUtil.predictPlayerTowardsTarget(n - 1, mc.f_28396371, entity);
         C_94584382 vec = new C_94584382(doubles[3], doubles[4] + mc.f_28396371.m_75246573(), doubles[5]);
         float collisionBorderSize = entity.m_27118460();
         float f = entity.f_89295741 / 2.0F;
         double posX = entity.f_78826675;
         double posY = entity.f_31030949;
         double posZ = entity.f_97691941;
         int realPosRotationIncrements = entity.realPosRotationIncrements;

         for (int i = 0; i < n && realPosRotationIncrements > 0; i++) {
            posX += (entity.realPosX - posX) / realPosRotationIncrements;
            posY += (entity.realPosY - posY) / realPosRotationIncrements;
            posZ += (entity.realPosZ - posZ) / realPosRotationIncrements;
            realPosRotationIncrements--;
         }

         C_82690114 box = new C_82690114(posX - f, posY, posZ - f, posX + f, posY + entity.f_80245663, posZ + f)
            .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
         C_94584382 vec2 = new C_94584382(
            C_45510667.m_07556073(vec.f_96140729, box.f_87518512, box.f_89130367),
            C_45510667.m_07556073(vec.f_95060918, box.f_80314167, box.f_98553650),
            C_45510667.m_07556073(vec.f_88390642, box.f_85940458, box.f_24562106)
         );
         if (ClientManagers.moduleManager.debug.isToggled() && ClientManagers.moduleManager.debug.lagRangeDebug.getValue()) {
            Debug debug3 = ClientManagers.moduleManager.debug;
            String str = n
               + 1
               + "  "
               + vec.m_74339345(vec2)
               + " "
               + mc.f_28396371.m_65039111(entity.realPosX, entity.realPosY, entity.realPosZ)
               + " "
               + (vec.m_74339345(vec2) < 3.0);
            debug3.sendChatMessage(str);
         }

         return vec.m_74339345(vec2) <= 3.0;
      } else {
         return true;
      }
   }

   private boolean shouldStartCharge(int n, C_74425583 entity) {
      if ((!this.onlyOnGround.getValue() || mc.f_28396371.f_47825615)
         && (!this.notInLiquid.getValue() || !mc.f_28396371.m_26067036() && !mc.f_28396371.m_16897760())
         && entity != null
         && !(mc.f_28396371.getDistanceToEntityBox(entity) < 3.0F)
         && (
            !ClientManagers.moduleManager.killAura.isToggled()
               || !ClientManagers.moduleManager.killAura.rangeMode.getSelectedValue().equals("Grim")
               || !ClientManagers.moduleManager.killAura.grimRangeActive
         )
         && entity.f_41909716 >= 20) {
         for (int i = n; i >= 1; i--) {
            if (this.canHitTargetAfterTicks(entity, n)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean canHitTargetAfterTicks(C_74425583 entity, int n) {
      if (System.currentTimeMillis() - this.lastAttackTimeMs < this.delayAfterAttack.getValue()) {
         return false;
      } else if ((!this.onlyOnGround.getValue() || mc.f_28396371.f_47825615)
         && (!this.notInLiquid.getValue() || !mc.f_28396371.m_26067036() && !mc.f_28396371.m_16897760())
         && (
            !ClientManagers.moduleManager.killAura.isToggled()
               || !ClientManagers.moduleManager.killAura.rangeMode.getSelectedValue().equals("Grim")
               || !ClientManagers.moduleManager.killAura.grimRangeActive
         )
         && entity.f_41909716 >= 20) {
         if (mc.f_28396371.m_53162711(1.0F).m_74339345(RotationUtil.getInterpolatedNearestPoint(entity, 1.0F)) <= 3.0) {
            return false;
         } else {
            int n2 = mc.f_28396371.f_41909716 + n;
            int ticksExisted = mc.f_28396371.f_41909716;
            ArrayList<C_94584382> list = TrajectoryPredictionUtil.predictTargetPositions(mc.f_28396371, entity, ticksExisted, n2, true);
            C_82690114 box = EntityBoundsUtil.createPlayerBoundingBox(mc.f_28396371.getInterpolatedPos(1.0F), true);

            for (C_94584382 vec2 : list) {
               C_94584382 vec3 = vec2.m_88858529(0.0, entity.m_75246573(), 0.0);
               if (RotationUtil.clampPointToBox(vec3, box).m_74339345(vec3) <= 3.0) {
                  return false;
               }
            }

            C_94584382 clampedPosition = TrajectoryPredictionUtil.getClampedPosition(list, 999999);
            int n5 = mc.f_28396371.f_41909716 + n;
            int ticksExisted2 = mc.f_28396371.f_41909716;
            int ticksExisted3 = mc.f_28396371.f_41909716;
            C_94584382 vec4 = TrajectoryPredictionUtil.getClampedPosition(
                  TrajectoryPredictionUtil.predictPlayerPositions(mc.f_28396371, ticksExisted3, ticksExisted2, 0, n5), 9999
               )
               .m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);
            return vec4.m_74339345(RotationUtil.clampPointToBox(vec4, EntityBoundsUtil.createPlayerBoundingBox(clampedPosition, true))) <= 3.0;
         }
      } else {
         return false;
      }
   }

   private boolean isPreAimRangeVisible() {
      return !this.onlyWhileKillAura.getValue();
   }
}
