package fr.augustusfabric.compat.optifine;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

public final class CapeUtils {
   private CapeUtils() {
   }

   public static BufferedImage parseCape(BufferedImage img) {
      int w = 64;

      int h;
      for (h = 32; w < img.getWidth() || h < img.getHeight(); h *= 2) {
         w *= 2;
      }

      BufferedImage out = new BufferedImage(w, h, 2);
      Graphics g = out.getGraphics();
      g.drawImage(img, 0, 0, null);
      g.dispose();
      return out;
   }
}
