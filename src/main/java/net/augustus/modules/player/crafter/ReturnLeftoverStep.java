package net.augustus.modules.player.crafter;

import net.minecraft.client.gui.screen.game.inventory.CraftingTableScreen;
import net.minecraft.item.Item;

public class ReturnLeftoverStep implements CraftingStep {
   @Override
   public boolean execute(CraftingInventoryActions craftingInventoryActions, CraftingTableScreen guiCrafting) {
      if (!craftingInventoryActions.hasHeldCursorStack()) {
         return true;
      }

      int n = craftingInventoryActions.findInventorySlot(guiCrafting, (Item)null, 0);
      return n < 0 ? false : craftingInventoryActions.pickupFromSlot(guiCrafting, n);
   }
}
