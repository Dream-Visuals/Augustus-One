package fr.augustusfabric.added;

import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public final class WorldRendererStatics {
   public static void drawOutlinedBoundingBox(double d, double d2, double d3, double d4, double d5, double d6, int n, int n2, int n3, int n4) {
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(3, C_90362304.f_58409821);
      worldRenderer.m_07150154(d, d2, d3).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d4, d2, d3).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d4, d2, d6).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d, d2, d6).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d, d2, d3).m_78017585(n, n2, n3, n4).m_27858740();
      instance.m_70070273();
      worldRenderer.m_90389466(3, C_90362304.f_58409821);
      worldRenderer.m_07150154(d, d5, d3).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d4, d5, d3).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d4, d5, d6).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d, d5, d6).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d, d5, d3).m_78017585(n, n2, n3, n4).m_27858740();
      instance.m_70070273();
      worldRenderer.m_90389466(1, C_90362304.f_58409821);
      worldRenderer.m_07150154(d, d2, d3).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d, d5, d3).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d4, d2, d3).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d4, d5, d3).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d4, d2, d6).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d4, d5, d6).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d, d2, d6).m_78017585(n, n2, n3, n4).m_27858740();
      worldRenderer.m_07150154(d, d5, d6).m_78017585(n, n2, n3, n4).m_27858740();
      instance.m_70070273();
   }
}
