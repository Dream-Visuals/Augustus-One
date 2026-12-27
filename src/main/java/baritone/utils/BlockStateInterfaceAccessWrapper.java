package baritone.utils;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_89604096;

public final class BlockStateInterfaceAccessWrapper implements C_46108969 {
   private final BlockStateInterface bsi;
   private final C_46108969 world;

   public boolean isAirBlock(int n, int n2, int n3) {
      return this.bsi.get0(n, n2, n3).m_41958956().m_80029306() == C_89604096.f_74758574;
   }

   public boolean m_64558657(C_32594356 pos) {
      return this.bsi.get0(pos.m_32364273(), pos.m_62825721(), pos.m_23514936()).m_41958956().m_80029306() == C_89604096.f_74758574;
   }

   public C_15815210 getBlockState(double d, double d2, double d3) {
      return this.bsi.get0((int)d, (int)d2, (int)d3);
   }

   public int m_48917424(C_32594356 pos, C_28786548 facing) {
      return 0;
   }

   public C_61837504 m_59003592() {
      return this.world.m_59003592();
   }

   public BlockStateInterfaceAccessWrapper(BlockStateInterface blockStateInterface, C_46108969 world2) {
      this.bsi = blockStateInterface;
      this.world = world2;
   }

   public boolean m_58307127() {
      return false;
   }

   public int getCombinedLight(int n, int n2, int n3, int n4) {
      return 0;
   }

   public int m_72193523(C_32594356 pos, int n) {
      return 0;
   }

   public C_28105876 m_25174963(C_32594356 pos) {
      return C_28105876.f_87807357;
   }

   public C_15815210 getBlockState2(int n, int n2, int n3) {
      return this.bsi.get0(n, n2, n3);
   }

   public C_15815210 m_77852500(C_32594356 pos) {
      return this.bsi.get0(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   public C_40735137 m_40611090(C_32594356 pos) {
      return null;
   }
}
