package net.augustus.cosmetics.render;

import net.minecraft.client.render.platform.GlStateManager;

public class GlMatrixTransformBridge implements MatrixTransformBridge {
   private static GlMatrixTransformBridge instance = new GlMatrixTransformBridge();

   @Override
   public void push() {
      GlStateManager.pushMatrix();
   }

   @Override
   public void rotate(float f, float f2, float f3) {
      GlStateManager.rotatef(f3, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotatef(f2, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotatef(f, 1.0F, 0.0F, 0.0F);
   }

   private GlMatrixTransformBridge() {
   }

   @Override
   public void pop() {
      GlStateManager.popMatrix();
   }

   public static GlMatrixTransformBridge getInstance() {
      return instance;
   }

   @Override
   public void scale(float f, float f2, float f3) {
      GlStateManager.scalef(f, f2, f3);
   }

   @Override
   public void rotateZ(float f) {
      GlStateManager.rotatef(f, 0.0F, 0.0F, 1.0F);
   }

   @Override
   public void rotateY(float f) {
      GlStateManager.rotatef(f, 0.0F, 1.0F, 0.0F);
   }

   @Override
   public void translate(float f, float f2, float f3) {
      GlStateManager.translatef(f, f2, f3);
   }

   @Override
   public void rotateX(float f) {
      GlStateManager.rotatef(f, 1.0F, 0.0F, 0.0F);
   }
}
