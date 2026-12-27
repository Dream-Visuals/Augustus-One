package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, priority = 100)
public abstract class DiagDoUseHookMixin {
   @Inject(method = "m_61857590", at = @At("HEAD"), require = 0)
   private void augustus$diagDoUse(CallbackInfo ci) {
      try {
         Minecraft mc = (Minecraft)(Object)this;
         Object t = mc.f_81460813;
         String s = t == null
            ? "rien"
            : mc.f_81460813.f_92820457
               + (mc.f_81460813.f_38514196 != null ? " " + mc.f_81460813.f_38514196.getClass().getSimpleName() : " " + mc.f_81460813.m_76126067());
         DiagMenus.log("clic droit : vise " + s + " ; minage en cours=" + mc.f_17639899.isHittingBlock());
      } catch (Throwable e) {
      }
   }
}
