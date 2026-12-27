package net.augustus.modules.modes.anticheat.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.math.DoubleSampleWindow;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_48895263;

public class HitDelayFixCCheck extends ModuleMode {
   private int swingsThisTick = 0;
   private final DoubleSampleWindow primaryLongWindow;
   private int tickCounter = 0;
   private final DoubleSampleWindow shortWindow;
   private int consecutiveHits = 0;
   private final DoubleSampleWindow microWindow = new DoubleSampleWindow(2);
   private final DoubleSampleWindow secondaryLongWindow;

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_48895263) {
         this.swingsThisTick++;
      }
   }

   public HitDelayFixCCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.shortWindow = new DoubleSampleWindow(5);
      this.primaryLongWindow = new DoubleSampleWindow(30);
      this.secondaryLongWindow = new DoubleSampleWindow(30);
   }

   @Override
   public void onTick() {
   }
}
