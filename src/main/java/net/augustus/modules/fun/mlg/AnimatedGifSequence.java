package net.augustus.modules.fun.mlg;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import javax.imageio.ImageIO;
import net.augustus.utils.audio.ClientSounds;
import net.augustus.utils.file.JarResourceListingUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;

public class AnimatedGifSequence {
   private C_22168528 currentFrameLocation;
   private final int frameDelayMs;
   private int width;
   private int height;
   private C_22168528 soundLocation;
   private final ArrayList frames = new ArrayList();
   private int currentFrameIndex = -1;
   private final int frameCount;
   private final String resourceFolder;
   private long lastFrameTimeMs = 0L;

   public C_22168528 getCurrentFrame() {
      return this.updateAndGetFrame(this.frameDelayMs);
   }

   public int getWidth() {
      return this.width;
   }

   public int getTotalDurationMs() {
      return this.frameDelayMs * this.frameCount;
   }

   private void resetAnimation() {
      this.currentFrameIndex = -1;
      this.lastFrameTimeMs = 0L;
   }

   public int getHeight() {
      return this.height;
   }

   private void advanceFrame() {
      this.currentFrameIndex++;
      if (this.currentFrameIndex >= this.frameCount) {
         this.currentFrameIndex = -1;
         this.lastFrameTimeMs = 0L;
      }
   }

   private C_22168528 updateAndGetFrame(int n) {
      long currentTimeMs = System.currentTimeMillis();
      if (this.lastFrameTimeMs == 0L) {
         if (this.soundLocation != null && Minecraft.m_20213497() != null && Minecraft.m_20213497().m_08508000() != null) {
            ClientSounds.playSound(this.soundLocation);
         }

         this.lastFrameTimeMs = currentTimeMs;
         this.advanceFrame();
         this.currentFrameLocation = (C_22168528)this.frames.get(this.currentFrameIndex);
      } else if (currentTimeMs - this.lastFrameTimeMs > n) {
         this.lastFrameTimeMs = currentTimeMs;
         this.currentFrameLocation = (C_22168528)this.frames.get(this.currentFrameIndex);
         this.advanceFrame();
      }

      return this.currentFrameLocation;
   }

   public String getResourceFolder() {
      return this.resourceFolder;
   }

   public AnimatedGifSequence(String str, int n) {
      this.soundLocation = null;
      n = !str.contains("yolo") && !str.contains("pussy") ? (str.contains("wow") ? 31 : (str.contains("snoop") ? 40 : (str.contains("sonic") ? 900 : n))) : 36;
      this.frameDelayMs = n;
      this.resourceFolder = str;
      ArrayList<String> list = JarResourceListingUtil.listResourceEntries(str);
      Collections.sort(list);
      String str2 = (String)list.get(0);
      if (str2.endsWith(".ogg")) {
         str2 = (String)list.get(1);
      }

      try {
         BufferedImage image = ImageIO.read(AnimatedGifSequence.class.getClassLoader().getResourceAsStream("assets/augustus/" + str + "/" + str2));
         this.width = image.getWidth();
         this.height = image.getHeight();
      } catch (IOException e) {
         this.width = 0;
         this.height = 0;
      }

      for (String str3 : list) {
         if (str3.endsWith(".ogg")) {
            String str4 = "mlg/gif/" + str.substring(9) + "/";
            String str5 = "sounds/" + str4;
            ArrayList list2 = JarResourceListingUtil.listResourceEntries(str5);
            if (!list2.isEmpty() && Minecraft.m_20213497() != null && Minecraft.m_20213497().m_08508000() != null) {
               String str6 = (String)list2.get(0);
               this.soundLocation = new C_22168528("augustus", str5 + str6);
               Minecraft.m_20213497().m_08508000().registerAugustusSound(this.soundLocation, str4 + str6.substring(0, str6.length() - 4));
            }
         } else {
            this.frames.add(new C_22168528("augustus", str + "/" + str3));
         }
      }

      this.frameCount = this.frames.size();
   }

   public int getElapsedFrameTimeMs() {
      return (int)(System.currentTimeMillis() - this.lastFrameTimeMs);
   }
}
