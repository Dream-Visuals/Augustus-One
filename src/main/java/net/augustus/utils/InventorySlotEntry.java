package net.augustus.utils;

import net.augustus.utils.inventory.InventorySlotEntrySyntheticMarker;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_88708284;

public class InventorySlotEntry {
   public final int slotIndex;
   public final C_88708284 stack;
   public final C_12356698 slot;

   private InventorySlotEntry(int n, C_12356698 slot2, C_88708284 stack2) {
      this.slotIndex = n;
      this.slot = slot2;
      this.stack = stack2;
   }

   public InventorySlotEntry(int n, C_12356698 slot2, C_88708284 stack2, InventorySlotEntrySyntheticMarker marker) {
      this(n, slot2, stack2);
   }
}
