package wdl;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DropperBlock;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.data.SyncedData.Entry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkNibbleStorage;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.WorldChunkSection;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.chunk.storage.RegionIo;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.NetherDimension;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.storage.AlphaWorldStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wdl.api.IEntityEditor;
import wdl.api.ITileEntityEditor;
import wdl.api.ITileEntityImportationIdentifier;
import wdl.api.ModInfo;
import wdl.api.TileEntityCreationMode;
import wdl.api.WDLApi;

public class WDLChunkLoader extends AnvilChunkStorage {
   private static Logger logger = LogManager.getLogger();
   private final File chunkSaveLocation2;

   public static WDLChunkLoader create(AlphaWorldStorage saveHandler, Dimension worldProvider) {
      return new WDLChunkLoader(getWorldSaveFolder(saveHandler, worldProvider));
   }

   private static File getWorldSaveFolder(AlphaWorldStorage saveHandler, Dimension worldProvider) {
      File worldDirectory = saveHandler.getDirectory();
      if (worldProvider instanceof NetherDimension) {
         File file = new File(worldDirectory, "DIM-1");
         file.mkdirs();
         return file;
      } else if (worldProvider instanceof TheEndDimension) {
         File file2 = new File(worldDirectory, "DIM1");
         file2.mkdirs();
         return file2;
      } else {
         return worldDirectory;
      }
   }

   public static void editTileEntity(BlockPos pos, NbtCompound tag, TileEntityCreationMode tileEntityCreationMode) {
      for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ITileEntityEditor.class)) {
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

   private NbtCompound saveChunkToNBT(WorldChunk chunk, World world) {
      NbtCompound tag = new NbtCompound();
      tag.putByte("V", (byte)1);
      tag.putInt("xPos", chunk.chunkX);
      tag.putInt("zPos", chunk.chunkZ);
      tag.putLong("LastUpdate", world.getTime());
      tag.putIntArray("HeightMap", chunk.getHeightMap());
      tag.putBoolean("TerrainPopulated", chunk.isTerrainPopulated());
      tag.putBoolean("LightPopulated", chunk.isLightPopulated());
      tag.putLong("InhabitedTime", chunk.getInhabitedTime());
      WorldChunkSection[] blockStorageArray = chunk.getSections();
      NbtList tagList = new NbtList();
      boolean flag = !world.dimension.hasNoSky();

      for (WorldChunkSection extendedBlockStorage : blockStorageArray) {
         if (extendedBlockStorage != null) {
            NbtCompound tag2 = new NbtCompound();
            tag2.putByte("Y", (byte)(extendedBlockStorage.getOffsetY() >> 4 & 0xFF));
            byte[] bytes = new byte[extendedBlockStorage.getBlockStates().length];
            ChunkNibbleStorage nibbleArray = new ChunkNibbleStorage();
            ChunkNibbleStorage nibbleArray2 = null;

            for (int i = 0; i < extendedBlockStorage.getBlockStates().length; i++) {
               char ch = extendedBlockStorage.getBlockStates()[i];
               int n = i & 15;
               int n2 = i >> 8 & 15;
               int n3 = i >> 4 & 15;
               if (ch >> '\f' != 0) {
                  if (nibbleArray2 == null) {
                     nibbleArray2 = new ChunkNibbleStorage();
                  }

                  nibbleArray2.set(n, n2, n3, ch >> '\f');
               }

               bytes[i] = (byte)(ch >> 4 & 0xFF);
               nibbleArray.set(n, n2, n3, ch & 15);
            }

            tag2.putByteArray("Blocks", bytes);
            tag2.putByteArray("Data", nibbleArray.getData());
            if (nibbleArray2 != null) {
               tag2.putByteArray("Add", nibbleArray2.getData());
            }

            tag2.putByteArray("BlockLight", extendedBlockStorage.getBlockLightStorage().getData());
            if (flag) {
               tag2.putByteArray("SkyLight", extendedBlockStorage.getSkyLightStorage().getData());
            } else {
               tag2.putByteArray("SkyLight", new byte[extendedBlockStorage.getBlockLightStorage().getData().length]);
            }

            tagList.addElement(tag2);
         }
      }

      tag.put("Sections", tagList);
      tag.putByteArray("Biomes", chunk.getBiomes());
      chunk.setHasEntities(false);
      NbtList entityList = this.getEntityList(chunk);
      tag.put("Entities", entityList);
      NbtList tileEntityList = this.getTileEntityList(chunk);
      tag.put("TileEntities", tileEntityList);
      List pendingBlockUpdates = world.getScheduledTicks(chunk, false);
      if (pendingBlockUpdates != null) {
         long totalWorldTime = world.getTime();
         NbtList tagList2 = new NbtList();

         for (ScheduledTick nextTickListEntry : (Iterable<ScheduledTick>)(Iterable)pendingBlockUpdates) {
            NbtCompound tag3 = new NbtCompound();
            Identifier nameForObject = (Identifier)Block.REGISTRY.getKey(nextTickListEntry.getBlock());
            tag3.putString("i", nameForObject == null ? "" : nameForObject.toString());
            tag3.putInt("x", nextTickListEntry.pos.getX());
            tag3.putInt("y", nextTickListEntry.pos.getY());
            tag3.putInt("z", nextTickListEntry.pos.getZ());
            tag3.putInt("t", (int)(nextTickListEntry.time - totalWorldTime));
            tag3.putInt("p", nextTickListEntry.priority);
            tagList2.addElement(tag3);
         }

         tag.put("TileTicks", tagList2);
      }

      return tag;
   }

   public Map getOldTileEntities(WorldChunk chunk) {
      DataInputStream in = null;
      HashMap map = new HashMap();

      HashMap map2;
      try {
         in = RegionIo.getChunkInputStream(this.chunkSaveLocation2, chunk.chunkX, chunk.chunkZ);
         if (in != null) {
            NbtList tagList = NbtIo.read(in).getCompound("Level").getList("TileEntities", 10);
            if (tagList != null) {
               for (int i = 0; i < tagList.size(); i++) {
                  NbtCompound compoundTagAt = tagList.getCompound(i);
                  String string = compoundTagAt.getString("id");
                  BlockPos pos = new BlockPos(compoundTagAt.getInt("x"), compoundTagAt.getInt("y"), compoundTagAt.getInt("z"));
                  if (this.shouldImportTileEntity(string, pos, chunk.getBlock(pos), compoundTagAt, chunk)) {
                     map.put(pos, compoundTagAt);
                  } else {
                     WDLMessages.chatMessageTranslated(WDLMessageTypes.LOAD_TILE_ENTITY, "wdl.messages.tileEntity.notImporting", new Object[]{string, pos});
                  }
               }
            }

            return map;
         }

         map2 = map;
      } catch (Exception e) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToImportTE", new Object[]{chunk.chunkX, chunk.chunkZ, e});
         return map;
      } finally {
         if (in != null) {
            try {
               in.close();
            } catch (Exception e2) {
               throw new RuntimeException(e2);
            }
         }
      }

      return map2;
   }

   public static boolean shouldSaveEntity(Entity entity) {
      if (entity instanceof PlayerEntity) {
         return false;
      } else if (!EntityUtils.isEntityEnabled2(entity)) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.REMOVE_ENTITY, "wdl.messages.removeEntity.notSavingUserPreference", new Object[]{entity});
         return false;
      } else {
         return true;
      }
   }

   public NbtList getTileEntityList(WorldChunk chunk) {
      NbtList tagList = new NbtList();
      if (!WDLPluginChannels.canSaveTileEntities(chunk)) {
         return tagList;
      }

      Map tileEntityMap = chunk.getBlockEntities();
      Map oldTileEntities = this.getOldTileEntities(chunk);
      Map map = (Map)WDL.newTileEntities.get(chunk.getPos());
      if (map == null) {
         map = new HashMap();
      }

      HashSet set = new HashSet();
      set.addAll(tileEntityMap.keySet());
      set.addAll(oldTileEntities.keySet());
      set.addAll(map.keySet());

      for (BlockPos pos : (Iterable<BlockPos>)(Iterable)set) {
         if (map.containsKey(pos)) {
            NbtCompound tag = new NbtCompound();
            BlockEntity tileEntity = (BlockEntity)map.get(pos);

            try {
               tileEntity.writeNbt(tag);
            } catch (Exception e) {
               WDLMessages.chatMessageTranslated(
                  WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToSaveTE", new Object[]{tileEntity, pos, chunk.chunkX, chunk.chunkZ, e}
               );
               logger.warn("Compound: " + tag);
               continue;
            }

            String str = tag.getString("id") + " (" + tileEntity.getClass().getCanonicalName() + ")";
            WDLMessages.chatMessageTranslated(WDLMessageTypes.LOAD_TILE_ENTITY, "wdl.messages.tileEntity.usingNew", new Object[]{str, pos});
            editTileEntity(pos, tag, TileEntityCreationMode.NEW);
            tagList.addElement(tag);
         } else if (oldTileEntities.containsKey(pos)) {
            NbtCompound tag2 = (NbtCompound)oldTileEntities.get(pos);
            String string = tag2.getString("id");
            WDLMessages.chatMessageTranslated(WDLMessageTypes.LOAD_TILE_ENTITY, "wdl.messages.tileEntity.usingOld", new Object[]{string, pos});
            editTileEntity(pos, tag2, TileEntityCreationMode.IMPORTED);
            tagList.addElement(tag2);
         } else if (tileEntityMap.containsKey(pos)) {
            BlockEntity tileEntity2 = (BlockEntity)tileEntityMap.get(pos);
            NbtCompound tag3 = new NbtCompound();

            try {
               tileEntity2.writeNbt(tag3);
            } catch (Exception e2) {
               WDLMessages.chatMessageTranslated(
                  WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToSaveTE", new Object[]{tileEntity2, pos, chunk.chunkX, chunk.chunkZ, e2}
               );
               logger.warn("Compound: " + tag3);
               continue;
            }

            editTileEntity(pos, tag3, TileEntityCreationMode.EXISTING);
            tagList.addElement(tag3);
         }
      }

      return tagList;
   }

   public NbtList getEntityList(WorldChunk chunk) {
      NbtList tagList = new NbtList();
      if (!WDLPluginChannels.canSaveEntities(chunk)) {
         return tagList;
      }

      ArrayList list = new ArrayList();

      for (TypeInstanceMultiMap classInheritanceMultiMap : chunk.getEntities()) {
         list.addAll(classInheritanceMultiMap);
      }

      for (Entity entity : (Iterable<Entity>)(Iterable)WDL.newEntities.get(chunk.getPos())) {
         entity.removed = false;
         list.add(entity);
      }

      for (Entity entity2 : (Iterable<Entity>)(Iterable)list) {
         if (entity2 == null) {
            logger.warn("[WDL] Null entity in chunk at " + chunk.getPos());
         } else if (shouldSaveEntity(entity2)) {
            for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IEntityEditor.class)) {
               try {
                  if (((IEntityEditor)modInfo.mod).shouldEdit(entity2)) {
                     ((IEntityEditor)modInfo.mod).editEntity(entity2);
                  }
               } catch (Exception e) {
                  throw new RuntimeException("Failed to edit entity " + entity2 + " for chunk at " + chunk.getPos() + " with extension " + modInfo, e);
               }
            }

            NbtCompound tag = new NbtCompound();

            try {
               if (entity2.writeNbtIfNotMount(tag)) {
                  chunk.setHasEntities(true);
                  tagList.addElement(tag);
               }
            } catch (Exception e2) {
               WDLMessages.chatMessageTranslated(
                  WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToSaveEntity", new Object[]{entity2, chunk.chunkX, chunk.chunkZ, e2}
               );
               logger.warn("Compound: " + tag);
               logger.warn("Entity metadata dump:");

               try {
                  List allWatched = entity2.getSyncedData().getAll();
                  if (allWatched == null) {
                     logger.warn("No entries (getAllWatched() returned null)");
                  } else {
                     logger.warn(allWatched);

                     for (Entry watchableObject : (Iterable<Entry>)(Iterable)allWatched) {
                        if (watchableObject != null) {
                           logger.warn(
                              "WatchableObject [getDataValueId()="
                                 + watchableObject.getId()
                                 + ", getObject()="
                                 + watchableObject.getValue()
                                 + ", getObjectType()="
                                 + watchableObject.getType()
                                 + ", isWatched()="
                                 + watchableObject.isDirty()
                                 + "]"
                           );
                        }
                     }
                  }
               } catch (Exception e3) {
                  logger.warn("Failed to complete dump: ", e2);
               }

               logger.warn("End entity metadata dump");
            }
         }
      }

      return tagList;
   }

   public boolean shouldImportTileEntity(String str, BlockPos pos, Block block, NbtCompound tag, WorldChunk chunk) {
      if (block instanceof ChestBlock && str.equals("Chest")) {
         return true;
      }

      if (block instanceof DispenserBlock && str.equals("Trap")) {
         return true;
      }

      if (block instanceof DropperBlock && str.equals("Dropper")) {
         return true;
      }

      if (block instanceof FurnaceBlock && str.equals("Furnace")) {
         return true;
      }

      if (block instanceof NoteBlock && str.equals("Music")) {
         return true;
      }

      if (block instanceof BrewingStandBlock && str.equals("Cauldron")) {
         return true;
      }

      if (block instanceof HopperBlock && str.equals("Hopper")) {
         return true;
      }

      if (block instanceof BeaconBlock && str.equals("Beacon")) {
         return true;
      }

      for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ITileEntityImportationIdentifier.class)) {
         if (((ITileEntityImportationIdentifier)modInfo.mod).shouldImportTileEntity(str, pos, block, tag, chunk)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void saveChunk(World world, WorldChunk chunk) throws SessionLockException, IOException {
      world.checkSessionLock();
      NbtCompound tag = this.saveChunkToNBT(chunk, world);
      NbtCompound tag2 = new NbtCompound();
      tag2.put("Level", tag);
      this.queueChunkSave(chunk.getPos(), tag2);
   }
}
