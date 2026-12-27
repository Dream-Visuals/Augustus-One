package fr.augustusfabric.mixin.hook;

import baritone.api.BaritoneAPI;
import baritone.api.event.events.WorldEvent;
import baritone.api.event.events.type.EventState;
import fr.augustusfabric.AugustusMod;
import net.augustus.Augustus;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.utils.WorldLoadWarmup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Minecraft.setWorld patché par Augustus, en injections : la méthode vanilla reste en place
 * (une vingtaine de mods de OneClient s'y accrochent : OSL, OneConfig, CrashPatch, Sarcio…).
 * Ajouts d'Augustus : événements Baritone PRE/POST, carte vidée au changement de monde,
 * événement LoadWorld, préchauffage après la création du joueur.
 */
@Mixin(Minecraft.class)
public abstract class MinecraftWorldHookMixin {
	@Inject(method = "setWorld(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V", at = @At("HEAD"))
	private void augustus$setWorldHead(ClientWorld world, String message, CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		if (augustus$baritone() && (mc.world != null || world != null)) {
			try {
				BaritoneAPI.getProvider().getPrimaryBaritone().getGameEventHandler().onWorldEvent(new WorldEvent(world, EventState.PRE));
			} catch (Throwable t) {
				AugustusMod.LOGGER.warn("Baritone (monde PRE)", t);
			}
		}
		try {
			if (world != mc.world && mc.gameRenderer != null) mc.gameRenderer.getMapRenderer().clearStateTextures();
		} catch (Throwable ignored) {
		}
		try {
			if (Augustus.getInstance().getModuleManager() != null) LoadWorldListener.postLoadWorld(world);
		} catch (Throwable t) {
			AugustusMod.LOGGER.warn("Événement LoadWorld", t);
		}
	}

	@Inject(method = "setWorld(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/ClientPlayerInteractionManager;adjustPlayer(Lnet/minecraft/entity/living/player/PlayerEntity;)V", shift = At.Shift.AFTER))
	private void augustus$setWorldWarmup(ClientWorld world, String message, CallbackInfo ci) {
		try {
			WorldLoadWarmup.warmup();
		} catch (Throwable t) {
			AugustusMod.LOGGER.warn("Préchauffage du monde", t);
		}
	}

	@Inject(method = "setWorld(Lnet/minecraft/client/world/ClientWorld;Ljava/lang/String;)V", at = @At("TAIL"))
	private void augustus$setWorldTail(ClientWorld world, String message, CallbackInfo ci) {
		if (!augustus$baritone()) return;
		try {
			BaritoneAPI.getProvider().getPrimaryBaritone().getGameEventHandler().onWorldEvent(new WorldEvent(world, EventState.POST));
		} catch (Throwable t) {
			AugustusMod.LOGGER.warn("Baritone (monde POST)", t);
		}
	}

	/**
	 * Argentum (OneClient) regroupe le texte vanilla et le dessine plus tard : dans la composition du HUD
	 * d'Augustus (flou / ombre), ce texte différé tombait dans les mauvais tampons, d'où un écran blanc ou
	 * noir-rouge. On coupe ce regroupement pendant la session (le fichier de config d'Argentum n'est pas modifié).
	 */
	@org.spongepowered.asm.mixin.Unique private static boolean augustus$argentumChecked;

	@Inject(method = "tick", at = @At("HEAD"))
	private void augustus$argentumFontBatching(CallbackInfo ci) {
		if (augustus$argentumChecked) return;
		augustus$argentumChecked = true;
		try {
			Object config = Class.forName("dev.rdh.argentum.impl.Argentum").getField("CONFIG").get(null);
			java.lang.reflect.Field f = config.getClass().getField("fontBatching");
			if (f.getBoolean(config)) {
				f.setBoolean(config, false);
				AugustusMod.LOGGER.info("Argentum : regroupement du texte désactivé (incompatible avec le HUD d'Augustus)");
			}
		} catch (ClassNotFoundException ignored) {
		} catch (Throwable t) {
			AugustusMod.LOGGER.warn("Argentum : impossible de couper le regroupement du texte", t);
		}
	}

	/** Diagnostic : toutes les 10 s en jeu, chunks reçus (cache) et chunks dessinés, dans le log. */
	@org.spongepowered.asm.mixin.Unique private int augustus$diagTicks;

	@Inject(method = "tick", at = @At("TAIL"))
	private void augustus$chunkDiag(CallbackInfo ci) {
		Minecraft mc = (Minecraft) (Object) this;
		if (!Boolean.getBoolean("augustus.tracepackets")) return; // client de dev uniquement
		if (mc.world == null || mc.worldRenderer == null) { augustus$diagTicks = 0; return; }
		if (++augustus$diagTicks % 200 != 1) return;
		try {
			AugustusMod.LOGGER.info("[diag] {} | {} | joueur {} {} {}", mc.world.getChunkSourceDebugInfo(), mc.worldRenderer.getChunkDebugInfo(),
				(int) mc.player.x, (int) mc.player.y, (int) mc.player.z);
		} catch (Throwable t) {
			AugustusMod.LOGGER.info("[diag] indisponible : {}", t.toString());
		}
	}

	private static boolean augustus$baritone() {
		try {
			return Augustus.getInstance().getModuleManager() != null && Augustus.getInstance().getModuleManager().baritone.isToggled();
		} catch (Throwable t) {
			return false;
		}
	}

	/**
	 * Zoom « OptiFine » d'Augustus (touche C, x4 + caméra lissée) : OneClient a déjà PolyZoom/Zoomify sur C.
	 * Les deux s'empilaient, et la touche d'Augustus volait C dans la table des touches. On ne la lie que si
	 * le module CustomZoom est activé ; sinon elle est déliée et C revient aux mods de zoom de OneClient.
	 */
	@Inject(method = "tick", at = @At("HEAD"), require = 0)
	private void augustus$zoomKey(CallbackInfo ci) {
		try {
			net.minecraft.client.options.KeyBinding kb = ((Minecraft) (Object) this).options.ofKeyBindZoom;
			if (kb == null) return;
			int wanted = net.augustus.ClientManagers.moduleManager.customZoom.isToggled() ? kb.getDefaultKeyCode() : 0;
			if (kb.getKeyCode() != wanted) {
				kb.setKeyCode(wanted);
				net.minecraft.client.options.KeyBinding.resetMapping();
			}
		} catch (Throwable ignored) {
		}
	}
}
