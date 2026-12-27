package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_18902094.class)
public abstract class DiagClickCreateHookMixin {
   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_32594356;ILnet/minecraft/unmapped/C_88708284;FFF)V", at = @At("RETURN"), require = 0)
   private void augustus$diagCreate(C_32594356 pos, int face, C_88708284 stack, float x, float y, float z, CallbackInfo ci) {
      if (face != 255) {
         DiagMenus.logWithStack("création clic droit bloc " + pos + " face=" + face);
      }
   }
}
