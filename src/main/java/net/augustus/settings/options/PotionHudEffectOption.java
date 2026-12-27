package net.augustus.settings.options;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.augustus.settings.SelectableOption;
import net.minecraft.unmapped.C_26934808;

public class PotionHudEffectOption implements SelectableOption {
   private final C_26934808 potion;
   private final String name;
   private boolean selected = true;

   private PotionHudEffectOption(C_26934808 potion2, String str) {
      this.potion = potion2;
      this.name = str;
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

   public C_26934808 getPotion() {
      return this.potion;
   }

   public static List<PotionHudEffectOption> createAllOptions() {
      ArrayList<PotionHudEffectOption> list = new ArrayList(C_26934808.f_21633586.length);

      for (C_26934808 potion2 : C_26934808.f_21633586) {
         if (potion2 != null) {
            String str = potion2.m_14916878().substring(7);
            list.add(new PotionHudEffectOption(potion2, str.substring(0, 1).toUpperCase() + str.substring(1)));
         }
      }

      return list.stream().sorted(Comparator.comparing(obj -> ((PotionHudEffectOption)obj).name)).collect(Collectors.toList());
   }
}
