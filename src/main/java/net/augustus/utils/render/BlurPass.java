package net.augustus.utils.render;

import net.minecraft.unmapped.C_06196994;

public interface BlurPass {
   void applyMaskedBlur(C_06196994 value, C_06196994 value2, int n);

   C_06196994 applyBlurToFramebuffer(C_06196994 value, int n);
}
