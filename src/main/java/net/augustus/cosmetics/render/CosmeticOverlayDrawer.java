package net.augustus.cosmetics.render;

import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;

public class CosmeticOverlayDrawer {
   public static void drawTexturedQuad(float f, float f2, float f3, float f4) {
      float f5 = 0.0F;
      float f6 = 0.0F;
      float f7 = f3 - f;
      float f8 = f4 - f2;
      float f9 = 0.00390625F;
      float f10 = 0.00390625F;
      Tesselator instance = Tesselator.getInstance();
      BufferBuilder worldRenderer = instance.getBuffer();
      worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX);
      worldRenderer.vertex(f + 0.0, f2 + f8, 0.0).texture((float)(f5 + 0.0) * f9, (f6 + f8) * f10).nextVertex();
      worldRenderer.vertex(f + f7, f2 + f8, 0.0).texture((f5 + f7) * f9, (f6 + f8) * f10).nextVertex();
      worldRenderer.vertex(f + f7, f2 + 0.0, 0.0).texture((f5 + f7) * f9, (float)(f6 + 0.0) * f10).nextVertex();
      worldRenderer.vertex(f + 0.0, f2 + 0.0, 0.0).texture((float)(f5 + 0.0) * f9, (float)(f6 + 0.0) * f10).nextVertex();
      instance.end();
   }

   public static void drawScaledOverlay(float f, float f2, float f3, float f4, float f5, float f6, float f7, int n) {
      float f8 = f5 / f3;
      float f9 = f6 / f4;
      GlStateManager.pushMatrix();
      GlStateManager.scaled(f8, f9, 0.0);
      if (f7 < 1.0F || n != -1) {
         GlStateManager.enableAlphaTest();
         GlStateManager.enableBlend();
         if (n != -1) {
            GlStateManager.color4f((n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, f7);
         } else {
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, f7);
         }
      }

      drawTexturedQuad(f / f8, f2 / f9, f / f8 + f3, f2 / f9 + f4);
      if (f7 < 1.0F || n != -1) {
         GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      }

      GlStateManager.popMatrix();
   }
}
