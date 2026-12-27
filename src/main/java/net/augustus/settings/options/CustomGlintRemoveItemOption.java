package net.augustus.settings.options;

import net.augustus.settings.SelectableOption;
import net.augustus.utils.UnaryFunction;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShearsItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolItem;

public enum CustomGlintRemoveItemOption implements SelectableOption {
   SWORDS("Swords", obj -> isSwordItem((Item)obj)),
   TOOLS("Tools", obj -> isToolItem((Item)obj)),
   ARMOR("Armor", obj -> isArmorItem((Item)obj)),
   REST("Rest", obj -> isOtherItem((Item)obj));

   private final UnaryFunction itemMatcher;
   private final String name;
   private boolean selected;

   CustomGlintRemoveItemOption(String str, UnaryFunction unaryFunction) {
      this.name = str;
      this.itemMatcher = unaryFunction;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public boolean isSelected() {
      return this.selected;
   }

   @Override
   public void setSelected(boolean flag) {
      this.selected = flag;
   }

   public boolean matchesItem(ItemStack stack) {
      Item item = stack != null ? stack.getItem() : null;
      return (Boolean)this.itemMatcher.apply(item);
   }

   public static boolean shouldRemoveGlint(ItemStack stack) {
      for (int i = values().length - 1; i >= 0; i--) {
         CustomGlintRemoveItemOption option = values()[i];
         if (option.matchesItem(stack)) {
            return option.isSelected();
         }
      }

      return false;
   }

   private static Boolean isOtherItem(Item item) {
      return !(Boolean)SWORDS.itemMatcher.apply(item) && !(Boolean)TOOLS.itemMatcher.apply(item) && !(Boolean)ARMOR.itemMatcher.apply(item);
   }

   private static Boolean isArmorItem(Item item) {
      return item instanceof ArmorItem;
   }

   private static Boolean isToolItem(Item item) {
      return item instanceof ToolItem || item instanceof ShearsItem;
   }

   private static Boolean isSwordItem(Item item) {
      return item instanceof SwordItem;
   }
}
