package net.augustus.settings.options;

import net.augustus.modules.render.BlockMarker;
import net.augustus.settings.SelectableOption;
import net.minecraft.unmapped.C_81592558;

public class BlockMarkerBlockOption implements SelectableOption {
   private final String name;
   private final C_81592558 block;
   private boolean selected;
   public final BlockMarker blockMarker;

   public BlockMarkerBlockOption(BlockMarker blockMarker2, String str, C_81592558 block2) {
      this.blockMarker = blockMarker2;
      this.name = str;
      this.block = block2;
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

   public static C_81592558 getBlock(BlockMarkerBlockOption blockMarkerBlockOption) {
      return blockMarkerBlockOption.block;
   }
}
