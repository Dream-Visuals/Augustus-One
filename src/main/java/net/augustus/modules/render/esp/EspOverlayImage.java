package net.augustus.modules.render.esp;

import java.awt.image.BufferedImage;
import net.augustus.modules.render.EspImageEntrySyntheticMarker;
import net.minecraft.unmapped.C_22168528;

public class EspOverlayImage {
   private final BufferedImage image;
   private final C_22168528 resourceLocation;

   private EspOverlayImage(BufferedImage image2, C_22168528 location) {
      this.image = image2;
      this.resourceLocation = location;
   }

   public int getWidth() {
      return this.image.getWidth();
   }

   public int getHeight() {
      return this.image.getHeight();
   }

   private C_22168528 getResourceLocation() {
      return this.resourceLocation;
   }

   public EspOverlayImage(BufferedImage image2, C_22168528 location, EspImageEntrySyntheticMarker marker) {
      this(image2, location);
   }

   public static C_22168528 getResourceLocation(EspOverlayImage espOverlayImage) {
      return espOverlayImage.getResourceLocation();
   }
}
