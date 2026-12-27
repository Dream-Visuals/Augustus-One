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
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.FireworksEntity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.decoration.DecorationEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.ambient.AmbientMobEntity;
import net.minecraft.entity.living.mob.ambient.BatEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.SlimeEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.util.crash.CrashReport;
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

   public static boolean isEntityEnabled2(Entity entity) {
      return isEntityEnabled(getEntityType(entity));
   }

   public static boolean isEntityEnabled(String str) {
      boolean flag = WDL.worldProps.getProperty("EntityGroup." + getEntityGroup(str) + ".Enabled", "true").equals("true");
      boolean flag2 = WDL.worldProps.getProperty("Entity." + str + ".Enabled", "true").equals("true");
      return flag && flag2;
   }

   public static Set getEntityTypes() {
      HashSet set = new HashSet();

      for (Entry entry : (Iterable<Entry>)(Iterable)stringToClassMapping.entrySet()) {
         if (!Modifier.isAbstract(((Class)entry.getValue()).getModifiers())) {
            set.add(entry.getKey());
         }
      }

      for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
         set.addAll(((ISpecialEntityHandler)modInfo.mod).getSpecialEntities().values());
      }

      return set;
   }

   public static int getEntityRangeFromClassMap(String str) {
      return getEntityRangeFromClassMap((String)classToStringMapping.get(str));
   }

   public static int getDefaultEntityRange2(Entity entity) {
      return WDL.isSpigot() ? getDefaultSpigotEntityRange(entity.getClass()) : getDefaultVanillaEntityRange2(getEntityType(entity));
   }

   public static int getEntityTrackDistance2(String str, Entity entity) {
      if ("default".equals(str)) {
         return getDefaultEntityRange2(entity);
      }

      if ("server".equals(str)) {
         int entityRange = WDLPluginChannels.getEntityRange(getEntityType(entity));
         if (entityRange < 0) {
            int defaultEntityRange2 = getDefaultEntityRange2(entity);
            return defaultEntityRange2 < 0 ? WDLPluginChannels.getEntityRange(Entities.getKey(entity)) : defaultEntityRange2;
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

   public static int getEntityTrackDistance(Entity entity) {
      return getEntityTrackDistance2(getTrackDistanceMode(), entity);
   }

   public static String getEntityType(Entity entity) {
      String entityString = Entities.getKey(entity);

      for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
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
      if (MonsterEntity.class.isAssignableFrom(clazz) || SlimeEntity.class.isAssignableFrom(clazz)) {
         return 48;
      } else if (!PathFinderMobEntity.class.isAssignableFrom(clazz) && !AmbientMobEntity.class.isAssignableFrom(clazz)) {
         return !ItemFrameEntity.class.isAssignableFrom(clazz)
               && !PaintingEntity.class.isAssignableFrom(clazz)
               && !ItemEntity.class.isAssignableFrom(clazz)
               && !ExperienceOrbEntity.class.isAssignableFrom(clazz)
            ? 64
            : 32;
      } else {
         return 48;
      }
   }

   public static String getEntityGroup(String str) {
      if (str == null) {
         return null;
      }

      for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IEntityAdder.class)) {
         List modEntities = ((IEntityAdder)modInfo.mod).getModEntities();
         if (modEntities == null) {
            LOGGER.warn(modInfo + " returned null for getModEntities()!");
         } else if (modEntities.contains(str)) {
            return ((IEntityAdder)modInfo.mod).getEntityCategory(str);
         }
      }

      for (ModInfo modInfo2 : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
         Multimap specialEntities = ((ISpecialEntityHandler)modInfo2.mod).getSpecialEntities();
         if (specialEntities == null) {
            LOGGER.warn(modInfo2 + " returned null for getSpecialEntities()!");
         } else if (specialEntities.containsValue(str)) {
            return ((ISpecialEntityHandler)modInfo2.mod).getSpecialEntityCategory(str);
         }
      }

      if (stringToClassMapping.containsKey(str)) {
         Class clazz = (Class)stringToClassMapping.get(str);
         if (Monster.class.isAssignableFrom(clazz)) {
            return "Hostile";
         } else {
            return SpawnableEntity.class.isAssignableFrom(clazz) ? "Passive" : "Other";
         }
      } else {
         return null;
      }
   }

   public static int getDefaultVanillaEntityRange2(String str) {
      if (str == null) {
         return -1;
      }

      for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(IEntityAdder.class)) {
         List modEntities = ((IEntityAdder)modInfo.mod).getModEntities();
         if (modEntities == null) {
            LOGGER.warn(modInfo + " returned null for getModEntities()!");
         } else if (modEntities.contains(str)) {
            return ((IEntityAdder)modInfo.mod).getDefaultEntityTrackDistance(str);
         }
      }

      for (ModInfo modInfo2 : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
         Multimap specialEntities = ((ISpecialEntityHandler)modInfo2.mod).getSpecialEntities();
         if (specialEntities == null) {
            LOGGER.warn(modInfo2 + " returned null for getSpecialEntities()!");
         } else {
            for (Entry entry : (Iterable<Entry>)(Iterable)specialEntities.entries()) {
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

   public static int getDefaultVanillaEntityRange(Class clazz) {
      if (clazz == null) {
         return -1;
      } else if (FishingBobberEntity.class.isAssignableFrom(clazz)
         || ArrowEntity.class.isAssignableFrom(clazz)
         || SmallFireballEntity.class.isAssignableFrom(clazz)
         || ProjectileEntity.class.isAssignableFrom(clazz)
         || SnowballEntity.class.isAssignableFrom(clazz)
         || EnderPearlEntity.class.isAssignableFrom(clazz)
         || EnderEyeEntity.class.isAssignableFrom(clazz)
         || EggEntity.class.isAssignableFrom(clazz)
         || PotionEntity.class.isAssignableFrom(clazz)
         || ExperienceBottleEntity.class.isAssignableFrom(clazz)
         || FireworksEntity.class.isAssignableFrom(clazz)
         || ItemEntity.class.isAssignableFrom(clazz)
         || SquidEntity.class.isAssignableFrom(clazz)) {
         return 64;
      } else if (MinecartEntity.class.isAssignableFrom(clazz)
         || BoatEntity.class.isAssignableFrom(clazz)
         || WitherEntity.class.isAssignableFrom(clazz)
         || BatEntity.class.isAssignableFrom(clazz)
         || SpawnableEntity.class.isAssignableFrom(clazz)) {
         return 80;
      } else if (!EnderDragonEntity.class.isAssignableFrom(clazz)
         && !PrimedTntEntity.class.isAssignableFrom(clazz)
         && !FallingBlockEntity.class.isAssignableFrom(clazz)
         && !DecorationEntity.class.isAssignableFrom(clazz)
         && !ArmorStandEntity.class.isAssignableFrom(clazz)
         && !ExperienceOrbEntity.class.isAssignableFrom(clazz)) {
         return EnderCrystalEntity.class.isAssignableFrom(clazz) ? 256 : -1;
      } else {
         return 160;
      }
   }

   public static String getTrackDistanceMode() {
      return WDL.worldProps.getProperty("Entity.TrackDistanceMode", "server");
   }

   public static Multimap getEntitiesByGroup() {
      HashMultimap hashMultimap = HashMultimap.create();

      for (String str : (Iterable<String>)(Iterable)getEntityTypes()) {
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
            for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
               for (Entry entry : (Iterable<Entry>)(Iterable)((ISpecialEntityHandler)modInfo.mod).getSpecialEntities().entries()) {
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

            for (ModInfo modInfo2 : (Iterable<ModInfo>)(Iterable)WDLApi.getImplementingExtensions(ISpecialEntityHandler.class)) {
               for (Entry entry2 : (Iterable<Entry>)(Iterable)((ISpecialEntityHandler)modInfo2.mod).getSpecialEntities().entries()) {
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

         for (Field field : Entities.class.getDeclaredFields()) {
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
         }

         if (map2 == null) {
            throw new Exception("WDL: Failed to find classToStringMapping!");
         }

         stringToClassMapping = map;
         classToStringMapping = map2;
      } catch (Exception e) {
         Minecraft.getInstance().integratedServerCrashed(new CrashReport("World Downloader Mod: failed to set up entity ranges!", e));
         throw new Error("World Downloader Mod: failed to set up entity ranges!", e);
      }
   }
}
