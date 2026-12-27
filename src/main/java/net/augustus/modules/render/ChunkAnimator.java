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
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_93816630;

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

   public void applyChunkAnimation(C_68333747 renderChunk) {
      if (this.isToggled()) {
         ChunkAnimationEntry chunkAnimationEntry = (ChunkAnimationEntry)this.chunkAnimations.get(renderChunk);
         if (chunkAnimationEntry != null) {
            long startTimeMs = chunkAnimationEntry.startTimeMs;
            int selectedIndex = this.mode.getSelectedIndex();
            if (startTimeMs == -1L) {
               startTimeMs = System.currentTimeMillis();
               chunkAnimationEntry.startTimeMs = startTimeMs;
               if (selectedIndex == 4) {
                  C_32594356 position = mc.f_28396371.m_07161287();
                  position = position.m_78204897(0, -position.m_62825721(), 0);
                  chunkAnimationEntry.slideDirection = getDominantHorizontalFacing(
                     position.m_28074946(renderChunk.m_08421318().m_78204897(8, -renderChunk.m_08421318().m_62825721(), 8))
                  );
               }
            }

            long l = System.currentTimeMillis() - startTimeMs;
            int value = (int)this.animationTime.getValue();
            if (l < value) {
               int y = renderChunk.m_08421318().m_62825721();
               if (selectedIndex == 2) {
                  if (y < mc.f_26407825.m_58351648()) {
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
                     C_37925375.m_89474766(0.0, d + this.evaluateEasingOffset(f, f2, f3), 0.0);
                     break;
                  case 1:
                     double d2 = 256 - y;
                     float f6 = (float)l;
                     float f7 = 256 - y;
                     float f8 = value;
                     C_37925375.m_89474766(0.0, d2 - this.evaluateEasingOffset(f6, f7, f8), 0.0);
                  case 2:
                  default:
                     break;
                  case 3:
                     if (chunkAnimationEntry.slideDirection != null) {
                        C_93816630 directionVec = chunkAnimationEntry.slideDirection.m_50026159();
                        float f11 = (float)l;
                        float f12 = value;
                        float f13 = 200.0F;
                        double d3 = -(200.0 - this.evaluateEasingOffset(f11, f13, f12));
                        C_37925375.m_89474766(directionVec.m_32364273() * d3, 0.0, directionVec.m_23514936() * d3);
                     }
               }
            } else {
               this.chunkAnimations.remove(renderChunk);
            }
         }
      }
   }

   private static C_28786548 getDominantHorizontalFacing(C_93816630 vec) {
      int n = Math.abs(vec.m_32364273());
      int n2 = Math.abs(vec.m_23514936());
      C_28786548 facing;
      if (n > n2) {
         if (vec.m_32364273() > 0) {
            facing = C_28786548.f_13837784;
         } else {
            facing = C_28786548.f_22873477;
         }
      } else if (vec.m_23514936() > 0) {
         facing = C_28786548.f_69435489;
      } else {
         facing = C_28786548.f_85894169;
      }

      return facing;
   }

   private double evaluateEasingOffset(float f, float f2, float f3) {
      return AnimationUtil.applyEasing(AnimationUtil.parseEasingType(this.animation.getSelectedValue()), f / f3) * f2;
   }

   public void onChunkPositionSet(C_68333747 renderChunk, C_32594356 pos) {
      if (this.isToggled() && mc.f_28396371 != null) {
         boolean flag = true;
         C_32594356 position = mc.f_28396371.m_07161287();
         position = position.m_78204897(0, -position.m_62825721(), 0);
         C_32594356 pos2 = pos.m_78204897(8, -pos.m_62825721(), 8);
         if (this.disableAroundPlayer.getValue()) {
            flag = position.m_62636919(pos2) > 4096.0;
         }

         if (flag) {
            C_28786548 facing = null;
            if (this.mode.getSelectedIndex() == 3) {
               facing = getDominantHorizontalFacing(position.m_28074946(pos2));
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
