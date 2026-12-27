package net.augustus.settings.options;

import net.augustus.settings.BooleanValue;
import net.augustus.settings.SelectableOption;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.UnaryFunction;
import net.augustus.utils.interfaces.MC;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SlimeBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.SlabBlock.Half;
import net.minecraft.block.state.BlockState;

public enum AutoJumpBlockOption implements SelectableOption {
   SLIME_BLOCKS("SlimeBlocks", false, obj -> ((BlockState)obj).getBlock() instanceof SlimeBlock),
   STAIRS("Stairs", true, obj -> ((BlockState)obj).getBlock() instanceof StairsBlock && (MC.mc.player.y % 1.0 != 0.0 || MC.mc.player.collidingHorizontally)),
   HALF_SLABS(
      "HalfSlabs",
      false,
      obj -> ((BlockState)obj).getBlock() instanceof SlabBlock
         && ((BlockState)obj).getBlock().getMaxY() == 0.5
         && ((BlockState)obj).get(SlabBlock.HALF) == Half.BOTTOM
   );

   private final String name;
   private boolean selected = true;
   private BooleanValue onlyWhileMovingSetting;
   private BooleanValue onlyWhileSprintingSetting;
   private UnaryFunction blockMatcher;

   AutoJumpBlockOption(String str, boolean flag, UnaryFunction unaryFunction) {
      this.name = str;
      this.selected = flag;
      this.blockMatcher = unaryFunction;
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

   public boolean shouldAutoJump(BlockState state) {
      if (!(Boolean)this.blockMatcher.apply(state)) {
         return false;
      } else if (!MoveUtil.isMoving() && this.onlyWhileMovingSetting.getValue()) {
         return false;
      } else {
         return MC.mc.player.isSprinting() ? true : !this.onlyWhileSprintingSetting.getValue();
      }
   }

   public static BooleanValue setOnlyWhileMovingSetting(AutoJumpBlockOption autoJumpBlockOption, BooleanValue booleanValue) {
      return autoJumpBlockOption.onlyWhileMovingSetting = booleanValue;
   }

   public static BooleanValue setOnlyWhileSprintingSetting(AutoJumpBlockOption autoJumpBlockOption, BooleanValue booleanValue) {
      return autoJumpBlockOption.onlyWhileSprintingSetting = booleanValue;
   }
}
