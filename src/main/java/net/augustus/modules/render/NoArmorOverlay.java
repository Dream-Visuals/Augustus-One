package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.NoArmorOverlaySelfArmorOption;
import net.augustus.settings.options.NoArmorOverlayTargetArmorOption;
import net.minecraft.entity.Entity;

public class NoArmorOverlay extends Module {
   private final MultiOptionSetting armorTypes = new MultiOptionSetting(this, "ArmorTypes", NoArmorOverlayTargetArmorOption.values());
   private final MultiOptionSetting armorTypesMyself = new MultiOptionSetting(this, "ArmorTypesMyself", NoArmorOverlaySelfArmorOption.values());

   public NoArmorOverlay() {
      super("NoArmorOverlay", "KeineArmor", new Color(157, 224, 190), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public boolean shouldHideHelmet(Entity entity) {
      return entity.equals(mc.player) ? NoArmorOverlaySelfArmorOption.HELMET.isSelected() : NoArmorOverlayTargetArmorOption.HELMET.isSelected();
   }

   public boolean shouldHideChestplate(Entity entity) {
      return entity.equals(mc.player) ? NoArmorOverlaySelfArmorOption.CHEST_PLATE.isSelected() : NoArmorOverlayTargetArmorOption.CHEST_PLATE.isSelected();
   }

   public boolean shouldHideLeggings(Entity entity) {
      return entity.equals(mc.player) ? NoArmorOverlaySelfArmorOption.TROUSERS.isSelected() : NoArmorOverlayTargetArmorOption.TROUSERS.isSelected();
   }

   public boolean shouldHideBoots(Entity entity) {
      return entity.equals(mc.player) ? NoArmorOverlaySelfArmorOption.BOOTS.isSelected() : NoArmorOverlayTargetArmorOption.BOOTS.isSelected();
   }
}
