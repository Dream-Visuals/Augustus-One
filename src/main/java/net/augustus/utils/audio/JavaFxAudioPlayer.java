package net.augustus.utils.audio;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import javazoom.jl.player.Player;
import net.augustus.Augustus;
import net.augustus.utils.file.ClientFileUtil;

public class JavaFxAudioPlayer {
   private volatile Player player = null;
   private volatile Thread thread = null;
   private volatile boolean playing = false;
   private volatile int cycleCount = 1;
   private String currentFile = null;

   public void playResource(String str, boolean flag) {
      if (str.startsWith("assets/augustus/")) {
         str = str.replace("assets/augustus/", "");
      }

      String[] parts = str.split("/");
      StringBuilder sb = new StringBuilder(Augustus.getInstance().getName().toLowerCase() + "/temp/musicplayer/");

      for (int i = 0; i < parts.length - 1; i++) {
         sb.append(parts[i]);
      }

      ClientFileUtil.extractResource("assets/augustus/" + str, sb.toString(), flag);
      this.playFile(ClientFileUtil.WORKING_DIR + sb + "/" + parts[parts.length - 1]);
   }

   public void stop() {
      this.playing = false;
      Player p = this.player;
      if (p != null) {
         try {
            p.close();
         } catch (Throwable e) {
            System.err.println("Failed to stop music player");
         }
      }
   }

   public void playResource(String str) {
      this.playResource(str, false);
   }

   public boolean isPlaying() {
      return this.playing;
   }

   public void playFile(String str) {
      this.stop();
      this.currentFile = str;
      this.playing = true;
      Thread t = new Thread(() -> {
         for (int done = 0; this.playing && str.equals(this.currentFile) && (this.cycleCount <= 0 || done < this.cycleCount); done++) {
            try {
               InputStream in = new BufferedInputStream(new FileInputStream(str));

               try {
                  Player p = new Player(in);
                  this.player = p;
                  p.play();
               } catch (Throwable e) {
                  try {
                     in.close();
                  } catch (Throwable e2) {
                     e2.addSuppressed(e2);
                  }

                  throw e;
               }

               in.close();
            } catch (Throwable e) {
               System.err.println("Failed to play " + str + ": " + e);
               break;
            }
         }

         if (str.equals(this.currentFile)) {
            this.playing = false;
         }
      }, "Augustus-MusicPlayer");
      t.setDaemon(true);
      this.thread = t;
      t.start();
   }

   public void setCycleCount(int cycleCount) {
      this.cycleCount = cycleCount;
   }

   public void setVolume(double volume) {
   }
}
