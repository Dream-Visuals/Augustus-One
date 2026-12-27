package net.augustus.cosmetics.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_88095733;

public class CosmeticBufferedTexture extends C_45915694 {
   private boolean uploaded;
   private BufferedImage bufferedImage;
   private int width;
   private int height;
   private float aspectRatio;

   public C_22168528 getTextureLocation() {
      return this.f_60166277;
   }

   public int getHeight() {
      return this.height;
   }

   public float getAspectRatio() {
      return this.aspectRatio;
   }

   public BufferedImage getBufferedImage() {
      return this.bufferedImage;
   }

   public int m_94041999() {
      int glTextureId2 = super.m_94041999();
      if (!this.uploaded && this.bufferedImage != null) {
         this.uploaded = true;
         C_88095733.m_47901016(glTextureId2, this.bufferedImage);
      }

      return glTextureId2;
   }

   public void setAspectRatio(float f) {
      this.aspectRatio = f;
   }

   public boolean isUploaded() {
      return this.uploaded;
   }

   public int getWidth() {
      return this.width;
   }

   public void setBufferedImage(BufferedImage image) {
      this.bufferedImage = image;
      this.width = image.getWidth();
      this.height = image.getHeight();
      this.aspectRatio = (float)this.width / this.height;
   }

   public void m_18285387(C_52500310 resourceManager) throws IOException {
   }

   public void releaseTexture() {
      this.m_39685013();
   }

   public void m_39685013() {
      super.m_39685013();
      this.bufferedImage = null;
   }

   public CosmeticBufferedTexture(C_22168528 location, BufferedImage image) {
      super(location);
      this.useResourceManager = true;
      if (image != null) {
         this.setBufferedImage(image);
      }
   }
}
