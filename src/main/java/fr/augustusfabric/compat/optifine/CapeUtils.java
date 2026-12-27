package fr.augustusfabric.compat.optifine;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

/** Remplace net.optifine.player.CapeUtils.parseCape : agrandit l'image à un multiple de 64x32. */
public final class CapeUtils {
	private CapeUtils() {}

	public static BufferedImage parseCape(BufferedImage img) {
		int w = 64, h = 32;
		while (w < img.getWidth() || h < img.getHeight()) { w *= 2; h *= 2; }
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		Graphics g = out.getGraphics();
		g.drawImage(img, 0, 0, null);
		g.dispose();
		return out;
	}
}
