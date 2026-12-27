package net.augustus.modules.player.crafter;

import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_98888256;

public class ReturnLeftoverStep implements CraftingStep {
   @Override
   public boolean execute(CraftingInventoryActions craftingInventoryActions, C_28000924 guiCrafting) {
      if (!craftingInventoryActions.hasHeldCursorStack()) {
         return true;
      } else {
         int n = craftingInventoryActions.findInventorySlot(guiCrafting, (C_98888256)null, 0);
         return n < 0 ? false : craftingInventoryActions.pickupFromSlot(guiCrafting, n);
      }
   }
}
