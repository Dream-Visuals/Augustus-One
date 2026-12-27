package net.augustus.modules.modes.anticheat.intave14.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;

public class Intave14P71PitchPrecisionCheck extends ModuleMode {
   private AntiCheatCheckTracker antiCheatCheckTracker = new AntiCheatCheckTracker(71, "rotated pitch too precisely", AntiCheatCategory.KILLAURA);
   private static final String c = "rotated pitch too precisely";

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }

   public Intave14P71PitchPrecisionCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }
}
