package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.optifine.EmissiveTextures;
import net.augustus.modules.render.XRay;
import net.augustus.modules.render.helper.XRayRenderMode;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_73390696.class)
public abstract class BlockEntityRenderDispatcherAdded {
   @Shadow private net.minecraft.unmapped.C_64041439 f_43340783;
   @Shadow private double f_48255563;
   @Shadow private double f_57748606;
   @Shadow private double f_72137092;
   @Shadow protected abstract void m_95164519(net.minecraft.unmapped.C_40735137 value, double d, double d2, double d3, float f, int n);

   public void augustus$patch$BlockEntityRenderDispatcher$render(C_40735137 tileEntity, float f, int n) {
      if (tileEntity.m_88525252(this.f_72137092, this.f_57748606, this.f_48255563) < tileEntity.m_63676680()) {
         if (XRay.enabled) {
            C_81592558 blockType = tileEntity.m_17864208();
            C_32594356 pos = tileEntity.m_98430793();
            if (XRay.getBlockRenderMode(blockType, (C_15815210)null, pos) == XRayRenderMode.HIDE) {
               return;
            }
         }

         C_14999373.m_00064778();
         int combinedLight = this.f_43340783.getCombinedLight(tileEntity.m_98430793(), 0);
         int n2 = combinedLight % 65536;
         int n3 = combinedLight / 65536;
         C_16155876.m_37892106(C_16155876.f_37399854, n2 / 1.0F, n3 / 1.0F);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_32594356 pos2 = tileEntity.m_98430793();
         if (!this.f_43340783.m_22523433(pos2, false)) {
            return;
         }

         if (EmissiveTextures.isActive()) {
            EmissiveTextures.beginRender();
         }

         this.m_95164519(
            tileEntity, pos2.m_32364273() - C_73390696.f_40384514, pos2.m_62825721() - C_73390696.f_81275363, pos2.m_23514936() - C_73390696.f_29392917, f, n
         );
         if (EmissiveTextures.isActive()) {
            if (EmissiveTextures.hasEmissive()) {
               EmissiveTextures.beginRenderEmissive();
               this.m_95164519(
                  tileEntity,
                  pos2.m_32364273() - C_73390696.f_40384514,
                  pos2.m_62825721() - C_73390696.f_81275363,
                  pos2.m_23514936() - C_73390696.f_29392917,
                  f,
                  n
               );
               EmissiveTextures.endRenderEmissive();
            }

            EmissiveTextures.endRender();
         }
      }
   }

   @Inject(method = "m_21260670(Lnet/minecraft/unmapped/C_40735137;FI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(C_40735137 value, float f, int n, CallbackInfo ci) {
      this.augustus$patch$BlockEntityRenderDispatcher$render(value, f, n);
      ci.cancel();
   }
}
