package net.augustus.modules.render;

import java.awt.Color;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.ItemEspItemOption;
import net.minecraft.unmapped.C_53672520;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;

public class ItemESP extends Module implements RenderListener, TickListener {
   public final StringValue mode = new StringValue(this, "Mode", "Box", new String[]{"Box", "Vanilla"});
   public final ColorSetting boxColor = new ColorSetting(this, "BoxColor", new Color(71, 151, 255, 100));
   public final BooleanValue renderCustomItemnames = new BooleanValue(this, "Render custom itemnames", false);
   public final BooleanValue applyNametagsRendering;
   private static BooleanValue onlyShowWhitelistedItems;
   private static HashMap<Object, ItemEspItemOption> ITEM_OPTIONS = new HashMap();

   public ItemESP() {
      super("ItemESP", "ArtikelDurchWandSehen", Color.RED, Categorys.RENDER);
      BooleanValue booleanValue = new BooleanValue(this, "Apply nametags rendering", false);
      BooleanValue renderCustomItemnames2 = this.renderCustomItemnames;
      this.applyNametagsRendering = (BooleanValue)booleanValue.withVisibility(() -> renderCustomItemnames2.getValue());
      onlyShowWhitelistedItems = new BooleanValue(this, "Only show whitelisted items", false);
      HashSet set = new HashSet();

      for (C_98888256 item : C_98888256.f_01608225) {
         String unlocalizedName = item.m_27822537();
         unlocalizedName = unlocalizedName.substring(5);
         if (set.contains(unlocalizedName)) {
            unlocalizedName = unlocalizedName + "-" + C_98888256.m_18004261(item);
         } else {
            set.add(unlocalizedName);
         }

         ITEM_OPTIONS.put(
            item,
            new ItemEspItemOption(
               unlocalizedName,
               item instanceof C_53672520
                  || item instanceof C_97645581
                  || item instanceof C_64104387
                  || item == C_97448347.f_38743102
                  || item == C_97448347.f_80605201
                  || item == C_97448347.f_74174800
                  || item == C_97448347.f_63423032
                  || item == C_97448347.f_75193511,
               null
            )
         );
      }

      ItemEspItemOption[] itemEspItemOptions = ITEM_OPTIONS.values().toArray(new ItemEspItemOption[0]);
      Arrays.sort(itemEspItemOptions, Comparator.comparing(ItemEspItemOption::getName));
      MultiOptionSetting multiOptionSetting = new MultiOptionSetting(this, "Whitelisted items", itemEspItemOptions);
      final BooleanValue onlyShowWhitelistedItems2 = onlyShowWhitelistedItems;
      multiOptionSetting.visibleWhen(() -> onlyShowWhitelistedItems2.getValue());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onEarlyTick() {
      this.setSuffix(this.mode.getSelectedValue());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   public static boolean isItemWhitelisted(C_98888256 item) {
      if (!onlyShowWhitelistedItems.getValue()) {
         return true;
      } else {
         ItemEspItemOption itemEspItemOption = (ItemEspItemOption)ITEM_OPTIONS.get(item);
         return itemEspItemOption != null && itemEspItemOption.selected;
      }
   }
}
