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
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02949887;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_06229858;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_14807773;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_30731159;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43616774;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_68019318;
import net.minecraft.unmapped.C_68529003;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_94377999;
import net.minecraft.unmapped.C_95807626;
import net.minecraft.unmapped.C_97313606;
import net.minecraft.unmapped.C_99656780;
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
   public static C_34399650 worldClient;
   public static C_05587068 networkManager = null;
   public static C_57778754 thePlayer;
   public static C_46053237 windowContainer;
   public static C_32594356 lastClickedBlock;
   public static C_42232651 lastEntity;
   public static C_68019318 saveHandler;
   public static C_99656780 chunkLoader;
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

   public static void saveTileEntity(C_32594356 pos, C_40735137 tileEntity) {
      int n = pos.m_32364273() / 16;
      int n2 = pos.m_23514936() / 16;
      C_97313606 chunkCoordIntPair = new C_97313606(n, n2);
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
         globalProps.store(new FileWriter(new File(mc.f_25803373, "WorldDownloader.txt")), C_38554624.m_54126296("wdl.props.global.title", new Object[0]));
      } catch (Exception e) {
      }
   }

   public static void saveContainerItems(C_46053237 container, C_43616774 inventory, int n) {
      int size = container.f_84566804.size();
      int sizeInventory = inventory.m_54518913();
      int n2 = n;

      for (int i = 0; n2 < size && i < sizeInventory; n2++) {
         inventory.m_33431716(i, container.m_89372629(n2).m_96527510());
         i++;
      }
   }

   public static void cancelDownload() {
      if (downloading) {
         mc.m_98129977().m_05162239();
         saveHandler.m_69780808();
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
      } else {
         File file = new File(mc.f_25803373, "saves");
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
               } catch (Exception e) {
                  logger.warn("Failed to close world props reader for " + worldName, e);
               }
            }
         }

         return properties2;
      }
   }

   public static String getBaseFolderName() {
      return getServerName().replaceAll("\\W+", "_");
   }

   public static void saveWorldInfo(GuiWDLSaveProgress guiWDLSaveProgress, C_74087615 tag) {
      if (WDLPluginChannels.canDownloadAtAll()) {
         guiWDLSaveProgress.startMajorTask(
            C_38554624.m_54126296("wdl.saveProgress.worldMetadata.title", new Object[0]), 3 + WDLApi.getImplementingExtensions(IWorldInfoEditor.class).size()
         );
         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.savingWorld", new Object[0]);
         guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.worldMetadata.creatingNBT", new Object[0]), 1);
         worldClient.m_67440400().m_03665861(19133);
         C_74087615 tag2 = worldClient.m_67440400().m_19289848(tag);
         guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.worldMetadata.editingNBT", new Object[0]), 2);
         applyOverridesToWorldInfo(tag2);
         int n = 3;

         for (ModInfo modInfo : WDLApi.getImplementingExtensions(IWorldInfoEditor.class)) {
            guiWDLSaveProgress.setMinorTaskProgress(
               C_38554624.m_54126296("wdl.saveProgress.worldMetadata.extension", new Object[]{modInfo.getDisplayName()}), n
            );
            ((IWorldInfoEditor)modInfo.mod).editWorldInfo(worldClient, worldClient.m_67440400(), saveHandler, tag2);
            n++;
         }

         guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.worldMetadata.writingNBT", new Object[0]), n);
         File worldDirectory = saveHandler.m_52081685();
         C_74087615 tag3 = new C_74087615();
         tag3.m_21770494("Data", tag2);
         worldProps.setProperty("LastSaved", Long.toString(tag2.m_76179339("LastPlayed")));
         FileOutputStream fileOutputStream = null;

         try {
            File file = new File(worldDirectory, "level.dat_new");
            File file2 = new File(worldDirectory, "level.dat_old");
            File file3 = new File(worldDirectory, "level.dat");
            fileOutputStream = new FileOutputStream(file);
            C_08565163.m_39608025(tag3, fileOutputStream);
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
               } catch (IOException e) {
                  throw new RuntimeException(e);
               }
            }
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.worldSaved", new Object[0]);
      }
   }

   public static C_74087615 savePlayer(GuiWDLSaveProgress guiWDLSaveProgress) {
      if (!WDLPluginChannels.canDownloadAtAll()) {
         return new C_74087615();
      } else {
         guiWDLSaveProgress.startMajorTask(
            C_38554624.m_54126296("wdl.saveProgress.playerData.title", new Object[0]), 3 + WDLApi.getImplementingExtensions(IPlayerInfoEditor.class).size()
         );
         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.savingPlayer", new Object[0]);
         guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.playerData.creatingNBT", new Object[0]), 1);
         C_74087615 tag = new C_74087615();
         thePlayer.m_41340873(tag);
         guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.playerData.editingNBT", new Object[0]), 2);
         applyOverridesToPlayer(tag);
         int n = 3;

         for (ModInfo modInfo : WDLApi.getImplementingExtensions(IPlayerInfoEditor.class)) {
            guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.playerData.extension", new Object[]{modInfo.getDisplayName()}), n);
            ((IPlayerInfoEditor)modInfo.mod).editPlayerInfo(thePlayer, saveHandler, tag);
            n++;
         }

         guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.playerData.writingNBT", new Object[0]), n);
         FileOutputStream fileOutputStream = null;

         try {
            File file = new File(saveHandler.m_52081685(), "playerdata");
            File file2 = new File(file, thePlayer.m_90846921().toString() + ".dat.tmp");
            File file3 = new File(file, thePlayer.m_90846921().toString() + ".dat");
            fileOutputStream = new FileOutputStream(file2);
            C_08565163.m_39608025(tag, fileOutputStream);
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
               } catch (IOException e) {
                  throw new RuntimeException(e);
               }
            }
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.playerSaved", new Object[0]);
         return tag;
      }
   }

   public static void stopDownload() {
      if (downloading) {
         downloading = false;
         startOnChange = false;
         WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.downloadStopped", new Object[0]);
         startSaveThread();
      }
   }

   public static void applyOverridesToWorldInfo(C_74087615 tag) {
      String property = baseProps.getProperty("ServerName");
      String property2 = worldProps.getProperty("WorldName");
      if (property2.isEmpty()) {
         tag.m_91017064("LevelName", property);
      } else {
         tag.m_91017064("LevelName", property + " - " + property2);
      }

      if (worldProps.getProperty("AllowCheats").equals("true")) {
         tag.m_11270099("allowCommands", true);
      } else {
         tag.m_11270099("allowCommands", false);
      }

      String property3 = worldProps.getProperty("GameType");
      if (property3.equals("keep")) {
         if (thePlayer.f_77844715.f_63336874) {
            tag.m_20318863("GameType", 1);
         } else {
            tag.m_20318863("GameType", 0);
         }
      } else if (property3.equals("survival")) {
         tag.m_20318863("GameType", 0);
      } else if (property3.equals("creative")) {
         tag.m_20318863("GameType", 1);
      } else if (property3.equals("hardcore")) {
         tag.m_20318863("GameType", 0);
         tag.m_11270099("hardcore", true);
      }

      String property4 = worldProps.getProperty("Time");
      if (!property4.equals("keep")) {
         long l = Integer.parseInt(property4);
         tag.m_94086206("Time", l);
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

      tag.m_94086206("RandomSeed", l2);
      boolean flag = Boolean.parseBoolean(worldProps.getProperty("MapFeatures"));
      tag.m_11270099("MapFeatures", flag);
      String property6 = worldProps.getProperty("GeneratorName");
      tag.m_91017064("generatorName", property6);
      String property7 = worldProps.getProperty("GeneratorOptions");
      tag.m_91017064("generatorOptions", property7);
      int n = Integer.parseInt(worldProps.getProperty("GeneratorVersion"));
      tag.m_20318863("generatorVersion", n);
      String property8 = worldProps.getProperty("Weather");
      if (property8.equals("sunny")) {
         tag.m_11270099("raining", false);
         tag.m_20318863("rainTime", 0);
         tag.m_11270099("thundering", false);
         tag.m_20318863("thunderTime", 0);
      } else if (property8.equals("rain")) {
         tag.m_11270099("raining", true);
         tag.m_20318863("rainTime", 24000);
         tag.m_11270099("thundering", false);
         tag.m_20318863("thunderTime", 0);
      } else if (property8.equals("thunderstorm")) {
         tag.m_11270099("raining", true);
         tag.m_20318863("rainTime", 24000);
         tag.m_11270099("thundering", true);
         tag.m_20318863("thunderTime", 24000);
      }

      String property9 = worldProps.getProperty("Spawn");
      if (property9.equals("player")) {
         int n2 = C_45510667.m_80489169(thePlayer.f_78826675);
         int n3 = C_45510667.m_80489169(thePlayer.f_31030949);
         int n4 = C_45510667.m_80489169(thePlayer.f_97691941);
         tag.m_20318863("SpawnX", n2);
         tag.m_20318863("SpawnY", n3);
         tag.m_20318863("SpawnZ", n4);
         tag.m_11270099("initialized", true);
      } else if (property9.equals("xyz")) {
         int n5 = Integer.parseInt(worldProps.getProperty("SpawnX"));
         int n6 = Integer.parseInt(worldProps.getProperty("SpawnY"));
         int n7 = Integer.parseInt(worldProps.getProperty("SpawnZ"));
         tag.m_20318863("SpawnX", n5);
         tag.m_20318863("SpawnY", n6);
         tag.m_20318863("SpawnZ", n7);
         tag.m_11270099("initialized", true);
      }
   }

   public static String getServerName() {
      try {
         if (mc.m_73689431() != null) {
            String serverName = mc.m_73689431().f_20279990;
            if (serverName.equals(C_38554624.m_54126296("selectServer.defaultName", new Object[0]))) {
               serverName = mc.m_73689431().f_01631523;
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

   public static void saveInventoryFields(C_43616774 inventory, C_43616774 inventory2) {
      for (int i = 0; i < inventory.m_41195936(); i++) {
         inventory2.m_98302683(i, inventory.m_05230056(i));
      }
   }

   public static void saveProps(String str, Properties properties) {
      File file = new File(mc.f_25803373, "saves");
      if (str.length() > 0) {
         String worldFolderName = getWorldFolderName(str);
         File file2 = new File(file, worldFolderName);
         file2.mkdirs();

         try {
            properties.store(new FileWriter(new File(file2, "WorldDownloader.txt")), C_38554624.m_54126296("wdl.props.world.title", new Object[0]));
         } catch (Exception e) {
         }
      } else if (!isMultiworld) {
         baseProps.putAll(properties);
      }

      File file3 = new File(file, baseFolderName);
      file3.mkdirs();

      try {
         baseProps.store(new FileWriter(new File(file3, "WorldDownloader.txt")), C_38554624.m_54126296("wdl.props.base.title", new Object[0]));
      } catch (Exception e) {
      }

      saveGlobalProps();
   }

   public static String getFullMinecraftVersion() {
      String minecraftVersion = getMinecraftVersion();
      String version = Minecraft.m_20213497().m_20759614();
      String clientModName = ClientBrandRetriever.getClientModName();
      return String.format("Minecraft %s (%s/%s)", minecraftVersion, version, clientModName);
   }

   public static void saveEverything() throws Exception {
      if (!WDLPluginChannels.canDownloadAtAll()) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ERROR, "wdl.messages.generalError.forbidden", new Object[0]);
      } else {
         WorldBackupType worldBackupType = WorldBackupType.match(baseProps.getProperty("Backup", "ZIP"));
         GuiWDLSaveProgress guiWDLSaveProgress = new GuiWDLSaveProgress(
            C_38554624.m_54126296("wdl.saveProgress.title", new Object[0]),
            (worldBackupType != WorldBackupType.NONE ? 6 : 5) + WDLApi.getImplementingExtensions(ISaveListener.class).size()
         );
         mc.m_78135006(new DisplaySaveProgressTask(guiWDLSaveProgress));
         saveProps();

         try {
            saveHandler.m_34534721();
         } catch (C_14807773 value) {
            throw new RuntimeException("WorldDownloader: Couldn't get session lock for saving the world!", value);
         }

         saveWorldInfo(guiWDLSaveProgress, savePlayer(guiWDLSaveProgress));
         saveMapData(guiWDLSaveProgress);
         saveChunks(guiWDLSaveProgress);
         saveProps();

         for (ModInfo modInfo : WDLApi.getImplementingExtensions(ISaveListener.class)) {
            guiWDLSaveProgress.startMajorTask(C_38554624.m_54126296("wdl.saveProgress.extension.title", new Object[]{modInfo.getDisplayName()}), 1);
            ((ISaveListener)modInfo.mod).afterChunksSaved(saveHandler.m_52081685());
         }

         try {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.flushingIO", new Object[0]);
            guiWDLSaveProgress.startMajorTask(C_38554624.m_54126296("wdl.saveProgress.flushingIO.title", new Object[0]), 1);
            guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.flushingIO.subtitle", new Object[0]), 1);
            C_68529003.m_44355827().m_27311198();
         } catch (Exception e) {
            throw new RuntimeException("Threw exception waiting for asynchronous IO to finish. Hmmm.", e);
         }

         if (worldBackupType != WorldBackupType.NONE) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.backingUp", new Object[0]);
            guiWDLSaveProgress.startMajorTask(worldBackupType.getTitle(), 1);
            guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.backingUp.preparing", new Object[0]), 1);

            try {
               WorldBackup.backupWorld(saveHandler.m_52081685(), getWorldFolderName(worldName), worldBackupType, guiWDLSaveProgress);
            } catch (IOException e) {
               WDLMessages.chatMessageTranslated(WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToBackUp", new Object[0]);
            }
         }

         guiWDLSaveProgress.setDoneWorking();
      }
   }

   public static void saveChunk(C_14917579 chunk) {
      if (WDLPluginChannels.canDownloadAtAll() && WDLPluginChannels.canSaveChunk(chunk)) {
         chunk.m_65351915(true);

         try {
            chunkLoader.m_65663774(worldClient, chunk);
         } catch (Exception e) {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToSaveChunk", new Object[]{chunk.f_61945954, chunk.f_46577147, e}
            );
         }
      }
   }

   public static String getMinecraftVersion() {
      Map sessionInfo = Minecraft.m_20467127();
      return sessionInfo.containsKey("X-Minecraft-Version") ? (String)sessionInfo.get("X-Minecraft-Version") : "1.8.9";
   }

   public static void loadBaseProps() {
      baseFolderName = getBaseFolderName();
      baseProps = new Properties(globalProps);
      FileReader fileReader = null;

      try {
         File file = new File(mc.f_25803373, "saves");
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
            } catch (Exception e) {
               logger.warn("Failed to close base properties reader", e);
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
         List list = (List)ReflectionUtils.stealAndGetField((C_30731159)worldClient.m_42764957(), List.class);
         guiWDLSaveProgress.startMajorTask(C_38554624.m_54126296("wdl.saveProgress.chunk.title", new Object[0]), list.size());

         for (int i = 0; i < list.size(); i++) {
            C_14917579 chunk = (C_14917579)list.get(i);
            if (chunk != null && WDLPluginChannels.canSaveChunk(chunk)) {
               guiWDLSaveProgress.setMinorTaskProgress(
                  C_38554624.m_54126296("wdl.saveProgress.chunk.saving", new Object[]{chunk.f_61945954, chunk.f_46577147}), i
               );
               saveChunk(chunk);
            }
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.chunksSaved", new Object[0]);
      }
   }

   public static void crashed(Throwable t, String str) {
      C_95807626 crashReport;
      if (t instanceof C_94377999) {
         C_95807626 crashReport2 = ((C_94377999)t).m_32273758();
         crashReport = C_95807626.m_88527793(crashReport2.m_85844861(), str + " (" + crashReport2.m_22384225() + ")");

         try {
            List list = (List)ReflectionUtils.stealAndGetField(crashReport2, List.class);
            ((List)ReflectionUtils.stealAndGetField(crashReport, List.class)).addAll(list);
         } catch (Exception e) {
            crashReport.m_56707617("An exception occured while trying to copy the origional categories.").m_95797723(":(", e);
         }
      } else {
         crashReport = C_95807626.m_88527793(t, str);
      }

      mc.m_90231421(crashReport);
   }

   public static void saveProps() {
      saveProps(worldName, worldProps);
   }

   public static void startDownload() {
      worldClient = mc.f_26407825;
      if (WDLPluginChannels.canDownloadAtAll()) {
         if (isMultiworld && worldName.isEmpty()) {
            mc.m_52715402(
               new GuiWDLMultiworldSelect(
                  C_38554624.m_54126296("wdl.gui.multiworldSelect.title.startDownload", new Object[0]), new StartDownloadMultiworldSelectCallback()
               )
            );
         } else {
            if (propsFound) {
               worldProps = loadWorldProps(worldName);
               saveHandler = (C_68019318)mc.m_98129977().m_46878601(getWorldFolderName(worldName), true);
               FileInputStream fileInputStream = null;

               try {
                  long l = Long.parseLong(worldProps.getProperty("LastSaved", "-1"));
                  fileInputStream = new FileInputStream(new File(saveHandler.m_52081685(), "level.dat"));
                  long l2 = C_08565163.m_38706312(fileInputStream).m_81819352("Data").m_76179339("LastPlayed");
                  if (!overrideLastModifiedCheck && l2 > l) {
                     mc.m_52715402(new GuiWDLOverwriteChanges(l, l2));
                     return;
                  }
               } catch (Exception e) {
                  logger.warn(
                     "Error while checking if the map has been played andneeds to be backed up (this is normal if this world has not been saved before): ",
                     e
                  );
               } finally {
                  if (fileInputStream != null) {
                     try {
                        fileInputStream.close();
                     } catch (Exception e) {
                        e.printStackTrace();
                     }
                  }
               }

               C_85740840 screen = (C_85740840)null;
               mc.m_52715402(screen);
               mc.m_57091929();
               chunkLoader = WDLChunkLoader.create(saveHandler, worldClient.f_00524883);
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

            mc.m_52715402(new GuiWDLMultiworld(new StartDownloadMultiworldCallback()));
         }
      }
   }

   public static void saveMapData(GuiWDLSaveProgress guiWDLSaveProgress) {
      if (WDLPluginChannels.canSaveMaps()) {
         File file = new File(saveHandler.m_52081685(), "data");
         file.mkdirs();
         guiWDLSaveProgress.startMajorTask(C_38554624.m_54126296("wdl.saveProgress.map.title", new Object[0]), newMapDatas.size());
         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.savingMapItemData", new Object[0]);
         int n = 0;

         for (Entry entry : (Iterable<Entry>)newMapDatas.entrySet()) {
            guiWDLSaveProgress.setMinorTaskProgress(C_38554624.m_54126296("wdl.saveProgress.map.saving", (Object[])entry.getKey()), ++n);
            File file2 = new File(file, "map_" + entry.getKey() + ".dat");
            C_74087615 tag = new C_74087615();
            C_74087615 tag2 = new C_74087615();
            ((C_88220120)entry.getValue()).m_21155264(tag2);
            tag.m_21770494("data", tag2);

            try {
               C_08565163.m_39608025(tag, new FileOutputStream(file2));
            } catch (IOException e) {
               throw new RuntimeException("WDL: Exception while writing map data for map " + entry.getKey() + "!", e);
            }
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.SAVING, "wdl.messages.saving.mapItemDataSaved", new Object[0]);
      }
   }

   public static void applyOverridesToPlayer(C_74087615 tag) {
      String property = worldProps.getProperty("PlayerHealth");
      if (!property.equals("keep")) {
         short s = Short.parseShort(property);
         tag.m_98335007("Health", s);
      }

      String property2 = worldProps.getProperty("PlayerFood");
      if (!property2.equals("keep")) {
         int n = Integer.parseInt(property2);
         tag.m_20318863("foodLevel", n);
         tag.m_20318863("foodTickTimer", 0);
         if (n == 20) {
            tag.m_72136054("foodSaturationLevel", 5.0F);
         } else {
            tag.m_72136054("foodSaturationLevel", 0.0F);
         }

         tag.m_72136054("foodExhaustionLevel", 0.0F);
      }

      if (worldProps.getProperty("PlayerPos").equals("xyz")) {
         int n2 = Integer.parseInt(worldProps.getProperty("PlayerX"));
         int n3 = Integer.parseInt(worldProps.getProperty("PlayerY"));
         int n4 = Integer.parseInt(worldProps.getProperty("PlayerZ"));
         C_79370641 tagList = new C_79370641();
         tagList.m_43125067(new C_06229858(n2 + 0.5));
         tagList.m_43125067(new C_06229858(n3 + 0.621));
         tagList.m_43125067(new C_06229858(n4 + 0.5));
         tag.m_21770494("Pos", tagList);
         C_79370641 tagList2 = new C_79370641();
         tagList2.m_43125067(new C_06229858(0.0));
         tagList2.m_43125067(new C_06229858(-1.0E-4));
         tagList2.m_43125067(new C_06229858(0.0));
         tag.m_21770494("Motion", tagList2);
         C_79370641 tagList3 = new C_79370641();
         tagList3.m_43125067(new C_02949887(0.0F));
         tagList3.m_43125067(new C_02949887(0.0F));
         tag.m_21770494("Rotation", tagList3);
      }

      if (thePlayer.f_77844715.f_77637162) {
         tag.m_81819352("abilities").m_11270099("flying", true);
      }
   }

   public static String getDebugInfo() {
      StringBuilder sb = new StringBuilder();
      sb.append("### CORE INFO\n\n");
      sb.append("WDL version: ").append("1.8.9a-beta2").append('\n');
      sb.append("Launched version: ").append(Minecraft.m_20213497().m_20759614()).append('\n');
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

      for (Entry entry : (Iterable<Entry>)wdlMods.entrySet()) {
         sb.append("\n#### ").append((String)entry.getKey()).append("\n\n");

         try {
            sb.append(((ModInfo)entry.getValue()).getInfo());
         } catch (Exception e) {
            sb.append("ERROR: ").append(e).append('\n');

            for (StackTraceElement stackTraceElement : e.getStackTrace()) {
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
      C_91543234 currentServerData = Minecraft.m_20213497().m_73689431();
      if (currentServerData == null) {
         sb.append("No data\n");
      } else {
         sb.append("Name: ").append(currentServerData.f_20279990).append('\n');
         sb.append("IP: ").append(currentServerData.f_01631523).append('\n');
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
      mc.m_98129977().m_05162239();
      saveHandler.m_69780808();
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
      return thePlayer != null && thePlayer.m_91382817() != null ? thePlayer.m_91382817().toLowerCase().contains("spigot") : false;
   }

   public static boolean loadWorld() {
      worldName = "";
      worldClient = mc.f_26407825;
      thePlayer = mc.f_28396371;
      windowContainer = thePlayer.f_25936683;
      overrideLastModifiedCheck = false;
      C_05587068 networkManager2 = thePlayer.f_92520382.m_35397109();
      if (networkManager != networkManager2) {
         loadBaseProps();
         WDLMessages.onNewServer();
      }

      WDLPluginChannels.onWorldLoad();
      if (networkManager != networkManager2) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.differentServer", new Object[0]);
         networkManager = networkManager2;
         if (isSpigot()) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.spigot", new Object[]{thePlayer.m_91382817()});
         } else {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.vanilla", new Object[]{thePlayer.m_91382817()});
         }

         startOnChange = false;
         return true;
      } else {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.sameServer", new Object[0]);
         if (isSpigot()) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.spigot", new Object[]{thePlayer.m_91382817()});
         } else {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_WORLD_LOAD, "wdl.messages.onWorldLoad.vanilla", new Object[]{thePlayer.m_91382817()});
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
         fileReader = new FileReader(new File(mc.f_25803373, "WorldDownloader.txt"));
         globalProps.load(fileReader);
      } catch (Exception e) {
         logger.debug("Failed to load global properties", e);
      } finally {
         if (fileReader != null) {
            try {
               fileReader.close();
            } catch (Exception e) {
               logger.warn("Failed to close global properties reader", e);
            }
         }
      }

      baseProps = new Properties(globalProps);
      worldProps = new Properties(baseProps);
   }
}
