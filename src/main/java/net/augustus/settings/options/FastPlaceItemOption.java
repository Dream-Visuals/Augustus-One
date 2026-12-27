package net.augustus.settings.options;

import java.util.function.BiFunction;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SelectableOption;
import net.augustus.utils.ActionRateAccumulator;
import net.minecraft.unmapped.C_15146037;
import net.minecraft.unmapped.C_16776552;
import net.minecraft.unmapped.C_54839583;
import net.minecraft.unmapped.C_59001570;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_87686542;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_92086655;

public enum FastPlaceItemOption implements SelectableOption {
   BLOCKS("Blocks", (obj, obj2) -> obj2 instanceof C_71827890),
   XP_BOTTLES("XP-Bottles", (obj, obj2) -> obj2 instanceof C_59001570),
   SNOWBALLS("SnowBalls", (obj, obj2) -> obj2 instanceof C_87686542),
   EGGS("Eggs", (obj, obj2) -> obj2 instanceof C_54839583),
   FOOD("Food", (obj, obj2) -> obj2 instanceof C_16776552),
   POTIONS("Potions", (obj, obj2) -> obj2 instanceof C_92086655 && !C_92086655.m_30601251(((C_88708284)obj).m_21098843())),
   REST(
      "Rest",
      (obj, obj2) -> !(obj2 instanceof C_16776552)
         && !(obj2 instanceof C_15146037)
         && (!(obj2 instanceof C_92086655) || C_92086655.m_30601251(((C_88708284)obj).m_21098843()))
   );

   public String name;
   public boolean selected;
   public BiFunction itemMatcher;
   public RandomizedRangeSettings cpsRange;
   public RandomizedRangeSettings doubleClickCpsRange;
   public final ActionRateAccumulator cpsAccumulator = new ActionRateAccumulator(20, 0.0);
   public final ActionRateAccumulator doubleClickCpsAccumulator = new ActionRateAccumulator(20, 0.0);

   private FastPlaceItemOption(String str, BiFunction biFunction) {
      this.name = str;
      this.itemMatcher = biFunction;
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
      return (Boolean)this.itemMatcher.apply(stack, stack.m_23235460());
   }
}
