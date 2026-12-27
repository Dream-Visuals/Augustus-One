package fr.augustusfabric.added;

import java.lang.reflect.Field;
import net.minecraft.unmapped.C_28706180;
import sun.misc.Unsafe;

public final class SoundCategoryStatics {
   public static final C_28706180 AUGUSTUS = create("AUGUSTUS", 9, "augustus", 9);

   private SoundCategoryStatics() {
   }

   private static C_28706180 create(String name, int ordinal, String key, int id) {
      try {
         Field field = Unsafe.class.getDeclaredField("theUnsafe");
         field.setAccessible(true);
         Unsafe unsafe = (Unsafe)field.get(null);
         C_28706180 category = (C_28706180)unsafe.allocateInstance(C_28706180.class);
         unsafe.putObject(category, unsafe.objectFieldOffset(Enum.class.getDeclaredField("name")), name);
         unsafe.putInt(category, unsafe.objectFieldOffset(Enum.class.getDeclaredField("ordinal")), ordinal);
         unsafe.putObject(category, unsafe.objectFieldOffset(C_28706180.class.getDeclaredField("f_30085138")), key);
         unsafe.putInt(category, unsafe.objectFieldOffset(C_28706180.class.getDeclaredField("f_39557275")), id);
         return category;
      } catch (ReflectiveOperationException e) {
         throw new ExceptionInInitializerError(e);
      }
   }
}
