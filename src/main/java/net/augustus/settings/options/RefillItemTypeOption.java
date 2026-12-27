package net.augustus.settings.options;

import java.util.Comparator;
import java.util.List;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import net.augustus.settings.SelectableOption;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.ContainerSlotQuery;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_97448347;

public enum RefillItemTypeOption implements SelectableOption {
   SOUPS("Soups", true, (obj, obj2) -> findSoupSlots((Integer)obj, (Integer)obj2)),
   HEAL_POTS("HealPots", true, (obj, obj2) -> findHealPotionSlots((Integer)obj, (Integer)obj2));

   private final BiFunction slotFinder;
   private final String name;
   private boolean selected;

   private RefillItemTypeOption(String str, boolean flag, BiFunction biFunction) {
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

   public List<Integer> findMatchingSlots(int n, int n2) {
      return (List)this.slotFinder.apply(n, n2);
   }

   private static List findHealPotionSlots(Integer num, Integer num2) {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(MC.mc.f_28396371.f_67740326);
      int n = num;
      containerSlotQuery = containerSlotQuery.fromSlot(n);
      int n2 = num2;
      containerSlotQuery = containerSlotQuery.toSlot(n2);
      return containerSlotQuery.filterItemExact(C_97448347.f_31382395).toSlotIndexList().stream().filter(obj -> {
         C_88708284 stack = MC.mc.f_28396371.f_67740326.m_89372629((Integer)obj).m_96527510();
         if (stack != null && stack.m_23235460() instanceof C_92086655) {
            List effects = ((C_92086655)stack.m_23235460()).m_91904504(stack);
            return effects != null && !effects.isEmpty() ? ((C_30281404)effects.get(0)).m_18765928() == 6 : false;
         } else {
            return false;
         }
      }).sorted(Comparator.comparingDouble(obj2 -> {
         C_88708284 stack2 = MC.mc.f_28396371.f_67740326.m_89372629((Integer)obj2).m_96527510();
         if (stack2 != null && stack2.m_23235460() instanceof C_92086655) {
            List effects2 = ((C_92086655)stack2.m_23235460()).m_91904504(stack2);
            if (effects2 != null && !effects2.isEmpty()) {
               C_30281404 potionEffect2 = (C_30281404)effects2.get(0);
               return potionEffect2.m_18765928() != 6 ? -10.0 : potionEffect2.m_93377630();
            } else {
               return -10.0;
            }
         } else {
            return -10.0;
         }
      })).collect(Collectors.toList());
   }

   private static List findSoupSlots(Integer num, Integer num2) {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(MC.mc.f_28396371.f_67740326);
      int n = num;
      containerSlotQuery = containerSlotQuery.fromSlot(n);
      int n2 = num2;
      containerSlotQuery = containerSlotQuery.toSlot(n2);
      return containerSlotQuery.filterItemExact(C_97448347.f_92001576).toSlotIndexList();
   }
}
