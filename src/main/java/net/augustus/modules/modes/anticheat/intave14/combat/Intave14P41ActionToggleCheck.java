package net.augustus.modules.modes.anticheat.intave14.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.modules.modes.anticheat.FlagCertainty;
import net.augustus.modules.modes.anticheat.HitbugFlagType;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_74445000;
import net.minecraft.unmapped.C_39385348.C_47412649;

public class Intave14P41ActionToggleCheck extends ModuleMode {
   private boolean flagEnabled = true;
   private int sneakToggleCount;
   private int sprintToggleCount;
   private AntiCheatCheckTracker antiCheatCheckTracker = new AntiCheatCheckTracker(41, "sent too many sprint/sneak toggles", AntiCheatCategory.KILLAURA);
   private static final String c = "sent too many sprint/sneak toggles";

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_39385348) {
         C_47412649 action = ((C_39385348)packet).m_16305494();
         boolean flag = action == C_47412649.f_67198469 || action == C_47412649.f_88255035;
         boolean flag2 = action == C_47412649.f_38620522 || action == C_47412649.f_34422704;
         if (flag || flag2) {
            if (mc.f_28396371.m_13836848()) {
               this.resetToggleCounts();
            } else {
               boolean flag3;
               if (flag) {
                  flag3 = this.sprintToggleCount++ > 0;
               } else {
                  flag3 = this.sneakToggleCount++ > 0;
               }

               if (flag3) {
                  if (this.flagEnabled) {
                     this.antiCheatCheckTracker.addViolation(1.0);
                     this.antiCheatCheckTracker.flag(FlagCertainty.PROBABLE);
                  }

                  if (flag) {
                     this.antiCheatCheckTracker.reportHitbug(HitbugFlagType.CANCEL);
                  }
               }
            }
         }
      }

      if (packet instanceof C_20099658 || packet instanceof C_74445000) {
         this.resetToggleCounts();
      }
   }

   public void resetToggleCounts() {
      this.sprintToggleCount = 0;
      this.sneakToggleCount = 0;
   }

   @Override
   public void onTick() {
   }

   public Intave14P41ActionToggleCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }
}
