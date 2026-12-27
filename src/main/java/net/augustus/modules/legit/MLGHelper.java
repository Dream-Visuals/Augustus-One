package net.augustus.modules.legit;

import com.google.common.collect.Lists;
import java.awt.Color;
import java.util.ArrayList;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.legit.helper.MlgJumpOutcome;
import net.augustus.render.RenderUtil;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.minecraft.block.AirBlock;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import org.lwjgl.opengl.GL11;

public class MLGHelper extends Module implements RenderListener {
   private final RangeSetting minDistance = new RangeSetting(this, "MinDistance", 10.0, 100.0, 10.0, 100.0, 0);
   private final ColorSetting textColor = new ColorSetting(this, "Color", new Color(255, 255, 255, 255));
   private final DoubleValue posX = new DoubleValue(this, "PosX", 50.0, 0.0, 100.0, 2);
   private final DoubleValue posY = new DoubleValue(this, "PosY", 0.0, 0.0, 100.0, 2);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 1.0, 0.5, 4.0, 1);
   private final ArrayList walkFallHeights = Lists.newArrayList(
      16,
      19,
      22,
      24,
      27,
      29,
      34,
      36,
      38,
      40,
      42,
      49,
      51,
      53,
      55,
      58,
      60,
      62,
      65,
      67,
      69,
      72,
      74,
      77,
      79,
      82,
      85,
      87,
      90,
      93,
      95,
      98,
      101,
      104,
      106,
      109,
      112,
      115,
      118,
      119,
      121,
      127,
      130,
      133,
      135,
      136
   );
   private final ArrayList jumpFallHeights = Lists.newArrayList(
      17,
      18,
      20,
      23,
      28,
      30,
      31,
      35,
      37,
      39,
      41,
      43,
      45,
      50,
      52,
      54,
      56,
      59,
      61,
      63,
      66,
      68,
      71,
      73,
      76,
      78,
      81,
      83,
      86,
      89,
      91,
      94,
      97,
      100,
      103,
      105,
      107,
      108,
      111,
      114,
      117,
      122,
      125,
      128
   );
   private final ArrayList bothFallHeights = Lists.newArrayList(10, 11, 13, 14, 15, 22, 26, 33, 47);

   public MLGHelper() {
      super("MLGHelper", "MLGHelfer", new Color(50, 168, 141), Categorys.LEGIT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      MlgJumpOutcome mlgJumpOutcome = this.calculateJumpOutcome();
      if (mlgJumpOutcome != MlgJumpOutcome.NOTHING) {
         GL11.glPushMatrix();
         GL11.glScaled(this.scale.getValue(), this.scale.getValue(), 1.0);
         TextRenderer fontRendererObj = mc.textRenderer;
         String displayName2 = mlgJumpOutcome.getDisplayName();
         int n = (int)(
            sr.getScaledWidth() / this.scale.getValue() * this.posX.getValue() / 100.0 - mc.textRenderer.getWidth(mlgJumpOutcome.getDisplayName()) / 2.0F
         );
         fontRendererObj.draw(
            displayName2, n, (int)(sr.getScaledHeight() / this.scale.getValue() * this.posY.getValue() / 100.0), this.textColor.getColorInt(0)
         );
         GL11.glPopMatrix();
      }

      RenderUtil.resetGlColorState();
   }

   public MlgJumpOutcome calculateJumpOutcome() {
      return mc.player != null && mc.world != null && !this.isMovingVertically() && this.isHoldingMlgItem()
         ? this.evaluateLookedAtBlock()
         : MlgJumpOutcome.NOTHING;
   }

   private boolean isMovingVertically() {
      return mc.player.lastY != mc.player.y;
   }

   private boolean isHoldingMlgItem() {
      ItemStack currentEquippedItem = mc.player.getItemInHand();
      return currentEquippedItem != null && (currentEquippedItem.getItem().equals(Item.byId(30)) || currentEquippedItem.getItem().equals(Item.byId(65)));
   }

   private MlgJumpOutcome evaluateLookedAtBlock() {
      HitResult hit = this.rayTraceLandingBlock();
      return hit != null && this.isWithinHorizontalRange(hit) && this.isAirAboveTargetBlock(hit)
         ? this.classifyFallHeight(this.getFallHeight(hit) - 1)
         : MlgJumpOutcome.NOTHING;
   }

   private HitResult rayTraceLandingBlock() {
      return mc.player.rayTrace(256.0, 1.0F);
   }

   private boolean isWithinHorizontalRange(HitResult hit) {
      BlockPos position = mc.player.getCommandSourceBlockPos();
      BlockPos blockPos = hit.getPos();
      int n = Math.abs(blockPos.getX() - position.getX());
      int n2 = Math.abs(blockPos.getZ() - position.getZ());
      double d = n;
      if (d <= this.minDistance.getMaxValue()) {
         d = n2;
         if (d <= this.minDistance.getMaxValue()) {
            return true;
         }
      }

      return false;
   }

   private boolean isAirAboveTargetBlock(HitResult hit) {
      BlockPos pos = hit.getPos().up();
      return mc.world.getBlockState(pos).getBlock() instanceof AirBlock;
   }

   private int getFallHeight(HitResult hit) {
      int y = hit.getPos().getY();
      return mc.player.getCommandSourceBlockPos().getY() - y;
   }

   private MlgJumpOutcome classifyFallHeight(int n) {
      if (n <= this.minDistance.getMinValue()) {
         return MlgJumpOutcome.NOTHING;
      } else if (this.walkFallHeights.contains(n)) {
         return MlgJumpOutcome.WALK;
      } else if (this.jumpFallHeights.contains(n)) {
         return MlgJumpOutcome.JUMP;
      } else {
         return this.bothFallHeights.contains(n) ? MlgJumpOutcome.BOTH : MlgJumpOutcome.IMPOSSIBLE;
      }
   }
}
