package wdl;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_05003382;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_09140510;
import net.minecraft.unmapped.C_09370188;
import net.minecraft.unmapped.C_12192847;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_21479319;
import net.minecraft.unmapped.C_22077616;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_27321163;
import net.minecraft.unmapped.C_29057998;
import net.minecraft.unmapped.C_30201075;
import net.minecraft.unmapped.C_31247841;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_34253829;
import net.minecraft.unmapped.C_41189336;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45915938;
import net.minecraft.unmapped.C_45955098;
import net.minecraft.unmapped.C_46126015;
import net.minecraft.unmapped.C_47329842;
import net.minecraft.unmapped.C_49852638;
import net.minecraft.unmapped.C_53392386;
import net.minecraft.unmapped.C_57523413;
import net.minecraft.unmapped.C_61207947;
import net.minecraft.unmapped.C_64466043;
import net.minecraft.unmapped.C_65663213;
import net.minecraft.unmapped.C_71021207;
import net.minecraft.unmapped.C_71700262;
import net.minecraft.unmapped.C_72103717;
import net.minecraft.unmapped.C_83946278;
import net.minecraft.unmapped.C_90250117;
import net.minecraft.unmapped.C_92696693;
import net.minecraft.unmapped.C_95807626;
import net.minecraft.unmapped.C_96168960;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wdl.api.IEntityAdder;
import wdl.api.ISpecialEntityHandler;
import wdl.api.ModInfo;
import wdl.api.WDLApi;

public class EntityUtils {
   private static final Logger LOGGER = LogManager.getLogger();
   public static final Map stringToClassMapping;
   public static final Map classToStringMapping;

   public static boolean isEntityEnabled2(C_42232651 entity) {
      return isEntityEnabled(getEntityType(entity));
   }

   public static boolean isEntityEnabled(String str) {
      boolean flag = WDL.worldProps.getProperty("EntityGroup." + getEntityGroup(str) + ".Enabled", "true").equals("true");
      boolean flag2 = WDL.worldProps.getProperty("Entity." + str + ".Enabled", "true").equals("true");
      return flag && flag2;
   }

   public static Set<String> getEntityTypes() {
      HashSet set = new HashSet();

      for (Entry entry : (Iterable<Entry>)stringToClassMapping.entrySet()) {
         if (!Modifier.isAbstract(((Class)entry.getValue()).getModifiers())) {
            set.add(entry.getKey());
         }
      }

      for (ModInfo modInfo : WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
         set.addAll(((ISpecialEntityHandler)modInfo.mod).getSpecialEntities().values());
      }

      return set;
   }

   public static int getEntityRangeFromClassMap(String str) {
      return getEntityRangeFromClassMap((String)classToStringMapping.get(str));
   }

   public static int getDefaultEntityRange2(C_42232651 entity) {
      return WDL.isSpigot() ? getDefaultSpigotEntityRange(entity.getClass()) : getDefaultVanillaEntityRange2(getEntityType(entity));
   }

   public static int getEntityTrackDistance2(String str, C_42232651 entity) {
      if ("default".equals(str)) {
         return getDefaultEntityRange2(entity);
      } else if ("server".equals(str)) {
         int entityRange = WDLPluginChannels.getEntityRange(getEntityType(entity));
         if (entityRange < 0) {
            int defaultEntityRange2 = getDefaultEntityRange2(entity);
            return defaultEntityRange2 < 0 ? WDLPluginChannels.getEntityRange(C_72103717.m_81044490(entity)) : defaultEntityRange2;
         } else {
            return entityRange;
         }
      } else if ("user".equals(str)) {
         int n = Integer.parseInt(WDL.worldProps.getProperty("Entity." + getEntityType(entity) + ".TrackDistance", "-1"));
         return n == -1 ? getEntityTrackDistance2("server", entity) : n;
      } else {
         throw new IllegalArgumentException("Mode is not a valid mode: " + str);
      }
   }

   public static int getEntityTrackDistance(C_42232651 entity) {
      return getEntityTrackDistance2(getTrackDistanceMode(), entity);
   }

   public static String getEntityType(C_42232651 entity) {
      String entityString = C_72103717.m_81044490(entity);

      for (ModInfo modInfo : WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
         if (((ISpecialEntityHandler)modInfo.mod).getSpecialEntities().containsKey(entityString)) {
            String specialEntityName = ((ISpecialEntityHandler)modInfo.mod).getSpecialEntityName(entity);
            if (specialEntityName != null) {
               return specialEntityName;
            }
         }
      }

      return entityString;
   }

   public static int getDefaultEntityRange(String str) {
      if (WDL.isSpigot()) {
         Class clazz = (Class)stringToClassMapping.get(str);
         return clazz != null ? getDefaultSpigotEntityRange(clazz) : getDefaultVanillaEntityRange2(str);
      } else {
         return getDefaultVanillaEntityRange2(str);
      }
   }

   public static int getDefaultSpigotEntityRange(Class clazz) {
      if (C_12192847.class.isAssignableFrom(clazz) || C_22077616.class.isAssignableFrom(clazz)) {
         return 48;
      } else if (!C_45915938.class.isAssignableFrom(clazz) && !C_92696693.class.isAssignableFrom(clazz)) {
         return !C_26894433.class.isAssignableFrom(clazz)
               && !C_57523413.class.isAssignableFrom(clazz)
               && !C_06774341.class.isAssignableFrom(clazz)
               && !C_96168960.class.isAssignableFrom(clazz)
            ? 64
            : 32;
      } else {
         return 48;
      }
   }

   public static String getEntityGroup(String str) {
      if (str == null) {
         return null;
      } else {
         for (ModInfo modInfo : WDLApi.getImplementingExtensions(IEntityAdder.class)) {
            List modEntities = ((IEntityAdder)modInfo.mod).getModEntities();
            if (modEntities == null) {
               LOGGER.warn(modInfo + " returned null for getModEntities()!");
            } else if (modEntities.contains(str)) {
               return ((IEntityAdder)modInfo.mod).getEntityCategory(str);
            }
         }

         for (ModInfo modInfo2 : WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
            Multimap specialEntities = ((ISpecialEntityHandler)modInfo2.mod).getSpecialEntities();
            if (specialEntities == null) {
               LOGGER.warn(modInfo2 + " returned null for getSpecialEntities()!");
            } else if (specialEntities.containsValue(str)) {
               return ((ISpecialEntityHandler)modInfo2.mod).getSpecialEntityCategory(str);
            }
         }

         if (stringToClassMapping.containsKey(str)) {
            Class clazz = (Class)stringToClassMapping.get(str);
            if (C_46126015.class.isAssignableFrom(clazz)) {
               return "Hostile";
            } else {
               return C_41189336.class.isAssignableFrom(clazz) ? "Passive" : "Other";
            }
         } else {
            return null;
         }
      }
   }

   public static int getDefaultVanillaEntityRange2(String str) {
      if (str == null) {
         return -1;
      } else {
         for (ModInfo modInfo : WDLApi.getImplementingExtensions(IEntityAdder.class)) {
            List modEntities = ((IEntityAdder)modInfo.mod).getModEntities();
            if (modEntities == null) {
               LOGGER.warn(modInfo + " returned null for getModEntities()!");
            } else if (modEntities.contains(str)) {
               return ((IEntityAdder)modInfo.mod).getDefaultEntityTrackDistance(str);
            }
         }

         for (ModInfo modInfo2 : WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
            Multimap specialEntities = ((ISpecialEntityHandler)modInfo2.mod).getSpecialEntities();
            if (specialEntities == null) {
               LOGGER.warn(modInfo2 + " returned null for getSpecialEntities()!");
            } else {
               for (Entry entry : (Iterable<Entry>)specialEntities.entries()) {
                  if (((String)entry.getValue()).equals(str)) {
                     int n = ((ISpecialEntityHandler)modInfo2.mod).getSpecialEntityTrackDistance((String)entry.getValue());
                     if (n < 0) {
                        n = getDefaultEntityRange((String)entry.getKey());
                     }

                     return n;
                  }
               }
            }
         }

         return getDefaultVanillaEntityRange((Class)stringToClassMapping.get(str));
      }
   }

   public static int getDefaultVanillaEntityRange(Class clazz) {
      if (clazz == null) {
         return -1;
      } else if (C_71021207.class.isAssignableFrom(clazz)
         || C_29057998.class.isAssignableFrom(clazz)
         || C_61207947.class.isAssignableFrom(clazz)
         || C_34253829.class.isAssignableFrom(clazz)
         || C_31247841.class.isAssignableFrom(clazz)
         || C_05003382.class.isAssignableFrom(clazz)
         || C_47329842.class.isAssignableFrom(clazz)
         || C_90250117.class.isAssignableFrom(clazz)
         || C_45955098.class.isAssignableFrom(clazz)
         || C_65663213.class.isAssignableFrom(clazz)
         || C_30201075.class.isAssignableFrom(clazz)
         || C_06774341.class.isAssignableFrom(clazz)
         || C_64466043.class.isAssignableFrom(clazz)) {
         return 64;
      } else if (C_21479319.class.isAssignableFrom(clazz)
         || C_13860305.class.isAssignableFrom(clazz)
         || C_27321163.class.isAssignableFrom(clazz)
         || C_53392386.class.isAssignableFrom(clazz)
         || C_41189336.class.isAssignableFrom(clazz)) {
         return 80;
      } else if (!C_83946278.class.isAssignableFrom(clazz)
         && !C_09140510.class.isAssignableFrom(clazz)
         && !C_71700262.class.isAssignableFrom(clazz)
         && !C_49852638.class.isAssignableFrom(clazz)
         && !C_32974152.class.isAssignableFrom(clazz)
         && !C_96168960.class.isAssignableFrom(clazz)) {
         return C_09370188.class.isAssignableFrom(clazz) ? 256 : -1;
      } else {
         return 160;
      }
   }

   public static String getTrackDistanceMode() {
      return WDL.worldProps.getProperty("Entity.TrackDistanceMode", "server");
   }

   public static Multimap getEntitiesByGroup() {
      HashMultimap hashMultimap = HashMultimap.create();

      for (String str : getEntityTypes()) {
         hashMultimap.put(getEntityGroup(str), str);
      }

      return hashMultimap;
   }

   public static int getEntityTrackDistance2(String str) {
      return getEntityTrackDistance(getTrackDistanceMode(), str);
   }

   public static int getEntityTrackDistance(String str, String str2) {
      if ("default".equals(str)) {
         int defaultEntityRange = getDefaultEntityRange(str2);
         if (defaultEntityRange < 0) {
            for (ModInfo modInfo : WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
               for (Entry entry : (Iterable<Entry>)((ISpecialEntityHandler)modInfo.mod).getSpecialEntities().entries()) {
                  if (str2.equals(entry.getValue())) {
                     return getEntityTrackDistance(str, (String)entry.getKey());
                  }
               }
            }
         }

         return defaultEntityRange;
      } else if (!"server".equals(str)) {
         if ("user".equals(str)) {
            int n = Integer.parseInt(WDL.worldProps.getProperty("Entity." + str2 + ".TrackDistance", "-1"));
            return n == -1 ? getEntityTrackDistance("server", str2) : n;
         } else {
            throw new IllegalArgumentException("Mode is not a valid mode: " + str);
         }
      } else {
         int entityRange = WDLPluginChannels.getEntityRange(str2);
         if (entityRange < 0) {
            int defaultEntityRange2 = getDefaultEntityRange(str2);
            if (defaultEntityRange2 >= 0) {
               return defaultEntityRange2;
            }

            for (ModInfo modInfo2 : WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
               for (Entry entry2 : (Iterable<Entry>)((ISpecialEntityHandler)modInfo2.mod).getSpecialEntities().entries()) {
                  if (str2.equals(entry2.getValue())) {
                     return getEntityTrackDistance(str, (String)entry2.getKey());
                  }
               }
            }
         }

         return entityRange;
      }
   }

   static {
      try {
         Map map = null;
         Map map2 = null;

         for (Field field : C_72103717.class.getDeclaredFields()) {
            if (field.getType().equals(Map.class)) {
               field.setAccessible(true);
               Map map3 = (Map)field.get(null);
               Entry entry = (Entry)map3.entrySet().toArray()[0];
               if (entry.getKey() instanceof String && entry.getValue() instanceof Class) {
                  map = map3;
               }

               if (entry.getKey() instanceof Class && entry.getValue() instanceof String) {
                  map2 = map3;
               }
            }
         }

         if (map == null) {
            throw new Exception("WDL: Failed to find stringToClassMapping!");
         } else if (map2 == null) {
            throw new Exception("WDL: Failed to find classToStringMapping!");
         } else {
            stringToClassMapping = map;
            classToStringMapping = map2;
         }
      } catch (Exception e) {
         Minecraft.m_20213497().m_90231421(new C_95807626("World Downloader Mod: failed to set up entity ranges!", e));
         throw new Error("World Downloader Mod: failed to set up entity ranges!", e);
      }
   }
}
