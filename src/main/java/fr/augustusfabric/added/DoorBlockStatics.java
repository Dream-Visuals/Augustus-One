package fr.augustusfabric.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_46108969;

public final class DoorBlockStatics {
   public static int combineMetadata(C_46108969 world, int n, int n2, int n3) {
      C_15815210 blockState2 = world.getBlockState2(n, n2, n3);
      int metaFromState = blockState2.m_41958956().m_14593609(blockState2);
      boolean isTop = C_23969718.m_77924857(metaFromState);
      C_15815210 blockState22 = world.getBlockState2(n, n2 - 1, n3);
      int metaFromState2 = blockState22.m_41958956().m_14593609(blockState22);
      int n4 = isTop ? metaFromState2 : metaFromState;
      C_15815210 blockState23 = world.getBlockState2(n, n2 + 1, n3);
      int metaFromState3 = blockState23.m_41958956().m_14593609(blockState23);
      int n5 = isTop ? metaFromState : metaFromState3;
      boolean flag = (n5 & 1) != 0;
      boolean flag2 = (n5 & 2) != 0;
      return C_23969718.m_65499011(n4) | (isTop ? 8 : 0) | (flag ? 16 : 0) | (flag2 ? 32 : 0);
   }
}
