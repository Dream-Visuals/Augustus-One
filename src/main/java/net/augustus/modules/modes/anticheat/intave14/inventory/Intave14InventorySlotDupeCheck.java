package net.augustus.modules.modes.anticheat.intave14.inventory;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.network.packet.Packet;

public class Intave14InventorySlotDupeCheck extends ModuleMode {
   private int lastSlotId = 0;
   private final AntiCheatCheckTracker antiCheatCheckTracker;
   private int duplicateCount = 0;

   @Override
   public void onClientPacket(Packet packet) {
   }

   public Intave14InventorySlotDupeCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.antiCheatCheckTracker = new AntiCheatCheckTracker(9669, "sent slot twice", AntiCheatCategory.KILLAURA);
   }

   @Override
   public void onTick() {
   }
}
