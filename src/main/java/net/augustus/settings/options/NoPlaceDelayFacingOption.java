package net.augustus.settings.options;

import net.augustus.settings.SelectableOption;
import net.minecraft.unmapped.C_28786548;

public class NoPlaceDelayFacingOption implements SelectableOption {
   private String name;
   private boolean selected;

   public NoPlaceDelayFacingOption(C_28786548 facing, boolean flag) {
      this.name = facing.m_50212521();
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
}
