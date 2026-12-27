package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GlStateManagerStatics;
import java.nio.Buffer;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_47647598;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_47647598.class)
public abstract class GlListRenderChunkListAdded extends C_47647598 {
   public IntBuffer bufferLists;
   public double viewEntityX2;
   public double viewEntityY2;
   public double viewEntityZ2;

   public void drawRegion(int n, int n2, IntBuffer intBuffer) {
      C_37925375.m_55305366();
      this.preRenderRegion(n, 0, n2);
      ((Buffer)intBuffer).flip();
      GlStateManagerStatics.callLists(intBuffer);
      ((Buffer)intBuffer).clear();
      C_37925375.m_23590488();
   }

   public void preRenderRegion(int n, int n2, int n3) {
      C_37925375.m_36201038((float)(n - this.viewEntityX2), (float)(n2 - this.viewEntityY2), (float)(n3 - this.viewEntityZ2));
   }

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(CallbackInfo ci) {
      this.bufferLists = C_02041937.m_47246992(16);
   }
}
