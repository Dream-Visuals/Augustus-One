package fr.augustusfabric.mixin.hook;

import net.augustus.events.listeners.GuiScaleListener;
import net.minecraft.unmapped.C_42672517;
import net.minecraft.unmapped.C_85125467;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_42672517.class)
public abstract class VideoOptionsHookMixin {
   @Inject(
      method = "m_30778170",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_42672517;m_55923303(Lnet/minecraft/client/Minecraft;II)V", shift = Shift.AFTER),
      require = 0
   )
   private void augustus$guiScale(C_85125467 button, CallbackInfo ci) {
      GuiScaleListener.postGuiScale();
   }
}
