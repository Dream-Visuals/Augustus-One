package net.augustus.settings.options;

import net.augustus.settings.SelectableOption;
import net.augustus.utils.UnaryFunction;
import net.minecraft.unmapped.C_17309128;
import net.minecraft.unmapped.C_53672520;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;

public enum CustomGlintRemoveItemOption implements SelectableOption {
   SWORDS("Swords", obj -> isSwordItem((C_98888256)obj)),
   TOOLS("Tools", obj -> isToolItem((C_98888256)obj)),
   ARMOR("Armor", obj -> isArmorItem((C_98888256)obj)),
   REST("Rest", obj -> isOtherItem((C_98888256)obj));

   private final UnaryFunction itemMatcher;
   private final String name;
   private boolean selected;

   private CustomGlintRemoveItemOption(String str, UnaryFunction unaryFunction) {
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

   public boolean matchesItem(C_88708284 stack) {
      C_98888256 item = stack != null ? stack.m_23235460() : null;
      return (Boolean)this.itemMatcher.apply(item);
   }

   public static boolean shouldRemoveGlint(C_88708284 stack) {
      for (int i = values().length - 1; i >= 0; i--) {
         CustomGlintRemoveItemOption option = values()[i];
         if (option.matchesItem(stack)) {
            return option.isSelected();
         }
      }

      return false;
   }

   private static Boolean isOtherItem(C_98888256 item) {
      return !(Boolean)SWORDS.itemMatcher.apply(item) && !(Boolean)TOOLS.itemMatcher.apply(item) && !(Boolean)ARMOR.itemMatcher.apply(item);
   }

   private static Boolean isArmorItem(C_98888256 item) {
      return item instanceof C_97645581;
   }

   private static Boolean isToolItem(C_98888256 item) {
      return item instanceof C_53672520 || item instanceof C_17309128;
   }

   private static Boolean isSwordItem(C_98888256 item) {
      return item instanceof C_64104387;
   }
}
