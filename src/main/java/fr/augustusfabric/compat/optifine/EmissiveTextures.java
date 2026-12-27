package fr.augustusfabric.compat.optifine;

import java.util.Map;
import net.minecraft.unmapped.C_65241354;

public final class EmissiveTextures {
   private EmissiveTextures() {
   }

   public static boolean isActive() {
      return false;
   }

   public static C_65241354 getEmissiveTexture(C_65241354 texture, Map map) {
      return texture;
   }

   public static void beginRender() {
   }

   public static void beginRenderEmissive() {
   }

   public static void endRender() {
   }

   public static void endRenderEmissive() {
   }

   public static boolean hasEmissive() {
      return false;
   }
}
