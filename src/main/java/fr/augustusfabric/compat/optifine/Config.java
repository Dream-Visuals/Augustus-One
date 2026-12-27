package fr.augustusfabric.compat.optifine;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24384787;
import org.lwjgl.opengl.DisplayMode;

public final class Config {
   public static boolean zoomMode;
   public static boolean zoomSmoothCamera;

   private Config() {
   }

   public static boolean isShaderPackLoaded() {
      return false;
   }

   public static boolean isFastRender() {
      return Boolean.getBoolean("augustus.nohudblur");
   }

   public static boolean isAntialiasing() {
      return false;
   }

   public static boolean isAnisotropicFiltering() {
      return false;
   }

   public static boolean isCustomColors() {
      return false;
   }

   public static boolean isCustomGuis() {
      return false;
   }

   public static boolean isRandomEntities() {
      return false;
   }

   public static C_24384787 getRenderGlobal() {
      Minecraft mc = Minecraft.m_20213497();
      return mc != null ? mc.f_48619021 : null;
   }

   public static DisplayMode[] getDisplayModes() {
      return new DisplayMode[0];
   }

   public static String[] getFullscreenModes() {
      return new String[0];
   }

   public static boolean isVignetteEnabled() {
      Minecraft mc = Minecraft.m_20213497();
      return mc != null && mc.f_58088711 != null && mc.f_58088711.f_76039125;
   }

   public static boolean isDynamicFov() {
      return true;
   }

   public static int limit(int val, int min, int max) {
      return val < min ? min : (val > max ? max : val);
   }

   public static boolean isCustomItems() {
      return false;
   }

   public static boolean isDynamicLights() {
      return false;
   }

   public static boolean isMipmaps() {
      return false;
   }

   public static boolean isRenderRegions() {
      return false;
   }

   public static void showGuiMessage(String str, String str2) {
   }
}
