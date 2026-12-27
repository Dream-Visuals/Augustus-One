package net.augustus.settings;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import net.augustus.modules.Module;
import net.augustus.settings.options.ItemFilterOption;
import net.augustus.utils.UnaryFunction;
import net.augustus.utils.player.InventoryUtil;
import net.minecraft.item.Item;
import net.minecraft.resource.Identifier;

public class ItemFilterSetting {
   private final HashMap itemOptions = new HashMap();

   public boolean isItemAllowed(Item item) {
      ItemFilterOption itemFilterOption = (ItemFilterOption)this.itemOptions.get(item);
      return itemFilterOption == null ? false : ItemFilterOption.isOptionSelected(itemFilterOption) && InventoryUtil.isNotSoupCraftIngredient(item);
   }

   public ItemFilterSetting(Module module, String str, SettingGroup doubleValue, SettingVisibilityCondition condition, UnaryFunction unaryFunction) {
      for (Identifier location : (Iterable<Identifier>)(Iterable)Item.REGISTRY.keySet()) {
         String resourcePath = location.getPath();
         Item byNameOrId = Item.byKey(resourcePath);
         this.itemOptions.put(byNameOrId, new ItemFilterOption(this, resourcePath, (Boolean)unaryFunction.apply(byNameOrId)));
      }

      ItemFilterOption[] itemFilterOptions = (ItemFilterOption[])this.itemOptions.values().toArray(new ItemFilterOption[0]);
      Arrays.sort(itemFilterOptions, Comparator.comparing(ItemFilterOption::getName));
      if (doubleValue == null) {
         new MultiOptionSetting(module, str, itemFilterOptions).visibleWhen(condition).markVisualOnly();
      } else {
         new MultiOptionSetting(module, str, itemFilterOptions, doubleValue).visibleWhen(condition).markVisualOnly();
      }
   }
}
