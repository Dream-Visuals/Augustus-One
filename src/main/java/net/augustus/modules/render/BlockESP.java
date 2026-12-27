package net.augustus.modules.render;

import com.google.common.collect.Maps;
import fr.augustusfabric.added.PacketUtilsStatics;
import java.awt.Color;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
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
import net.augustus.render.CubeVboBatchRenderer;
import net.augustus.render.RenderUtil;
import net.augustus.render.VboCubeEntry;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.BlockEspBlockOption;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_97313606;

public class BlockESP extends Module implements RenderListener, RenderBlockListener, TickListener, LoadWorldListener, ChunkUnloadListener, BlockChangeListener {
   private final StringValue mode = (StringValue)new StringValue(this, "Mode", "Old", new String[]{"Old", "New"})
      .withChangeListener(() -> this.onRenderModeChanged());
   private final BooleanValue oneColor = new BooleanValue(this, "OneColor", true);
   public final ColorSetting color2;
   public final DoubleValue lineWidth;
   public final BlurShadowSettings blurShadowSettings;
   private static final HashMap<Object, BlockEspBlockOption> BLOCK_OPTIONS = new HashMap();
   private static final Map<C_32594356, Object> TRACKED_BLOCK_CUBES = Maps.newConcurrentMap();
   private static final Map TRACKED_BLOCK_OPTIONS = Maps.newConcurrentMap();
   private static final Map<Long, Set<C_32594356>> BLOCKS_BY_CHUNK = Maps.newConcurrentMap();
   private long lastColorUpdateMs;
   private CubeVboBatchRenderer cubeVboBatchRenderer;
   private boolean needsRendererReload;

   public BlockESP() {
      super("BlockESP", "BlockDurchWandSehen", new Color(171, 9, 41), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "Color", new Color(21, 121, 230, 65));
      BooleanValue oneColor2 = this.oneColor;
      this.color2 = (ColorSetting)colorSetting.withVisibility(() -> oneColor2.getValue());
      DoubleValue lineWidthSetting = new DoubleValue(this, "LineWidth", 6.0, 0.0, 15.0, 0);
      SettingVisibilityCondition condition2 = () -> this.mode.getSelectedValue().equals("Old");
      this.lineWidth = lineWidthSetting.visibleWhen(condition2);
      this.blurShadowSettings = new BlurShadowSettings(this).disableBlurByDefault().withCustomShadowColor(Color.black);
      this.lastColorUpdateMs = 0L;
      this.cubeVboBatchRenderer = new CubeVboBatchRenderer(200);
      this.needsRendererReload = false;

      for (C_22168528 location : C_81592558.f_83036452.m_71903807()) {
         String resourcePath = location.m_88974028();
         C_81592558 blockFromName = C_81592558.m_58693857(resourcePath);
         BLOCK_OPTIONS.put(blockFromName, new BlockEspBlockOption(this, resourcePath, blockFromName == C_53524147.f_43394770, null));
      }

      BlockEspBlockOption[] blockEspBlockOptions = BLOCK_OPTIONS.values().toArray(new BlockEspBlockOption[0]);
      Arrays.sort(blockEspBlockOptions, Comparator.comparing(BlockEspBlockOption::getName));
      new MultiOptionSetting(this, "Blocks", blockEspBlockOptions);

      for (BlockEspBlockOption blockEspBlockOption : blockEspBlockOptions) {
         BlockEspBlockOption.initOptionColorSetting(blockEspBlockOption);
      }
   }

   @Override
   public void onEnable() {
      this.clearTrackedBlocks();
      mc.f_48619021.m_12518137();
   }

   @Override
   public void onDisable() {
      this.clearTrackedBlocks();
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
   public void onTick() {
      if (this.needsRendererReload) {
         mc.f_48619021.m_12518137();
         this.needsRendererReload = false;
      }
   }

   @Override
   public void onBlockChange(EventBlockChange event) {
      C_32594356 blockPos = event.getBlockPos();
      if (TRACKED_BLOCK_CUBES.containsKey(blockPos)) {
         C_15815210 blockState = event.getBlockState();
         if (blockState != null && !((BlockEspBlockOption)BLOCK_OPTIONS.get(blockState.m_41958956())).selected) {
            PacketUtilsStatics.runOnMainThreadImmediate(() -> this.handleBlockRemoved(blockPos));
         }
      }
   }

   @Override
   public void onRenderBlock(EventRenderBlock event) {
      BlockEspBlockOption blockEspBlockOption;
      if (TRACKED_BLOCK_CUBES.size() < 2000
         && event.getBlockState() != null
         && event.getBlockState().m_41958956() != C_53524147.f_11276734
         && (blockEspBlockOption = (BlockEspBlockOption)BLOCK_OPTIONS.get(event.getBlockState().m_41958956())).selected) {
         C_32594356 immutableBlockPos = event.getImmutableBlockPos();
         if (immutableBlockPos == null) {
            return;
         }

         if (!TRACKED_BLOCK_CUBES.containsKey(immutableBlockPos)) {
            C_81592558 block = event.getBlockState().m_41958956();
            VboCubeEntry vboCubeEntry = new VboCubeEntry(
               immutableBlockPos.m_32364273() + block.m_48635736(),
               immutableBlockPos.m_62825721() + block.m_87001552(),
               immutableBlockPos.m_23514936() + block.m_31019677(),
               block.m_00876361(),
               block.m_34246495(),
               block.m_61749209()
            );
            PacketUtilsStatics.runOnMainThreadImmediate(() -> this.registerTrackedBlock(immutableBlockPos, vboCubeEntry, blockEspBlockOption));
         }
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.clearTrackedBlocks();
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (mc.f_28396371 != null && mc.f_26407825 != null) {
         RenderUtil.begin3DRender();
         boolean flag = this.mode.getSelectedValue().equals("Old");
         long currentTimeMs = System.currentTimeMillis();
         boolean flag2 = currentTimeMs - this.lastColorUpdateMs > 1L;
         if (flag2) {
            this.lastColorUpdateMs = currentTimeMs;
         }

         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(true, shaderRenderPass -> this.renderTrackedBlocksPass(flag, flag2, shaderRenderPass));
         RenderUtil.end3DRender();
      }
   }

   @Override
   public void onChunkUnload(long chunkKey) {
      HashSet<C_32594356> set = (HashSet)BLOCKS_BY_CHUNK.get(chunkKey);
      if (set != null) {
         for (C_32594356 pos : set) {
            this.removeTrackedBlockEntry(pos, false);
         }

         BLOCKS_BY_CHUNK.remove(chunkKey);
      }
   }

   private void clearTrackedBlocks() {
      TRACKED_BLOCK_CUBES.clear();
      BLOCKS_BY_CHUNK.clear();
      this.cubeVboBatchRenderer.clear();
   }

   private void removeTrackedBlock(C_32594356 pos) {
      this.removeTrackedBlockEntry(pos, true);
   }

   private void removeTrackedBlockEntry(C_32594356 pos, boolean flag) {
      if (this.mode.getSelectedValue().equals("New")) {
         VboCubeEntry vboCubeEntry = (VboCubeEntry)TRACKED_BLOCK_CUBES.get(pos);
         this.cubeVboBatchRenderer.removeCube(vboCubeEntry);
      }

      TRACKED_BLOCK_CUBES.remove(pos);
      TRACKED_BLOCK_OPTIONS.remove(pos);
      if (flag) {
         this.removeFromChunkIndex(pos);
      }
   }

   private void removeFromChunkIndex(C_32594356 pos) {
      long l = C_97313606.m_72770831(pos.m_32364273() >> 4, pos.m_23514936() >> 4);
      HashSet set = (HashSet)BLOCKS_BY_CHUNK.get(l);
      if (set != null) {
         set.remove(pos);
         if (set.isEmpty()) {
            BLOCKS_BY_CHUNK.remove(l);
         }
      }
   }

   private void addTrackedBlockEntry(C_32594356 pos, VboCubeEntry vboCubeEntry, BlockEspBlockOption blockEspBlockOption) {
      TRACKED_BLOCK_CUBES.put(pos, vboCubeEntry);
      TRACKED_BLOCK_OPTIONS.put(pos, blockEspBlockOption);
      BLOCKS_BY_CHUNK.computeIfAbsent(C_97313606.m_72770831(pos.m_32364273() >> 4, pos.m_23514936() >> 4), obj -> new HashSet<>()).add(pos);
   }

   private void renderTrackedBlocksPass(boolean flag, boolean flag2, ShaderRenderPass shaderRenderPass) {
      C_37925375.m_55305366();
      C_37925375.m_64365553(0.0F, 1.0F, 0.0F, 1.0F);
      int n = 0;
      if (flag) {
         for (C_32594356 pos : TRACKED_BLOCK_CUBES.keySet()) {
            if (pos != null) {
               float f = (float)(this.lineWidth.getValue() / 2.0);
               int n2 = this.oneColor.getValue()
                  ? this.color2.getColorInt(n)
                  : ((BlockEspBlockOption)TRACKED_BLOCK_OPTIONS.get(pos)).colorSetting.getColorInt(n);
               double distance = mc.f_28396371.m_65039111(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
               if (distance > 1.0) {
                  double d = 1.0 - distance / 20.0;
                  if (d < 0.3) {
                     d = 0.3;
                  }

                  f *= (float)d;
               }

               RenderUtil.drawBlockEspBox(
                  pos, this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n2), n), 1.0F, f
               );
               n++;
            }
         }
      } else {
         C_37925375.m_89474766(-mc.m_64046137().getRenderPosX(), -mc.m_64046137().getRenderPosY(), -mc.m_64046137().getRenderPosZ());

         for (Entry entry : TRACKED_BLOCK_CUBES.entrySet()) {
            VboCubeEntry value = (VboCubeEntry)entry.getValue();
            C_32594356 key = (C_32594356)entry.getKey();
            if (value != null) {
               if (flag2) {
                  value.setColor(
                        this.oneColor.getValue()
                           ? this.color2.getColorInt(n)
                           : ((BlockEspBlockOption)TRACKED_BLOCK_OPTIONS.get(key)).colorSetting.getColorInt(n)
                     )
                     .flushIfDirty();
               }

               n++;
            }
         }

         this.cubeVboBatchRenderer.render();
      }

      C_37925375.m_23590488();
   }

   private void registerTrackedBlock(C_32594356 pos, VboCubeEntry vboCubeEntry, BlockEspBlockOption blockEspBlockOption) {
      this.addTrackedBlockEntry(pos, vboCubeEntry, blockEspBlockOption);
      if (this.mode.getSelectedValue().equals("New")) {
         this.cubeVboBatchRenderer.addCube(vboCubeEntry);
      }
   }

   private void handleBlockRemoved(C_32594356 pos) {
      this.removeTrackedBlock(pos);
   }

   private void onRenderModeChanged() {
      this.clearTrackedBlocks();
      mc.f_48619021.m_12518137();
   }

   public static void clearTrackedBlocksBridge(BlockESP blockESP) {
      blockESP.clearTrackedBlocks();
   }

   public static boolean setNeedsRendererReload(BlockESP blockESP, boolean flag) {
      return blockESP.needsRendererReload = flag;
   }

   public static BooleanValue getOneColorSetting(BlockESP blockESP) {
      return blockESP.oneColor;
   }
}
