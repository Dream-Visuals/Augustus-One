package fr.augustusfabric.compat.optifine;

import java.util.Map;
import net.minecraft.client.render.texture.Texture;

/** Sans OptiFine : pas de textures émissives. */
public final class EmissiveTextures {
	private EmissiveTextures() {}
	public static boolean isActive() { return false; }
	public static Texture getEmissiveTexture(Texture texture, Map map) { return texture; }
}
