package fr.augustusfabric.mixin.hook;

import net.augustus.events.listeners.BlockChangeListener;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_14917579.class)
public abstract class WorldChunkEventsHookMixin {
   @Inject(method = "m_71444197", at = @At("RETURN"), require = 0)
   private void augustus$blockChange(C_32594356 pos, C_15815210 state, CallbackInfoReturnable<C_15815210> cir) {
      try {
         BlockChangeListener.onBlockChange(pos.m_32364273(), pos.m_62825721(), pos.m_23514936(), state, pos);
      } catch (Throwable e) {
      }
   }
}
