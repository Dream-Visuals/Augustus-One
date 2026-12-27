package net.augustus.modules.modes.anticheat.intave14.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;

public class Intave14P83YawAccuracyCheck extends ModuleMode {
   private final AntiCheatCheckTracker antiCheatCheckTracker = new AntiCheatCheckTracker(83, "high accuracy rotation yaw vl:", AntiCheatCategory.KILLAURA);
   private double violationBuffer = 0.0;

   @Override
   public void onClientPacket(C_03562565 packet) {
   }

   public Intave14P83YawAccuracyCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onTick() {
   }
}
