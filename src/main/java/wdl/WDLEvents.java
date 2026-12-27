package wdl;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.NoteBlockBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.vehicle.ChestMinecartEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.inventory.AnimalInventory;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.inventory.menu.HopperMenu;
import net.minecraft.inventory.menu.HorseMenu;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.HitResult.Type;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import wdl.api.IWorldLoadListener;
import wdl.api.ModInfo;
import wdl.api.WDLApi;

public class WDLEvents {
   private static final Profiler profiler;

   public static void onItemGuiOpened() {
      if (WDL.downloading && WDL.mc.crosshairTarget != null) {
         if (WDL.mc.crosshairTarget.type == Type.ENTITY) {
            WDL.lastEntity = WDL.mc.crosshairTarget.entity;
         } else {
            WDL.lastEntity = null;
            WDL.lastClickedBlock = WDL.mc.crosshairTarget.getPos();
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

   public static void onChunkNoLongerNeeded(WorldChunk chunk) {
      if (WDL.downloading && chunk != null) {
         if (WDLPluginChannels.canSaveChunk(chunk)) {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.ON_CHUNK_NO_LONGER_NEEDED, "wdl.messages.onChunkNoLongerNeeded.saved", new Object[]{chunk.chunkX, chunk.chunkZ}
            );
            WDL.saveChunk(chunk);
         } else {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.ON_CHUNK_NO_LONGER_NEEDED, "wdl.messages.onChunkNoLongerNeeded.didNotSave", new Object[]{chunk.chunkX, chunk.chunkZ}
            );
         }
      }
   }

   public static boolean onItemGuiClosed() {
      if (!WDL.downloading) {
         return true;
      }

      String str = "";
      if (WDL.thePlayer.vehicle != null && WDL.thePlayer.vehicle instanceof HorseBaseEntity && WDL.windowContainer instanceof HorseMenu) {
         HorseBaseEntity entityHorse = (HorseBaseEntity)ReflectionUtils.stealAndGetField(WDL.windowContainer, HorseBaseEntity.class);
         if (entityHorse == WDL.thePlayer.vehicle) {
            if (!WDLPluginChannels.canSaveEntities(entityHorse.chunkX, entityHorse.chunkZ)) {
               WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.cannotSaveEntities", new Object[0]);
               return true;
            }

            HorseBaseEntity ridingEntity = (HorseBaseEntity)WDL.thePlayer.vehicle;
            AnimalInventory animalChest = new AnimalInventory(
               "HorseChest", ridingEntity.hasChest() && (ridingEntity.getType() == 1 || ridingEntity.getType() == 2) ? 17 : 2
            );
            animalChest.setCustomName(ridingEntity.getName());
            WDL.saveContainerItems(WDL.windowContainer, animalChest, 0);
            animalChest.addListener(ridingEntity);
            ReflectionUtils.stealAndSetField(ridingEntity, AnimalInventory.class, animalChest);
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.savedRiddenHorse", new Object[0]);
            return true;
         }
      }

      if (WDL.lastEntity != null) {
         if (!WDLPluginChannels.canSaveEntities(WDL.lastEntity.chunkX, WDL.lastEntity.chunkZ)) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.cannotSaveEntities", new Object[0]);
            return true;
         }

         if (WDL.lastEntity instanceof ChestMinecartEntity && WDL.windowContainer instanceof ChestMenu) {
            ChestMinecartEntity lastEntity = (ChestMinecartEntity)WDL.lastEntity;

            for (int i = 0; i < lastEntity.getSize(); i++) {
               lastEntity.setItem(i, WDL.windowContainer.getSlot(i).getItem());
            }

            str = "storageMinecart";
         } else if (WDL.lastEntity instanceof HopperMinecartEntity && WDL.windowContainer instanceof HopperMenu) {
            HopperMinecartEntity lastEntity2 = (HopperMinecartEntity)WDL.lastEntity;

            for (int j = 0; j < lastEntity2.getSize(); j++) {
               lastEntity2.setItem(j, WDL.windowContainer.getSlot(j).getItem());
            }

            str = "hopperMinecart";
         } else if (WDL.lastEntity instanceof VillagerEntity && WDL.windowContainer instanceof TraderMenu) {
            VillagerEntity lastEntity3 = (VillagerEntity)WDL.lastEntity;
            short s = 17931;
            TradeOffers recipes = ((Trader)ReflectionUtils.stealAndGetField(WDL.windowContainer, Trader.class)).getOffers(WDL.thePlayer);
            ReflectionUtils.stealAndSetField(lastEntity3, TradeOffers.class, recipes);
            str = "villager";
         } else {
            if (!(WDL.lastEntity instanceof HorseBaseEntity) || !(WDL.windowContainer instanceof HorseMenu)) {
               return false;
            }

            HorseBaseEntity lastEntity4 = (HorseBaseEntity)WDL.lastEntity;
            AnimalInventory animalChest2 = new AnimalInventory(
               "HorseChest", lastEntity4.hasChest() && (lastEntity4.getType() == 1 || lastEntity4.getType() == 2) ? 17 : 2
            );
            short s2 = 19486;
            animalChest2.setCustomName(lastEntity4.getName());
            WDL.saveContainerItems(WDL.windowContainer, animalChest2, 0);
            animalChest2.addListener(lastEntity4);
            ReflectionUtils.stealAndSetField(lastEntity4, AnimalInventory.class, animalChest2);
            str = "horse";
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.savedEntity." + str, new Object[0]);
         return true;
      } else {
         BlockEntity tileEntity = WDL.worldClient.getBlockEntity(WDL.lastClickedBlock);
         if (tileEntity == null) {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.ON_GUI_CLOSED_WARNING, "wdl.messages.onGuiClosedWarning.couldNotGetTE", new Object[]{WDL.lastClickedBlock}
            );
            return true;
         }

         if (!WDLPluginChannels.canSaveContainers(tileEntity.getPos().getX() << 4, tileEntity.getPos().getZ() << 4)) {
            WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.cannotSaveTileEntities", new Object[0]);
            return true;
         }

         if (WDL.windowContainer instanceof ChestMenu && tileEntity instanceof ChestBlockEntity) {
            if (WDL.windowContainer.slots.size() > 63) {
               BlockPos lastClickedBlock = WDL.lastClickedBlock;
               BlockPos pos = null;
               BlockPos pos2 = null;
               ChestBlockEntity tileEntityChest = null;
               ChestBlockEntity tileEntityChest2 = null;
               BlockPos pos3 = lastClickedBlock.add(0, 0, 1);
               BlockEntity tileEntity2 = WDL.worldClient.getBlockEntity(pos3);
               if (tileEntity2 instanceof ChestBlockEntity && ((ChestBlockEntity)tileEntity2).getChestType() == ((ChestBlockEntity)tileEntity).getChestType()) {
                  tileEntityChest = (ChestBlockEntity)tileEntity;
                  tileEntityChest2 = (ChestBlockEntity)tileEntity2;
                  pos = lastClickedBlock;
                  pos2 = pos3;
               }

               pos3 = lastClickedBlock.add(0, 0, -1);
               tileEntity2 = WDL.worldClient.getBlockEntity(pos3);
               if (tileEntity2 instanceof ChestBlockEntity && ((ChestBlockEntity)tileEntity2).getChestType() == ((ChestBlockEntity)tileEntity).getChestType()) {
                  tileEntityChest = (ChestBlockEntity)tileEntity2;
                  tileEntityChest2 = (ChestBlockEntity)tileEntity;
                  pos = pos3;
                  pos2 = lastClickedBlock;
               }

               pos3 = lastClickedBlock.add(1, 0, 0);
               tileEntity2 = WDL.worldClient.getBlockEntity(pos3);
               if (tileEntity2 instanceof ChestBlockEntity && ((ChestBlockEntity)tileEntity2).getChestType() == ((ChestBlockEntity)tileEntity).getChestType()) {
                  tileEntityChest = (ChestBlockEntity)tileEntity;
                  tileEntityChest2 = (ChestBlockEntity)tileEntity2;
                  pos = lastClickedBlock;
                  pos2 = pos3;
               }

               pos3 = lastClickedBlock.add(-1, 0, 0);
               tileEntity2 = WDL.worldClient.getBlockEntity(pos3);
               if (tileEntity2 instanceof ChestBlockEntity && ((ChestBlockEntity)tileEntity2).getChestType() == ((ChestBlockEntity)tileEntity).getChestType()) {
                  tileEntityChest = (ChestBlockEntity)tileEntity2;
                  tileEntityChest2 = (ChestBlockEntity)tileEntity;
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
               WDL.saveContainerItems(WDL.windowContainer, (ChestBlockEntity)tileEntity, 0);
               short s4 = 266;
               WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
               str = "singleChest";
            }
         } else if (WDL.windowContainer instanceof ChestMenu && tileEntity instanceof EnderChestBlockEntity) {
            EnderChestInventory inventoryEnderChest = WDL.thePlayer.getEnderChestInventory();
            int sizeInventory = inventoryEnderChest.getSize();
            int size = WDL.windowContainer.slots.size();

            for (int k = 0; k < size && k < sizeInventory; k++) {
               inventoryEnderChest.setItem(k, WDL.windowContainer.getSlot(k).getItem());
            }

            str = "enderChest";
         } else if (WDL.windowContainer instanceof BrewingStandMenu && tileEntity instanceof BrewingStandBlockEntity) {
            Inventory inventory = (Inventory)ReflectionUtils.stealAndGetField(WDL.windowContainer, Inventory.class);
            short s5 = 26408;
            WDL.saveContainerItems(WDL.windowContainer, (BrewingStandBlockEntity)tileEntity, 0);
            WDL.saveInventoryFields(inventory, (BrewingStandBlockEntity)tileEntity);
            WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
            str = "brewingStand";
         } else if (WDL.windowContainer instanceof DispenserMenu && tileEntity instanceof DispenserBlockEntity) {
            WDL.saveContainerItems(WDL.windowContainer, (DispenserBlockEntity)tileEntity, 0);
            short s6 = 29269;
            WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
            str = "dispenser";
         } else if (WDL.windowContainer instanceof FurnaceMenu && tileEntity instanceof FurnaceBlockEntity) {
            Inventory inventory2 = (Inventory)ReflectionUtils.stealAndGetField(WDL.windowContainer, Inventory.class);
            short s7 = 12876;
            WDL.saveContainerItems(WDL.windowContainer, (FurnaceBlockEntity)tileEntity, 0);
            WDL.saveInventoryFields(inventory2, (FurnaceBlockEntity)tileEntity);
            WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
            str = "furnace";
         } else if (WDL.windowContainer instanceof HopperMenu && tileEntity instanceof HopperBlockEntity) {
            WDL.saveContainerItems(WDL.windowContainer, (HopperBlockEntity)tileEntity, 0);
            short s8 = 10906;
            WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
            str = "hopper";
         } else {
            if (!(WDL.windowContainer instanceof BeaconMenu) || !(tileEntity instanceof BeaconBlockEntity)) {
               return false;
            }

            Inventory tileBeacon = ((BeaconMenu)WDL.windowContainer).getTileBeacon();
            BeaconBlockEntity tileEntityBeacon = (BeaconBlockEntity)tileEntity;
            WDL.saveContainerItems(WDL.windowContainer, tileEntityBeacon, 0);
            WDL.saveInventoryFields(tileBeacon, tileEntityBeacon);
            WDL.saveTileEntity(WDL.lastClickedBlock, tileEntity);
            str = "beacon";
         }

         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_GUI_CLOSED_INFO, "wdl.messages.onGuiClosedInfo.savedTileEntity." + str, new Object[0]);
         return true;
      }
   }

   public static void onPluginChannelPacket(String str, byte[] bytes) {
      WDLPluginChannels.onPluginChannelPacket(str, bytes);
   }

   public static void onMapDataLoaded(int n, SavedMapData mapData) {
      if (WDL.downloading && WDLPluginChannels.canSaveMaps()) {
         WDL.newMapDatas.put(n, mapData);
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_MAP_SAVED, "wdl.messages.onMapSaved", new Object[]{n});
      }
   }

   public static void onBlockEvent(BlockPos pos, Block block, int n, int n2) {
      if (WDL.downloading && WDLPluginChannels.canSaveTileEntities(pos.getX() << 4, pos.getZ() << 4) && block == Blocks.NOTEBLOCK) {
         NoteBlockBlockEntity tileEntityNote = new NoteBlockBlockEntity();
         tileEntityNote.note = (byte)(n2 % 25);
         WDL.worldClient.setBlockEntity(pos, tileEntityNote);
         WDL.saveTileEntity(pos, tileEntityNote);
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ON_BLOCK_EVENT, "wdl.messages.onBlockEvent.noteblock", new Object[]{pos, n2, tileEntityNote});
      }
   }

   public static void onWorldLoad(ClientWorld world) {
      profiler.push("Core");
      if (!WDL.mc.isIntegratedServerRunning()) {
         if (WDL.downloading) {
            if (!WDL.saving) {
               WDLMessages.chatMessageTranslated(WDLMessageTypes.INFO, "wdl.messages.generalInfo.worldChanged", new Object[0]);
               WDL.worldLoadingDeferred = true;
               WDL.startSaveThread();
            }

            profiler.pop();
         } else {
            boolean flag = WDL.loadWorld();
            profiler.pop();

            for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IWorldLoadListener.class)) {
               profiler.push(modInfo.id);
               ((IWorldLoadListener)modInfo.mod).onWorldLoad(world, flag);
               profiler.pop();
            }
         }
      }
   }

   public static void onRemoveEntityFromWorld(Entity entity) {
      if (WDL.downloading && entity != null && WDLPluginChannels.canSaveEntities(entity.chunkX, entity.chunkZ)) {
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

         double distance = entity.distanceTo(WDL.thePlayer.x, entity.y, WDL.thePlayer.z);
         if (distance > entityTrackDistance) {
            WDLMessages.chatMessageTranslated(
               WDLMessageTypes.REMOVE_ENTITY, "wdl.messages.removeEntity.savingDistance", new Object[]{entity, distance, entityTrackDistance}
            );
            entity.chunkX = MathHelper.floor(entity.x / 16.0);
            entity.chunkZ = MathHelper.floor(entity.z / 16.0);
            WDL.newEntities.put(new ChunkPos(entity.chunkX, entity.chunkZ), entity);
            return;
         }

         WDLMessages.chatMessageTranslated(
            WDLMessageTypes.REMOVE_ENTITY, "wdl.messages.removeEntity.allowingRemoveDistance", new Object[]{entity, distance, entityTrackDistance}
         );
      }
   }

   static {
      profiler = Minecraft.getInstance().profiler;
   }
}
