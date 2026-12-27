package fr.augustusfabric.compat.optifine;

import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.Texture;

/** Sans OptiFine : liaison de texture classique. */
public final class ShadersTex {
	private ShadersTex() {}
	public static void bindTexture(Texture texture) { GlStateManager.bindTexture(texture.getGlId()); }
}
