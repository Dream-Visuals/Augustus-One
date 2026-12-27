package wdl;

import com.google.common.collect.HashMultimap;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import net.augustus.utils.interfaces.MC;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.chunk.ClientChunkCache;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.Connection;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.storage.ChunkStorage;
import net.minecraft.world.chunk.storage.io.ChunkIo;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wdl.api.IPlayerInfoEditor;
import wdl.api.ISaveListener;
import wdl.api.IWorldInfoEditor;
import wdl.api.ModInfo;
import wdl.api.WDLApi;
import wdl.gui.GuiWDLMultiworld;
import wdl.gui.GuiWDLMultiworldSelect;
import wdl.gui.GuiWDLOverwriteChanges;
import wdl.gui.GuiWDLSaveProgress;

public class WDL implements MC {
   public static final String VERSION = null;
   public static final String EXPECTED_MINECRAFT_VERSION = null;
   public static ClientWorld worldClient;
   public static Connection networkManager = null;
   public static LocalClientPlayerEntity thePlayer;
   public static InventoryMenu windowContainer;
   public static BlockPos lastClickedBlock;
   public static Entity lastEntity;
   public static AlphaWorldStorage saveHandler;
   public static ChunkStorage chunkLoader;
   public static HashMap newTileEntities = new HashMap();
   public static HashMultimap newEntities = HashMultimap.create();
   public static HashMap newMapDatas = new HashMap();
   public static boolean downloading = false;
   public static boolean isMultiworld = false;
   public static boolean propsFound = false;
   public static boolean startOnChange = false;
   public static boolean overrideLastModifiedCheck = false;
   public static boolean saving = false;
   public static boolean worldLoadingDeferred = false;
   public static String worldName = "WorldDownloaderERROR";
   public static String baseFolderName = "WorldDownloaderERROR";
   public static Properties baseProps;
   public static Properties worldProps;
   public static final Properties defaultProps = new Properties();
   public static final Properties globalProps = new Properties(defaultProps);
   private static Logger logger = LogManager.getLogger();
   private static final int ANVIL_SAVE_VERSION = 19133;

   public static void saveTileEntity(BlockPos pos, BlockEntity tileEntity) {
      int n = pos.getX() / 16;
      int n2 = pos.getZ() / 16;
      ChunkPos chunkCoordIntPair = new ChunkPos(n, n2);
      if (!newTileEntities.containsKey(chunkCoordIntPair)) {
         newTileEntities.put(chunkCoordIntPair, new HashMap());
      }

      ((Map)newTileEntities.get(chunkCoordIntPair)).put(pos, tileEntity);
   }

   public static String getWorldFolderName(String str) {
      return str.isEmpty() ? baseFolderName : baseFolderName + " - " + str;
   }

   public static void saveGlobalProps() {
      try {
         globalProps.store(new FileWriter(new File(mc.gameDir, "WorldDownloader.txt")), I18n.translate("wdl.props.global.title", new Object[0]));
      } catch (Exception var1) {
      }
   }

   public static void saveContainerItems(InventoryMenu container, Inventory inventory, int n) {
      int size = container.slots.size();
      int sizeInventory = inventory.getSize();
      int n2 = n;

      for (int i = 0; n2 < size && i < sizeInventory; n2++) {
         inventory.setItem(i, container.getSlot(n2).getItem());
         i++;
      }
   }

   public static void cancelDownload() {
      if (downloading) {
         mc.getWorldStorageSource().flush();
         saveHandler.forceSave();
         startOnChange = false;
         saving = false;
         downloading = false;
         worldLoadingDeferred = false;
         WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.downloadCanceled", new Object[0]);
      }
   }

   public static Properties loadWorldProps(String str) {
      Properties properties = new Properties(baseProps);
      if (str.isEmpty()) {
         return properties;
      }

      File file = new File(mc.gameDir, "saves");
      String worldFolderName = getWorldFolderName(str);
      File file2 = new File(file, worldFolderName);
      FileReader fileReader = null;

      Properties properties2;
      try {
         fileReader = new FileReader(new File(file2, "WorldDownloader.txt"));
         properties.load(fileReader);
         return properties;
      } catch (Exception e) {
         logger.debug("Failed to load world props for " + worldName, e);
         properties2 = properties;
      } finally {
         if (fileReader != null) {
            try {
               fileReader.close();
            } catch (Exception e2) {
               logger.warn("Failed to close world props reader for " + worldName, e2);
            }
         }
      }

      return properties2;
   }

   public static String getBaseFolderName() {
      return getServerName().replaceAll("\\W+", "_");
   }

   public static void saveWorldInfo(GuiWDLSaveProgress guiWDLSaveProgress, NbtCompound tag) {
      if (WDLPluginChannels.canDownloadAtAll()) {
         guiWDLSaveProgress.startMajorTask(
            I18n.translate("wdl.saveProgress.worldMetadata.title", new Object[0]), 3 + WDLApi.getImplementingExtensions(IWorldInfoEditor.class).size()
         );
         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.savingWorld", new Object[0]);
         guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.worldMetadata.creatingNBT", new Object[0]), 1);
         worldClient.getData().setVersion(19133);
         NbtCompound tag2 = worldClient.getData().toNbt(tag);
         guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.worldMetadata.editingNBT", new Object[0]), 2);
         applyOverridesToWorldInfo(tag2);
         int n = 3;

         for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IWorldInfoEditor.class)) {
            guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.worldMetadata.extension", modInfo.getDisplayName()), n);
            ((IWorldInfoEditor)modInfo.mod).editWorldInfo(worldClient, worldClient.getData(), saveHandler, tag2);
            n++;
         }

         guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.worldMetadata.writingNBT", new Object[0]), n);
         File worldDirectory = saveHandler.getDirectory();
         NbtCompound tag3 = new NbtCompound();
         tag3.put("Data", tag2);
         worldProps.setProperty("LastSaved", Long.toString(tag2.getLong("LastPlayed")));
         FileOutputStream fileOutputStream = null;

         try {
            File file = new File(worldDirectory, "level.dat_new");
            File file2 = new File(worldDirectory, "level.dat_old");
            File file3 = new File(worldDirectory, "level.dat");
            fileOutputStream = new FileOutputStream(file);
            NbtIo.writeCompressed(tag3, fileOutputStream);
            if (file2.exists()) {
               file2.delete();
            }

            file3.renameTo(file2);
            if (file3.exists()) {
               file3.delete();
            }

            file.renameTo(file3);
            if (file.exists()) {
               file.delete();
            }
         } catch (Exception e) {
            throw new RuntimeException("Couldn't save the world metadata!", e);
         } finally {
            if (fileOutputStream != null) {
               try {
                  fileOutputStream.close();
               } catch (IOException e2) {
                  throw new RuntimeException(e2);
               }
            }
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.worldSaved", new Object[0]);
      }
   }

   public static NbtCompound savePlayer(GuiWDLSaveProgress guiWDLSaveProgress) {
      if (!WDLPluginChannels.canDownloadAtAll()) {
         return new NbtCompound();
      }

      guiWDLSaveProgress.startMajorTask(
         I18n.translate("wdl.saveProgress.playerData.title", new Object[0]), 3 + WDLApi.getImplementingExtensions(IPlayerInfoEditor.class).size()
      );
      WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.savingPlayer", new Object[0]);
      guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.playerData.creatingNBT", new Object[0]), 1);
      NbtCompound tag = new NbtCompound();
      thePlayer.writeNbtWithoutId(tag);
      guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.playerData.editingNBT", new Object[0]), 2);
      applyOverridesToPlayer(tag);
      int n = 3;

      for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IPlayerInfoEditor.class)) {
         guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.playerData.extension", modInfo.getDisplayName()), n);
         ((IPlayerInfoEditor)modInfo.mod).editPlayerInfo(thePlayer, saveHandler, tag);
         n++;
      }

      guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.playerData.writingNBT", new Object[0]), n);
      FileOutputStream fileOutputStream = null;

      try {
         File file = new File(saveHandler.getDirectory(), "playerdata");
         File file2 = new File(file, thePlayer.getUuid().toString() + ".dat.tmp");
         File file3 = new File(file, thePlayer.getUuid().toString() + ".dat");
         fileOutputStream = new FileOutputStream(file2);
         NbtIo.writeCompressed(tag, fileOutputStream);
         if (file3.exists()) {
            file3.delete();
         }

         file2.renameTo(file3);
      } catch (Exception e) {
         throw new RuntimeException("Couldn't save the player!", e);
      } finally {
         if (fileOutputStream != null) {
            try {
               fileOutputStream.close();
            } catch (IOException e2) {
               throw new RuntimeException(e2);
            }
         }
      }

      WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.playerSaved", new Object[0]);
      return tag;
   }

   public static void stopDownload() {
      if (downloading) {
         downloading = false;
         startOnChange = false;
         WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.downloadStopped", new Object[0]);
         startSaveThread();
      }
   }

   public static void applyOverridesToWorldInfo(NbtCompound tag) {
      String property = baseProps.getProperty("ServerName");
      String property2 = worldProps.getProperty("WorldName");
      if (property2.isEmpty()) {
         tag.putString("LevelName", property);
      } else {
         tag.putString("LevelName", property + " - " + property2);
      }

      if (worldProps.getProperty("AllowCheats").equals("true")) {
         tag.putBoolean("allowCommands", true);
      } else {
         tag.putBoolean("allowCommands", false);
      }

      String property3 = worldProps.getProperty("GameType");
      if (property3.equals("keep")) {
         if (thePlayer.abilities.creativeMode) {
            tag.putInt("GameType", 1);
         } else {
            tag.putInt("GameType", 0);
         }
      } else if (property3.equals("survival")) {
         tag.putInt("GameType", 0);
      } else if (property3.equals("creative")) {
         tag.putInt("GameType", 1);
      } else if (property3.equals("hardcore")) {
         tag.putInt("GameType", 0);
         tag.putBoolean("hardcore", true);
      }

      String property4 = worldProps.getProperty("Time");
      if (!property4.equals("keep")) {
         long l = Integer.parseInt(property4);
         tag.putLong("Time", l);
      }

      String property5 = worldProps.getProperty("RandomSeed");
      long l2 = 0L;
      if (!property5.isEmpty()) {
         try {
            l2 = Long.parseLong(property5);
         } catch (NumberFormatException e) {
            l2 = property5.hashCode();
         }
      }

      tag.putLong("RandomSeed", l2);
      boolean flag = Boolean.parseBoolean(worldProps.getProperty("MapFeatures"));
      tag.putBoolean("MapFeatures", flag);
      String property6 = worldProps.getProperty("GeneratorName");
      tag.putString("generatorName", property6);
      String property7 = worldProps.getProperty("GeneratorOptions");
      tag.putString("generatorOptions", property7);
      int n = Integer.parseInt(worldProps.getProperty("GeneratorVersion"));
      tag.putInt("generatorVersion", n);
      String property8 = worldProps.getProperty("Weather");
      if (property8.equals("sunny")) {
         tag.putBoolean("raining", false);
         tag.putInt("rainTime", 0);
         tag.putBoolean("thundering", false);
         tag.putInt("thunderTime", 0);
      } else if (property8.equals("rain")) {
         tag.putBoolean("raining", true);
         tag.putInt("rainTime", 24000);
         tag.putBoolean("thundering", false);
         tag.putInt("thunderTime", 0);
      } else if (property8.equals("thunderstorm")) {
         tag.putBoolean("raining", true);
         tag.putInt("rainTime", 24000);
         tag.putBoolean("thundering", true);
         tag.putInt("thunderTime", 24000);
      }

      String property9 = worldProps.getProperty("Spawn");
      if (property9.equals("player")) {
         int n2 = MathHelper.floor(thePlayer.x);
         int n3 = MathHelper.floor(thePlayer.y);
         int n4 = MathHelper.floor(thePlayer.z);
         tag.putInt("SpawnX", n2);
         tag.putInt("SpawnY", n3);
         tag.putInt("SpawnZ", n4);
         tag.putBoolean("initialized", true);
      } else if (property9.equals("xyz")) {
         int n5 = Integer.parseInt(worldProps.getProperty("SpawnX"));
         int n6 = Integer.parseInt(worldProps.getProperty("SpawnY"));
         int n7 = Integer.parseInt(worldProps.getProperty("SpawnZ"));
         tag.putInt("SpawnX", n5);
         tag.putInt("SpawnY", n6);
         tag.putInt("SpawnZ", n7);
         tag.putBoolean("initialized", true);
      }
   }

   public static String getServerName() {
      try {
         if (mc.getCurrentServerEntry() != null) {
            String serverName = mc.getCurrentServerEntry().name;
            if (serverName.equals(I18n.translate("selectServer.defaultName", new Object[0]))) {
               serverName = mc.getCurrentServerEntry().ip;
            }

            return serverName;
         }
      } catch (Exception e) {
         logger.warn("Exception while getting server name: ", e);
      }

      return "Unidentified Server";
   }

   public static void startSaveThread() {
      WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.saveStarted", new Object[0]);
      saving = true;
      new WDLSaveThread("WDL Save Thread").start();
   }

   public static void saveInventoryFields(Inventory inventory, Inventory inventory2) {
      for (int i = 0; i < inventory.getDataSize(); i++) {
         inventory2.setData(i, inventory.getData(i));
      }
   }

   public static void saveProps(String str, Properties properties) {
      File file = new File(mc.gameDir, "saves");
      if (str.length() > 0) {
         String worldFolderName = getWorldFolderName(str);
         File file2 = new File(file, worldFolderName);
         file2.mkdirs();

         try {
            properties.store(new FileWriter(new File(file2, "WorldDownloader.txt")), I18n.translate("wdl.props.world.title", new Object[0]));
         } catch (Exception var7) {
         }
      } else if (!isMultiworld) {
         baseProps.putAll(properties);
      }

      File file3 = new File(file, baseFolderName);
      file3.mkdirs();

      try {
         baseProps.store(new FileWriter(new File(file3, "WorldDownloader.txt")), I18n.translate("wdl.props.base.title", new Object[0]));
      } catch (Exception var6) {
      }

      saveGlobalProps();
   }

   public static String getFullMinecraftVersion() {
      String minecraftVersion = getMinecraftVersion();
      String version = Minecraft.getInstance().getGameVersion();
      String clientModName = ClientBrandRetriever.getClientModName();
      return String.format("Minecraft %s (%s/%s)", minecraftVersion, version, clientModName);
   }

   public static void saveEverything() throws Exception {
      if (!WDLPluginChannels.canDownloadAtAll()) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ERROR, "wdl.messages.generalError.forbidden", new Object[0]);
      } else {
         WorldBackupType worldBackupType = WorldBackupType.match(baseProps.getProperty("Backup", "ZIP"));
         GuiWDLSaveProgress guiWDLSaveProgress = new GuiWDLSaveProgress(
            I18n.translate("wdl.saveProgress.title", new Object[0]),
            (worldBackupType != WorldBackupType.NONE ? 6 : 5) + WDLApi.getImplementingExtensions(ISaveListener.class).size()
         );
         mc.executeTask(new DisplaySaveProgressTask(guiWDLSaveProgress));
         saveProps();

         try {
            saveHandler.checkSessionLock();
         } catch (SessionLockException e) {
            throw new RuntimeException("WorldDownloader: Couldn't get session lock for saving the world!", e);
         }

         saveWorldInfo(guiWDLSaveProgress, savePlayer(guiWDLSaveProgress));
         saveMapData(guiWDLSaveProgress);
         saveChunks(guiWDLSaveProgress);
         saveProps();

         for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ISaveListener.class)) {
            guiWDLSaveProgress.startMajorTask(I18n.translate("wdl.saveProgress.extension.title", modInfo.getDisplayName()), 1);
            ((ISaveListener)modInfo.mod).afterChunksSaved(saveHandler.getDirectory());
         }

         try {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.flushingIO", new Object[0]);
            guiWDLSaveProgress.startMajorTask(I18n.translate("wdl.saveProgress.flushingIO.title", new Object[0]), 1);
            guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.flushingIO.subtitle", new Object[0]), 1);
            ChunkIo.getInstance().waitUntilFinished();
         } catch (Exception e2) {
            throw new RuntimeException("Threw exception waiting for asynchronous IO to finish. Hmmm.", e2);
         }

         if (worldBackupType != WorldBackupType.NONE) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.backingUp", new Object[0]);
            guiWDLSaveProgress.startMajorTask(worldBackupType.getTitle(), 1);
            guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.backingUp.preparing", new Object[0]), 1);

            try {
               WorldBackup.backupWorld(saveHandler.getDirectory(), getWorldFolderName(worldName), worldBackupType, guiWDLSaveProgress);
            } catch (IOException e3) {
               WDLMessages.chatMessageTranslated(WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToBackUp", new Object[0]);
            }
         }

         guiWDLSaveProgress.setDoneWorking();
      }
   }

   public static void saveChunk(WorldChunk chunk) {
      if (WDLPluginChannels.canDownloadAtAll() && WDLPluginChannels.canSaveChunk(chunk)) {
         chunk.setTerrainPopulated(true);

         try {
            chunkLoader.saveChunk(worldClient, chunk);
         } catch (Exception e) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToSaveChunk", new Object[]{chunk.chunkX, chunk.chunkZ, e});
         }
      }
   }

   public static String getMinecraftVersion() {
      Map sessionInfo = Minecraft.getHttpRequestProperties();
      return sessionInfo.containsKey("X-Minecraft-Version") ? (String)sessionInfo.get("X-Minecraft-Version") : "1.8.9";
   }

   public static void loadBaseProps() {
      baseFolderName = getBaseFolderName();
      baseProps = new Properties(globalProps);
      FileReader fileReader = null;

      try {
         File file = new File(mc.gameDir, "saves");
         File file2 = new File(file, baseFolderName);
         fileReader = new FileReader(new File(file2, "WorldDownloader.txt"));
         baseProps.load(fileReader);
         propsFound = true;
      } catch (Exception e) {
         propsFound = false;
         logger.debug("Failed to load base properties", e);
      } finally {
         if (fileReader != null) {
            try {
               fileReader.close();
            } catch (Exception e2) {
               logger.warn("Failed to close base properties reader", e2);
            }
         }
      }

      if (baseProps.getProperty("LinkedWorlds").isEmpty()) {
         isMultiworld = false;
         worldProps = new Properties(baseProps);
      } else {
         isMultiworld = true;
      }
   }

   public static void saveChunks(GuiWDLSaveProgress guiWDLSaveProgress) throws IllegalArgumentException, IllegalAccessException {
      if (WDLPluginChannels.canDownloadAtAll()) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.savingChunks", new Object[0]);
         List list = (List)ReflectionUtils.stealAndGetField((ClientChunkCache)worldClient.getChunkSource(), List.class);
         guiWDLSaveProgress.startMajorTask(I18n.translate("wdl.saveProgress.chunk.title", new Object[0]), list.size());

         for (int i = 0; i < list.size(); i++) {
            WorldChunk chunk = (WorldChunk)list.get(i);
            if (chunk != null && WDLPluginChannels.canSaveChunk(chunk)) {
               guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.chunk.saving", chunk.chunkX, chunk.chunkZ), i);
               saveChunk(chunk);
            }
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.chunksSaved", new Object[0]);
      }
   }

   public static void crashed(Throwable t, String str) {
      CrashReport crashReport;
      if (t instanceof CrashException) {
         CrashReport crashReport2 = ((CrashException)t).getReport();
         crashReport = CrashReport.of(crashReport2.getException(), str + " (" + crashReport2.getExceptionMessage() + ")");

         try {
            List list = (List)ReflectionUtils.stealAndGetField(crashReport2, List.class);
            ((List)ReflectionUtils.stealAndGetField(crashReport, List.class)).addAll(list);
         } catch (Exception e) {
            crashReport.addCategory("An exception occured while trying to copy the origional categories.").add(":(", e);
         }
      } else {
         crashReport = CrashReport.of(t, str);
      }

      mc.integratedServerCrashed(crashReport);
   }

   public static void saveProps() {
      saveProps(worldName, worldProps);
   }

   public static void startDownload() {
      worldClient = mc.world;
      if (WDLPluginChannels.canDownloadAtAll()) {
         if (isMultiworld && worldName.isEmpty()) {
            mc.openScreen(
               new GuiWDLMultiworldSelect(I18n.translate("wdl.gui.multiworldSelect.title.startDownload", new Object[0]), new StartDownloadMultiworldSelectCallback())
            );
         } else if (!propsFound) {
            mc.openScreen(new GuiWDLMultiworld(new StartDownloadMultiworldCallback()));
         } else {
            worldProps = loadWorldProps(worldName);
            saveHandler = (AlphaWorldStorage)mc.getWorldStorageSource().get(getWorldFolderName(worldName), true);
            FileInputStream fileInputStream = null;

            try {
               long l = Long.parseLong(worldProps.getProperty("LastSaved", "-1"));
               fileInputStream = new FileInputStream(new File(saveHandler.getDirectory(), "level.dat"));
               long l2 = NbtIo.readCompressed(fileInputStream).getCompound("Data").getLong("LastPlayed");
               if (!overrideLastModifiedCheck && l2 > l) {
                  mc.openScreen(new GuiWDLOverwriteChanges(l, l2));
                  return;
               }
            } catch (Exception e) {
               logger.warn(
                  "Error while checking if the map has been played andneeds to be backed up (this is normal if this world has not been saved before): ", e
               );
            } finally {
               if (fileInputStream != null) {
                  try {
                     fileInputStream.close();
                  } catch (Exception e2) {
                     e2.printStackTrace();
                  }
               }
            }

            Screen screen = (Screen)null;
            mc.openScreen(screen);
            mc.lockMouse();
            chunkLoader = WDLChunkLoader.create(saveHandler, worldClient.dimension);
            newTileEntities = new HashMap();
            newEntities = HashMultimap.create();
            newMapDatas = new HashMap();
            if (baseProps.getProperty("ServerName").isEmpty()) {
               baseProps.setProperty("ServerName", getServerName());
            }

            startOnChange = true;
            downloading = true;
            WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.downloadStarted", new Object[0]);
            return;
         }
      }
   }

   public static void saveMapData(GuiWDLSaveProgress guiWDLSaveProgress) {
      if (WDLPluginChannels.canSaveMaps()) {
         File file = new File(saveHandler.getDirectory(), "data");
         file.mkdirs();
         guiWDLSaveProgress.startMajorTask(I18n.translate("wdl.saveProgress.map.title", new Object[0]), newMapDatas.size());
         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.savingMapItemData", new Object[0]);
         int n = 0;

         for (Entry entry : (Iterable<Entry>)(Iterable)newMapDatas.entrySet()) {
            guiWDLSaveProgress.setMinorTaskProgress(I18n.translate("wdl.saveProgress.map.saving", (Object[])entry.getKey()), ++n);
            File file2 = new File(file, "map_" + entry.getKey() + ".dat");
            NbtCompound tag = new NbtCompound();
            NbtCompound tag2 = new NbtCompound();
            ((SavedMapData)entry.getValue()).writeNbt(tag2);
            tag.put("data", tag2);

            try {
               NbtIo.writeCompressed(tag, new FileOutputStream(file2));
            } catch (IOException e) {
               throw new RuntimeException("WDL: Exception while writing map data for map " + entry.getKey() + "!", e);
            }
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.mapItemDataSaved", new Object[0]);
      }
   }

   public static void applyOverridesToPlayer(NbtCompound tag) {
      String property = worldProps.getProperty("PlayerHealth");
      if (!property.equals("keep")) {
         short s = Short.parseShort(property);
         tag.putShort("Health", s);
      }

      String property2 = worldProps.getProperty("PlayerFood");
      if (!property2.equals("keep")) {
         int n = Integer.parseInt(property2);
         tag.putInt("foodLevel", n);
         tag.putInt("foodTickTimer", 0);
         if (n == 20) {
            tag.putFloat("foodSaturationLevel", 5.0F);
         } else {
            tag.putFloat("foodSaturationLevel", 0.0F);
         }

         tag.putFloat("foodExhaustionLevel", 0.0F);
      }

      if (worldProps.getProperty("PlayerPos").equals("xyz")) {
         int n2 = Integer.parseInt(worldProps.getProperty("PlayerX"));
         int n3 = Integer.parseInt(worldProps.getProperty("PlayerY"));
         int n4 = Integer.parseInt(worldProps.getProperty("PlayerZ"));
         NbtList tagList = new NbtList();
         tagList.addElement(new NbtDouble(n2 + 0.5));
         tagList.addElement(new NbtDouble(n3 + 0.621));
         tagList.addElement(new NbtDouble(n4 + 0.5));
         tag.put("Pos", tagList);
         NbtList tagList2 = new NbtList();
         tagList2.addElement(new NbtDouble(0.0));
         tagList2.addElement(new NbtDouble(-1.0E-4));
         tagList2.addElement(new NbtDouble(0.0));
         tag.put("Motion", tagList2);
         NbtList tagList3 = new NbtList();
         tagList3.addElement(new NbtFloat(0.0F));
         tagList3.addElement(new NbtFloat(0.0F));
         tag.put("Rotation", tagList3);
      }

      if (thePlayer.abilities.canFly) {
         tag.getCompound("abilities").putBoolean("flying", true);
      }
   }

   public static String getDebugInfo() {
      StringBuilder sb = new StringBuilder();
      sb.append("### CORE INFO\n\n");
      sb.append("WDL version: ").append("1.8.9a-beta2").append('\n');
      sb.append("Launched version: ").append(Minecraft.getInstance().getGameVersion()).append('\n');
      sb.append("Client brand: ").append(ClientBrandRetriever.getClientModName()).append('\n');
      sb.append("File location: ");

      try {
         String path = new File(WDL.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getPath();
         path = path.replace(System.getProperty("user.name"), "<USERNAME>");
         sb.append(path);
      } catch (Exception e) {
         sb.append("Unknown (").append(e).append(')');
      }

      sb.append("\n\n### EXTENSIONS\n\n");
      Map wdlMods = WDLApi.getWDLMods();
      sb.append(wdlMods.size()).append(" loaded\n");

      for (Entry entry : (Iterable<Entry>)(Iterable)wdlMods.entrySet()) {
         sb.append("\n#### ").append((String)entry.getKey()).append("\n\n");

         try {
            sb.append(((ModInfo)entry.getValue()).getInfo());
         } catch (Exception e2) {
            sb.append("ERROR: ").append(e2).append('\n');

            for (StackTraceElement stackTraceElement : e2.getStackTrace()) {
               sb.append(stackTraceElement).append('\n');
            }
         }
      }

      sb.append("\n### STATE\n\n");
      sb.append("minecraft: ").append(mc).append('\n');
      sb.append("worldClient: ").append(worldClient).append('\n');
      sb.append("networkManager: ").append(networkManager).append('\n');
      sb.append("thePlayer: ").append(thePlayer).append('\n');
      sb.append("windowContainer: ").append(windowContainer).append('\n');
      sb.append("lastClickedBlock: ").append(lastClickedBlock).append('\n');
      sb.append("lastEntity: ").append(lastEntity).append('\n');
      sb.append("saveHandler: ").append(saveHandler).append('\n');
      sb.append("chunkLoader: ").append(chunkLoader).append('\n');
      sb.append("newTileEntities: ").append(newTileEntities).append('\n');
      sb.append("newEntities: ").append(newEntities).append('\n');
      sb.append("newMapDatas: ").append(newMapDatas).append('\n');
      sb.append("downloading: ").append(downloading).append('\n');
      sb.append("isMultiworld: ").append(isMultiworld).append('\n');
      sb.append("propsFound: ").append(propsFound).append('\n');
      sb.append("startOnChange: ").append(startOnChange).append('\n');
      sb.append("overrideLastModifiedCheck: ").append(overrideLastModifiedCheck).append('\n');
      sb.append("saving: ").append(saving).append('\n');
      sb.append("worldLoadingDeferred: ").append(worldLoadingDeferred).append('\n');
      sb.append("worldName: ").append(worldName).append('\n');
      sb.append("baseFolderName: ").append(baseFolderName).append('\n');
      sb.append("### CONNECTED SERVER\n\n");
      ServerListEntry currentServerData = Minecraft.getInstance().getCurrentServerEntry();
      if (currentServerData == null) {
         sb.append("No data\n");
      } else {
         sb.append("Name: ").append(currentServerData.name).append('\n');
         sb.append("IP: ").append(currentServerData.ip).append('\n');
      }

      sb.append("\n### PROPERTIES\n\n");
      sb.append("\n#### BASE\n\n");
      if (baseProps != null) {
         if (!baseProps.isEmpty()) {
            for (Entry entry2 : baseProps.entrySet()) {
               sb.append(entry2.getKey()).append(": ").append(entry2.getValue());
               sb.append('\n');
            }
         } else {
            sb.append("empty\n");
         }
      } else {
         sb.append("null\n");
      }

      sb.append("\n#### WORLD\n\n");
      if (worldProps != null) {
         if (!worldProps.isEmpty()) {
            for (Entry entry3 : worldProps.entrySet()) {
               sb.append(entry3.getKey()).append(": ").append(entry3.getValue());
               sb.append('\n');
            }
         } else {
            sb.append("empty\n");
         }
      } else {
         sb.append("null\n");
      }

      sb.append("\n#### DEFAULT\n\n");
      if (globalProps != null) {
         if (!globalProps.isEmpty()) {
            for (Entry entry4 : globalProps.entrySet()) {
               sb.append(entry4.getKey()).append(": ").append(entry4.getValue());
               sb.append('\n');
            }
         } else {
            sb.append("empty\n");
         }
      } else {
         sb.append("null\n");
      }

      return sb.toString();
   }

   public static void onSaveComplete() {
      mc.getWorldStorageSource().flush();
      saveHandler.forceSave();
      worldClient = null;
      worldLoadingDeferred = false;
      if (downloading) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.saveComplete.startingAgain", new Object[0]);
         loadWorld();
      } else {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.saveComplete.done", new Object[0]);
      }
   }

   public static boolean isSpigot() {
      return thePlayer != null && thePlayer.getServerBrand() != null ? thePlayer.getServerBrand().toLowerCase().contains("spigot") : false;
   }

   public static boolean loadWorld() {
      worldName = "";
      worldClient = mc.world;
      thePlayer = mc.player;
      windowContainer = thePlayer.menu;
      overrideLastModifiedCheck = false;
      Connection networkManager2 = thePlayer.networkHandler.getConnection();
      if (networkManager != networkManager2) {
         loadBaseProps();
         WDLMessages.onNewServer();
      }

      WDLPluginChannels.onWorldLoad();
      if (networkManager != networkManager2) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.differentServer", new Object[0]);
         networkManager = networkManager2;
         if (isSpigot()) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.spigot", new Object[]{thePlayer.getServerBrand()});
         } else {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.vanilla", new Object[]{thePlayer.getServerBrand()});
         }

         startOnChange = false;
         return true;
      } else {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.sameServer", new Object[0]);
         if (isSpigot()) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.spigot", new Object[]{thePlayer.getServerBrand()});
         } else {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.vanilla", new Object[]{thePlayer.getServerBrand()});
         }

         if (startOnChange) {
            startDownload();
         }

         return false;
      }
   }

   static {
      defaultProps.setProperty("ServerName", "");
      defaultProps.setProperty("WorldName", "");
      defaultProps.setProperty("LinkedWorlds", "");
      defaultProps.setProperty("Backup", "ZIP");
      defaultProps.setProperty("AllowCheats", "true");
      defaultProps.setProperty("GameType", "keep");
      defaultProps.setProperty("Time", "keep");
      defaultProps.setProperty("Weather", "keep");
      defaultProps.setProperty("MapFeatures", "false");
      defaultProps.setProperty("RandomSeed", "");
      defaultProps.setProperty("MapGenerator", "void");
      defaultProps.setProperty("GeneratorName", "flat");
      defaultProps.setProperty("GeneratorVersion", "0");
      defaultProps.setProperty("GeneratorOptions", ";0");
      defaultProps.setProperty("Spawn", "player");
      defaultProps.setProperty("SpawnX", "8");
      defaultProps.setProperty("SpawnY", "127");
      defaultProps.setProperty("SpawnZ", "8");
      defaultProps.setProperty("PlayerPos", "keep");
      defaultProps.setProperty("PlayerX", "8");
      defaultProps.setProperty("PlayerY", "127");
      defaultProps.setProperty("PlayerZ", "8");
      defaultProps.setProperty("PlayerHealth", "20");
      defaultProps.setProperty("PlayerFood", "20");
      defaultProps.setProperty("Messages.enableAll", "true");
      defaultProps.setProperty("Entity.TrackDistanceMode", "server");
      defaultProps.setProperty("Entity.FireworksRocketEntity.Enabled", "false");
      defaultProps.setProperty("Entity.EnderDragon.Enabled", "false");
      defaultProps.setProperty("Entity.WitherBoss.Enabled", "false");
      defaultProps.setProperty("Entity.PrimedTnt.Enabled", "false");
      defaultProps.setProperty("Entity.null.Enabled", "false");
      defaultProps.setProperty("EntityGroup.Other.Enabled", "true");
      defaultProps.setProperty("EntityGroup.Hostile.Enabled", "true");
      defaultProps.setProperty("EntityGroup.Passive.Enabled", "true");
      defaultProps.setProperty("LastSaved", "-1");
      defaultProps.setProperty("TutorialShown", "false");
      defaultProps.setProperty("UpdateMinecraftVersion", "client");
      defaultProps.setProperty("UpdateAllowBetas", "true");
      FileReader fileReader = null;

      try {
         fileReader = new FileReader(new File(mc.gameDir, "WorldDownloader.txt"));
         globalProps.load(fileReader);
      } catch (Exception e) {
         logger.debug("Failed to load global properties", e);
      } finally {
         if (fileReader != null) {
            try {
               fileReader.close();
            } catch (Exception e2) {
               logger.warn("Failed to close global properties reader", e2);
            }
         }
      }

      baseProps = new Properties(globalProps);
      worldProps = new Properties(baseProps);
   }
}
