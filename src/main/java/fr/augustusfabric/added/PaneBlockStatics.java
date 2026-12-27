package fr.augustusfabric.added;

import net.minecraft.unmapped.C_10672040;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_82690114;

public final class PaneBlockStatics {
   public static C_82690114[] AABB_BY_INDEX = new C_82690114[]{
      new C_82690114(0.4375, 0.0, 0.4375, 0.5625, 1.0, 0.5625),
      new C_82690114(0.4375, 0.0, 0.4375, 0.5625, 1.0, 1.0),
      new C_82690114(0.0, 0.0, 0.4375, 0.5625, 1.0, 0.5625),
      new C_82690114(0.0, 0.0, 0.4375, 0.5625, 1.0, 1.0),
      new C_82690114(0.4375, 0.0, 0.0, 0.5625, 1.0, 0.5625),
      new C_82690114(0.4375, 0.0, 0.0, 0.5625, 1.0, 1.0),
      new C_82690114(0.0, 0.0, 0.0, 0.5625, 1.0, 0.5625),
      new C_82690114(0.0, 0.0, 0.0, 0.5625, 1.0, 1.0),
      new C_82690114(0.4375, 0.0, 0.4375, 1.0, 1.0, 0.5625),
      new C_82690114(0.4375, 0.0, 0.4375, 1.0, 1.0, 1.0),
      new C_82690114(0.0, 0.0, 0.4375, 1.0, 1.0, 0.5625),
      new C_82690114(0.0, 0.0, 0.4375, 1.0, 1.0, 1.0),
      new C_82690114(0.4375, 0.0, 0.0, 1.0, 1.0, 0.5625),
      new C_82690114(0.4375, 0.0, 0.0, 1.0, 1.0, 1.0),
      new C_82690114(0.0, 0.0, 0.0, 1.0, 1.0, 0.5625),
      new C_82690114(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)
   };

   public static int getBoundingBoxIndex2(C_15815210 state) {
      int n = 0;
      if ((Boolean)state.m_55588988(C_10672040.f_13411396)) {
         n |= getBoundingBoxIndex(C_28786548.f_85894169);
      }

      if ((Boolean)state.m_55588988(C_10672040.f_77979698)) {
         n |= getBoundingBoxIndex(C_28786548.f_13837784);
      }

      if ((Boolean)state.m_55588988(C_10672040.f_35083202)) {
         n |= getBoundingBoxIndex(C_28786548.f_69435489);
      }

      if ((Boolean)state.m_55588988(C_10672040.f_60812000)) {
         n |= getBoundingBoxIndex(C_28786548.f_22873477);
      }

      return n;
   }

   public static int getBoundingBoxIndex(C_28786548 facing) {
      return 1 << facing.m_41789645();
   }
}
