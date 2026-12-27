package fr.augustusfabric.compat.optifine;

import net.minecraft.resource.Identifier;

/** Sans OptiFine : pas de textures d'entités aléatoires. */
public final class RandomEntities {
	private RandomEntities() {}
	public static Identifier getTextureLocation(Identifier id) { return id; }
}
