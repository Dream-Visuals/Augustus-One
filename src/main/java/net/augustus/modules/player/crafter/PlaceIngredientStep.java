package net.augustus.modules.player.crafter;

import net.minecraft.client.gui.screen.game.inventory.CraftingTableScreen;

public class PlaceIngredientStep implements CraftingStep {
   private final int craftingSlot;

   public PlaceIngredientStep(int n) {
      this.craftingSlot = n;
   }

   @Override
   public boolean execute(CraftingInventoryActions craftingInventoryActions, CraftingTableScreen guiCrafting) {
      return craftingInventoryActions.placeOneInSlot(guiCrafting, this.craftingSlot);
   }
}
