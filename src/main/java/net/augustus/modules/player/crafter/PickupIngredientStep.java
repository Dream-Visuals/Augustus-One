package net.augustus.modules.player.crafter;

import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_98888256;

public class PickupIngredientStep implements CraftingStep {
   private final C_98888256 item;
   private final int requiredCount;

   public PickupIngredientStep(C_98888256 item2, int n) {
      this.item = item2;
      this.requiredCount = n;
   }

   @Override
   public boolean execute(CraftingInventoryActions craftingInventoryActions, C_28000924 guiCrafting) {
      int requiredCount2 = this.requiredCount;
      int n = craftingInventoryActions.findInventorySlot(guiCrafting, this.item, requiredCount2);
      return n < 0 ? false : craftingInventoryActions.pickupFromSlot(guiCrafting, n);
   }
}
