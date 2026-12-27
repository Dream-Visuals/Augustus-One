package fr.augustusfabric.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89604096;

public final class FallingBlockStatics {
   public static boolean canFallThrough(C_15815210 state) {
      C_81592558 block = state.m_41958956();
      C_89604096 material = block.m_80029306();
      return block == C_53524147.f_31212988 || material == C_89604096.f_74758574 || material == C_89604096.f_99458234 || material == C_89604096.f_70482856;
   }
}
