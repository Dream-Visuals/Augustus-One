package net.augustus.utils.render;

import fr.augustusfabric.compat.optifine.Config;
import net.augustus.ClientManagers;
import net.augustus.render.FramebufferStack;
import net.augustus.utils.shader.ShaderProgram;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06196994;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class BlurShaderRenderer {
   private final GlStateSaver glStateSaver = GlStateSaver.create();
   private final Minecraft mc = Minecraft.m_20213497();
   private final C_06196994 guiMaskFramebuffer = new ResizableFramebuffer(this.mc.f_31800787, this.mc.f_74192110, true);
   private final C_06196994 hudMaskFramebuffer = new ResizableFramebuffer(this.mc.f_31800787, this.mc.f_74192110, true);
   private final ShaderProgram cutoutShader = new ShaderProgram(
      RenderSystemAssetLoader.loadAssetString("legacy.vert"), RenderSystemAssetLoader.loadAssetString("cutout.frag")
   );

   public void endMaskCapture() {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.popFramebuffer();
      } else {
         this.mc.m_17688331().m_33031986(Minecraft.f_12015368);
      }
   }

   public void beginMaskCapture(boolean flag, boolean flag2) {
      if (Config.isShaderPackLoaded()) {
         FramebufferStack.pushFramebuffer();
      }

      if (flag2) {
         this.guiMaskFramebuffer.m_33031986(flag);
      } else {
         this.hudMaskFramebuffer.m_33031986(flag);
      }
   }

   public void renderBlurPass(boolean flag, int n) {
      if (Display.isActive()) {
         C_06196994 framebuffer = flag ? this.guiMaskFramebuffer : this.hudMaskFramebuffer;
         BlurMode blurMode = BlurMode.fromName(ClientManagers.moduleManager.blur.modesNew.getSelectedValue());
         GL11.glPushMatrix();
         this.glStateSaver.setCull(false);
         this.glStateSaver.setTexture2D(true);
         this.glStateSaver.setBlend(false);
         if (blurMode == BlurMode.KAWASE) {
            C_06196994 framebuffer4 = blurMode.applyBlurToFramebuffer(this.mc.m_17688331(), n);
            this.mc.m_17688331().m_33031986(Minecraft.f_12015368);
            this.cutoutShader.bind();
            String str = "shapes";
            this.cutoutShader.bindTextureUniform(str, framebuffer);
            String str2 = "tex";
            this.cutoutShader.bindTextureUniform(str2, framebuffer4);
            float framebufferTextureWidth = framebuffer.f_30707394;
            float framebufferTextureHeight = framebuffer.f_78498832;
            String str3 = "resolution";
            this.cutoutShader.setUniform2f(str3, framebufferTextureWidth, framebufferTextureHeight);
            float f4 = framebuffer.f_30707394;
            float f5 = framebuffer.f_78498832;
            float f7 = 0.0F;
            float f8 = 0.0F;
            this.cutoutShader.drawQuad(f8, f7, f4, f5);
            this.cutoutShader.unbind();
         } else {
            blurMode.applyMaskedBlur(this.mc.m_17688331(), framebuffer, n);
         }

         this.guiMaskFramebuffer.m_28431709();
         this.hudMaskFramebuffer.m_28431709();
         this.mc.m_17688331().m_33031986(Minecraft.f_12015368);
         this.glStateSaver.restoreCull();
         this.glStateSaver.restoreTexture2D();
         this.glStateSaver.restoreBlend();
         GL11.glPopMatrix();
      }
   }
}
