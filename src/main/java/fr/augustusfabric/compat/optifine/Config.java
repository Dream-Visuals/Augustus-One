package fr.augustusfabric.compat.optifine;

import net.minecraft.client.Minecraft;

/** Remplace net.optifine.config.Config : OneClient n'a pas OptiFine, on répond comme le jeu vanilla. */
public final class Config {
	private Config() {}

	public static boolean isShaderPackLoaded() { return false; }
	/** « Fast render » n'existe pas sans OptiFine ; -Daugustus.nohudblur=true sert au diagnostic (désactive le flou du HUD). */
	public static boolean isFastRender() { return Boolean.getBoolean("augustus.nohudblur"); }
	public static boolean isAntialiasing() { return false; }
	public static boolean isAnisotropicFiltering() { return false; }
	public static boolean isCustomColors() { return false; }
	public static boolean isCustomGuis() { return false; }
	public static boolean isRandomEntities() { return false; }

	/**
	 * Le WorldRenderer du jeu (OptiFine : Config.getRenderGlobal). Renvoyer null faisait planter en silence
	 * chaque paquet de position (clientPreProcessPacket) : « Chargement du terrain » infini, monde vide.
	 */
	public static net.minecraft.client.render.world.WorldRenderer getRenderGlobal() {
		Minecraft mc = Minecraft.getInstance();
		return mc != null ? mc.worldRenderer : null;
	}

	public static org.lwjgl.opengl.DisplayMode[] getDisplayModes() { return new org.lwjgl.opengl.DisplayMode[0]; }
	public static String[] getFullscreenModes() { return new String[0]; }

	/** En vanilla, la vignette suit le mode graphique « Détaillé ». */
	public static boolean isVignetteEnabled() {
		Minecraft mc = Minecraft.getInstance();
		return mc != null && mc.options != null && mc.options.fancyGraphics;
	}

	/**
	 * FOV dynamique (sprint, Vitesse, arc). Sans OptiFine, le jeu vanilla l'applique toujours : le stub généré
	 * renvoyait false, donc l'écran ne s'élargissait plus en sprintant.
	 */
	public static boolean isDynamicFov() { return true; }

	/** Bornage (OptiFine : Config.limit). Le stub généré renvoyait 0. */
	public static int limit(int val, int min, int max) { return val < min ? min : (val > max ? max : val); }
}
