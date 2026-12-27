package fr.augustusfabric.compat.optifine;

import net.minecraft.entity.Entity;

/** Remplace net.optifine.shaders.Shaders : sans shaders, il n'y a jamais de passe d'ombre. */
public final class Shaders {
	private Shaders() {}

	public static boolean isShadowPass = false;

	public static void nextEntity(Entity entity) {}

	public static void enableTexture2D() {}

	public static void beginBeaconBeam() {}

	public static void endBeaconBeam() {}

	public static void disableTexture2D() {}
}
