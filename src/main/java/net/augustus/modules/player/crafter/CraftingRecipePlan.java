package net.augustus.modules.player.crafter;

import java.util.List;
import net.minecraft.unmapped.C_88708284;

public class CraftingRecipePlan {
   public final C_88708284 output;
   public final List<RecipeIngredientSlot> ingredientSlots;

   public CraftingRecipePlan(C_88708284 stack, List list) {
      this.output = stack;
      this.ingredientSlots = list;
   }
}
