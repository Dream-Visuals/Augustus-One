package net.augustus.modules.world;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.WeaponFilterSettings;
import net.minecraft.unmapped.C_50456764;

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
         && (
            !this.onlypickaxesWhenLeftclicking.getValue()
               || mc.f_28396371.m_01577449() != null && mc.f_28396371.m_01577449().m_23235460() instanceof C_50456764
         )
         && (!this.excludedWeapons.isItemAllowed(mc.f_28396371.m_01577449()) || mc.f_17639899.f_02920086 && this.alwaysAfterBlockBreakStarted.getValue());
   }
}
