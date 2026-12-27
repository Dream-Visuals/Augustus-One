package net.augustus.modules.combat.helper;

import net.augustus.modules.misc.MurdererFinder;
import net.augustus.utils.interfaces.MC;
import net.minecraft.item.BowItem;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class MurderWeaponSlotUtil {
   public static int findMurderWeaponSlot() {
      for (int i = 36; i < MC.mc.player.playerMenu.slots.size(); i++) {
         ItemStack stack = MC.mc.player.playerMenu.getSlot(i).getItem();
         if (stack != null) {
            Item item = stack.getItem();
            if (MurdererFinder.MURDERER_WEAPONS.contains(item) || item instanceof DyeItem) {
               return i - 36;
            }
         }
      }

      return -1;
   }

   public static int findBowSlot() {
      for (int i = 36; i < MC.mc.player.playerMenu.slots.size(); i++) {
         ItemStack stack = MC.mc.player.playerMenu.getSlot(i).getItem();
         if (stack != null && stack.getItem() instanceof BowItem) {
            return i - 36;
         }
      }

      return -1;
   }
}
