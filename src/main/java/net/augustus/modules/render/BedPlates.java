package net.augustus.modules.render;

import com.google.common.collect.Maps;
import fr.augustusfabric.added.PacketUtilsStatics;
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
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97313606;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_75957563.C_68309369;

public class BedPlates extends Module implements RenderListener, RenderBlockListener, TickListener, LoadWorldListener, ChunkUnloadListener, BlockChangeListener {
   private final DoubleValue displayDistance = new DoubleValue(this, "DisplayDistance", 40.0, 5.0, 100.0, 0);
   private final DoubleValue scanRadius = new DoubleValue(this, "ScanRadius", 3.0, 1.0, 5.0, 0);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 1.0, 0.5, 3.0, 2);
   private final BooleanValue showDistance = new BooleanValue(this, "ShowDistance", true);
   private final ColorSetting backgroundColor = new ColorSetting(this, "Background", new Color(0, 0, 0, 140));
   private final BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this);
   private static final Map<C_32594356, Object> TRACKED_BED_POSITIONS = Maps.newConcurrentMap();
   private static final Map<Long, HashSet<C_32594356>> BEDS_BY_CHUNK = Maps.newConcurrentMap();
   private static final long SCAN_INTERVAL_MS = 500L;
   private long lastScanTimeMs = 0L;
   private final Map<C_32594356, Object> cachedBedDefenses = new LinkedHashMap();
   private final Map projectedBedCoords = new LinkedHashMap();

   public BedPlates() {
      super("BedPlates", "BettVerteidigung", new Color(255, 85, 85), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      this.clearTrackedBeds();
      mc.f_48619021.m_12518137();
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
      C_15815210 blockState = event.getBlockState();
      if (blockState != null && blockState.m_41958956() == C_53524147.f_43394770 && blockState.m_55588988(C_75957563.f_65057992) == C_68309369.f_03685706) {
         C_32594356 immutableBlockPos = event.getImmutableBlockPos();
         if (immutableBlockPos != null && !TRACKED_BED_POSITIONS.containsKey(immutableBlockPos)) {
            PacketUtilsStatics.runOnMainThreadImmediate(() -> this.trackBedPosition(immutableBlockPos));
         }
      }
   }

   @Override
   public void onBlockChange(EventBlockChange event) {
      C_32594356 blockPos = event.getBlockPos();
      C_15815210 blockState = event.getBlockState();
      if (TRACKED_BED_POSITIONS.containsKey(blockPos)) {
         if (blockState == null || blockState.m_41958956() != C_53524147.f_43394770 || blockState.m_55588988(C_75957563.f_65057992) != C_68309369.f_03685706) {
            PacketUtilsStatics.runOnMainThreadImmediate(() -> this.untrackBedPosition(blockPos));
         }
      } else if (blockState != null
         && blockState.m_41958956() == C_53524147.f_43394770
         && blockState.m_55588988(C_75957563.f_65057992) == C_68309369.f_03685706) {
         PacketUtilsStatics.runOnMainThreadImmediate(() -> this.trackBedPosition(blockPos));
      }
   }

   @Override
   public void onChunkUnload(long chunkKey) {
      HashSet<C_32594356> set = (HashSet)BEDS_BY_CHUNK.get(chunkKey);
      if (set != null) {
         for (C_32594356 pos : set) {
            TRACKED_BED_POSITIONS.remove(pos);
            this.cachedBedDefenses.remove(pos);
         }

         BEDS_BY_CHUNK.remove(chunkKey);
      }
   }

   private void trackBedPosition(C_32594356 pos) {
      TRACKED_BED_POSITIONS.put(pos, Boolean.TRUE);
      long l = C_97313606.m_72770831(pos.m_32364273() >> 4, pos.m_23514936() >> 4);
      BEDS_BY_CHUNK.computeIfAbsent(l, obj -> new HashSet<>()).add(pos);
   }

   private void untrackBedPosition(C_32594356 pos) {
      TRACKED_BED_POSITIONS.remove(pos);
      this.cachedBedDefenses.remove(pos);
      long l = C_97313606.m_72770831(pos.m_32364273() >> 4, pos.m_23514936() >> 4);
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
      if (mc.f_28396371 != null && mc.f_26407825 != null) {
         long currentTimeMs = System.currentTimeMillis();
         if (currentTimeMs - this.lastScanTimeMs >= 500L) {
            this.lastScanTimeMs = currentTimeMs;
            double value = this.displayDistance.getValue();
            int value2 = (int)this.scanRadius.getValue();
            LinkedHashMap map = new LinkedHashMap();

            for (C_32594356 pos : TRACKED_BED_POSITIONS.keySet()) {
               if (!(mc.f_28396371.m_65039111(pos.m_32364273() + 0.5, pos.m_62825721() + 0.5, pos.m_23514936() + 0.5) > value)) {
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
      if (mc.f_28396371 != null && mc.f_26407825 != null && !this.cachedBedDefenses.isEmpty()) {
         C_43718703 sr = new C_43718703(mc);
         LinkedHashMap map = new LinkedHashMap();

         for (C_32594356 pos : this.cachedBedDefenses.keySet()) {
            double d = pos.m_32364273() + 0.5;
            double d2 = pos.m_62825721() + 1.4;
            double d3 = pos.m_23514936() + 0.5;
            map.put(
               pos,
               ProjectionUtil.project3DTo2D(d - mc.m_64046137().getRenderPosX(), d2 - mc.m_64046137().getRenderPosY(), d3 - mc.m_64046137().getRenderPosZ(), sr)
            );
         }

         this.projectedBedCoords.clear();
         this.projectedBedCoords.putAll(map);
      }
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (mc.f_28396371 != null && mc.f_26407825 != null && !this.cachedBedDefenses.isEmpty() && !this.projectedBedCoords.isEmpty()) {
         for (Entry entry : this.cachedBedDefenses.entrySet()) {
            C_32594356 key = (C_32594356)entry.getKey();
            BedDefenseLayers value = (BedDefenseLayers)entry.getValue();
            C_94584382 vec = (C_94584382)this.projectedBedCoords.get(key);
            if (vec != null && !(vec.f_88390642 < 0.0) && !(vec.f_88390642 > 1.0)) {
               double xCoord = vec.f_96140729;
               double yCoord = vec.f_95060918;
               C_37925375.m_55305366();
               double value2 = this.scale.getValue();
               C_37925375.m_89474766(xCoord, yCoord, 0.0);
               C_37925375.m_55521633(value2, value2, 1.0);
               C_37925375.m_89474766(-xCoord, -yCoord, 0.0);
               this.renderBedPlate(xCoord, yCoord, value, key);
               C_37925375.m_23590488();
            }
         }

         RenderUtil.resetGlColorState();
      }
   }

   private void renderBedPlate(double d, double d2, BedDefenseLayers bedDefenseLayers, C_32594356 pos) {
      byte b = 4;
      byte b2 = 16;
      byte b3 = 2;
      int fontheight = mc.f_21497584.f_30706543;
      String str = null;
      int n = 0;
      if (this.showDistance.getValue()) {
         double distance = mc.f_28396371.m_65039111(pos.m_32364273() + 0.5, pos.m_62825721() + 0.5, pos.m_23514936() + 0.5);
         str = "§7" + String.format("%.1f", distance) + "m";
         n = mc.f_21497584.m_09235706(str);
      }

      if (bedDefenseLayers.blocks.isEmpty()) {
         String str2 = "§cUnprotected";
         double stringWidth = mc.f_21497584.m_09235706(str2);
         double d3 = Math.max(stringWidth, (double)n) + b * 2;
         double d4 = fontheight + (str != null ? fontheight + 2 : 0) + b * 2;
         double d5 = d - d3 / 2.0;
         double d6 = d2 - d4 - 2.0;
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderUnprotectedBackground(d5, d6, d3, d4, shaderRenderPass));
         mc.f_21497584.m_27673420(str2, (float)(d - stringWidth / 2.0), (float)(d6 + b), -1);
         if (str != null) {
            mc.f_21497584.m_27673420(str, (float)(d - n / 2.0F), (float)(d6 + b + fontheight + 2.0), -1);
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
            mc.f_21497584.m_27673420(str, (float)(d - n / 2.0F), (float)d11, -1);
            d11 += fontheight + 3;
         }

         int n3 = (int)d - n2 / 2;
         C_14999373.m_28358909();

         for (int i = 0; i < size; i++) {
            C_81592558 block = (C_81592558)bedDefenseLayers.blocks.get(i);
            int n4 = n3 + i * (b2 + b3);
            if (C_98888256.m_11873116(block) != null) {
               RenderUtil.renderItemIntoGuiElevated(new C_88708284(block), n4, (int)d11, false);
            }
         }

         C_14999373.m_94129982();
      }
   }

   private BedDefenseLayers scanBedDefenseLayers(C_32594356 pos, int n) {
      C_15815210 blockState = mc.f_26407825.m_77852500(pos);
      if (blockState.m_41958956() != C_53524147.f_43394770) {
         return new BedDefenseLayers(null);
      } else {
         C_32594356 pos2 = pos.m_39481470((C_28786548)blockState.m_55588988(C_75957563.f_68133861));
         int y = pos.m_62825721();
         HashSet set = new HashSet();
         set.add(pos);
         set.add(pos2);
         Set<C_32594356> set2 = new HashSet<>();
         set2.add(pos);
         set2.add(pos2);
         LinkedHashSet set3 = new LinkedHashSet();

         for (int i = 1; i <= n; i++) {
            LinkedHashSet set4 = new LinkedHashSet();

            for (C_32594356 pos3 : set2) {
               for (C_28786548 facing : C_28786548.values()) {
                  if (facing != C_28786548.f_49145803 || pos3.m_62825721() > y) {
                     C_32594356 pos4 = pos3.m_39481470(facing);
                     if (set.add(pos4) && pos4.m_62825721() >= y) {
                        C_81592558 block = mc.f_26407825.m_77852500(pos4).m_41958956();
                        if (block != C_53524147.f_43394770 && block != C_53524147.f_11276734) {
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
         list.sort(Comparator.comparingDouble(obj -> getBlockSortKey((C_81592558)obj)));
         BedDefenseLayers bedDefenseLayers = new BedDefenseLayers(null);
         bedDefenseLayers.blocks = list;
         return bedDefenseLayers;
      }
   }

   private void clearTrackedBeds() {
      TRACKED_BED_POSITIONS.clear();
      BEDS_BY_CHUNK.clear();
      this.cachedBedDefenses.clear();
      this.projectedBedCoords.clear();
      this.lastScanTimeMs = 0L;
   }

   private static float getBlockDefenseStrength(C_81592558 block) {
      if (block == C_53524147.f_17954586) {
         return 50.0F;
      } else if (block == C_53524147.f_97447241) {
         return 3.0F;
      } else if (block == C_53524147.f_20528538) {
         return 5.0F;
      } else if (block == C_53524147.f_17806193) {
         return 5.0F;
      } else if (block == C_53524147.f_28383203) {
         return 5.0F;
      } else if (block == C_53524147.f_61414588 || block == C_53524147.f_23521663) {
         return 1.25F;
      } else if (block == C_53524147.f_57569845 || block == C_53524147.f_55862445) {
         return 2.0F;
      } else if (block == C_53524147.f_63873065) {
         return 2.0F;
      } else if (block == C_53524147.f_06064716) {
         return 0.8F;
      } else if (block != C_53524147.f_75048302 && block != C_53524147.f_21511884) {
         try {
            return block.m_01230849(null, null);
         } catch (Exception e) {
            return 1.0F;
         }
      } else {
         return 0.3F;
      }
   }

   private static double getBlockSortKey(C_81592558 block) {
      return -getBlockDefenseStrength(block);
   }

   private void renderProtectedBackground(double d, double d2, double d3, double d4, ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawRect(d, d2, d + d3, d2 + d4, ColorUtil.resolvePassColor(shaderRenderPass, this.backgroundColor.getColorInt(0)));
   }

   private void renderUnprotectedBackground(double d, double d2, double d3, double d4, ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawRect(d, d2, d + d3, d2 + d4, ColorUtil.resolvePassColor(shaderRenderPass, this.backgroundColor.getColorInt(0)));
   }
}
