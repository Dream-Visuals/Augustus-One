package net.augustus.modules.modes.anticheat.intave14.inventory;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;

public class Intave14InventoryWalkingCheck extends ModuleMode {
   private int walkingClickViolations = 0;

   @Override
   public void onClientPacket(C_03562565 packet) {
   }

   public Intave14InventoryWalkingCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onTick() {
   }
}
