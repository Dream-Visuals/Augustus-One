package net.augustus.modules.player.crafter;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ArmorItem.Tier;

public class CraftingItemScorer {
   public static double scoreSword(ItemStack stack) {
      return !(stack.getItem() instanceof SwordItem)
         ? -1.0
         : net.augustus.utils.player.InventoryUtil.swordDamage((net.minecraft.item.SwordItem)stack.getItem())
            + EnchantmentHelper.getLevel(Enchantment.SHARPNESS.id, stack) * 1.25
            + EnchantmentHelper.getLevel(Enchantment.FIRE_ASPECT.id, stack) / 11.0
            + EnchantmentHelper.getLevel(Enchantment.KNOCKBACK.id, stack) / 11.0
            + EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 11.0;
   }

   public static double scoreArmor(ItemStack stack) {
      if (!(stack.getItem() instanceof ArmorItem)) {
         return -1.0;
      }

      ArmorItem item = (ArmorItem)stack.getItem();
      double d = (
               item.protection
                  + (6 + EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack) * EnchantmentHelper.getLevel(Enchantment.PROTECTION.id, stack)) / 3.0
            )
            * 1.4
         + EnchantmentHelper.getLevel(Enchantment.BLAST_PROTECTION.id, stack) / 11.0
         + EnchantmentHelper.getLevel(Enchantment.PROJECTILE_PROTECTION.id, stack) / 11.0
         + EnchantmentHelper.getLevel(Enchantment.FIRE_PROTECTION.id, stack) / 11.0
         + EnchantmentHelper.getLevel(Enchantment.UNBREAKING.id, stack) / 69.0
         + EnchantmentHelper.getLevel(Enchantment.THORNS.id, stack) / 11.0
         + EnchantmentHelper.getLevel(Enchantment.FEATHER_FALLING.id, stack) / 11.0;
      if (item.slot == 0 && item.getTier() == Tier.GOLD) {
         d -= 0.01;
      }

      return d;
   }
}
