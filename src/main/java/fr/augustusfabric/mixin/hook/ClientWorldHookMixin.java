package fr.augustusfabric.mixin.hook;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.type.EventState;
import fr.augustusfabric.AugustusMod;
import net.augustus.Augustus;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * WorldClient.doPreChunk et tick patchés par Augustus, en injections : remplacer la méthode empêchait
 * Argentum (moteur de rendu du terrain de OneClient) de voir arriver les chunks, d'où un monde vide.
 * Ajouts d'Augustus : événements de chunk Baritone PRE/POST et crochet World Downloader.
 */
@Mixin(ClientWorld.class)
public abstract class ClientWorldHookMixin {
	@Inject(method = "updateChunk", at = @At("HEAD"))
	private void augustus$chunkPre(int x, int z, boolean load, CallbackInfo ci) {
		augustus$baritone(EventState.PRE, x, z, load);
		try {
			wdl.WDLHooks.onWorldDoPreChunk((ClientWorld) (Object) this, x, z, load);
		} catch (Throwable t) {
			AugustusMod.LOGGER.warn("WDL (chunk)", t);
		}
	}

	@Inject(method = "updateChunk", at = @At("TAIL"))
	private void augustus$chunkPost(int x, int z, boolean load, CallbackInfo ci) {
		augustus$baritone(EventState.POST, x, z, load);
	}

	/** WorldClient.tick d'Augustus : seul ajout utile, le tick du World Downloader (la branche Ambiance réécrit l'heure à l'identique). */
	@Inject(method = "tick", at = @At("TAIL"))
	private void augustus$wdlTick(CallbackInfo ci) {
		try {
			wdl.WDLHooks.onWorldClientTick((ClientWorld) (Object) this);
		} catch (Throwable t) {
			AugustusMod.LOGGER.warn("WDL (tick)", t);
		}
	}

	private void augustus$baritone(EventState state, int x, int z, boolean load) {
		try {
			if (Augustus.getInstance().getModuleManager() == null || !Augustus.getInstance().getModuleManager().baritone.isToggled()) return;
			for (Object o : BaritoneAPI.getProvider().getAllBaritones()) {
				IBaritone b = (IBaritone) o;
				if (b.getPlayerContext().world() == (Object) this)
					b.getGameEventHandler().onChunkEvent(new ChunkEvent(state, load ? ChunkEvent.Type.LOAD : ChunkEvent.Type.UNLOAD, x, z));
			}
		} catch (Throwable t) {
			AugustusMod.LOGGER.warn("Baritone (chunk)", t);
		}
	}
}
