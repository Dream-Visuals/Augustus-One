package fr.augustusfabric.mixin.added;

import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.unmapped.C_87542771;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_87542771.class)
public abstract class PlayerInventoryAdded extends C_87542771 {
   protected PlayerInventoryAdded() {
      super((net.minecraft.unmapped.C_40996800)null);
   }

   public void augustus$patch$PlayerInventory$scrollInHotbar(int n) {
      if (n > 0) {
         n = 1;
      }

      if (n < 0) {
         n = -1;
      }

      SilentSlotManager.realHotbarSlot -= n;

      while (SilentSlotManager.realHotbarSlot < 0) {
         SilentSlotManager.realHotbarSlot += 9;
      }

      while (SilentSlotManager.realHotbarSlot >= 9) {
         SilentSlotManager.realHotbarSlot -= 9;
      }

      this.f_13682807 -= n;

      while (this.f_13682807 < 0) {
         this.f_13682807 += 9;
      }

      while (this.f_13682807 >= 9) {
         this.f_13682807 -= 9;
      }
   }

   @Inject(method = "m_49669981(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$scrollInHotbar$0(int n, CallbackInfo ci) {
      this.augustus$patch$PlayerInventory$scrollInHotbar(n);
      ci.cancel();
   }
}
