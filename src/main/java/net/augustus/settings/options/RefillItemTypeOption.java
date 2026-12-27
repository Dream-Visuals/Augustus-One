package net.augustus.settings.options;

import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import net.augustus.settings.SelectableOption;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.ContainerSlotQuery;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;

public enum RefillItemTypeOption implements SelectableOption {
   SOUPS("Soups", true, (obj, obj2) -> findSoupSlots((Integer)obj, (Integer)obj2)),
   HEAL_POTS("HealPots", true, (obj, obj2) -> findHealPotionSlots((Integer)obj, (Integer)obj2));

   private final BiFunction slotFinder;
   private final String name;
   private boolean selected;

   RefillItemTypeOption(String str, boolean flag, BiFunction biFunction) {
      this.name = str;
      this.slotFinder = biFunction;
      this.selected = flag;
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

   public List findMatchingSlots(int n, int n2) {
      return (List)this.slotFinder.apply(n, n2);
   }

   private static List findHealPotionSlots(Integer num, Integer num2) {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(MC.mc.player.playerMenu);
      int n = num;
      containerSlotQuery = containerSlotQuery.fromSlot(n);
      int n2 = num2;
      containerSlotQuery = containerSlotQuery.toSlot(n2);
      return (List)containerSlotQuery.filterItemExact(Items.POTION).toSlotIndexList().stream().filter(obj -> {
         ItemStack stack = MC.mc.player.playerMenu.getSlot((Integer)obj).getItem();
         if (stack != null && stack.getItem() instanceof PotionItem) {
            List effects = ((PotionItem)stack.getItem()).getPotionEffects(stack);
            return effects != null && !effects.isEmpty() ? ((StatusEffectInstance)effects.get(0)).getId() == 6 : false;
         } else {
            return false;
         }
      }).sorted(Comparator.comparingDouble(obj2 -> {
         ItemStack stack2 = MC.mc.player.playerMenu.getSlot((Integer)obj2).getItem();
         if (stack2 != null && stack2.getItem() instanceof PotionItem) {
            List effects2 = ((PotionItem)stack2.getItem()).getPotionEffects(stack2);
            if (effects2 != null && !effects2.isEmpty()) {
               StatusEffectInstance potionEffect2 = (StatusEffectInstance)effects2.get(0);
               return potionEffect2.getId() != 6 ? -10.0 : potionEffect2.getAmplifier();
            } else {
               return -10.0;
            }
         } else {
            return -10.0;
         }
      })).collect(Collectors.toList());
   }

   private static List findSoupSlots(Integer num, Integer num2) {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(MC.mc.player.playerMenu);
      int n = num;
      containerSlotQuery = containerSlotQuery.fromSlot(n);
      int n2 = num2;
      containerSlotQuery = containerSlotQuery.toSlot(n2);
      return containerSlotQuery.filterItemExact(Items.MUSHROOM_STEW).toSlotIndexList();
   }
}
