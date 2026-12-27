package net.augustus.cosmetics.render;

import java.awt.image.BufferedImage;
import java.io.IOException;
import net.minecraft.client.render.texture.SimpleTexture;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.resource.Identifier;

public class CosmeticBufferedTexture extends SimpleTexture {
   private boolean uploaded;
   private BufferedImage bufferedImage;
   private int width;
   private int height;
   private float aspectRatio;

   public Identifier getTextureLocation() {
      return this.location;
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

   @Override
   public int getGlId() {
      int glTextureId2 = super.getGlId();
      if (!this.uploaded && this.bufferedImage != null) {
         this.uploaded = true;
         TextureUtil.uploadTexture(glTextureId2, this.bufferedImage);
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

   @Override
   public void load(ResourceManager resourceManager) throws IOException {
   }

   public void releaseTexture() {
      this.clearGlId();
   }

   @Override
   public void clearGlId() {
      super.clearGlId();
      this.bufferedImage = null;
   }

   public CosmeticBufferedTexture(Identifier location, BufferedImage image) {
      super(location);
      this.useResourceManager = true;
      if (image != null) {
         this.setBufferedImage(image);
      }
   }
}
