package net.augustus.render;

import net.augustus.utils.interfaces.MC;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;

public final class HudBlurCompositor implements MC {
   public static void beginHudCapture() {
      if (BlurShadowManager.isShadersCompatible()) {
         BlurShadowManager.beginHudComposition();
         GlStateManager.clearColor(0.0F, 0.0F, 0.0F, 0.0F);
         mc.getRenderTarget().bindWrite(true);
         GlStateManager.clear(16640);
         GlStateManager.enableBlend();
         GlStateManager.blendFuncSeparate(770, 771, 1, 771);
      }
   }

   private static void drawHudFramebufferOverlay(Window sr) {
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(1, 771);
      GlStateManager.disableDepthTest();
      GlStateManager.disableAlphaTest();
      GlStateManager.disableTexture();
      GlStateManager.enableTexture();
      RenderTarget blurFramebuffer = mc.blurFramebuffer;
      blurFramebuffer.bindRead();
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      float f = (float)blurFramebuffer.viewWidth / blurFramebuffer.width;
      float f2 = (float)blurFramebuffer.viewHeight / blurFramebuffer.height;
      Tesselator instance = Tesselator.getInstance();
      BufferBuilder worldRenderer = instance.getBuffer();
      worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX);
      double scaledWidthDouble = sr.getScaledWidth();
      double scaledHeightDouble = sr.getScaledHeight();
      worldRenderer.vertex(0.0, scaledHeightDouble, 0.0).texture(0.0, 0.0).nextVertex();
      worldRenderer.vertex(scaledWidthDouble, scaledHeightDouble, 0.0).texture(f, 0.0).nextVertex();
      worldRenderer.vertex(scaledWidthDouble, 0.0, 0.0).texture(f, f2).nextVertex();
      worldRenderer.vertex(0.0, 0.0, 0.0).texture(0.0, f2).nextVertex();
      instance.end();
      blurFramebuffer.unbindRead();
      GlStateManager.enableDepthTest();
      GlStateManager.enableAlphaTest();
   }

   private HudBlurCompositor() {
   }

   public static void compositeHud(Window sr, boolean flag, Runnable runnable) {
      BlurShadowManager.endHudComposition();
      if (!BlurShadowManager.isShadersCompatible()) {
         if (runnable != null) {
            runnable.run();
         }

         GlStateManager.enableDepthTest();
         GlStateManager.enableAlphaTest();
         GlStateManager.disableBlend();
         GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      } else {
         BlurShadowManager.endHudComposition();
         mc.getRenderTarget().bindWrite(true);
         BlurShadowManager.flushRenderQueues(sr, flag);
         mc.gameRenderer.setupOverlayRendering(sr);
         if (runnable != null) {
            runnable.run();
         }

         drawHudFramebufferOverlay(sr);
      }
   }
}
