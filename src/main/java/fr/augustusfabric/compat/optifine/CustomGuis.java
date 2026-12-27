package fr.augustusfabric.compat.optifine;

import net.minecraft.resource.Identifier;

/** Sans OptiFine : pas de GUI personnalisées. */
public final class CustomGuis {
	private CustomGuis() {}
	public static Identifier getTextureLocation(Identifier id) { return id; }
}
