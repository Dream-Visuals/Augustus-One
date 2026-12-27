package fr.augustusfabric.mixin.hook;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.type.EventState;
import fr.augustusfabric.AugustusMod;
import net.augustus.Augustus;
import net.minecraft.unmapped.C_34399650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wdl.WDLHooks;

@Mixin(C_34399650.class)
public abstract class ClientWorldHookMixin {
   @Inject(method = "m_66086785", at = @At("HEAD"))
   private void augustus$chunkPre(int x, int z, boolean load, CallbackInfo ci) {
      this.augustus$baritone(EventState.PRE, x, z, load);

      try {
         WDLHooks.onWorldDoPreChunk((C_34399650)(Object)this, x, z, load);
      } catch (Throwable e) {
         AugustusMod.LOGGER.warn("WDL (chunk)", e);
      }
   }

   @Inject(method = "m_66086785", at = @At("TAIL"))
   private void augustus$chunkPost(int x, int z, boolean load, CallbackInfo ci) {
      this.augustus$baritone(EventState.POST, x, z, load);
   }

   @Inject(method = "m_77531466", at = @At("TAIL"))
   private void augustus$wdlTick(CallbackInfo ci) {
      try {
         WDLHooks.onWorldClientTick((C_34399650)(Object)this);
      } catch (Throwable e) {
         AugustusMod.LOGGER.warn("WDL (tick)", e);
      }
   }

   private void augustus$baritone(EventState state, int x, int z, boolean load) {
      try {
         if (Augustus.getInstance().getModuleManager() == null || !Augustus.getInstance().getModuleManager().baritone.isToggled()) {
            return;
         }

         for (Object o : BaritoneAPI.getProvider().getAllBaritones()) {
            IBaritone b = (IBaritone)o;
            if (b.getPlayerContext().world() == (Object)this) {
               b.getGameEventHandler().onChunkEvent(new ChunkEvent(state, load ? ChunkEvent.Type.LOAD : ChunkEvent.Type.UNLOAD, x, z));
            }
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.warn("Baritone (chunk)", e);
      }
   }
}
