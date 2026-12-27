package net.augustus.modules.modes.anticheat.intave14.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;

public class Intave14P85CornerYawCheck extends ModuleMode {
   private float lastYawDiff = 0.0F;
   private int violationBuffer;
   private final AntiCheatCheckTracker antiCheatCheckTracker = new AntiCheatCheckTracker(
      85, "high accuracy rotation yaw on hit-box corners", AntiCheatCategory.KILLAURA
   );
   private static final String c = "high accuracy rotation yaw on hit-box corners";

   @Override
   public void onTick() {
   }

   public Intave14P85CornerYawCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }
}
