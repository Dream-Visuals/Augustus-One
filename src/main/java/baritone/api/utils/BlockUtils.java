package baritone.api.utils;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_81592558;

public class BlockUtils {
   private static transient Map resourceCache = new HashMap();

   public static C_81592558 stringToBlockNullable(String str) {
      C_81592558 block = (C_81592558)resourceCache.get(str);
      if (block != null) {
         return block;
      } else if (resourceCache.containsKey(str)) {
         return null;
      } else {
         block = C_81592558.m_58693857(str.contains(":") ? str : "minecraft:" + str);
         HashMap map = new HashMap(resourceCache);
         map.put(str, block);
         resourceCache = map;
         return block;
      }
   }

   public static C_81592558 stringToBlockRequired(String str) {
      C_81592558 block = stringToBlockNullable(str);
      if (block == null) {
         throw new IllegalArgumentException(String.format("Invalid block name %s", str));
      } else {
         return block;
      }
   }

   public static String blockToString(C_81592558 block) {
      C_22168528 nameForObject = (C_22168528)C_81592558.f_83036452.m_55287479(block);
      String resourcePath = nameForObject.m_88974028();
      if (!nameForObject.m_28565097().equals("minecraft")) {
         resourcePath = nameForObject.toString();
      }

      return resourcePath;
   }

   private BlockUtils() {
   }
}
