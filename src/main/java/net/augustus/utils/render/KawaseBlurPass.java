package net.augustus.utils.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.augustus.utils.TuplePair;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.shader.ShaderProgram;
import net.minecraft.unmapped.C_06196994;

public class KawaseBlurPass implements BlurPass, MC {
   private final Map passPresets = new HashMap();
   private final C_06196994 pongFramebuffer;
   private final C_06196994 pingFramebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, true);
   private final ShaderProgram upsampleShader;
   private final ShaderProgram downsampleShader;

   @Override
   public void applyMaskedBlur(C_06196994 framebuffer, C_06196994 framebuffer2, int n) {
   }

   public KawaseBlurPass(ShaderProgram shaderProgram, ShaderProgram shaderProgram2) {
      this.pongFramebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, true);
      this.upsampleShader = shaderProgram;
      this.downsampleShader = shaderProgram2;
      ArrayList list = new ArrayList();
      list.add(new TuplePair(1, 1.25F));
      list.add(new TuplePair(1, 2.25F));
      list.add(new TuplePair(2, 2.0F));
      list.add(new TuplePair(2, 3.0F));
      list.add(new TuplePair(2, 4.25F));
      list.add(new TuplePair(3, 2.5F));
      list.add(new TuplePair(3, 3.25F));
      list.add(new TuplePair(3, 4.25F));
      list.add(new TuplePair(3, 5.5F));
      list.add(new TuplePair(4, 3.25F));
      list.add(new TuplePair(4, 4.0F));
      list.add(new TuplePair(4, 5.0F));
      list.add(new TuplePair(4, 6.0F));
      list.add(new TuplePair(4, 7.25F));
      list.add(new TuplePair(4, 8.25F));
      list.add(new TuplePair(5, 4.5F));
      list.add(new TuplePair(5, 5.25F));
      list.add(new TuplePair(5, 6.25F));
      list.add(new TuplePair(5, 7.25F));
      list.add(new TuplePair(5, 8.5F));

      for (int i = 0; i < list.size(); i++) {
         TuplePair tuplePair = (TuplePair)list.get(i);
         TuplePair[] tuplePairs = new TuplePair[(Integer)tuplePair.getFirst() * 2];

         for (int j = 0; j < tuplePairs.length; j++) {
            tuplePairs[j] = new TuplePair(tuplePair.getSecond(), j < tuplePairs.length / 2 ? 0.5F : 2.0F);
         }

         if (tuplePairs.length % 2 != 0) {
            int n = tuplePairs.length - 1;
            tuplePairs[n] = new TuplePair(tuplePairs[n].getFirst(), 1.0F);
         }

         this.passPresets.put(i, tuplePairs);
      }
   }

   @Override
   public C_06196994 applyBlurToFramebuffer(C_06196994 framebuffer, int n) {
      if (n > 20) {
         n = 20;
      }

      C_06196994 framebuffer2 = null;
      float f = 1.0F;
      int n2 = 0;

      for (TuplePair tuplePair : (TuplePair[])this.passPresets.get(n - 1)) {
         C_06196994 framebuffer3 = null;
         C_06196994 framebuffer4 = null;
         if (n2 == 0) {
            framebuffer3 = framebuffer;
            framebuffer4 = this.pingFramebuffer;
         } else if (n2 % 2 != 0) {
            framebuffer3 = this.pingFramebuffer;
            framebuffer4 = this.pongFramebuffer;
         } else if (n2 % 2 == 0) {
            framebuffer3 = this.pongFramebuffer;
            framebuffer4 = this.pingFramebuffer;
         }

         f *= (Float)tuplePair.getSecond();
         float second = (Float)tuplePair.getSecond();
         float first = (Float)tuplePair.getFirst();
         framebuffer2 = this.renderSamplePass(first, f, second, framebuffer4, framebuffer3);
         n2++;
      }

      return framebuffer2;
   }

   public C_06196994 renderSamplePass(float f, float f2, float f3, C_06196994 framebuffer, C_06196994 framebuffer2) {
      framebuffer.m_33031986(true);
      ShaderProgram shaderProgram = f3 > 1.0F ? this.upsampleShader : this.downsampleShader;
      shaderProgram.bind();
      shaderProgram.setUniform1f("offset", f);
      shaderProgram.bindTextureUniform("tex", framebuffer2);
      float f4 = framebuffer2.f_30707394 * f3;
      float f5 = framebuffer2.f_78498832 * f3;
      shaderProgram.setUniform2f("resolution", f4, f5);
      float f7 = f2 == 1.0F ? framebuffer2.f_78498832 : framebuffer2.f_78498832 - framebuffer2.f_78498832 * f2;
      float f8 = framebuffer2.f_30707394 * f2;
      float f9 = 0.0F;
      shaderProgram.drawQuad(0.0F, f7, f8, f9);
      shaderProgram.unbind();
      return framebuffer;
   }
}
