package net.augustus.utils.render;

import net.augustus.ClientManagers;
import net.augustus.render.FramebufferStack;
import net.augustus.utils.shader.ShaderProgram;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.pipeline.RenderTarget;
import fr.augustusfabric.compat.optifine.Config;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class BlurShaderRenderer {
   private final GlStateSaver glStateSaver = GlStateSaver.create();
   private final Minecraft mc = Minecraft.getInstance();
   private final RenderTarget guiMaskFramebuffer = new ResizableFramebuffer(this.mc.width, this.mc.height, true);
   private final RenderTarget hudMaskFramebuffer = new ResizableFramebuffer(this.mc.width, this.mc.height, true);
   private final ShaderProgram cutoutShader = new ShaderProgram(
      RenderSystemAssetLoader.loadAssetString("legacy.vert"), RenderSystemAssetLoader.loadAssetString("cutout.frag")
   );

   public void endMaskCapture() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.popFramebuffer();
      } else {
         this.mc.getRenderTarget().bindWrite(Minecraft.IS_MAC);
      }
   }

   public void beginMaskCapture(boolean flag, boolean flag2) {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.pushFramebuffer();
      }

      if (flag2) {
         this.guiMaskFramebuffer.bindWrite(flag);
      } else {
         this.hudMaskFramebuffer.bindWrite(flag);
      }
   }

   public void renderBlurPass(boolean flag, int n) {
      if (Display.isActive()) {
         RenderTarget framebuffer = flag ? this.guiMaskFramebuffer : this.hudMaskFramebuffer;
         BlurMode blurMode = BlurMode.fromName(ClientManagers.moduleManager.blur.modesNew.getSelectedValue());
         GL11.glPushMatrix();
         this.glStateSaver.setCull(false);
         this.glStateSaver.setTexture2D(true);
         this.glStateSaver.setBlend(false);
         if (blurMode == BlurMode.KAWASE) {
            RenderTarget framebuffer4 = blurMode.applyBlurToFramebuffer(this.mc.getRenderTarget(), n);
            this.mc.getRenderTarget().bindWrite(Minecraft.IS_MAC);
            this.cutoutShader.bind();
            String str = "shapes";
            this.cutoutShader.bindTextureUniform(str, framebuffer);
            String str2 = "tex";
            this.cutoutShader.bindTextureUniform(str2, framebuffer4);
            float framebufferTextureWidth = framebuffer.width;
            float framebufferTextureHeight = framebuffer.height;
            String str3 = "resolution";
            this.cutoutShader.setUniform2f(str3, framebufferTextureWidth, framebufferTextureHeight);
            float f4 = framebuffer.width;
            float f5 = framebuffer.height;
            float f7 = 0.0F;
            float f8 = 0.0F;
            this.cutoutShader.drawQuad(f8, f7, f4, f5);
            this.cutoutShader.unbind();
         } else {
            blurMode.applyMaskedBlur(this.mc.getRenderTarget(), framebuffer, n);
         }

         this.guiMaskFramebuffer.clear();
         this.hudMaskFramebuffer.clear();
         this.mc.getRenderTarget().bindWrite(Minecraft.IS_MAC);
         this.glStateSaver.restoreCull();
         this.glStateSaver.restoreTexture2D();
         this.glStateSaver.restoreBlend();
         GL11.glPopMatrix();
      }
   }
}
