package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_28000924;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_87542771;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_28000924.class)
public abstract class CraftingTableScreenAdded extends C_28000924 {
   protected CraftingTableScreenAdded() {
      super((net.minecraft.unmapped.C_87542771)null, (net.minecraft.unmapped.C_64041439)null);
   }

   public double[] centerPos;

   @Inject(
      method = "<init>(Lnet/minecraft/unmapped/C_87542771;Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_32594356;)V",
      at = @At("CTOR_HEAD"),
      require = 0
   )
   private void augustus$initFields$0(C_87542771 value, C_64041439 value2, C_32594356 value3, CallbackInfo ci) {
      this.centerPos = null;
   }
}
