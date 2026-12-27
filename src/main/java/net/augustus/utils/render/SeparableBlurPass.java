package net.augustus.utils.render;

import net.augustus.utils.interfaces.MC;
import net.augustus.utils.shader.ShaderProgram;
import net.minecraft.unmapped.C_06196994;

public class SeparableBlurPass implements BlurPass, MC {
   private final C_06196994 outputFramebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, true);
   private final C_06196994 intermediateFramebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, true);
   private final ShaderProgram blurShader;

   @Override
   public void applyMaskedBlur(C_06196994 framebuffer, C_06196994 framebuffer2, int n) {
      if (this.blurShader != null) {
         this.intermediateFramebuffer.m_28431709();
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
   public C_06196994 applyBlurToFramebuffer(C_06196994 framebuffer, int n) {
      return this.outputFramebuffer;
   }

   public void renderDirectionalPass(
      float f, C_06196994 framebuffer, C_06196994 framebuffer2, BlurPassDirection blurPassDirection, C_06196994 framebuffer3, boolean flag
   ) {
      framebuffer.m_33031986(true);
      this.blurShader.bind();
      String str = "power";
      this.blurShader.setUniform1f(str, f);
      String str2 = "tex";
      this.blurShader.bindTextureUniform(str2, framebuffer2);
      float f2 = blurPassDirection.x;
      float f3 = blurPassDirection.y;
      String str3 = "direction";
      this.blurShader.setUniform2f(str3, f2, f3);
      f2 = framebuffer.f_30707394;
      float framebufferTextureHeight = framebuffer.f_78498832;
      String str4 = "resolution";
      this.blurShader.setUniform2f(str4, f2, framebufferTextureHeight);
      String str5 = "mask";
      this.blurShader.bindTextureUniform(str5, framebuffer3);
      int n = flag ? 1 : 0;
      String str6 = "isFirstPass";
      this.blurShader.setUniform1i(str6, n);
      float framebufferTextureWidth = framebuffer.f_30707394;
      float f8 = framebuffer.f_78498832;
      float f10 = 0.0F;
      float f11 = 0.0F;
      this.blurShader.drawQuad(f11, f10, framebufferTextureWidth, f8);
      this.blurShader.unbind();
   }
}
