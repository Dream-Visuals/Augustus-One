package net.augustus.modules.render.esp;

import java.awt.image.BufferedImage;
import net.augustus.modules.render.EspImageEntrySyntheticMarker;
import net.minecraft.resource.Identifier;

public class EspOverlayImage {
   private final BufferedImage image;
   private final Identifier resourceLocation;

   private EspOverlayImage(BufferedImage image2, Identifier location) {
      this.image = image2;
      this.resourceLocation = location;
   }

   public int getWidth() {
      return this.image.getWidth();
   }

   public int getHeight() {
      return this.image.getHeight();
   }

   private Identifier getResourceLocation() {
      return this.resourceLocation;
   }

   public EspOverlayImage(BufferedImage image2, Identifier location, EspImageEntrySyntheticMarker marker) {
      this(image2, location);
   }

   public static Identifier getResourceLocation(EspOverlayImage espOverlayImage) {
      return espOverlayImage.getResourceLocation();
   }
}
