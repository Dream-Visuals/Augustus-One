package net.augustus.utils.render;

import net.minecraft.client.render.pipeline.RenderTarget;

public interface BlurPass {
   void applyMaskedBlur(RenderTarget var1, RenderTarget var2, int var3);

   RenderTarget applyBlurToFramebuffer(RenderTarget var1, int var2);
}
