package net.augustus.modules.modes.anticheat.autoclicker;

import java.util.ArrayList;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.MathStatisticsUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_94816707.C_11587539;

public class AutoClickerP3Check extends ModuleMode {
   private int attacksThisTick;
   private final TimeHelper timeHelper;
   private C_74425583 currentTarget;
   private final ArrayList zeroHurtTimeAttackSamples;
   private double violationLevel = 0.0;

   public AutoClickerP3Check(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.zeroHurtTimeAttackSamples = new ArrayList();
      this.currentTarget = null;
      this.timeHelper = new TimeHelper();
      this.visibleInGui = true;
   }

   @Override
   public void onTick() {
   }

   @Override
   public void resetState() {
      this.zeroHurtTimeAttackSamples.clear();
      this.violationLevel = 0.0;
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_20099658) {
         boolean flag = mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583;
         if (this.timeHelper.reached(3000L)) {
            this.currentTarget = null;
         }

         if (flag && this.attacksThisTick > 0) {
            this.timeHelper.reset();
            this.currentTarget = (C_74425583)mc.f_81460813.f_38514196;
         }

         if (flag && ((C_74425583)mc.f_81460813.f_38514196).f_51635995 == 0 && ((C_74425583)mc.f_81460813.f_38514196).prevHurtTime == 0) {
            if (this.currentTarget == null) {
               return;
            }

            this.zeroHurtTimeAttackSamples.add(this.attacksThisTick);

            while (this.zeroHurtTimeAttackSamples.size() > 20) {
               this.zeroHurtTimeAttackSamples.remove(0);
            }

            if (this.zeroHurtTimeAttackSamples.size() == 20) {
               double d = MathStatisticsUtil.averageInt(this.zeroHurtTimeAttackSamples);
               double d2 = MathStatisticsUtil.stdDevInt(this.zeroHurtTimeAttackSamples);
               int n = MathStatisticsUtil.minInt(this.zeroHurtTimeAttackSamples);
               int n2 = MathStatisticsUtil.maxInt(this.zeroHurtTimeAttackSamples);
               if (d > 0.1 && d2 < 0.25 || n > 0 || n2 < 2 && d > 0.88) {
                  this.violationLevel++;
                  if (d2 == 0.0) {
                     this.violationLevel++;
                  }

                  if (n > 0) {
                     this.violationLevel += 2.0;
                  }

                  ChatUtil.sendChat("AutoClickerP3 vl: " + this.violationLevel + " " + d2);
                  this.zeroHurtTimeAttackSamples.clear();
               } else {
                  this.violationLevel = Math.max(this.violationLevel - 0.001, 0.0);
               }

               if (this.violationLevel > 10.0) {
                  this.violationLevel = 0.0;
                  ChatUtil.sendChat("Banned I think! Reset Violations");
               }
            }
         }

         this.attacksThisTick = 0;
      }

      if (packet instanceof C_94816707 && ((C_94816707)packet).m_62746061() == C_11587539.f_13181237) {
         this.attacksThisTick++;
      }
   }
}
