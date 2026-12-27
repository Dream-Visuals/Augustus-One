package net.augustus.modules.modes.anticheat.autoclicker;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_48895263;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_94816707.C_11587539;

public class AutoClickerP5Check extends ModuleMode {
   private int attacksThisTick;
   private int violationLevel;
   private int swingsThisTick = 0;

   @Override
   public void resetState() {
      this.violationLevel = 0;
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_94816707 && ((C_94816707)packet).m_62746061() == C_11587539.f_13181237) {
         this.attacksThisTick++;
      }

      if (packet instanceof C_48895263) {
         this.swingsThisTick++;
      }

      if (packet instanceof C_20099658) {
         if (mc.f_17639899.m_65722964()
            && (
               this.attacksThisTick > 0 && this.swingsThisTick > this.attacksThisTick
                  || this.attacksThisTick > this.swingsThisTick
                  || this.attacksThisTick == 0 && this.swingsThisTick > 1 && !mc.f_17639899.f_02920086
            )) {
            this.violationLevel++;
            ChatUtil.sendChat("AutoClickerP5 lv: " + this.violationLevel);
         }

         this.attacksThisTick = 0;
         this.swingsThisTick = 0;
      }
   }

   public AutoClickerP5Check(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.attacksThisTick = 0;
      this.violationLevel = 0;
      this.visibleInGui = true;
   }

   @Override
   public void onTick() {
   }
}
