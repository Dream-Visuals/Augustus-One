package net.augustus.modules.modes.anticheat.autoclicker;

import java.util.ArrayList;
import java.util.HashMap;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.combat.CombatTargetUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_94816707.C_11587539;

public abstract class AbstractHurtTimeClickCheck extends ModuleMode {
   private C_74425583 currentTarget;
   private final TimeHelper timeHelper;
   private int attacksThisTick;
   private int sampleWindowSize;
   private final HashMap hurtTimeAttackSamples = new HashMap();
   private int lastTargetHurtTime;

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_20099658) {
         C_74425583 lookedAtTarget = this.getLookedAtTarget();
         if (lookedAtTarget != null) {
            this.currentTarget = lookedAtTarget;
            this.timeHelper.reset();
         }

         if (this.timeHelper.reached(3000L)) {
            this.currentTarget = null;
         }

         if (this.currentTarget != null) {
            if (mc.f_81460813 != null && mc.f_81460813.f_38514196 instanceof C_74425583 && this.currentTarget.f_51635995 != this.lastTargetHurtTime) {
               ((ArrayList)this.hurtTimeAttackSamples.get(this.currentTarget.f_51635995)).add(this.attacksThisTick);
            }

            this.lastTargetHurtTime = this.currentTarget.f_51635995;
         }

         this.attacksThisTick = 0;
         if (this.hurtTimeAttackSamples.isEmpty()) {
            this.resetHurtTimeSamples();
         }

         for (int i = 0; i < 11; i++) {
            ArrayList list2 = (ArrayList)this.hurtTimeAttackSamples.get(i);

            while (list2.size() > this.sampleWindowSize) {
               list2.remove(0);
            }
         }

         this.analyzeHurtTimeSamples(this.hurtTimeAttackSamples);
      } else if (packet instanceof C_94816707 && ((C_94816707)packet).m_62746061() == C_11587539.f_13181237) {
         this.attacksThisTick++;
      }
   }

   private void resetHurtTimeSamples() {
      this.hurtTimeAttackSamples.clear();

      for (int i = 0; i < 11; i++) {
         this.hurtTimeAttackSamples.put(i, new ArrayList());
      }
   }

   private C_74425583 getLookedAtTarget() {
      C_74425583 entity = null;
      if (mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583) {
         entity = (C_74425583)mc.f_81460813.f_38514196;
      }

      return CombatTargetUtil.getActiveTargetOrDefault(entity);
   }

   @Override
   public void onTick() {
   }

   @Override
   public void onClearTarget() {
      this.currentTarget = null;
   }

   public abstract void analyzeHurtTimeSamples(HashMap hashMap);

   @Override
   public void resetState() {
      this.resetHurtTimeSamples();
   }

   public AbstractHurtTimeClickCheck(String str, AntiCheatPlayerData antiCheatPlayerData2, int n) {
      super(str, antiCheatPlayerData2);
      this.timeHelper = new TimeHelper();
      this.lastTargetHurtTime = 0;
      this.sampleWindowSize = n;
      this.visibleInGui = true;
   }
}
