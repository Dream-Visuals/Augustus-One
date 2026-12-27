package net.augustus.utils.shader;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.logging.Level;
import java.util.stream.Collectors;
import net.augustus.Augustus;
import net.augustus.config.ClientSettingsConfigFile;
import net.augustus.render.GpuVendorDetector;
import net.augustus.settings.property.StringProperty;
import net.augustus.utils.file.ClientFileUtil;
import net.augustus.utils.file.ClientPaths;
import net.minecraft.unmapped.C_69897416;
import org.apache.commons.io.FileUtils;

public class BackgroundShaderManager {
   private final StringProperty selectedShader;
   private final HashMap<String, BackgroundShader> shadersByName = new HashMap();
   private final List<BackgroundShader> sortedShaders;
   private BackgroundShader currentShader;

   public BackgroundShader getCurrentShader() {
      return this.currentShader;
   }

   private void extractResourceFile(String str, String str2, boolean flag) {
      if (str != null && !str.equals("")) {
         str = str.replace('\\', '/');
         InputStream resourceAsStream = C_69897416.class.getClassLoader().getResourceAsStream(str);
         if (resourceAsStream == null) {
            throw new IllegalArgumentException("The embedded resource '" + str + "' cannot be found in client");
         } else {
            File file = new File(str);
            File file2 = new File(ClientFileUtil.WORKING_DIR + str2 + "/" + file.getName());
            if (!file2.getParentFile().exists()) {
               try {
                  Files.createDirectories(file2.getParentFile().toPath());
               } catch (IOException e) {
                  e.printStackTrace();
               }
            }

            try {
               if (!file2.exists() || flag) {
                  FileUtils.copyInputStreamToFile(resourceAsStream, file2);
                  resourceAsStream.close();
               }
            } catch (IOException e) {
               System.err.println(Level.SEVERE + "Could not save " + file2.getName() + " to " + file2.getAbsolutePath());
            }
         }
      } else {
         throw new IllegalArgumentException("ResourcePath cannot be null or empty");
      }
   }

   public List getSortedShaders() {
      return this.sortedShaders;
   }

   public String getCurrentShaderName() {
      return this.currentShader.getName().toLowerCase(Locale.ROOT);
   }

   public void selectShader(String str) {
      BackgroundShader backgroundShader = (BackgroundShader)this.shadersByName.get(str.toLowerCase(Locale.ROOT));
      if (backgroundShader != null) {
         this.currentShader = backgroundShader;
      }
   }

   private boolean supportsExtendedShaders() {
      return GpuVendorDetector.isNvidia();
   }

   public BackgroundShaderManager() {
      this.selectedShader = (StringProperty)((StringProperty)new StringProperty(ClientSettingsConfigFile.abstractFeature, "SelectedShader", "")
            .withOnValueChanged(obj -> this.selectShader((String)obj)))
         .withValueSupplier(() -> this.getCurrentShaderName());
      String str = Augustus.getInstance().getName().toLowerCase(Locale.ROOT);
      String str2 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/abraxas.frag", str2, false);
      str2 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/galaxy.frag", str2, false);
      str2 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/galaxy2.frag", str2, false);
      str2 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/purplewater.frag", str2, false);
      String str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/liquidbounce.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/redwaterlike.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/sexy.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/metal.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/snowstar.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/spider.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/trinity.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/bluefog.frag", str11, false);
      if (this.supportsExtendedShaders()) {
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/cloudtunnel.frag", str11, false);
      }

      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/geometry.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/ukraine.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/town.frag", str11, false);
      if (this.supportsExtendedShaders()) {
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/labyrinth.frag", str11, false);
      }

      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/minecraft.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/starfog.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/polarlights.frag", str11, false);
      if (this.supportsExtendedShaders()) {
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/squeezysound.frag", str11, false);
      }

      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/burningsun.frag", str11, false);
      if (this.supportsExtendedShaders()) {
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/mandelbrot.frag", str11, false);
      }

      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/Augustus1.frag", str11, false);
      if (this.supportsExtendedShaders()) {
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/Augustus2.frag", str11, false);
      }

      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/Clean.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/Dynamic.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rise1.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/water.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/fade.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rise2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rise3.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/purple.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/purplefade.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/circle.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/clean2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/space3.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/dynamic2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/dynamic3.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/cube2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/core2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/retrowave.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/donut.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/cube.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/bubbles.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/core.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/heart.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/river.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/space.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/BasicStarfield2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/LilaFrag.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/NShader1.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/NShader2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/RandomGalaxy2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/RandomGalaxy3.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/RedOrangeDiashow.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/TheEvolution.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/auroras.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/bash.frag", str11, false);
      if (this.supportsExtendedShaders()) {
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/bash117.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/blackhole.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/BlueArt.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/core3.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/core4.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/Cubictrip.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/dvdlogo.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/dynamic5.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/FavCurrent.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/fireworks.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/foggy.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/foggy2.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/fractal.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/galaxystorm.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/idk1.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/LenniZwei.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/pulse.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/random_galaxy.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/randomboxes.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/retrostarnight.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/ricky.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/rkfadeside.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/singularity.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/snowflakes.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/space2.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/star.frag", str11, false);
         str11 = str + "/shaders";
         this.extractResourceFile("assets/augustus/shaders/theshy.frag", str11, false);
      }

      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/bloodmaxiter.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/bluefade.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/bluefade2.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/cryptonic_1_12.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/deadtome.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/debug.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/eject.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/ejectlila.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/fixed_rednight.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/full_polarlights.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/ghosttravel.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/lbday.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/lennidark.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/master.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/maxiter.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/neonsunrise.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/panorama.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/pixelgradient.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/prestige.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rednight.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rednightnew.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/retrosuntravel.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rickandmortylike.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rings.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rkblue.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/rknight.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/sandstorm.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/snowtravel.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/startrip.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/tunnel.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/unicode.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/dynamic4.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/Deutschland.frag", str11, false);
      str11 = str + "/shaders";
      this.extractResourceFile("assets/augustus/shaders/matrix.frag", str11, false);
      str11 = str + "/settings";
      this.extractResourceFile("assets/augustus/ip_changer_fritzbox.vbs", str11, false);
      str11 = str + "/settings";
      this.extractResourceFile("assets/augustus/reconnect.sh", str11, false);

      for (File file2 : new File(ClientPaths.CLIENT_DIR + "/shaders").listFiles()) {
         if (file2.getName().contains(".")) {
            String[] parts = file2.getName().split("\\.");
            if (parts.length > 1 && parts[1].equals("frag")) {
               BackgroundShader backgroundShader = new BackgroundShader();
               char[] chars = parts[0].toCharArray();
               chars[0] = Character.toUpperCase(chars[0]);
               backgroundShader.loadFromFile(file2.getAbsolutePath(), new String(chars));
               this.shadersByName.put(parts[0].toLowerCase(Locale.ROOT), backgroundShader);
            }
         }
      }

      BackgroundShader backgroundShader2 = (BackgroundShader)this.shadersByName.get("bluefog");
      if (backgroundShader2 == null) {
         backgroundShader2 = (BackgroundShader)this.shadersByName.values().iterator().next();
      }

      this.currentShader = backgroundShader2;
      this.sortedShaders = this.shadersByName
         .values()
         .stream()
         .sorted(Comparator.comparing(obj2 -> ((BackgroundShader)obj2).getName()))
         .collect(Collectors.toList());
   }
}
