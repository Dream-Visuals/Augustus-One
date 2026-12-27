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
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_60779176;
import net.minecraft.unmapped.C_81592558;

public class XRay extends Module implements NightVisionListener, TickListener {
   public static boolean enabled = false;
   private static BooleanValue antiXray;
   private static BooleanValue simple;
   private static DoubleValue minimumFreeSpace;
   private static boolean lastAntiXrayEnabled;
   private static boolean lastSimpleAntiXrayEnabled;
   private static int lastMinFreeSpace;
   private static HashMap<Object, XRayBlockOption> blockOptions = new HashMap();
   private boolean reloadRenderersPending = false;

   public XRay() {
      super("XRay", "Röntgenstrahl", Color.BLUE, Categorys.RENDER);

      for (C_22168528 location : C_81592558.f_83036452.m_71903807()) {
         String resourcePath = location.m_88974028();
         C_81592558 blockFromName = C_81592558.m_58693857(resourcePath);
         blockOptions.put(
            blockFromName, new XRayBlockOption(this, resourcePath, blockFromName instanceof C_60779176 || blockFromName instanceof C_13709197, null)
         );
      }

      XRayBlockOption[] xRayBlockOptions = blockOptions.values().toArray(new XRayBlockOption[0]);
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
      if (mc.f_48619021 != null) {
         mc.f_48619021.m_12518137();
      }

      this.snapshotAntiXraySettings();
   }

   @Override
   public void onDisable() {
      enabled = false;
      if (mc.f_48619021 != null) {
         mc.f_48619021.m_12518137();
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(22);
      this.toggleEventSubscription(40);
   }

   public static XRayRenderMode getBlockRenderMode(C_81592558 block, C_15815210 state, C_32594356 pos) {
      XRayBlockOption xRayBlockOption = (XRayBlockOption)blockOptions.get(block);
      if (xRayBlockOption == null) {
         return XRayRenderMode.HIDE;
      } else if (!xRayBlockOption.selected) {
         return XRayRenderMode.HIDE;
      } else if (antiXray.getValue()) {
         if (simple.getValue()) {
            return XRayRenderMode.NOTHING;
         } else {
            int value = (int)minimumFreeSpace.getValue();
            if (hasTranslucentExposure(pos, C_28786548.f_59813843, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else if (hasTranslucentExposure(pos, C_28786548.f_49145803, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else if (hasTranslucentExposure(pos, C_28786548.f_13837784, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else if (hasTranslucentExposure(pos, C_28786548.f_22873477, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else if (hasTranslucentExposure(pos, C_28786548.f_85894169, value)) {
               return XRayRenderMode.FORCE_VISIBLE;
            } else {
               return hasTranslucentExposure(pos, C_28786548.f_69435489, value) ? XRayRenderMode.FORCE_VISIBLE : XRayRenderMode.HIDE;
            }
         }
      } else {
         return XRayRenderMode.FORCE_VISIBLE;
      }
   }

   private static boolean hasTranslucentExposure(C_32594356 pos, C_28786548 facing, int n) {
      for (int i = 1; i <= n; i++) {
         int n2 = pos.m_62825721() + i * facing.m_29389506();
         if (n2 < 0 || n2 > 255) {
            return false;
         }

         int n3 = pos.m_32364273() + facing.m_48689500() * i;
         int n4 = pos.m_23514936() + facing.m_22521050() * i;
         C_14917579 chunkFromBlockCoords = mc.f_26407825.getChunkFromBlockCoords(n3, n4);
         if (chunkFromBlockCoords.m_44951106()) {
            return false;
         }

         if (!mc.f_26407825.getBlockStateFromChunk(chunkFromBlockCoords, n3, pos.m_62825721() + facing.m_29389506() * i, n4).m_41958956().m_90880983()) {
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
         mc.f_48619021.m_12518137();
      }

      if (antiXray.getValue() != lastAntiXrayEnabled
         || lastAntiXrayEnabled
            && (lastSimpleAntiXrayEnabled != simple.getValue() || !lastSimpleAntiXrayEnabled && lastMinFreeSpace != minimumFreeSpace.getValue())) {
         mc.f_48619021.m_12518137();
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
