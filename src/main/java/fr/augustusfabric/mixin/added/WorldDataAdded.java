package fr.augustusfabric.mixin.added;

import net.augustus.events.listeners.WorldTimeListener;
import net.minecraft.unmapped.C_64676926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_64676926.class)
public abstract class WorldDataAdded extends C_64676926 {
   @Shadow private long f_73481781;

   public void augustus$patch$WorldData$setTimeOfDay(long l) {
      this.f_73481781 = WorldTimeListener.postWorldTime(l).getWorldTime();
   }

   @Inject(method = "m_73319017(J)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setTimeOfDay$0(long value, CallbackInfo ci) {
      this.augustus$patch$WorldData$setTimeOfDay(value);
      ci.cancel();
   }
}
