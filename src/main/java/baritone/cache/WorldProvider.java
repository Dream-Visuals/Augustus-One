package baritone.cache;

import baritone.Baritone;
import baritone.api.cache.IWorldData;
import baritone.api.cache.IWorldProvider;
import baritone.api.utils.IPlayerContext;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.unmapped.C_22977370;
import net.minecraft.unmapped.C_27018031;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_87593838;
import net.minecraft.unmapped.C_91543234;
import org.apache.commons.lang3.SystemUtils;

public class WorldProvider implements IWorldProvider {
   private static final Map<Path, WorldData> worldCache = new HashMap();
   private final Baritone baritone;
   private final IPlayerContext ctx;
   private WorldData currentWorld;
   private C_64041439 currentMcWorld;

   public final void closeWorld() {
      WorldData currentWorld2 = this.currentWorld;
      this.currentWorld = null;
      this.currentMcWorld = null;
      if (currentWorld2 != null) {
         currentWorld2.saveAsync();
      }
   }

   @Override
   public IWorldData getCurrentWorld() {
      return this.getCurrentWorld2();
   }

   private void validateWorld() {
      if (this.currentMcWorld != this.ctx.world()) {
         if (this.currentWorld != null) {
            System.out.println("mc.world unloaded unnoticed! Unloading Baritone cache now.");
            this.closeWorld();
         }

         if (this.ctx.world() != null) {
            System.out.println("mc.world loaded unnoticed! Loading Baritone cache now.");
            this.loadWorld(this.ctx.world());
         }
      } else if (this.currentWorld == null && this.ctx.world() != null && (this.ctx.getMc().m_10057689() || this.ctx.getMc().m_73689431() != null)) {
         System.out.println("Retrying to load Baritone cache");
         this.loadWorld(this.ctx.world());
      }
   }

   public WorldProvider(Baritone baritone2) {
      this.baritone = baritone2;
      this.ctx = baritone2.getPlayerContext();
   }

   private Optional getWorldDirectory(C_64041439 world) {
      Path path;
      Path path2;
      if (this.ctx.getMc().m_10057689()) {
         int dimensionId = world.f_00524883.m_94051470();
         path2 = ((C_87593838)((C_27018031)this.ctx.getMc().m_37046522().m_54705229(dimensionId).m_42764957()).f_44910827).f_35814245.toPath();
         if (path2.relativize(this.ctx.getMc().f_25803373.toPath()).getNameCount() != 2) {
            path2 = path2.getParent();
         }

         path2 = path2.resolve("baritone");
         path = path2;
      } else {
         C_91543234 currentServerData = this.ctx.getMc().m_73689431();
         if (currentServerData == null) {
            System.out.println("World seems to be a replay. Not loading Baritone cache.");
            this.currentWorld = null;
            this.currentMcWorld = this.ctx.world();
            return Optional.empty();
         }

         String serverIP = currentServerData.f_01631523;
         if (SystemUtils.IS_OS_WINDOWS) {
            serverIP = serverIP.replace(":", "_");
         }

         path2 = this.baritone.getDirectory().resolve(serverIP);
         path = this.baritone.getDirectory();
      }

      return Optional.of(new C_22977370(path2, path));
   }

   public final WorldData getCurrentWorld2() {
      this.validateWorld();
      return this.currentWorld;
   }

   private Path getDimensionDirectory(Path path, C_64041439 world) {
      return path.resolve("DIM" + world.f_00524883.m_94051470());
   }

   public final void loadWorld(C_64041439 world) {
      this.getWorldDirectory(world).ifPresent(obj -> {
         Path first = (Path)((C_22977370)obj).m_78984803();
         Path second = (Path)((C_22977370)obj).m_25244225();

         try {
            Files.createDirectories(second);
            Files.write(second.resolve("readme.txt"), "https://github.com/cabaletta/baritone\n".getBytes(StandardCharsets.US_ASCII));
         } catch (IOException e) {
         }

         Path dimensionDirectory = this.getDimensionDirectory(first, world);

         try {
            Files.createDirectories(dimensionDirectory);
         } catch (IOException e) {
         }

         System.out.println("Baritone world data dir: " + dimensionDirectory);
         synchronized (worldCache) {
            int dimensionId = world.f_00524883.m_94051470();
            this.currentWorld = worldCache.computeIfAbsent(dimensionDirectory, obj2 -> new WorldData(obj2, dimensionId));
         }

         this.currentMcWorld = this.ctx.world();
      });
   }
}
