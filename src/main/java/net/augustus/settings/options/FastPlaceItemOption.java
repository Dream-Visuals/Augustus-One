package net.augustus.settings.options;

import java.util.function.BiFunction;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SelectableOption;
import net.augustus.utils.ActionRateAccumulator;
import net.minecraft.item.BlockItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MilkBucketItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SnowballItem;

public enum FastPlaceItemOption implements SelectableOption {
   BLOCKS("Blocks", (obj, obj2) -> obj2 instanceof BlockItem),
   XP_BOTTLES("XP-Bottles", (obj, obj2) -> obj2 instanceof ExperienceBottleItem),
   SNOWBALLS("SnowBalls", (obj, obj2) -> obj2 instanceof SnowballItem),
   EGGS("Eggs", (obj, obj2) -> obj2 instanceof EggItem),
   FOOD("Food", (obj, obj2) -> obj2 instanceof FoodItem),
   POTIONS("Potions", (obj, obj2) -> obj2 instanceof PotionItem && !PotionItem.isSplashPotion(((ItemStack)obj).getMetadata())),
   REST(
      "Rest",
      (obj, obj2) -> !(obj2 instanceof FoodItem)
         && !(obj2 instanceof MilkBucketItem)
         && (!(obj2 instanceof PotionItem) || PotionItem.isSplashPotion(((ItemStack)obj).getMetadata()))
   );

   public String name;
   public boolean selected;
   public BiFunction itemMatcher;
   public RandomizedRangeSettings cpsRange;
   public RandomizedRangeSettings doubleClickCpsRange;
   public final ActionRateAccumulator cpsAccumulator = new ActionRateAccumulator(20, 0.0);
   public final ActionRateAccumulator doubleClickCpsAccumulator = new ActionRateAccumulator(20, 0.0);

   FastPlaceItemOption(String str, BiFunction biFunction) {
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

   public boolean matchesItem(ItemStack stack) {
      return (Boolean)this.itemMatcher.apply(stack, stack.getItem());
   }
}
