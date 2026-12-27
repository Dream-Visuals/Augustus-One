package net.augustus.modules.modes.anticheat.eagle;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_39385348.C_47412649;

public class EagleASneakTimingCheck extends ModuleMode {
   private int zeroTickBuffer;
   private int lastPlaceTick = 0;
   private int tickCounter;
   private static final String b = "diff: ";

   @Override
   public void onTick() {
   }

   public EagleASneakTimingCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.zeroTickBuffer = 0;
      this.tickCounter = 0;
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_20099658) {
         this.tickCounter++;
      }

      if (packet instanceof C_18902094) {
         if (((C_18902094)packet).m_16292275() <= 6) {
            this.lastPlaceTick = this.tickCounter;
         }
      } else if (packet instanceof C_39385348 && ((C_39385348)packet).m_16305494() == C_47412649.f_38620522) {
         int n = this.tickCounter - this.lastPlaceTick;
         if (n == 0) {
            if (++this.zeroTickBuffer >= 5) {
               this.sendAlert("diff: " + n);
               this.zeroTickBuffer = 0;
            }
         } else {
            this.zeroTickBuffer = 0;
         }
      }
   }
}
