package net.augustus.modules.render;

import com.google.common.collect.Maps;
import java.awt.Color;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.augustus.events.EventBlockChange;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventRenderBlock;
import net.augustus.events.listeners.BlockChangeListener;
import net.augustus.events.listeners.ChunkUnloadListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.RenderBlockListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.render.helper.BedDefenseLayers;
import net.augustus.render.ProjectionUtil;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BedBlock.Part;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class BedPlates extends Module implements RenderListener, RenderBlockListener, TickListener, LoadWorldListener, ChunkUnloadListener, BlockChangeListener {
   private final DoubleValue displayDistance = new DoubleValue(this, "DisplayDistance", 40.0, 5.0, 100.0, 0);
   private final DoubleValue scanRadius = new DoubleValue(this, "ScanRadius", 3.0, 1.0, 5.0, 0);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 1.0, 0.5, 3.0, 2);
   private final BooleanValue showDistance = new BooleanValue(this, "ShowDistance", true);
   private final ColorSetting backgroundColor = new ColorSetting(this, "Background", new Color(0, 0, 0, 140));
   private final BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this);
   private static final Map TRACKED_BED_POSITIONS = Maps.newConcurrentMap();
   private static final Map BEDS_BY_CHUNK = Maps.newConcurrentMap();
   private static final long SCAN_INTERVAL_MS = 500L;
   private long lastScanTimeMs = 0L;
   private final Map cachedBedDefenses = new LinkedHashMap();
   private final Map projectedBedCoords = new LinkedHashMap();

   public BedPlates() {
      super("BedPlates", "BettVerteidigung", new Color(255, 85, 85), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      this.clearTrackedBeds();
      mc.worldRenderer.reload();
   }

   @Override
   public void onDisable() {
      this.clearTrackedBeds();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(30);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(64);
      this.toggleEventSubscription(55);
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.clearTrackedBeds();
   }

   @Override
   public void onRenderBlock(EventRenderBlock event) {
      BlockState blockState = event.getBlockState();
      if (blockState != null && blockState.getBlock() == Blocks.BED && blockState.get(BedBlock.PART) == Part.FOOT) {
         BlockPos immutableBlockPos = event.getImmutableBlockPos();
         if (immutableBlockPos != null && !TRACKED_BED_POSITIONS.containsKey(immutableBlockPos)) {
            PacketUtils.runOnMainThreadImmediate(() -> this.trackBedPosition(immutableBlockPos));
         }
      }
   }

   @Override
   public void onBlockChange(EventBlockChange event) {
      BlockPos blockPos = event.getBlockPos();
      BlockState blockState = event.getBlockState();
      if (TRACKED_BED_POSITIONS.containsKey(blockPos)) {
         if (blockState == null || blockState.getBlock() != Blocks.BED || blockState.get(BedBlock.PART) != Part.FOOT) {
            PacketUtils.runOnMainThreadImmediate(() -> this.untrackBedPosition(blockPos));
         }
      } else if (blockState != null && blockState.getBlock() == Blocks.BED && blockState.get(BedBlock.PART) == Part.FOOT) {
         PacketUtils.runOnMainThreadImmediate(() -> this.trackBedPosition(blockPos));
      }
   }

   @Override
   public void onChunkUnload(long chunkKey) {
      HashSet set = (HashSet)BEDS_BY_CHUNK.get(chunkKey);
      if (set != null) {
         for (BlockPos pos : (Iterable<BlockPos>)(Iterable)set) {
            TRACKED_BED_POSITIONS.remove(pos);
            this.cachedBedDefenses.remove(pos);
         }

         BEDS_BY_CHUNK.remove(chunkKey);
      }
   }

   private void trackBedPosition(BlockPos pos) {
      TRACKED_BED_POSITIONS.put(pos, Boolean.TRUE);
      long l = ChunkPos.toLong(pos.getX() >> 4, pos.getZ() >> 4);
      ((java.util.Collection)BEDS_BY_CHUNK.computeIfAbsent(l, obj -> new HashSet<>())).add(pos);
   }

   private void untrackBedPosition(BlockPos pos) {
      TRACKED_BED_POSITIONS.remove(pos);
      this.cachedBedDefenses.remove(pos);
      long l = ChunkPos.toLong(pos.getX() >> 4, pos.getZ() >> 4);
      HashSet set = (HashSet)BEDS_BY_CHUNK.get(l);
      if (set != null) {
         set.remove(pos);
         if (set.isEmpty()) {
            BEDS_BY_CHUNK.remove(l);
         }
      }
   }

   @Override
   public void onTick() {
      if (mc.player != null && mc.world != null) {
         long currentTimeMs = System.currentTimeMillis();
         if (currentTimeMs - this.lastScanTimeMs >= 500L) {
            this.lastScanTimeMs = currentTimeMs;
            double value = this.displayDistance.getValue();
            int value2 = (int)this.scanRadius.getValue();
            LinkedHashMap map = new LinkedHashMap();

            for (BlockPos pos : (Iterable<BlockPos>)(Iterable)TRACKED_BED_POSITIONS.keySet()) {
               if (!(mc.player.distanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > value)) {
                  map.put(pos, this.scanBedDefenseLayers(pos, value2));
               }
            }

            this.cachedBedDefenses.clear();
            this.cachedBedDefenses.putAll(map);
         }
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (mc.player != null && mc.world != null && !this.cachedBedDefenses.isEmpty()) {
         Window sr = new Window(mc);
         LinkedHashMap map = new LinkedHashMap();

         for (BlockPos pos : (Iterable<BlockPos>)(Iterable)this.cachedBedDefenses.keySet()) {
            double d = pos.getX() + 0.5;
            double d2 = pos.getY() + 1.4;
            double d3 = pos.getZ() + 0.5;
            map.put(
               pos,
               ProjectionUtil.project3DTo2D(
                  d - mc.getEntityRenderDispatcher().getRenderPosX(),
                  d2 - mc.getEntityRenderDispatcher().getRenderPosY(),
                  d3 - mc.getEntityRenderDispatcher().getRenderPosZ(),
                  sr
               )
            );
         }

         this.projectedBedCoords.clear();
         this.projectedBedCoords.putAll(map);
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      if (mc.player != null && mc.world != null && !this.cachedBedDefenses.isEmpty() && !this.projectedBedCoords.isEmpty()) {
         for (Entry entry : (Iterable<Entry>)(Iterable)this.cachedBedDefenses.entrySet()) {
            BlockPos key = (BlockPos)entry.getKey();
            BedDefenseLayers value = (BedDefenseLayers)entry.getValue();
            Vec3d vec = (Vec3d)this.projectedBedCoords.get(key);
            if (vec != null && !(vec.z < 0.0) && !(vec.z > 1.0)) {
               double xCoord = vec.x;
               double yCoord = vec.y;
               GlStateManager.pushMatrix();
               double value2 = this.scale.getValue();
               GlStateManager.translated(xCoord, yCoord, 0.0);
               GlStateManager.scaled(value2, value2, 1.0);
               GlStateManager.translated(-xCoord, -yCoord, 0.0);
               this.renderBedPlate(xCoord, yCoord, value, key);
               GlStateManager.popMatrix();
            }
         }

         RenderUtil.resetGlColorState();
      }
   }

   private void renderBedPlate(double d, double d2, BedDefenseLayers bedDefenseLayers, BlockPos pos) {
      byte b = 4;
      byte b2 = 16;
      byte b3 = 2;
      int fontheight = mc.textRenderer.fontHeight;
      String str = null;
      int n = 0;
      if (this.showDistance.getValue()) {
         double distance = mc.player.distanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
         str = "§7" + String.format("%.1f", distance) + "m";
         n = mc.textRenderer.getWidth(str);
      }

      if (bedDefenseLayers.blocks.isEmpty()) {
         String str2 = "§cUnprotected";
         double stringWidth = mc.textRenderer.getWidth(str2);
         double d3 = Math.max(stringWidth, n) + b * 2;
         double d4 = fontheight + (str != null ? fontheight + 2 : 0) + b * 2;
         double d5 = d - d3 / 2.0;
         double d6 = d2 - d4 - 2.0;
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderUnprotectedBackground(d5, d6, d3, d4, shaderRenderPass));
         mc.textRenderer.drawWithShadow(str2, (float)(d - stringWidth / 2.0), (float)(d6 + b), -1);
         if (str != null) {
            mc.textRenderer.drawWithShadow(str, (float)(d - n / 2.0F), (float)(d6 + b + fontheight + 2.0), -1);
         }
      } else {
         int size = bedDefenseLayers.blocks.size();
         int n2 = size * b2 + (size - 1) * b3;
         double d7 = Math.max(n2, n) + b * 2;
         double d8 = b + (str != null ? fontheight + 3 : 0) + b2 + b;
         double d9 = d - d7 / 2.0;
         double d10 = d2 - d8 - 2.0;
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass2 -> this.renderProtectedBackground(d9, d10, d7, d8, shaderRenderPass2));
         double d11 = d10 + b;
         if (str != null) {
            mc.textRenderer.drawWithShadow(str, (float)(d - n / 2.0F), (float)d11, -1);
            d11 += fontheight + 3;
         }

         int n3 = (int)d - n2 / 2;
         Lighting.turnOnGui();

         for (int i = 0; i < size; i++) {
            Block block = (Block)bedDefenseLayers.blocks.get(i);
            int n4 = n3 + i * (b2 + b3);
            if (Item.byBlock(block) != null) {
               RenderUtil.renderItemIntoGuiElevated(new ItemStack(block), n4, (int)d11, false);
            }
         }

         Lighting.turnOff();
      }
   }

   private BedDefenseLayers scanBedDefenseLayers(BlockPos pos, int n) {
      BlockState blockState = mc.world.getBlockState(pos);
      if (blockState.getBlock() != Blocks.BED) {
         return new BedDefenseLayers(null);
      }

      BlockPos pos2 = pos.offset((Direction)blockState.get(BedBlock.FACING));
      int y = pos.getY();
      HashSet set = new HashSet();
      set.add(pos);
      set.add(pos2);
      Set<BlockPos> set2 = new HashSet<>();
      set2.add(pos);
      set2.add(pos2);
      LinkedHashSet set3 = new LinkedHashSet();

      for (int i = 1; i <= n; i++) {
         LinkedHashSet set4 = new LinkedHashSet();

         for (BlockPos pos3 : set2) {
            for (Direction facing : Direction.values()) {
               if (facing != Direction.DOWN || pos3.getY() > y) {
                  BlockPos pos4 = pos3.offset(facing);
                  if (set.add(pos4) && pos4.getY() >= y) {
                     Block block = mc.world.getBlockState(pos4).getBlock();
                     if (block != Blocks.BED && block != Blocks.AIR) {
                        set3.add(block);
                        set4.add(pos4);
                     }
                  }
               }
            }
         }

         set2 = set4;
         if (set4.isEmpty()) {
            break;
         }
      }

      java.util.ArrayList list = new java.util.ArrayList(set3);
      list.sort(Comparator.comparingDouble(obj -> getBlockSortKey((Block)obj)));
      BedDefenseLayers bedDefenseLayers = new BedDefenseLayers(null);
      bedDefenseLayers.blocks = list;
      return bedDefenseLayers;
   }

   private void clearTrackedBeds() {
      TRACKED_BED_POSITIONS.clear();
      BEDS_BY_CHUNK.clear();
      this.cachedBedDefenses.clear();
      this.projectedBedCoords.clear();
      this.lastScanTimeMs = 0L;
   }

   private static float getBlockDefenseStrength(Block block) {
      if (block == Blocks.OBSIDIAN) {
         return 50.0F;
      }

      if (block == Blocks.END_STONE) {
         return 3.0F;
      }

      if (block == Blocks.IRON_BLOCK) {
         return 5.0F;
      }

      if (block == Blocks.DIAMOND_BLOCK) {
         return 5.0F;
      }

      if (block == Blocks.EMERALD_BLOCK) {
         return 5.0F;
      }

      if (block == Blocks.STAINED_HARDENED_CLAY || block == Blocks.HARDENED_CLAY) {
         return 1.25F;
      }

      if (block == Blocks.COBBLESTONE || block == Blocks.STONE) {
         return 2.0F;
      }

      if (block == Blocks.PLANKS) {
         return 2.0F;
      }

      if (block == Blocks.WOOL) {
         return 0.8F;
      }

      if (block != Blocks.GLASS && block != Blocks.STAINED_GLASS) {
         try {
            return block.getMiningTime(null, null);
         } catch (Exception e) {
            return 1.0F;
         }
      } else {
         return 0.3F;
      }
   }

   private static double getBlockSortKey(Block block) {
      return -getBlockDefenseStrength(block);
   }

   private void renderProtectedBackground(double d, double d2, double d3, double d4, ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawRect(d, d2, d + d3, d2 + d4, ColorUtil.resolvePassColor(shaderRenderPass, this.backgroundColor.getColorInt(0)));
   }

   private void renderUnprotectedBackground(double d, double d2, double d3, double d4, ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawRect(d, d2, d + d3, d2 + d4, ColorUtil.resolvePassColor(shaderRenderPass, this.backgroundColor.getColorInt(0)));
   }
}
