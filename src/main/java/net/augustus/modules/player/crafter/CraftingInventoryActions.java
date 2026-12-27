package net.augustus.modules.player.crafter;

import net.minecraft.client.gui.screen.game.inventory.CraftingTableScreen;
import net.minecraft.item.Item;

public interface CraftingInventoryActions {
   boolean pickupFromSlot(CraftingTableScreen var1, int var2);

   boolean placeOneInSlot(CraftingTableScreen var1, int var2);

   boolean takeResultSlot(CraftingTableScreen var1, int var2);

   int findInventorySlot(CraftingTableScreen var1, Item var2, int var3);

   boolean hasHeldCursorStack();
}
