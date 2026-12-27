package net.augustus.modules.player.crafter;

import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_98888256;

public interface CraftingInventoryActions {
   boolean pickupFromSlot(C_28000924 value, int n);

   boolean placeOneInSlot(C_28000924 value, int n);

   boolean takeResultSlot(C_28000924 value, int n);

   int findInventorySlot(C_28000924 value, C_98888256 value2, int n);

   boolean hasHeldCursorStack();
}
