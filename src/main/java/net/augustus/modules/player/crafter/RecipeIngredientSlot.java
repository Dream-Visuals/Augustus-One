package net.augustus.modules.player.crafter;

import net.minecraft.unmapped.C_98888256;

public class RecipeIngredientSlot {
   public final int craftingSlot;
   public final C_98888256 item;

   public RecipeIngredientSlot(int n, C_98888256 item2) {
      this.craftingSlot = n;
      this.item = item2;
   }
}
