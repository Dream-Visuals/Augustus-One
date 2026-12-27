package net.augustus.utils.audio;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import javazoom.jl.player.Player;
import net.augustus.Augustus;
import net.augustus.utils.file.ClientFileUtil;

/**
 * Port Fabric : JavaFX n'existe pas dans OneClient. Même API qu'avant, mais la lecture
 * des mp3 passe par JLayer (javazoom), dans un fil à part. Le volume n'est pas géré par JLayer.
 */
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
      final String file = str;
      Thread t = new Thread(() -> {
         int done = 0;
         while (this.playing && file.equals(this.currentFile) && (this.cycleCount <= 0 || done < this.cycleCount)) {
            try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
               Player p = new Player(in);
               this.player = p;
               p.play();
            } catch (Throwable e) {
               System.err.println("Failed to play " + file + ": " + e);
               break;
            }
            done++;
         }
         if (file.equals(this.currentFile)) {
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
