package net.augustus.cosmetics.render;

import net.minecraft.unmapped.C_37925375;

public class GlMatrixTransformBridge implements MatrixTransformBridge {
   private static GlMatrixTransformBridge instance = new GlMatrixTransformBridge();

   @Override
   public void push() {
      C_37925375.m_55305366();
   }

   @Override
   public void rotate(float f, float f2, float f3) {
      C_37925375.m_51248307(f3, 0.0F, 0.0F, 1.0F);
      C_37925375.m_51248307(f2, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(f, 1.0F, 0.0F, 0.0F);
   }

   private GlMatrixTransformBridge() {
   }

   @Override
   public void pop() {
      C_37925375.m_23590488();
   }

   public static GlMatrixTransformBridge getInstance() {
      return instance;
   }

   @Override
   public void scale(float f, float f2, float f3) {
      C_37925375.m_77345436(f, f2, f3);
   }

   @Override
   public void rotateZ(float f) {
      C_37925375.m_51248307(f, 0.0F, 0.0F, 1.0F);
   }

   @Override
   public void rotateY(float f) {
      C_37925375.m_51248307(f, 0.0F, 1.0F, 0.0F);
   }

   @Override
   public void translate(float f, float f2, float f3) {
      C_37925375.m_36201038(f, f2, f3);
   }

   @Override
   public void rotateX(float f) {
      C_37925375.m_51248307(f, 1.0F, 0.0F, 0.0F);
   }
}
