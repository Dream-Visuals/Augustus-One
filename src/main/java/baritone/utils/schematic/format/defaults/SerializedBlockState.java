package baritone.utils.schematic.format.defaults;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_35946071;
import net.minecraft.unmapped.C_81592558;

public final class SerializedBlockState {
   private static final Pattern REGEX = Pattern.compile("(?<location>(\\w+:)?\\w+)(\\[(?<properties>(\\w+=\\w+,?)+)])?");
   private final C_22168528 resourceLocation;
   private final Map properties;
   private C_15815210 blockState;

   private static C_15815210 setPropertyValue(C_15815210 state, C_35946071 property, String str) {
      return state.m_58033855(property, state.m_55588988(property));
   }

   public static C_15815210 getBlockState(SerializedBlockState serializedBlockState) {
      return serializedBlockState.deserialize();
   }

   private C_15815210 deserialize() {
      if (this.blockState == null) {
         C_81592558 object = (C_81592558)C_81592558.f_83036452.m_65457132(this.resourceLocation);
         this.blockState = object.m_52891069();
         this.properties.keySet().stream().sorted((obj, obj2) -> ((String)obj).compareTo((String)obj2)).forEachOrdered(obj3 -> {
            C_35946071 property = null;

            for (C_35946071 property2 : object.m_15783862().m_67595700()) {
               if (property2.m_22168822().equals(obj3)) {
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
      } else {
         try {
            String str2 = matcher.group("location");
            String str3 = matcher.group("properties");
            C_22168528 location = new C_22168528(str2);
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
   }

   private SerializedBlockState(C_22168528 location, Map map) {
      this.resourceLocation = location;
      this.properties = map;
   }

   public static SerializedBlockState fromString(String str) {
      return getFromString(str);
   }
}
