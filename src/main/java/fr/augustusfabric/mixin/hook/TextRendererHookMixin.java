package fr.augustusfabric.mixin.hook;

import net.minecraft.client.render.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Le FontRenderer d'Augustus (version OptiFine) mesure le texte avec un tableau float charWidth
 * que OptiFine remplit en lisant la texture de police. Sans OptiFine il restait à zéro : toutes les
 * largeurs valaient 0 (ArrayList hors de l'écran, textes mal alignés). On le recopie depuis les
 * largeurs vanilla à chaque chargement de la police.
 */
@Mixin(TextRenderer.class)
public abstract class TextRendererHookMixin {
	@Shadow private int[] characterWidths;
	@Shadow @org.spongepowered.asm.mixin.Final private net.minecraft.resource.Identifier fontLocation;
	@Shadow @org.spongepowered.asm.mixin.Final private net.minecraft.client.render.texture.TextureManager textureManager;

	/**
	 * Le rendu de texte d'Augustus met les lettres ASCII en lot et le dessine à la fin de la chaîne. Pour un caractère
	 * Unicode (ex. « ▸ » des serveurs), il appelle drawUnicodeGlyph, qui lie la page Unicode ; la version patchée
	 * reliait ensuite la police ASCII, la version vanilla non → tout le lot était dessiné avec la page de symboles
	 * (chat illisible). On relie la police ASCII en sortie, comme l'original.
	 */
	@Inject(method = "drawUnicodeGlyph(CZ)F", at = @At("RETURN"))
	private void augustus$rebindAscii(char ch, boolean italic, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float> cir) {
		try { textureManager.bind(fontLocation); } catch (Throwable ignored) { }
	}

	@Inject(method = "init()V", at = @At("TAIL"))
	private void augustus$fillFloatWidths(CallbackInfo ci) {
		float[] dst = ((TextRenderer) (Object) this).charWidth;
		if (dst == null || characterWidths == null) return;
		for (int i = 0; i < Math.min(dst.length, characterWidths.length); i++) dst[i] = characterWidths[i];
	}
}
