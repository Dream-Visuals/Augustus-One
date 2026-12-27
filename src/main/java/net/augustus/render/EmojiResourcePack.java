package net.augustus.render;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Set;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_63452286;
import net.minecraft.unmapped.C_81137139;
import net.minecraft.unmapped.C_97766904;

public class EmojiResourcePack implements C_81137139 {
   private File baseDirectory;

   public C_63452286 m_02779181(C_97766904 metadataSerializer, String str) throws IOException {
      return null;
   }

   public InputStream m_53481189(C_22168528 location) throws IOException {
      return Files.newInputStream(new File(this.baseDirectory, location.m_88974028()).toPath());
   }

   public EmojiResourcePack(File file) {
      this.baseDirectory = file;
   }

   public BufferedImage m_56983715() throws IOException {
      return null;
   }

   public boolean m_07271527(C_22168528 location) {
      try {
         return this.m_53481189(location) != null;
      } catch (IOException e) {
         return false;
      }
   }

   public Set m_04072986() {
      return Collections.singleton("emojis");
   }

   public String m_72023005() {
      return "emojify";
   }
}
