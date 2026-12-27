package net.augustus.modules.render;

import java.awt.Color;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import net.augustus.events.EventNightVision;
import net.augustus.events.listeners.NightVisionListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.render.helper.XRayRenderMode;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.XRayBlockOption;
import net.minecraft.block.Block;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.OreBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.chunk.WorldChunk;

public class XRay extends Module implements NightVisionListener, TickListener {
   public static boolean enabled = false;
   private static BooleanValue antiXray;
   private static BooleanValue simple;
   private static DoubleValue minimumFreeSpace;
   private static boolean lastAntiXrayEnabled;
   private static boolean lastSimpleAntiXrayEnabled;
   private static int lastMinFreeSpace;
   private static HashMap blockOptions = new HashMap();
   private boolean reloadRenderersPending = false;

   public XRay() {
      super("XRay", "Röntgenstrahl", Color.BLUE, Categorys.RENDER);

      for (Identifier location : (Iterable<Identifier>)(Iterable)Block.REGISTRY.keySet()) {
         String resourcePath = location.getPath();
         Block blockFromName = Block.byKey(resourcePath);
         blockOptions.put(
            blockFromName, new XRayBlockOption(this, resourcePath, blockFromName instanceof OreBlock || blockFromName instanceof LiquidBlock, null)
         );
      }

      XRayBlockOption[] xRayBlockOptions = (XRayBlockOption[])blockOptions.values().toArray(new XRayBlockOption[0]);
      Arrays.sort(xRayBlockOptions, Comparator.comparing(XRayBlockOption::getName));
      new MultiOptionSetting(this, "Visible Blocks", xRayBlockOptions);
      antiXray = new BooleanValue(this, "Anti-Xray", false);
      BooleanValue booleanValue = new BooleanValue(this, "Simple", true);
      BooleanValue booleanValue2 = antiXray;
      simple = (BooleanValue)booleanValue.withVisibility(() -> booleanValue2.getValue());
      minimumFreeSpace = new DoubleValue(this, "Minimum free space", 1.0, 1.0, 10.0, 0).visibleWhen(() -> isMinFreeSpaceVisible());
   }

   @Override
   public void onEnable() {
      enabled = true;
      if (mc.worldRenderer != null) {
         mc.worldRenderer.reload();
      }

      this.snapshotAntiXraySettings();
   }

   @Override
   public void onDisable() {
      enabled = false;
      if (mc.worldRenderer != null) {
         mc.worldRenderer.reload();
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(22);
      this.toggleEventSubscription(40);
   }

   public static XRayRenderMode getBlockRenderMode(Block block, BlockState state, BlockPos pos) {
      XRayBlockOption xRayBlockOption = (XRayBlockOption)blockOptions.get(block);
      if (xRayBlockOption == null) {
         return XRayRenderMode.HIDE;
      }

      if (!xRayBlockOption.selected) {
         return XRayRenderMode.HIDE;
      }

      if (antiXray.getValue()) {
         if (simple.getValue()) {
            return XRayRenderMode.NOTHING;
         } else {
            int value = (int)minimumFreeSpace.getValue();
            if (hasTranslucentExposure(pos, Direction.UP, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else if (hasTranslucentExposure(pos, Direction.DOWN, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else if (hasTranslucentExposure(pos, Direction.EAST, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else if (hasTranslucentExposure(pos, Direction.WEST, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else if (hasTranslucentExposure(pos, Direction.NORTH, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else {
               return hasTranslucentExposure(pos, Direction.SOUTH, value) ? XRayRenderMode.FORCE_VISIBLE : XRayRenderMode.HIDE;
            }
         }
      } else {
         return XRayRenderMode.FORCE_VISIBLE;
      }
   }

   private static boolean hasTranslucentExposure(BlockPos pos, Direction facing, int n) {
      for (int i = 1; i <= n; i++) {
         int n2 = pos.getY() + i * facing.getOffsetY();
         if (n2 < 0 || n2 > 255) {
            return false;
         }

         int n3 = pos.getX() + facing.getOffsetX() * i;
         int n4 = pos.getZ() + facing.getOffsetZ() * i;
         WorldChunk chunkFromBlockCoords = mc.world.getChunkFromBlockCoords(n3, n4);
         if (chunkFromBlockCoords.isEmpty()) {
            return false;
         }

         if (!mc.world.getBlockStateFromChunk(chunkFromBlockCoords, n3, pos.getY() + facing.getOffsetY() * i, n4).getBlock().isTranslucent()) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void onNightVision(EventNightVision event) {
      event.setEnabled(true);
   }

   @Override
   public void onFogNightVision(EventNightVision event) {
      event.setEnabled(true);
   }

   @Override
   public void onEarlyTick() {
      if (this.reloadRenderersPending) {
         this.reloadRenderersPending = false;
         mc.worldRenderer.reload();
      }

      if (antiXray.getValue() != lastAntiXrayEnabled
         || lastAntiXrayEnabled
            && (lastSimpleAntiXrayEnabled != simple.getValue() || !lastSimpleAntiXrayEnabled && lastMinFreeSpace != minimumFreeSpace.getValue())) {
         mc.worldRenderer.reload();
         this.snapshotAntiXraySettings();
      }
   }

   private void snapshotAntiXraySettings() {
      lastMinFreeSpace = (int)minimumFreeSpace.getValue();
      lastAntiXrayEnabled = antiXray.getValue();
      lastSimpleAntiXrayEnabled = simple.getValue();
   }

   private static boolean isMinFreeSpaceVisible() {
      return antiXray.getValue() && !simple.getValue();
   }

   public static boolean setReloadRenderersPending(XRay xRay, boolean flag) {
      return xRay.reloadRenderersPending = flag;
   }
}
