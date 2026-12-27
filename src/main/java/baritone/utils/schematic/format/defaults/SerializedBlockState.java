package baritone.utils.schematic.format.defaults;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Property;
import net.minecraft.resource.Identifier;

public final class SerializedBlockState {
   private static final Pattern REGEX = Pattern.compile("(?<location>(\\w+:)?\\w+)(\\[(?<properties>(\\w+=\\w+,?)+)])?");
   private final Identifier resourceLocation;
   private final Map properties;
   private BlockState blockState;

   private static BlockState setPropertyValue(BlockState state, Property property, String str) {
      return state.set(property, state.get(property));
   }

   public static BlockState getBlockState(SerializedBlockState serializedBlockState) {
      return serializedBlockState.deserialize();
   }

   private BlockState deserialize() {
      if (this.blockState == null) {
         Block object = (Block)Block.REGISTRY.get(this.resourceLocation);
         this.blockState = object.defaultState();
         this.properties.keySet().stream().sorted((obj, obj2) -> ((String)obj).compareTo((String)obj2)).forEachOrdered(obj3 -> {
            Property property = null;

            for (Property property2 : (Iterable<Property>)(Iterable)object.stateDefinition().properties()) {
               if (property2.getName().equals(obj3)) {
                  property = property2;
                  break;
               }
            }

            if (property != null) {
               this.blockState = setPropertyValue(this.blockState, property, (String)this.properties.get(obj3));
            }
         });
      }

      return this.blockState;
   }

   private static SerializedBlockState getFromString(String str) {
      Matcher matcher = REGEX.matcher(str);
      if (!matcher.matches()) {
         return null;
      }

      try {
         String str2 = matcher.group("location");
         String str3 = matcher.group("properties");
         Identifier location = new Identifier(str2);
         HashMap map = new HashMap();
         if (str3 != null) {
            for (String str4 : str3.split(",")) {
               String[] strings = str4.split("=");
               map.put(strings[0], strings[1]);
            }
         }

         return new SerializedBlockState(location, map);
      } catch (Exception e) {
         e.printStackTrace();
         return null;
      }
   }

   private SerializedBlockState(Identifier location, Map map) {
      this.resourceLocation = location;
      this.properties = map;
   }

   public static SerializedBlockState fromString(String str) {
      return getFromString(str);
   }
}
