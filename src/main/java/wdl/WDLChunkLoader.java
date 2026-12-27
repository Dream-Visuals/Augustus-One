package wdl;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.unmapped.C_06250119;
import net.minecraft.unmapped.C_08565163;
import net.minecraft.unmapped.C_08783725;
import net.minecraft.unmapped.C_14807773;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_24410359;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_49271388;
import net.minecraft.unmapped.C_54163610;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_57247398;
import net.minecraft.unmapped.C_59053975;
import net.minecraft.unmapped.C_62418920;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66617355;
import net.minecraft.unmapped.C_68019318;
import net.minecraft.unmapped.C_71226614;
import net.minecraft.unmapped.C_71405804;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_75648698;
import net.minecraft.unmapped.C_79298269;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_83152105;
import net.minecraft.unmapped.C_87593838;
import net.minecraft.unmapped.C_90532916;
import net.minecraft.unmapped.C_61027059.C_95179189;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wdl.api.IEntityEditor;
import wdl.api.ITileEntityEditor;
import wdl.api.ITileEntityImportationIdentifier;
import wdl.api.ModInfo;
import wdl.api.TileEntityCreationMode;
import wdl.api.WDLApi;

public class WDLChunkLoader extends C_87593838 {
   private static Logger logger = LogManager.getLogger();
   private final File chunkSaveLocation2;

   public static WDLChunkLoader create(C_68019318 saveHandler, C_90532916 worldProvider) {
      return new WDLChunkLoader(getWorldSaveFolder(saveHandler, worldProvider));
   }

   private static File getWorldSaveFolder(C_68019318 saveHandler, C_90532916 worldProvider) {
      File worldDirectory = saveHandler.m_52081685();
      if (worldProvider instanceof C_49271388) {
         File file = new File(worldDirectory, "DIM-1");
         file.mkdirs();
         return file;
      } else if (worldProvider instanceof C_08783725) {
         File file2 = new File(worldDirectory, "DIM1");
         file2.mkdirs();
         return file2;
      } else {
         return worldDirectory;
      }
   }

   public static void editTileEntity(C_32594356 pos, C_74087615 tag, TileEntityCreationMode tileEntityCreationMode) {
      for (ModInfo modInfo : WDLApi.getImplementingExtensions(ITileEntityEditor.class)) {
         try {
            if (((ITileEntityEditor)modInfo.mod).shouldEdit(pos, tag, tileEntityCreationMode)) {
               ((ITileEntityEditor)modInfo.mod).editTileEntity(pos, tag, tileEntityCreationMode);
               WDLMessages.chatMessageTranslated(
                  WDLMessageTypes.LOAD_TILE_ENTITY, "wdl.messages.tileEntity.edited", new Object[]{pos, modInfo.getDisplayName()}
               );
            }
         } catch (Exception e) {
            throw new RuntimeException(
               "Failed to edit tile entity at "
                  + pos
                  + " with extension "
                  + modInfo
                  + "; NBT is now "
                  + tag
                  + " (this may be the initial value, an edited value, or a partially edited value)",
               e
            );
         }
      }
   }

   public WDLChunkLoader(File file) {
      super(file);
      this.chunkSaveLocation2 = file;
   }

   private C_74087615 saveChunkToNBT(C_14917579 chunk, C_64041439 world) {
      C_74087615 tag = new C_74087615();
      tag.m_41884431("V", (byte)1);
      tag.m_20318863("xPos", chunk.f_61945954);
      tag.m_20318863("zPos", chunk.f_46577147);
      tag.m_94086206("LastUpdate", world.m_13949261());
      tag.m_91884657("HeightMap", chunk.m_26512460());
      tag.m_11270099("TerrainPopulated", chunk.m_39619905());
      tag.m_11270099("LightPopulated", chunk.m_90894135());
      tag.m_94086206("InhabitedTime", chunk.m_90691793());
      C_56057114[] blockStorageArray = chunk.m_38475086();
      C_79370641 tagList = new C_79370641();
      boolean flag = !world.f_00524883.m_24546655();

      for (C_56057114 extendedBlockStorage : blockStorageArray) {
         if (extendedBlockStorage != null) {
            C_74087615 tag2 = new C_74087615();
            tag2.m_41884431("Y", (byte)(extendedBlockStorage.m_14143953() >> 4 & 0xFF));
            byte[] bytes = new byte[extendedBlockStorage.m_62107772().length];
            C_66617355 nibbleArray = new C_66617355();
            C_66617355 nibbleArray2 = null;

            for (int i = 0; i < extendedBlockStorage.m_62107772().length; i++) {
               char ch = extendedBlockStorage.m_62107772()[i];
               int n = i & 15;
               int n2 = i >> 8 & 15;
               int n3 = i >> 4 & 15;
               if (ch >> '\f' != 0) {
                  if (nibbleArray2 == null) {
                     nibbleArray2 = new C_66617355();
                  }

                  nibbleArray2.m_21403103(n, n2, n3, ch >> '\f');
               }

               bytes[i] = (byte)(ch >> 4 & 0xFF);
               nibbleArray.m_21403103(n, n2, n3, ch & 15);
            }

            tag2.m_06603839("Blocks", bytes);
            tag2.m_06603839("Data", nibbleArray.m_83649283());
            if (nibbleArray2 != null) {
               tag2.m_06603839("Add", nibbleArray2.m_83649283());
            }

            tag2.m_06603839("BlockLight", extendedBlockStorage.m_43392600().m_83649283());
            if (flag) {
               tag2.m_06603839("SkyLight", extendedBlockStorage.m_00079949().m_83649283());
            } else {
               tag2.m_06603839("SkyLight", new byte[extendedBlockStorage.m_43392600().m_83649283().length]);
            }

            tagList.m_43125067(tag2);
         }
      }

      tag.m_21770494("Sections", tagList);
      tag.m_06603839("Biomes", chunk.m_17523919());
      chunk.m_08749509(false);
      C_79370641 entityList = this.getEntityList(chunk);
      tag.m_21770494("Entities", entityList);
      C_79370641 tileEntityList = this.getTileEntityList(chunk);
      tag.m_21770494("TileEntities", tileEntityList);
      List<C_71226614> pendingBlockUpdates = world.m_89416657(chunk, false);
      if (pendingBlockUpdates != null) {
         long totalWorldTime = world.m_13949261();
         C_79370641 tagList2 = new C_79370641();

         for (C_71226614 nextTickListEntry : pendingBlockUpdates) {
            C_74087615 tag3 = new C_74087615();
            C_22168528 nameForObject = (C_22168528)C_81592558.f_83036452.m_55287479(nextTickListEntry.m_41942209());
            tag3.m_91017064("i", nameForObject == null ? "" : nameForObject.toString());
            tag3.m_20318863("x", nextTickListEntry.f_05684558.m_32364273());
            tag3.m_20318863("y", nextTickListEntry.f_05684558.m_62825721());
            tag3.m_20318863("z", nextTickListEntry.f_05684558.m_23514936());
            tag3.m_20318863("t", (int)(nextTickListEntry.f_98309471 - totalWorldTime));
            tag3.m_20318863("p", nextTickListEntry.f_76112154);
            tagList2.m_43125067(tag3);
         }

         tag.m_21770494("TileTicks", tagList2);
      }

      return tag;
   }

   public Map getOldTileEntities(C_14917579 chunk) {
      DataInputStream in = null;
      HashMap map = new HashMap();

      HashMap hashMap;
      try {
         in = C_59053975.m_25811662(this.chunkSaveLocation2, chunk.f_61945954, chunk.f_46577147);
         if (in == null) {
            return map;
         }

         C_79370641 tagList = C_08565163.m_07155133(in).m_81819352("Level").m_95654166("TileEntities", 10);
         if (tagList != null) {
            for (int i = 0; i < tagList.m_89439680(); i++) {
               C_74087615 compoundTagAt = tagList.m_41419071(i);
               String string = compoundTagAt.m_47517355("id");
               C_32594356 pos = new C_32594356(compoundTagAt.m_35587574("x"), compoundTagAt.m_35587574("y"), compoundTagAt.m_35587574("z"));
               if (this.shouldImportTileEntity(string, pos, chunk.m_16393782(pos), compoundTagAt, chunk)) {
                  map.put(pos, compoundTagAt);
               } else {
                  WDLMessages.chatMessageTranslated(WDLMessageTypes.LOAD_TILE_ENTITY, "wdl.messages.tileEntity.notImporting", new Object[]{string, pos});
               }
            }
         }

         hashMap = map;
      } catch (Exception e) {
         WDLMessages.chatMessageTranslated(
            WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToImportTE", new Object[]{chunk.f_61945954, chunk.f_46577147, e}
         );
         return map;
      } finally {
         if (in != null) {
            try {
               in.close();
            } catch (Exception e) {
               throw new RuntimeException(e);
            }
         }
      }

      return hashMap;
   }

   public static boolean shouldSaveEntity(C_42232651 entity) {
      if (entity instanceof C_40996800) {
         return false;
      } else if (!EntityUtils.isEntityEnabled2(entity)) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.REMOVE_ENTITY, "wdl.messages.removeEntity.notSavingUserPreference", new Object[]{entity});
         return false;
      } else {
         return true;
      }
   }

   public C_79370641 getTileEntityList(C_14917579 chunk) {
      C_79370641 tagList = new C_79370641();
      if (!WDLPluginChannels.canSaveTileEntities(chunk)) {
         return tagList;
      } else {
         Map tileEntityMap = chunk.m_00617234();
         Map oldTileEntities = this.getOldTileEntities(chunk);
         Map map = (Map)WDL.newTileEntities.get(chunk.m_63368859());
         if (map == null) {
            map = new HashMap();
         }

         HashSet<C_32594356> set = new HashSet();
         set.addAll(tileEntityMap.keySet());
         set.addAll(oldTileEntities.keySet());
         set.addAll(map.keySet());

         for (C_32594356 pos : set) {
            if (map.containsKey(pos)) {
               C_74087615 tag = new C_74087615();
               C_40735137 tileEntity = (C_40735137)map.get(pos);

               try {
                  tileEntity.m_55164141(tag);
               } catch (Exception e) {
                  WDLMessages.chatMessageTranslated(
                     WDLMessageTypes.ERROR,
                     "wdl.messages.generalError.failedToSaveTE",
                     new Object[]{tileEntity, pos, chunk.f_61945954, chunk.f_46577147, e}
                  );
                  logger.warn("Compound: " + tag);
                  continue;
               }

               String str = tag.m_47517355("id") + " (" + tileEntity.getClass().getCanonicalName() + ")";
               WDLMessages.chatMessageTranslated(WDLMessageTypes.LOAD_TILE_ENTITY, "wdl.messages.tileEntity.usingNew", new Object[]{str, pos});
               editTileEntity(pos, tag, TileEntityCreationMode.NEW);
               tagList.m_43125067(tag);
            } else if (oldTileEntities.containsKey(pos)) {
               C_74087615 tag2 = (C_74087615)oldTileEntities.get(pos);
               String string = tag2.m_47517355("id");
               WDLMessages.chatMessageTranslated(WDLMessageTypes.LOAD_TILE_ENTITY, "wdl.messages.tileEntity.usingOld", new Object[]{string, pos});
               editTileEntity(pos, tag2, TileEntityCreationMode.IMPORTED);
               tagList.m_43125067(tag2);
            } else if (tileEntityMap.containsKey(pos)) {
               C_40735137 tileEntity2 = (C_40735137)tileEntityMap.get(pos);
               C_74087615 tag3 = new C_74087615();

               try {
                  tileEntity2.m_55164141(tag3);
               } catch (Exception e) {
                  WDLMessages.chatMessageTranslated(
                     WDLMessageTypes.ERROR,
                     "wdl.messages.generalError.failedToSaveTE",
                     new Object[]{tileEntity2, pos, chunk.f_61945954, chunk.f_46577147, e}
                  );
                  logger.warn("Compound: " + tag3);
                  continue;
               }

               editTileEntity(pos, tag3, TileEntityCreationMode.EXISTING);
               tagList.m_43125067(tag3);
            }
         }

         return tagList;
      }
   }

   public C_79370641 getEntityList(C_14917579 chunk) {
      C_79370641 tagList = new C_79370641();
      if (!WDLPluginChannels.canSaveEntities(chunk)) {
         return tagList;
      } else {
         ArrayList<C_42232651> list = new ArrayList();

         for (C_24410359 classInheritanceMultiMap : chunk.m_47288479()) {
            list.addAll(classInheritanceMultiMap);
         }

         for (C_42232651 entity : (Iterable<C_42232651>)WDL.newEntities.get(chunk.m_63368859())) {
            entity.f_42219270 = false;
            list.add(entity);
         }

         for (C_42232651 entity2 : list) {
            if (entity2 == null) {
               logger.warn("[WDL] Null entity in chunk at " + chunk.m_63368859());
            } else if (shouldSaveEntity(entity2)) {
               for (ModInfo modInfo : WDLApi.getImplementingExtensions(IEntityEditor.class)) {
                  try {
                     if (((IEntityEditor)modInfo.mod).shouldEdit(entity2)) {
                        ((IEntityEditor)modInfo.mod).editEntity(entity2);
                     }
                  } catch (Exception e) {
                     throw new RuntimeException(
                        "Failed to edit entity " + entity2 + " for chunk at " + chunk.m_63368859() + " with extension " + modInfo, e
                     );
                  }
               }

               C_74087615 tag = new C_74087615();

               try {
                  if (entity2.m_51611787(tag)) {
                     chunk.m_08749509(true);
                     tagList.m_43125067(tag);
                  }
               } catch (Exception e) {
                  WDLMessages.chatMessageTranslated(
                     WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToSaveEntity", new Object[]{entity2, chunk.f_61945954, chunk.f_46577147, e}
                  );
                  logger.warn("Compound: " + tag);
                  logger.warn("Entity metadata dump:");

                  try {
                     List<C_95179189> allWatched = entity2.m_82885919().m_64545226();
                     if (allWatched == null) {
                        logger.warn("No entries (getAllWatched() returned null)");
                     } else {
                        logger.warn(allWatched);

                        for (C_95179189 watchableObject : allWatched) {
                           if (watchableObject != null) {
                              logger.warn(
                                 "WatchableObject [getDataValueId()="
                                    + watchableObject.m_34487317()
                                    + ", getObject()="
                                    + watchableObject.m_25249027()
                                    + ", getObjectType()="
                                    + watchableObject.m_89539409()
                                    + ", isWatched()="
                                    + watchableObject.m_39370854()
                                    + "]"
                              );
                           }
                        }
                     }
                  } catch (Exception e2) {
                     logger.warn("Failed to complete dump: ", e2);
                  }

                  logger.warn("End entity metadata dump");
               }
            }
         }

         return tagList;
      }
   }

   public boolean shouldImportTileEntity(String str, C_32594356 pos, C_81592558 block, C_74087615 tag, C_14917579 chunk) {
      if (block instanceof C_57247398 && str.equals("Chest")) {
         return true;
      } else if (block instanceof C_75648698 && str.equals("Trap")) {
         return true;
      } else if (block instanceof C_54163610 && str.equals("Dropper")) {
         return true;
      } else if (block instanceof C_83152105 && str.equals("Furnace")) {
         return true;
      } else if (block instanceof C_62418920 && str.equals("Music")) {
         return true;
      } else if (block instanceof C_71405804 && str.equals("Cauldron")) {
         return true;
      } else if (block instanceof C_06250119 && str.equals("Hopper")) {
         return true;
      } else if (block instanceof C_79298269 && str.equals("Beacon")) {
         return true;
      } else {
         for (ModInfo modInfo : WDLApi.getImplementingExtensions(ITileEntityImportationIdentifier.class)) {
            if (((ITileEntityImportationIdentifier)modInfo.mod).shouldImportTileEntity(str, pos, block, tag, chunk)) {
               return true;
            }
         }

         return false;
      }
   }

   public void m_65663774(C_64041439 world, C_14917579 chunk) throws C_14807773, IOException {
      world.m_75538572();
      C_74087615 tag = this.saveChunkToNBT(chunk, world);
      C_74087615 tag2 = new C_74087615();
      tag2.m_21770494("Level", tag);
      this.m_17469348(chunk.m_63368859(), tag2);
   }
}
