package fr.augustusfabric.mixin.added;

import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_69418014;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_69418014.class)
public abstract class MobRendererAdded extends C_69418014 {
   protected MobRendererAdded() {
      super((net.minecraft.unmapped.C_32232284)null, (net.minecraft.unmapped.C_36076665)null, 0.0F);
   }

   public boolean augustus$patch$MobRenderer$shouldRenderNameTag(C_21461336 entityLiving) {
      return this.m_00180693(entityLiving)
         && !ClientManagers.moduleManager.antiStrike.shouldHideOtherNameTags()
         && entityLiving.isRenderNameTag()
         && (entityLiving.m_65738693() || entityLiving.m_48744697() && entityLiving == super.f_93698334.f_37411277);
   }

   @Inject(method = "m_36874177(Lnet/minecraft/unmapped/C_21461336;)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$shouldRenderNameTag$0(C_21461336 value, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$MobRenderer$shouldRenderNameTag(value);
      cir.setReturnValue(result);
   }
}
