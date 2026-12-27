package net.augustus.render;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Set;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializers;
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.resource.Identifier;

public class EmojiResourcePack implements ResourcePack {
   private File baseDirectory;

   @Override
   public ResourceMetadataSection getMetadataSection(ResourceMetadataSerializers metadataSerializer, String str) throws IOException {
      return null;
   }

   @Override
   public InputStream getResource(Identifier location) throws IOException {
      return Files.newInputStream(new File(this.baseDirectory, location.getPath()).toPath());
   }

   public EmojiResourcePack(File file) {
      this.baseDirectory = file;
   }

   @Override
   public BufferedImage getIcon() throws IOException {
      return null;
   }

   @Override
   public boolean hasResource(Identifier location) {
      try {
         return this.getResource(location) != null;
      } catch (IOException e) {
         return false;
      }
   }

   @Override
   public Set getNamespaces() {
      return Collections.singleton("emojis");
   }

   @Override
   public String getName() {
      return "emojify";
   }
}
