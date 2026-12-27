package net.augustus.settings;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import net.augustus.modules.Module;
import net.augustus.settings.options.ItemFilterOption;
import net.augustus.utils.UnaryFunction;
import net.augustus.utils.player.InventoryUtil;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_98888256;

public class ItemFilterSetting {
   private final HashMap<Object, ItemFilterOption> itemOptions = new HashMap();

   public boolean isItemAllowed(C_98888256 item) {
      ItemFilterOption itemFilterOption = (ItemFilterOption)this.itemOptions.get(item);
      return itemFilterOption == null ? false : ItemFilterOption.isOptionSelected(itemFilterOption) && InventoryUtil.isNotSoupCraftIngredient(item);
   }

   public ItemFilterSetting(Module module, String str, SettingGroup doubleValue, SettingVisibilityCondition condition, UnaryFunction unaryFunction) {
      for (C_22168528 location : C_98888256.f_01608225.m_71903807()) {
         String resourcePath = location.m_88974028();
         C_98888256 byNameOrId = C_98888256.m_57542431(resourcePath);
         this.itemOptions.put(byNameOrId, new ItemFilterOption(this, resourcePath, (Boolean)unaryFunction.apply(byNameOrId)));
      }

      ItemFilterOption[] itemFilterOptions = this.itemOptions.values().toArray(new ItemFilterOption[0]);
      Arrays.sort(itemFilterOptions, Comparator.comparing(ItemFilterOption::getName));
      if (doubleValue == null) {
         new MultiOptionSetting(module, str, itemFilterOptions).visibleWhen(condition).markVisualOnly();
      } else {
         new MultiOptionSetting(module, str, itemFilterOptions, doubleValue).visibleWhen(condition).markVisualOnly();
      }
   }
}
