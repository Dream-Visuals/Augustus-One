package net.augustus.modules.modes.fastladder;

import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.movement.FastLadder;
import net.augustus.settings.SettingGroup;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.MathHelper;

public abstract class FastLadderMode extends AbstractSubMode {
   public FastLadderMode(FastLadder fastLadder, SettingGroup doubleValue, String str) {
      super(fastLadder, doubleValue, str);
   }

   public boolean isClimbableAtYOffset(double d) {
      int n = MathHelper.floor(mc.player.x);
      int n2 = MathHelper.floor(mc.player.getShape().minY + d);
      int n3 = MathHelper.floor(mc.player.z);
      Block block = mc.player.entityWorld.getBlockState2(n, n2, n3).getBlock();
      return block == Blocks.LADDER || block == Blocks.VINE && ((FastLadder)this.parentModule).vines.getValue();
   }
}
