package net.augustus.modules.render;

import java.awt.Color;
import java.util.WeakHashMap;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.render.helper.ChunkAnimationEntry;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.animation.AnimationUtil;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.world.RenderChunk;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;

public final class ChunkAnimator extends Module {
   private final String[] animationModes = new String[]{"Below", "Above", "Horizon", "Cardinal", "Variation"};
   public final StringValue mode = new StringValue(this, "Mode", this.animationModes[0], this.animationModes);
   public final StringValue animation = new StringValue(this, "Animation", "easeOutBack", AnimationUtil.getEasingNames(true));
   public final DoubleValue animationTime = new DoubleValue(this, "AnimationTime", 500.0, 0.0, 2000.0, 0).visibleWhen(() -> this.isAnimationTimeVisible());
   public final BooleanValue disableAroundPlayer = new BooleanValue(this, "DisableAroundPlayer", false);
   private final WeakHashMap chunkAnimations = new WeakHashMap();

   public ChunkAnimator() {
      super("ChunkAnimator", "LadungsAnimationFürBereiche", new Color(54, 21, 230), Categorys.RENDER);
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

   public void applyChunkAnimation(RenderChunk renderChunk) {
      if (this.isToggled()) {
         ChunkAnimationEntry chunkAnimationEntry = (ChunkAnimationEntry)this.chunkAnimations.get(renderChunk);
         if (chunkAnimationEntry != null) {
            long startTimeMs = chunkAnimationEntry.startTimeMs;
            int selectedIndex = this.mode.getSelectedIndex();
            if (startTimeMs == -1L) {
               startTimeMs = System.currentTimeMillis();
               chunkAnimationEntry.startTimeMs = startTimeMs;
               if (selectedIndex == 4) {
                  BlockPos position = mc.player.getCommandSourceBlockPos();
                  position = position.add(0, -position.getY(), 0);
                  chunkAnimationEntry.slideDirection = getDominantHorizontalFacing(
                     position.subtract(renderChunk.getOrigin().add(8, -renderChunk.getOrigin().getY(), 8))
                  );
               }
            }

            long l = System.currentTimeMillis() - startTimeMs;
            int value = (int)this.animationTime.getValue();
            if (l < value) {
               int y = renderChunk.getOrigin().getY();
               if (selectedIndex == 2) {
                  if (y < mc.world.getHorizonHeight()) {
                     selectedIndex = 0;
                  } else {
                     selectedIndex = 1;
                  }
               }

               if (selectedIndex == 4) {
                  selectedIndex = 3;
               }

               switch (selectedIndex) {
                  case 0:
                     double d = -y;
                     float f = (float)l;
                     float f2 = y;
                     float f3 = value;
                     GlStateManager.translated(0.0, d + this.evaluateEasingOffset(f, f2, f3), 0.0);
                     break;
                  case 1:
                     double d2 = 256 - y;
                     float f6 = (float)l;
                     float f7 = 256 - y;
                     float f8 = value;
                     GlStateManager.translated(0.0, d2 - this.evaluateEasingOffset(f6, f7, f8), 0.0);
                  case 2:
                  default:
                     break;
                  case 3:
                     if (chunkAnimationEntry.slideDirection != null) {
                        Vec3i directionVec = chunkAnimationEntry.slideDirection.getNormal();
                        float f11 = (float)l;
                        float f12 = value;
                        float f13 = 200.0F;
                        double d3 = -(200.0 - this.evaluateEasingOffset(f11, f13, f12));
                        GlStateManager.translated(directionVec.getX() * d3, 0.0, directionVec.getZ() * d3);
                     }
               }
            } else {
               this.chunkAnimations.remove(renderChunk);
            }
         }
      }
   }

   private static Direction getDominantHorizontalFacing(Vec3i vec) {
      int n = Math.abs(vec.getX());
      int n2 = Math.abs(vec.getZ());
      Direction facing;
      if (n > n2) {
         if (vec.getX() > 0) {
            facing = Direction.EAST;
         } else {
            facing = Direction.WEST;
         }
      } else if (vec.getZ() > 0) {
         facing = Direction.SOUTH;
      } else {
         facing = Direction.NORTH;
      }

      return facing;
   }

   private double evaluateEasingOffset(float f, float f2, float f3) {
      return AnimationUtil.applyEasing(AnimationUtil.parseEasingType(this.animation.getSelectedValue()), f / f3) * f2;
   }

   public void onChunkPositionSet(RenderChunk renderChunk, BlockPos pos) {
      if (this.isToggled() && mc.player != null) {
         boolean flag = true;
         BlockPos position = mc.player.getCommandSourceBlockPos();
         position = position.add(0, -position.getY(), 0);
         BlockPos pos2 = pos.add(8, -pos.getY(), 8);
         if (this.disableAroundPlayer.getValue()) {
            flag = position.squaredDistanceTo(pos2) > 4096.0;
         }

         if (flag) {
            Direction facing = null;
            if (this.mode.getSelectedIndex() == 3) {
               facing = getDominantHorizontalFacing(position.subtract(pos2));
            }

            ChunkAnimationEntry chunkAnimationEntry = new ChunkAnimationEntry(-1L, facing);
            this.chunkAnimations.put(renderChunk, chunkAnimationEntry);
         } else {
            this.chunkAnimations.remove(renderChunk);
         }
      }
   }

   private boolean isAnimationTimeVisible() {
      return !this.animation.getSelectedValue().equals("None");
   }
}
