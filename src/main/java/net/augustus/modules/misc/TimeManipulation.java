package net.augustus.modules.misc;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventTimer;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TimerListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.input.MouseInputUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;

public class TimeManipulation extends Module implements RenderListener, LoadWorldListener, TimerListener {
   private final TimeHelper idleChargeTimer = new TimeHelper();
   public final TimeHelper timerRangeCooldown = new TimeHelper();
   public final DoubleValue minTicksAvailable = new DoubleValue(this, "MinTicksAvailable", 0.0, -10.0, 10.0, 0);
   public final DoubleValue maxChargingTicks = new DoubleValue(this, "MaxChargingTicks", 8.0, 1.0, 100.0, 0);
   public final BooleanValue correct = new BooleanValue(this, "Correct", true);
   public final BooleanValue autoCharge = new BooleanValue(this, "AutoCharge", false);
   public final BooleanValue sneakCharge = new BooleanValue(this, "SneakCharge", true);
   public final BooleanValue updateEntityPositions = new BooleanValue(this, "UpdateEntityPositions", false);
   public final BooleanValue resetAtWorldChange = new BooleanValue(this, "ResetAtWorldChange", true);
   public final BooleanValue timerRangeBool = (BooleanValue)new BooleanValue(this, "TimerRangeBool", false).withDisplayName("TimerRange");
   public final SettingGroup timerRange;
   public final DoubleValue delay;
   public final DoubleValue timerTicksForward;
   public final DoubleValue tolerance;
   public final BooleanValue onlyOnGround;
   public final BooleanValue dynamic;
   public final BooleanValue onlyKillAura;
   public final BooleanValue clickCheck;
   public final BooleanValue forbiddenSneak;

   public TimeManipulation() {
      super("TimeManipulation", "ZeitManipulation", new Color(50, 168, 82), Categorys.MISC);
      SettingGroup timerRangeGroup = new SettingGroup(this, "TimerRange");
      BooleanValue timerRangeBool2 = this.timerRangeBool;
      this.timerRange = timerRangeGroup.visibleWhen(() -> timerRangeBool2.getValue());
      this.delay = new DoubleValue(this, "Delay", 0.0, 0.0, 20000.0, 0, this.timerRange);
      this.timerTicksForward = new DoubleValue(this, "TimerTicksForward", 3.0, 1.0, 10.0, 0, this.timerRange);
      this.tolerance = new DoubleValue(this, "Tolerance", 0.0, -1.0, 1.0, 2, this.timerRange);
      this.onlyOnGround = new BooleanValue(this, "OnlyOnGround", false, this.timerRange);
      this.dynamic = new BooleanValue(this, "Dynamic", true, this.timerRange);
      this.onlyKillAura = new BooleanValue(this, "OnlyKillAura", true, this.timerRange);
      this.clickCheck = new BooleanValue(this, "ClickCheck", false, this.timerRange);
      this.forbiddenSneak = new BooleanValue(this, "ForbiddenSneak", true, this.timerRange);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      mc.gameElapsedTicks = 0L;
      mc.realElapsedTicks = 0L;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(41);
   }

   @Override
   public void onTimerTick(EventTimer event) {
      if (this.timerRangeBool.getValue()
         && !BlockUtil.isScaffoldActiveAndValid()
         && mc.isNotInGui()
         && mc.f_26407825 != null
         && mc.f_28396371 != null
         && !ClientManagers.moduleManager.airStuck.isToggled()
         && (!ClientManagers.moduleManager.bugUp.buggingUp || !ClientManagers.moduleManager.bugUp.isToggled())
         && (!this.forbiddenSneak.getValue() || !mc.f_28396371.m_40164672())
         && (!this.clickCheck.getValue() || mc.f_58088711.f_16700522.m_70603120())
         && (!this.onlyOnGround.getValue() || mc.f_28396371.f_47825615)
         && this.timerRangeCooldown.reached((long)this.delay.getValue())
         && (
            ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               || ClientManagers.moduleManager.aimBot.isToggled() && ClientManagers.moduleManager.aimBot.target != null
               || !this.onlyKillAura.getValue()
         )) {
         for (int i = (int)this.timerTicksForward.getValue(); i >= 1; i--) {
            for (Object obj : mc.f_26407825.f_97717459) {
               if (obj instanceof C_74425583) {
                  if (this.onlyKillAura.getValue()) {
                     obj = CombatTargetUtil.getActiveTargetOrDefault((C_74425583)obj);
                  }

                  if (obj instanceof C_54810664) {
                     C_54810664 entityOtherPlayerMP = (C_54810664)obj;
                     float f = entityOtherPlayerMP.f_89295741 / 2.0F;
                     float height = entityOtherPlayerMP.f_80245663;
                     int n = entityOtherPlayerMP.f_00652100;
                     double d = entityOtherPlayerMP.f_78826675 + (entityOtherPlayerMP.f_13718234 - entityOtherPlayerMP.f_78826675) / Math.max(1, n);
                     double d2 = entityOtherPlayerMP.f_31030949 + (entityOtherPlayerMP.f_98729689 - entityOtherPlayerMP.f_31030949) / Math.max(1, n);
                     double d3 = entityOtherPlayerMP.f_97691941 + (entityOtherPlayerMP.f_25686687 - entityOtherPlayerMP.f_97691941) / Math.max(1, n);
                     n--;

                     for (int j = 0; j < i; j++) {
                        d = entityOtherPlayerMP.f_78826675 + (entityOtherPlayerMP.f_13718234 - entityOtherPlayerMP.f_78826675) / Math.max(1, n);
                        d2 = entityOtherPlayerMP.f_31030949 + (entityOtherPlayerMP.f_98729689 - entityOtherPlayerMP.f_31030949) / Math.max(1, n);
                        d3 = entityOtherPlayerMP.f_97691941 + (entityOtherPlayerMP.f_25686687 - entityOtherPlayerMP.f_97691941) / Math.max(1, n);
                        n--;
                     }

                     float collisionBorderSize = ((C_42232651)obj).m_27118460();
                     C_82690114 box = new C_82690114(d - f, d2, d3 - f, d + f, d2 + height, d3 + f);
                     box = box.m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                     double[] doubles = PlayerUtil.predictPlayerPosition(i, mc.f_28396371);
                     double d4 = mc.f_28396371.getServerPos().f_96140729 + (doubles[0] - mc.f_28396371.getServerPos().f_96140729) / 3.0;
                     double d5 = mc.f_28396371.getServerPos().f_95060918 + (doubles[1] - mc.f_28396371.getServerPos().f_95060918) / 3.0;
                     double d6 = mc.f_28396371.getServerPos().f_88390642 + (doubles[2] - mc.f_28396371.getServerPos().f_88390642) / 3.0;
                     C_94584382 vec = new C_94584382(doubles[3], doubles[4] + mc.f_28396371.m_75246573(), doubles[5]);
                     C_94584382 vec2 = new C_94584382(
                        C_45510667.m_07556073(vec.f_96140729, box.f_87518512, box.f_89130367),
                        C_45510667.m_07556073(vec.f_95060918, box.f_80314167, box.f_98553650),
                        C_45510667.m_07556073(vec.f_88390642, box.f_85940458, box.f_24562106)
                     );
                     C_82690114 box2 = entityOtherPlayerMP.m_41837471().m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                     C_94584382 positionEyes = mc.f_28396371.m_53162711(1.0F);
                     C_94584382 vec3 = new C_94584382(
                        C_45510667.m_07556073(positionEyes.f_96140729, box2.f_87518512, box2.f_89130367),
                        C_45510667.m_07556073(positionEyes.f_95060918, box2.f_80314167, box2.f_98553650),
                        C_45510667.m_07556073(positionEyes.f_88390642, box2.f_85940458, box2.f_24562106)
                     );
                     C_94584382 vec4 = new C_94584382(
                        entityOtherPlayerMP.f_13718234, entityOtherPlayerMP.f_98729689 + entityOtherPlayerMP.m_75246573(), entityOtherPlayerMP.f_25686687
                     );
                     double d7 = ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
                        ? ClientManagers.moduleManager.killAura.currentRange
                        : (ClientManagers.moduleManager.range.isCombatRangeActive() ? ClientManagers.moduleManager.range.getCurrentRange() : 3.0);
                     C_82690114 box3 = new C_82690114(d4 - f, d5, d6 - f, d4 + f, d5 + height, d6 + f)
                        .m_76425512(collisionBorderSize, collisionBorderSize, collisionBorderSize);
                     C_94584382 vec5 = new C_94584382(
                        C_45510667.m_07556073(vec4.f_96140729, box3.f_87518512, box3.f_89130367),
                        C_45510667.m_07556073(vec4.f_95060918, box3.f_80314167, box3.f_98553650),
                        C_45510667.m_07556073(vec4.f_88390642, box3.f_85940458, box3.f_24562106)
                     );
                     if (vec.m_74339345(vec2) < d7 && vec4.m_74339345(vec5) > 3.0 - this.tolerance.getValue() && positionEyes.m_74339345(vec3) > 3.0) {
                        event.setExtraTicks(i);
                        if (ClientManagers.moduleManager.debug.isToggled() && ClientManagers.moduleManager.debug.timerRangeDebug.getValue()) {
                           ClientManagers.moduleManager.debug.outputDebugMessage("Timered:  " + vec4.m_74339345(vec5) + "  " + vec.m_74339345(vec2));
                        }

                        this.timerRangeCooldown.reset();
                        break;
                     }

                     if (!this.dynamic.getValue()
                        || this.onlyKillAura.getValue()
                           && (obj == ClientManagers.moduleManager.killAura.target || obj == ClientManagers.moduleManager.aimBot.target)) {
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   public boolean shouldChargeTick(int n) {
      boolean flag;
      if (mc.f_28396371 != null && this.isChargeConditionMet()) {
         if (n < this.maxChargingTicks.getValue(true)) {
            flag = true;
         } else {
            flag = false;
         }
      } else {
         flag = false;
      }

      if (mc.f_28396371 != null && ClientManagers.moduleManager.debug.isToggled() && ClientManagers.moduleManager.debug.timeManipulation.getValue()) {
         String str = "TickBuffer: " + n;
         ClientManagers.moduleManager.debug.outputDebugMessage(str);
      }

      return flag;
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      if (this.resetAtWorldChange.getValue()) {
         mc.gameElapsedTicks = 0L;
         mc.realElapsedTicks = 0L;
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      int n = (int)(mc.realElapsedTicks - mc.gameElapsedTicks);
      mc.f_21497584.m_72964882("" + n, sr.m_39119333() - mc.f_21497584.m_09235706("" + n), sr.m_16103615() - 30, -1);
      RenderUtil.resetGlColorState();
   }

   private boolean isChargeConditionMet() {
      boolean flag = this.sneakCharge.getValue() && KeyboardInputUtil.isKeyDown(mc.f_58088711.f_89071996.m_31350030()) && mc.isNotInGui();
      if (this.autoCharge.getValue()) {
         if (mc.f_70816363 == null
            && mc.f_28396371 != null
            && mc.f_26407825 != null
            && !MoveUtil.hasHorizontalMotion()
            && mc.f_28396371.f_41909716 > 20
            && !MouseInputUtil.isButtonDown(0)
            && !MouseInputUtil.isButtonDown(1)) {
            for (int i = 0; i < 223; i++) {
               if (KeyboardInputUtil.isKeyDown(i)) {
                  this.idleChargeTimer.reset();
                  break;
               }
            }

            if (this.idleChargeTimer.reached(100L)) {
               flag = true;
            }
         } else {
            this.idleChargeTimer.reset();
         }
      }

      return this.timerRangeBool.getValue() ? true : flag;
   }

   public void updateOtherEntities() {
      if (mc.f_26407825 != null) {
         for (int i = 0; i < mc.f_26407825.f_97717459.size(); i++) {
            C_42232651 entity = (C_42232651)mc.f_26407825.f_97717459.get(i);
            if (!(entity instanceof C_57778754)) {
               mc.f_26407825.m_96495453(entity);
            }
         }
      }
   }

   @Override
   public void onTimerSpeed(EventTimer event) {
   }
}
