package net.augustus.modules.modes.anticheat.intave14.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;

public class Intave14P82ZeroYawDiffCheck extends ModuleMode {
   private final AntiCheatCheckTracker antiCheatCheckTracker = new AntiCheatCheckTracker(82, "rotated yaw too precise (0.0)", AntiCheatCategory.KILLAURA);
   private static final String c = "rotated yaw too precise (0.0)";

   public Intave14P82ZeroYawDiffCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }

   @Override
   public void onTick() {
   }
}
