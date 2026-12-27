package fr.augustusfabric.mixin.hook;

import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_82920792;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_23014920.class)
public abstract class TextRendererHookMixin {
   @Shadow
   private int[] f_45069205;
   @Shadow
   @Final
   private C_22168528 f_17758444;
   @Shadow
   @Final
   private C_82920792 f_62601189;

   @Inject(method = "m_02598855(CZ)F", at = @At("RETURN"))
   private void augustus$rebindAscii(char ch, boolean italic, CallbackInfoReturnable<Float> cir) {
      try {
         this.f_62601189.m_69671809(this.f_17758444);
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_48284401()V", at = @At("TAIL"))
   private void augustus$fillFloatWidths(CallbackInfo ci) {
      float[] dst = ((C_23014920)(Object)this).charWidth;
      if (dst != null && this.f_45069205 != null) {
         for (int i = 0; i < Math.min(dst.length, this.f_45069205.length); i++) {
            dst[i] = this.f_45069205[i];
         }
      }
   }
}
