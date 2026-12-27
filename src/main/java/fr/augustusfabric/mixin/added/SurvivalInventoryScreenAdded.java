package fr.augustusfabric.mixin.added;

import net.augustus.utils.player.InventoryUtil;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_85589673;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_85589673.class)
public abstract class SurvivalInventoryScreenAdded extends C_85589673 {
   protected SurvivalInventoryScreenAdded() {
      super((net.minecraft.unmapped.C_40996800)null);
   }

   public void augustus$patch$SurvivalInventoryScreen$init() {
      super.f_78519977.clear();
      if (super.f_78495264.f_17639899.m_87073809()) {
         super.f_78495264.m_52715402(new C_70699216(super.f_78495264.f_28396371));
      } else {
         super.m_41805697();
      }

      C_43718703 sr = new C_43718703(super.f_78495264);
      InventoryUtil.setLastCursorPos(sr.m_39119333() / 2.0F, sr.m_16103615() / 2.0F);
   }

   @Inject(method = "m_41805697()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$init$0(CallbackInfo ci) {
      this.augustus$patch$SurvivalInventoryScreen$init();
      ci.cancel();
   }
}
