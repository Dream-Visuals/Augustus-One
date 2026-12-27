package fr.augustusfabric.mixin.added;

import net.augustus.Augustus;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_47900077;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_47900077.C_00953996;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_00953996.class)
public abstract class ItemParticle_FactoryAdded extends C_00953996 {
   public C_47540058 augustus$patch$ItemParticle_Factory$create(
      int n, C_64041439 world, double d, double d2, double d3, double d4, double d5, double d6, int... ints
   ) {
      if (Augustus.getInstance().getModuleManager().exploitFixer.isToggled() && ints.length == 0) {
         return null;
      } else {
         int n2 = ints.length > 1 ? ints[1] : 0;
         return new C_47900077(world, d, d2, d3, d4, d5, d6, C_98888256.m_06629599(ints[0]), n2);
      }
   }

   @Inject(
      method = "m_17974287(ILnet/minecraft/unmapped/C_64041439;DDDDDD[I)Lnet/minecraft/unmapped/C_47540058;",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$create$0(
      int n, C_64041439 value, double d, double d2, double d3, double d4, double d5, double d6, int[] ns, CallbackInfoReturnable cir
   ) {
      C_47540058 value2 = this.augustus$patch$ItemParticle_Factory$create(n, value, d, d2, d3, d4, d5, d6, ns);
      cir.setReturnValue(value2);
   }
}
