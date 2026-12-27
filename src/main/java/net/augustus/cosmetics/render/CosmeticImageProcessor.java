package net.augustus.cosmetics.render;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

public interface CosmeticImageProcessor {
   CosmeticImageProcessor IDENTITY = img -> img;
   CosmeticImageProcessor CLOAK_NORMALIZER = CosmeticImageProcessor::normalizeCloakImage;

   BufferedImage processImage(BufferedImage bufferedImage);

   static BufferedImage normalizeCloakImage(BufferedImage image) {
      if (image.getWidth() / 2 == image.getHeight()) {
         return image;
      } else {
         int targetWidth = 64;
         int targetHeight = 32;
         int width = image.getWidth();

         for (int height = image.getHeight(); targetWidth < width || targetHeight < height; targetHeight *= 2) {
            targetWidth *= 2;
         }

         BufferedImage normalized = new BufferedImage(targetWidth, targetHeight, 2);
         Graphics graphics = normalized.getGraphics();
         graphics.drawImage(image, 0, 0, null);
         graphics.dispose();
         return normalized;
      }
   }
}
