package net.augustus.modules.player.crafter;

import net.minecraft.unmapped.C_28000924;

public class TakeCraftResultStep implements CraftingStep {
   private final int resultSlot;

   public TakeCraftResultStep(int n) {
      this.resultSlot = n;
   }

   @Override
   public boolean execute(CraftingInventoryActions craftingInventoryActions, C_28000924 guiCrafting) {
      return craftingInventoryActions.takeResultSlot(guiCrafting, this.resultSlot);
   }
}
