package baritone.api.utils;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.resource.Identifier;

public class BlockUtils {
   private static transient Map resourceCache = new HashMap();

   public static Block stringToBlockNullable(String str) {
      Block block = (Block)resourceCache.get(str);
      if (block != null) {
         return block;
      }

      if (resourceCache.containsKey(str)) {
         return null;
      }

      block = Block.byKey(str.contains(":") ? str : "minecraft:" + str);
      HashMap map = new HashMap(resourceCache);
      map.put(str, block);
      resourceCache = map;
      return block;
   }

   public static Block stringToBlockRequired(String str) {
      Block block = stringToBlockNullable(str);
      if (block == null) {
         throw new IllegalArgumentException(String.format("Invalid block name %s", str));
      } else {
         return block;
      }
   }

   public static String blockToString(Block block) {
      Identifier nameForObject = (Identifier)Block.REGISTRY.getKey(block);
      String resourcePath = nameForObject.getPath();
      if (!nameForObject.getNamespace().equals("minecraft")) {
         resourcePath = nameForObject.toString();
      }

      return resourcePath;
   }

   private BlockUtils() {
   }
}
