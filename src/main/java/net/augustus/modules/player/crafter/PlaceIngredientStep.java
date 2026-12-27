package net.augustus.modules.player.crafter;

import net.minecraft.unmapped.C_28000924;

public class PlaceIngredientStep implements CraftingStep {
   private final int craftingSlot;

   public PlaceIngredientStep(int n) {
      this.craftingSlot = n;
   }

   @Override
   public boolean execute(CraftingInventoryActions craftingInventoryActions, C_28000924 guiCrafting) {
      return craftingInventoryActions.placeOneInSlot(guiCrafting, this.craftingSlot);
   }
}
