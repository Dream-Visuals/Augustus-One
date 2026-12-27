package fr.augustusfabric.compat.optifine;

import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;

public class CustomItems {
   public static boolean bindCustomArmorTexture(C_88708284 value, int n, String str) {
      return false;
   }

   public static C_41102159 getCustomItemModel(C_88708284 value, C_41102159 value2, C_22168528 value3, boolean flag) {
      return value2;
   }

   public static boolean isUseGlint() {
      return false;
   }

   public static boolean renderCustomArmorEffect(
      C_74425583 value, C_88708284 value2, C_36076665 value3, float f, float f2, float f3, float f4, float f5, float f6, float f7
   ) {
      return false;
   }

   public static boolean renderCustomEffect(C_84615110 value, C_88708284 value2, C_41102159 value3) {
      return false;
   }
}
