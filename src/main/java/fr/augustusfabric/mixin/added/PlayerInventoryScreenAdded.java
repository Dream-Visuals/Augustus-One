package fr.augustusfabric.mixin.added;

import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_20139014;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_20139014.class)
public abstract class PlayerInventoryScreenAdded extends C_20139014 {
   protected PlayerInventoryScreenAdded() {
      super((net.minecraft.unmapped.C_46053237)null);
   }

   @Shadow private boolean f_41980198;

   public void augustus$patch$PlayerInventoryScreen$checkStatusEffects() {
      if (!super.f_78495264.f_28396371.m_90679760().isEmpty()) {
         if (ClientManagers.moduleManager.centeredPotionInventory.isToggled()) {
            super.f_86721753 = (super.f_05230747 - super.f_99871233) / 2;
         } else {
            super.f_86721753 = 160 + (super.f_05230747 - super.f_99871233 - 200) / 2;
         }

         this.f_41980198 = true;
      } else {
         super.f_86721753 = (super.f_05230747 - super.f_99871233) / 2;
         this.f_41980198 = false;
      }
   }

   @Inject(method = "m_41469868()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$checkStatusEffects$0(CallbackInfo ci) {
      this.augustus$patch$PlayerInventoryScreen$checkStatusEffects();
      ci.cancel();
   }
}
