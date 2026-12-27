package net.augustus.modules.world;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.WeaponFilterSettings;
import net.minecraft.item.PickaxeItem;

public class NoMiningTrace extends Module {
   public final BooleanValue alwaysAtRightClicking = (BooleanValue)new BooleanValue(this, "AlwaysAtRightClicking", true).markVisualOnly();
   public final BooleanValue alwaysAfterBlockBreakStarted = (BooleanValue)new BooleanValue(this, "AlwaysAfterBlockBreakStarted", true).markVisualOnly();
   public final BooleanValue onlypickaxesWhenLeftclicking = (BooleanValue)new BooleanValue(this, "OnlyPickaxes when leftclicking", false).markVisualOnly();
   public final WeaponFilterSettings excludedWeapons = (WeaponFilterSettings)new WeaponFilterSettings(this, "Excluded weapons").markAllVisualOnly();

   public NoMiningTrace() {
      super("NoMiningTrace", "KeineBergbauspuren", new Color(66, 135, 245), Categorys.WORLD);
      String str = "Rest";
      this.excludedWeapons.setOptionEnabled(str, false);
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

   public boolean shouldIgnoreEntities() {
      return this.isToggled()
         && (!this.onlypickaxesWhenLeftclicking.getValue() || mc.player.getItemInHand() != null && mc.player.getItemInHand().getItem() instanceof PickaxeItem)
         && (
            !this.excludedWeapons.isItemAllowed(mc.player.getItemInHand())
               || mc.interactionManager.isMiningBlock && this.alwaysAfterBlockBreakStarted.getValue()
         );
   }
}
