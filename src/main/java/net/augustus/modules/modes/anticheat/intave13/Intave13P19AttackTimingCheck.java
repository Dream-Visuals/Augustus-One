package net.augustus.modules.modes.anticheat.intave13;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_20099658.C_12465969;

public class Intave13P19AttackTimingCheck extends ModuleMode {
   private final AntiCheatCheckTracker antiCheatCheckTracker;
   private long lastPosLookTime = 0L;

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_12465969) {
         this.lastPosLookTime = System.currentTimeMillis();
      }

      if (packet instanceof C_94816707) {
         long l = System.currentTimeMillis() - this.lastPosLookTime;
         if (l <= 22L && l != 0L && l >= 0L) {
            this.antiCheatCheckTracker.addViolation(1.0);
            int violationLevel = (int)this.antiCheatCheckTracker.getViolationLevel();
            if (this.antiCheatCheckTracker.getViolationLevel() > 10.0) {
               this.antiCheatCheckTracker.addViolation(-(this.antiCheatCheckTracker.getViolationLevel() - 10.0));
            }

            if (violationLevel >= 6) {
               ChatUtil.sendChat("P19 (Intave13 Debug) " + mc.f_28396371.m_98997855() + " l: " + l + " vl: " + violationLevel);
               if (violationLevel >= 9) {
                  ChatUtil.sendChat("P19: Hits get canceled. Level: " + this.antiCheatCheckTracker.getViolationLevel());
               }
            }
         } else if (this.antiCheatCheckTracker.getViolationLevel() > 0.0) {
            this.antiCheatCheckTracker.addViolation(-1.0);
         }
      }
   }

   public Intave13P19AttackTimingCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.antiCheatCheckTracker = new AntiCheatCheckTracker(19, "Attacks to fast after tick", AntiCheatCategory.KILLAURA);
      this.visibleInGui = true;
   }

   @Override
   public void onTick() {
   }
}
