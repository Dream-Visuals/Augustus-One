package wdl;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_02577590;
import net.minecraft.unmapped.C_04419417;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_23084473;
import net.minecraft.unmapped.C_27154081;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43616774;
import net.minecraft.unmapped.C_44722841;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_48121078;
import net.minecraft.unmapped.C_49356631;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_51405651;
import net.minecraft.unmapped.C_53060402;
import net.minecraft.unmapped.C_53504297;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56964626;
import net.minecraft.unmapped.C_60400654;
import net.minecraft.unmapped.C_63102660;
import net.minecraft.unmapped.C_64256396;
import net.minecraft.unmapped.C_74717501;
import net.minecraft.unmapped.C_76093612;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_84191846;
import net.minecraft.unmapped.C_85546361;
import net.minecraft.unmapped.C_86293685;
import net.minecraft.unmapped.C_86654682;
import net.minecraft.unmapped.C_87535732;
import net.minecraft.unmapped.C_88220120;
import net.minecraft.unmapped.C_91643673;
import net.minecraft.unmapped.C_92307791;
import net.minecraft.unmapped.C_94280636;
import net.minecraft.unmapped.C_97313606;
import net.minecraft.unmapped.C_24654288.C_25850426;
import wdl.api.IWorldLoadListener;
import wdl.api.ModInfo;
import wdl.api.WDLApi;

public class WDLEvents {
   private static final C_27154081 profiler = Minecraft.m_20213497().f_40149437;

   public static void onItemGuiOpened() {
      if (WDL.downloading && WDL.mc.f_81460813 != null) {
         if (WDL.mc.f_81460813.f_92820457 == C_25850426.f_19478796) {
            WDL.lastEntity = WDL.mc.f_81460813.f_38514196;
         } else {
            WDL.lastEntity = null;
            WDL.lastClickedBlock = WDL.mc.f_81460813.m_76126067();
         }
      }
   }

   public static void onChatMessage(String str) {
      if (WDL.downloading && str.startsWith("Seed: ")) {
         String str2 = str.substring(6);
         WDL.worldProps.setProperty("RandomSeed", str2);
         if (WDL.worldProps.getProperty("MapGenerator", "void").equals("void")) {
            WDL.worldProps.setProperty("MapGenerator", "default");
            WDL.worldProps.setProperty("GeneratorName", "default");
            WDL.worldProps.setProperty("GeneratorVersion", "1");
            WDL.worldProps.setProperty("GeneratorOptions", "");
            WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.seedAndGenSet", new Object[]{str2});
         } else {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.seedSet", new Object[]{str2});
         }
      }
   }

   public static void onChunkNoLongerNeeded(C_14917579 chunk) {
      if (WDL.downloading && chunk != null) {
         if (WDLPluginChannels.canSaveChunk(chunk)) {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.ON_CHUNK_NO_LONGER_NEEDED, "wdl.messages.onChunkNoLongerNeeded.saved", new Object[]{chunk.f_61945954, chunk.f_46577147}
            );
            WDL.saveChunk(chunk);
         } else {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.ON_CHUNK_NO_LONGER_NEEDED, "wdl.messages.onChunkNoLongerNeeded.didNotSave", new Object[]{chunk.f_61945954, chunk.f_46577147}
            );
         }
      }
   }

   public static boolean onItemGuiClosed() {
      if (!WDL.downloading) {
         return true;
      } else {
         String str = "";
         if (WDL.thePlayer.f_03824457 != null && WDL.thePlayer.f_03824457 instanceof C_44722841 && WDL.windowContainer instanceof C_23084473) {
            C_44722841 entityHorse = (C_44722841)ReflectionUtils.stealAndGetField(WDL.windowContainer, C_44722841.class);
            if (entityHorse == WDL.thePlayer.f_03824457) {
               if (!WDLPluginChannels.canSaveEntities(entityHorse.f_04365121, entityHorse.f_49167582)) {
                  WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.cannotSaveEntities", new Object[0]);
                  return true;
               }

               C_44722841 ridingEntity = (C_44722841)WDL.thePlayer.f_03824457;
               C_91643673 animalChest = new C_91643673(
                  "HorseChest", !ridingEntity.m_75141225() || ridingEntity.m_24899657() != 1 && ridingEntity.m_24899657() != 2 ? 2 : 17
               );
               animalChest.m_27152804(ridingEntity.m_98997855());
               WDL.saveContainerItems(WDL.windowContainer, animalChest, 0);
               animalChest.m_50080122(ridingEntity);
               ReflectionUtils.stealAndSetField(ridingEntity, C_91643673.class, animalChest);
               WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.savedRiddenHorse", new Object[0]);
               return true;
            }
         }

         if (WDL.lastEntity != null) {
            if (!WDLPluginChannels.canSaveEntities(WDL.lastEntity.f_04365121, WDL.lastEntity.f_49167582)) {
               WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.cannotSaveEntities", new Object[0]);
               return true;
            } else {
               if (WDL.lastEntity instanceof C_51405651 && WDL.windowContainer instanceof C_04419417) {
                  C_51405651 lastEntity = (C_51405651)WDL.lastEntity;

                  for (int i = 0; i < lastEntity.m_54518913(); i++) {
                     lastEntity.m_33431716(i, WDL.windowContainer.m_89372629(i).m_96527510());
                  }

                  str = "storageMinecart";
               } else if (WDL.lastEntity instanceof C_84191846 && WDL.windowContainer instanceof C_48121078) {
                  C_84191846 lastEntity2 = (C_84191846)WDL.lastEntity;

                  for (int j = 0; j < lastEntity2.m_54518913(); j++) {
                     lastEntity2.m_33431716(j, WDL.windowContainer.m_89372629(j).m_96527510());
                  }

                  str = "hopperMinecart";
               } else if (WDL.lastEntity instanceof C_56964626 && WDL.windowContainer instanceof C_86654682) {
                  C_56964626 lastEntity3 = (C_56964626)WDL.lastEntity;
                  short s = 17931;
                  C_76093612 recipes = ((C_87535732)ReflectionUtils.stealAndGetField(WDL.windowContainer, C_87535732.class)).m_10556492(WDL.thePlayer);
                  ReflectionUtils.stealAndSetField(lastEntity3, C_76093612.class, recipes);
                  str = "villager";
               } else {
                  if (!(WDL.lastEntity instanceof C_44722841) || !(WDL.windowContainer instanceof C_23084473)) {
                     return false;
                  }

                  C_44722841 lastEntity4 = (C_44722841)WDL.lastEntity;
                  C_91643673 animalChest2 = new C_91643673(
                     "HorseChest", !lastEntity4.m_75141225() || lastEntity4.m_24899657() != 1 && lastEntity4.m_24899657() != 2 ? 2 : 17
                  );
                  short s2 = 19486;
                  animalChest2.m_27152804(lastEntity4.m_98997855());
                  WDL.saveContainerItems(WDL.windowContainer, animalChest2, 0);
                  animalChest2.m_50080122(lastEntity4);
                  ReflectionUtils.stealAndSetField(lastEntity4, C_91643673.class, animalChest2);
                  str = "horse";
               }

               WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.savedEntity." + str, new Object[0]);
               return true;
            }
         } else {
            C_40735137 tileEntity = WDL.worldClient.m_40611090(WDL.lastClickedBlock);
            if (tileEntity == null) {
               WDLMessages.chatMessageTranslated(
                  WDLMessageTypes.ON_GUI_CLOSED_WARNING, "wdl.messages.onGuiClosedWarning.couldNotGetTE", new Object[]{WDL.lastClickedBlock}
               );
               return true;
            } else if (!WDLPluginChannels.canSaveContainers(tileEntity.m_98430793().m_32364273() << 4, tileEntity.m_98430793().m_23514936() << 4)) {
               WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.cannotSaveTileEntities", new Object[0]);
               return true;
            } else {
               if (WDL.windowContainer instanceof C_04419417 && tileEntity instanceof C_51369719) {
                  if (WDL.windowContainer.f_84566804.size() > 63) {
                     C_32594356 lastClickedBlock = WDL.lastClickedBlock;
                     C_32594356 pos = null;
                     C_32594356 pos2 = null;
                     C_51369719 tileEntityChest = null;
                     C_51369719 tileEntityChest2 = null;
                     C_32594356 pos3 = lastClickedBlock.m_78204897(0, 0, 1);
                     C_40735137 tileEntity2 = WDL.worldClient.m_40611090(pos3);
                     if (tileEntity2 instanceof C_51369719 && ((C_51369719)tileEntity2).m_33117904() == ((C_51369719)tileEntity).m_33117904()) {
                        tileEntityChest = (C_51369719)tileEntity;
                        tileEntityChest2 = (C_51369719)tileEntity2;
                        pos = lastClickedBlock;
                        pos2 = pos3;
                     }

                     pos3 = lastClickedBlock.m_78204897(0, 0, -1);
                     tileEntity2 = WDL.worldClient.m_40611090(pos3);
                     if (tileEntity2 instanceof C_51369719 && ((C_51369719)tileEntity2).m_33117904() == ((C_51369719)tileEntity).m_33117904()) {
                        tileEntityChest = (C_51369719)tileEntity2;
                        tileEntityChest2 = (C_51369719)tileEntity;
                        pos = pos3;
                        pos2 = lastClickedBlock;
                     }

                     pos3 = lastClickedBlock.m_78204897(1, 0, 0);
                     tileEntity2 = WDL.worldClient.m_40611090(pos3);
                     if (tileEntity2 instanceof C_51369719 && ((C_51369719)tileEntity2).m_33117904() == ((C_51369719)tileEntity).m_33117904()) {
                        tileEntityChest = (C_51369719)tileEntity;
                        tileEntityChest2 = (C_51369719)tileEntity2;
                        pos = lastClickedBlock;
                        pos2 = pos3;
                     }

                     pos3 = lastClickedBlock.m_78204897(-1, 0, 0);
                     tileEntity2 = WDL.worldClient.m_40611090(pos3);
                     if (tileEntity2 instanceof C_51369719 && ((C_51369719)tileEntity2).m_33117904() == ((C_51369719)tileEntity).m_33117904()) {
                        tileEntityChest = (C_51369719)tileEntity2;
                        tileEntityChest2 = (C_51369719)tileEntity;
                        pos = pos3;
                        pos2 = lastClickedBlock;
                     }

                     if (tileEntityChest == null || tileEntityChest2 == null || pos == null || pos2 == null) {
                        WDLMessages.chatMessageTranslated(WDLMessageTypes.ERROR, "wdl.messages.onGuiClosedWarning.failedToFindDoubleChest", new Object[0]);
                        return true;
                     }

                     WDL.saveContainerItems(WDL.windowContainer, tileEntityChest, 0);
                     short s3 = 28518;
                     WDL.saveContainerItems(WDL.windowContainer, tileEntityChest2, 27);
                     WDL.saveTileEntity(pos, tileEntityChest);
                     WDL.saveTileEntity(pos2, tileEntityChest2);
                     str = "doubleChest";
                  } else {
                     WDL.saveContainerItems(WDL.windowContainer, (C_51369719)tileEntity, 0);
                     short s4 = 266;
                     WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
                     str = "singleChest";
                  }
               } else if (WDL.windowContainer instanceof C_04419417 && tileEntity instanceof C_85546361) {
                  C_74717501 inventoryEnderChest = WDL.thePlayer.m_94068239();
                  int sizeInventory = inventoryEnderChest.m_54518913();
                  int size = WDL.windowContainer.f_84566804.size();

                  for (int k = 0; k < size && k < sizeInventory; k++) {
                     inventoryEnderChest.m_33431716(k, WDL.windowContainer.m_89372629(k).m_96527510());
                  }

                  str = "enderChest";
               } else if (WDL.windowContainer instanceof C_49356631 && tileEntity instanceof C_60400654) {
                  C_43616774 inventory = (C_43616774)ReflectionUtils.stealAndGetField(WDL.windowContainer, C_43616774.class);
                  short s5 = 26408;
                  WDL.saveContainerItems(WDL.windowContainer, (C_60400654)tileEntity, 0);
                  WDL.saveInventoryFields(inventory, (C_60400654)tileEntity);
                  WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
                  str = "brewingStand";
               } else if (WDL.windowContainer instanceof C_64256396 && tileEntity instanceof C_63102660) {
                  WDL.saveContainerItems(WDL.windowContainer, (C_63102660)tileEntity, 0);
                  short s6 = 29269;
                  WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
                  str = "dispenser";
               } else if (WDL.windowContainer instanceof C_02577590 && tileEntity instanceof C_53504297) {
                  C_43616774 inventory2 = (C_43616774)ReflectionUtils.stealAndGetField(WDL.windowContainer, C_43616774.class);
                  short s7 = 12876;
                  WDL.saveContainerItems(WDL.windowContainer, (C_53504297)tileEntity, 0);
                  WDL.saveInventoryFields(inventory2, (C_53504297)tileEntity);
                  WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
                  str = "furnace";
               } else if (WDL.windowContainer instanceof C_48121078 && tileEntity instanceof C_94280636) {
                  WDL.saveContainerItems(WDL.windowContainer, (C_94280636)tileEntity, 0);
                  short s8 = 10906;
                  WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
                  str = "hopper";
               } else {
                  if (!(WDL.windowContainer instanceof C_53060402) || !(tileEntity instanceof C_92307791)) {
                     return false;
                  }

                  C_43616774 tileBeacon = ((C_53060402)WDL.windowContainer).getTileBeacon();
                  C_92307791 tileEntityBeacon = (C_92307791)tileEntity;
                  WDL.saveContainerItems(WDL.windowContainer, tileEntityBeacon, 0);
                  WDL.saveInventoryFields(tileBeacon, tileEntityBeacon);
                  WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
                  str = "beacon";
               }

               WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.savedTileEntity." + str, new Object[0]);
               return true;
            }
         }
      }
   }

   public static void onPluginChannelPacket(String str, byte[] bytes) {
      WDLPluginChannels.onPluginChannelPacket(str, bytes);
   }

   public static void onMapDataLoaded(int n, C_88220120 mapData) {
      if (WDL.downloading && WDLPluginChannels.canSaveMaps()) {
         WDL.newMapDatas.put(n, mapData);
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_MAP_SAVED, "wdl.messages.onMapSaved", new Object[]{n});
      }
   }

   public static void onBlockEvent(C_32594356 pos, C_81592558 block, int n, int n2) {
      if (WDL.downloading && WDLPluginChannels.canSaveTileEntities(pos.m_32364273() << 4, pos.m_23514936() << 4) && block == C_53524147.f_94295319) {
         C_86293685 tileEntityNote = new C_86293685();
         tileEntityNote.f_96908043 = (byte)(n2 % 25);
         WDL.worldClient.m_50369088(pos, tileEntityNote);
         WDL.saveTileEntity(pos, tileEntityNote);
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_BLOCK_EVENT, "wdl.messages.onBlockEvent.noteblock", new Object[]{pos, n2, tileEntityNote});
      }
   }

   public static void onWorldLoad(C_34399650 world) {
      profiler.m_31706472("Core");
      if (!WDL.mc.m_16222516()) {
         if (WDL.downloading) {
            if (!WDL.saving) {
               WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.worldChanged", new Object[0]);
               WDL.worldLoadingDeferred = true;
               WDL.startSaveThread();
            }

            profiler.m_05582507();
         } else {
            boolean flag = WDL.loadWorld();
            profiler.m_05582507();

            for (ModInfo modInfo : WDLApi.getImplementingExtensions(IWorldLoadListener.class)) {
               profiler.m_31706472(modInfo.id);
               ((IWorldLoadListener)modInfo.mod).onWorldLoad(world, flag);
               profiler.m_05582507();
            }
         }
      }
   }

   public static void onRemoveEntityFromWorld(C_42232651 entity) {
      if (WDL.downloading && entity != null && WDLPluginChannels.canSaveEntities(entity.f_04365121, entity.f_49167582)) {
         if (!EntityUtils.isEntityEnabled2(entity)) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.REMOVE_ENTITY, "wdl.messages.removeEntity.allowingRemoveUserPref", new Object[]{entity});
            return;
         }

         int entityTrackDistance = EntityUtils.getEntityTrackDistance(entity);
         if (entityTrackDistance < 0) {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.REMOVE_ENTITY, "wdl.messages.removeEntity.allowingRemoveUnrecognizedDistance", new Object[]{entity}
            );
            return;
         }

         double distance = entity.m_65039111(WDL.thePlayer.f_78826675, entity.f_31030949, WDL.thePlayer.f_97691941);
         if (distance > entityTrackDistance) {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.REMOVE_ENTITY, "wdl.messages.removeEntity.savingDistance", new Object[]{entity, distance, entityTrackDistance}
            );
            entity.f_04365121 = C_45510667.m_80489169(entity.f_78826675 / 16.0);
            entity.f_49167582 = C_45510667.m_80489169(entity.f_97691941 / 16.0);
            WDL.newEntities.put(new C_97313606(entity.f_04365121, entity.f_49167582), entity);
            return;
         }

         WDLMessages.chatMessageTranslated(
            WDLMessageTypes.REMOVE_ENTITY, "wdl.messages.removeEntity.allowingRemoveDistance", new Object[]{entity, distance, entityTrackDistance}
         );
      }
   }
}
