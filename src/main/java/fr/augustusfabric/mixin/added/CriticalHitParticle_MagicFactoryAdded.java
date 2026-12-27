package fr.augustusfabric.mixin.added;

import net.augustus.Augustus;
import net.augustus.modules.render.AttackEffects;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_63701906;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_63701906.C_51887036;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_51887036.class)
public abstract class CriticalHitParticle_MagicFactoryAdded extends C_51887036 {
   public C_47540058 augustus$patch$CriticalHitParticle_MagicFactory$create(
      int n, C_64041439 world, double d, double d2, double d3, double d4, double d5, double d6, int... ints
   ) {
      C_63701906 entityCrit2FX = new C_63701906(world, d, d2, d3, d4, d5, d6);
      AttackEffects attackEffects = Augustus.getInstance().getModuleManager().attackEffects;
      if (attackEffects.isToggled() && attackEffects.noColorFilterOnCrits.getValue()) {
         entityCrit2FX.m_92890268(1.0F, 1.0F, 1.0F);
      } else {
         entityCrit2FX.m_92890268(entityCrit2FX.m_44703648() * 0.3F, entityCrit2FX.m_19995857() * 0.8F, entityCrit2FX.m_84102338());
      }

      entityCrit2FX.m_38074710();
      return entityCrit2FX;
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
      C_47540058 value2 = this.augustus$patch$CriticalHitParticle_MagicFactory$create(n, value, d, d2, d3, d4, d5, d6, ns);
      cir.setReturnValue(value2);
   }
}
