package net.augustus.modules.modes.anticheat.intave14.inventory;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;

public class Intave14P131FastCloseCheck extends ModuleMode {
   private int ticksSinceClick;
   private boolean clickedInInventory;
   private final AntiCheatCheckTracker antiCheatCheckTracker = new AntiCheatCheckTracker(131, "closed inventory too quickly (0)", AntiCheatCategory.KILLAURA);

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }

   public Intave14P131FastCloseCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }
}
