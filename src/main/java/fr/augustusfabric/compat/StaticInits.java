package fr.augustusfabric.compat;

import java.util.Arrays;
import net.minecraft.client.render.TextRenderer;

/**
 * Initialisations statiques des porteurs générés (fr.augustusfabric.added.*Statics) que
 * l'extraction automatique ne sait pas reproduire (boucles dans le <clinit> d'origine).
 * Le nom de chaque méthode = nom simple du porteur ; GenAdded l'appelle depuis son <clinit>.
 * Les accès « TextRenderer.X » ci-dessous sont redirigés vers le porteur lors de la génération.
 */
public final class StaticInits {
	private StaticInits() {}

	private static final String CHARS = "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ\u0000\u0000\u0000\u0000\u0000\u0000\u0000 !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0000ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■\u0000";

	public static void TextRendererStatics() {
		int[] colors = new int[128];
		Arrays.fill(colors, -1);
		String codes = "0123456789abcdefklmnor";
		for (int n = 0; n < codes.length(); n++) {
			char ch = codes.charAt(n);
			colors[ch] = n;
			colors[Character.toLowerCase(ch)] = n;
		}
		TextRenderer.COLOR_CODE_LOOKUP = colors;

		char max = 0;
		for (int i = 0; i < CHARS.length(); i++) if (CHARS.charAt(i) > max) max = CHARS.charAt(i);
		int[] ascii = new int[max + 1];
		Arrays.fill(ascii, -1);
		for (int j = 0; j < CHARS.length(); j++) if (ascii[CHARS.charAt(j)] == -1) ascii[CHARS.charAt(j)] = j;
		TextRenderer.ASCII_CHAR_LOOKUP = ascii;
	}
}
