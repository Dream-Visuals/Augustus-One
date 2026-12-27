package net.augustus.utils.render;

import net.augustus.utils.interfaces.MC;
import net.augustus.utils.shader.ShaderProgram;
import net.minecraft.client.render.pipeline.RenderTarget;

public class SeparableBlurPass implements BlurPass, MC {
   private final RenderTarget outputFramebuffer = new ResizableFramebuffer(mc.width, mc.height, true);
   private final RenderTarget intermediateFramebuffer = new ResizableFramebuffer(mc.width, mc.height, true);
   private final ShaderProgram blurShader;

   @Override
   public void applyMaskedBlur(RenderTarget framebuffer, RenderTarget framebuffer2, int n) {
      if (this.blurShader != null) {
         this.intermediateFramebuffer.clear();
         float f = n;
         BlurPassDirection horizontal = BlurPassDirection.HORIZONTAL;
         this.renderDirectionalPass(f, this.intermediateFramebuffer, framebuffer, horizontal, framebuffer2, true);
         f = n;
         BlurPassDirection vertical = BlurPassDirection.VERTICAL;
         this.renderDirectionalPass(f, framebuffer, this.intermediateFramebuffer, vertical, framebuffer2, false);
      }
   }

   public SeparableBlurPass(ShaderProgram shaderProgram) {
      this.blurShader = shaderProgram;
   }

   @Override
   public RenderTarget applyBlurToFramebuffer(RenderTarget framebuffer, int n) {
      return this.outputFramebuffer;
   }

   public void renderDirectionalPass(
      float f, RenderTarget framebuffer, RenderTarget framebuffer2, BlurPassDirection blurPassDirection, RenderTarget framebuffer3, boolean flag
   ) {
      framebuffer.bindWrite(true);
      this.blurShader.bind();
      String str = "power";
      this.blurShader.setUniform1f(str, f);
      String str2 = "tex";
      this.blurShader.bindTextureUniform(str2, framebuffer2);
      float f2 = blurPassDirection.x;
      float f3 = blurPassDirection.y;
      float f4 = f2;
      String str3 = "direction";
      this.blurShader.setUniform2f(str3, f4, f3);
      f2 = framebuffer.width;
      float framebufferTextureHeight = framebuffer.height;
      float f6 = f2;
      String str4 = "resolution";
      this.blurShader.setUniform2f(str4, f6, framebufferTextureHeight);
      String str5 = "mask";
      this.blurShader.bindTextureUniform(str5, framebuffer3);
      int n = flag ? 1 : 0;
      String str6 = "isFirstPass";
      this.blurShader.setUniform1i(str6, n);
      float framebufferTextureWidth = framebuffer.width;
      float f8 = framebuffer.height;
      float f10 = 0.0F;
      float f11 = 0.0F;
      this.blurShader.drawQuad(f11, f10, framebufferTextureWidth, f8);
      this.blurShader.unbind();
   }
}
