package fr.augustusfabric.added;

import fr.augustusfabric.compat.optifine.Config;
import java.lang.reflect.Field;
import net.minecraft.unmapped.C_76792751.C_92207510;
import sun.misc.Unsafe;

public final class GameOptions_OptionStatics {
   public static final C_92207510 CLOUD_HEIGHT = create("CLOUD_HEIGHT", 49, "of.options.CLOUD_HEIGHT", true, false, 0.0F, 1.0F, 0.0F);
   public static final C_92207510 AO_LEVEL = create("AO_LEVEL", 56, "of.options.AO_LEVEL", true, false, 0.0F, 1.0F, 0.0F);
   public static final C_92207510 AA_LEVEL = create("AA_LEVEL", 94, "of.options.AA_LEVEL", true, false, 0.0F, 16.0F, 1.0F);
   public static final C_92207510 AF_LEVEL = create("AF_LEVEL", 95, "of.options.AF_LEVEL", true, false, 1.0F, 16.0F, 1.0F);
   public static final C_92207510 MIPMAP_TYPE = create("MIPMAP_TYPE", 46, "of.options.MIPMAP_TYPE", true, false, 0.0F, 3.0F, 1.0F);
   public static final C_92207510 FULLSCREEN_MODE = create("FULLSCREEN_MODE", 84, "of.options.FULLSCREEN_MODE", true, false, 0.0F, Config.getDisplayModes().length, 1.0F);

   private GameOptions_OptionStatics() {
   }

   private static C_92207510 create(String name, int ordinal, String key, boolean bool, boolean bool2, float min, float max, float step) {
      try {
         Field field = Unsafe.class.getDeclaredField("theUnsafe");
         field.setAccessible(true);
         Unsafe unsafe = (Unsafe)field.get(null);
         C_92207510 option = (C_92207510)unsafe.allocateInstance(C_92207510.class);
         unsafe.putObject(option, unsafe.objectFieldOffset(Enum.class.getDeclaredField("name")), name);
         unsafe.putInt(option, unsafe.objectFieldOffset(Enum.class.getDeclaredField("ordinal")), ordinal);
         unsafe.putObject(option, unsafe.objectFieldOffset(C_92207510.class.getDeclaredField("f_64689630")), key);
         unsafe.putBoolean(option, unsafe.objectFieldOffset(C_92207510.class.getDeclaredField("f_94180940")), bool);
         unsafe.putBoolean(option, unsafe.objectFieldOffset(C_92207510.class.getDeclaredField("f_11134959")), bool2);
         unsafe.putFloat(option, unsafe.objectFieldOffset(C_92207510.class.getDeclaredField("f_63716926")), min);
         unsafe.putFloat(option, unsafe.objectFieldOffset(C_92207510.class.getDeclaredField("f_46695407")), max);
         unsafe.putFloat(option, unsafe.objectFieldOffset(C_92207510.class.getDeclaredField("f_66985129")), step);
         return option;
      } catch (ReflectiveOperationException e) {
         throw new ExceptionInInitializerError(e);
      }
   }
}
