package fr.augustusfabric.added;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42182049;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_73390696;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;

public final class BeaconRendererStatics {
   public static void renderBeaconBeam(double d, double d2, double d3, float f, long l, int n, float[] floats) {
      if (Config.isShaderPackLoaded()) {
         Shaders.beginBeaconBeam();
      }

      C_37925375.m_65380947(516, 0.1F);
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      C_37925375.m_31619385();
      byte b = 0;
      int n2 = b + n;
      C_73390696.f_87512249.f_34833512.m_69671809(C_42182049.f_39056873);
      GL11.glTexParameterf(3553, 10242, 10497.0F);
      GL11.glTexParameterf(3553, 10243, 10497.0F);
      C_37925375.m_04437956();
      C_37925375.m_96682108();
      C_37925375.m_72824863();
      C_37925375.m_94091499(true);
      C_37925375.m_55656894(770, 1, 1, 0);
      double d4 = (double)l + f;
      double d5 = MathHelperStatics.frac(-d4 * 0.2 - C_45510667.m_80489169(-d4 * 0.1));
      float f2 = floats[0];
      float f3 = floats[1];
      float f4 = floats[2];
      double d6 = d4 * 0.025 * -1.5;
      double d7 = 0.2;
      double d8 = 0.5 + Math.cos(d6 + (Math.PI * 3.0 / 4.0)) * 0.2;
      double d9 = 0.5 + Math.sin(d6 + (Math.PI * 3.0 / 4.0)) * 0.2;
      double d10 = 0.5 + Math.cos(d6 + (Math.PI / 4)) * 0.2;
      double d11 = 0.5 + Math.sin(d6 + (Math.PI / 4)) * 0.2;
      double d12 = 0.5 + Math.cos(d6 + (Math.PI * 5.0 / 4.0)) * 0.2;
      double d13 = 0.5 + Math.sin(d6 + (Math.PI * 5.0 / 4.0)) * 0.2;
      double d14 = 0.5 + Math.cos(d6 + (Math.PI * 7.0 / 4.0)) * 0.2;
      double d15 = 0.5 + Math.sin(d6 + (Math.PI * 7.0 / 4.0)) * 0.2;
      double d16 = 0.0;
      double d17 = 1.0;
      double d18 = -1.0 + d5;
      double d19 = n * 2.5 + d18;
      worldRenderer.m_90389466(7, C_90362304.f_70949019);
      worldRenderer.m_07150154(d + d8, d2 + n2, d3 + d9).m_37170459(1.0, d19).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d8, d2 + b, d3 + d9).m_37170459(1.0, d18).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d10, d2 + b, d3 + d11).m_37170459(0.0, d18).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d10, d2 + n2, d3 + d11).m_37170459(0.0, d19).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d14, d2 + n2, d3 + d15).m_37170459(1.0, d19).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d14, d2 + b, d3 + d15).m_37170459(1.0, d18).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d12, d2 + b, d3 + d13).m_37170459(0.0, d18).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d12, d2 + n2, d3 + d13).m_37170459(0.0, d19).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d10, d2 + n2, d3 + d11).m_37170459(1.0, d19).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d10, d2 + b, d3 + d11).m_37170459(1.0, d18).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d14, d2 + b, d3 + d15).m_37170459(0.0, d18).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d14, d2 + n2, d3 + d15).m_37170459(0.0, d19).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d12, d2 + n2, d3 + d13).m_37170459(1.0, d19).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d12, d2 + b, d3 + d13).m_37170459(1.0, d18).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d8, d2 + b, d3 + d9).m_37170459(0.0, d18).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      worldRenderer.m_07150154(d + d8, d2 + n2, d3 + d9).m_37170459(0.0, d19).m_01677209(f2, f3, f4, 1.0F).m_27858740();
      instance.m_70070273();
      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 1, 0);
      C_37925375.m_94091499(false);
      d6 = 0.2;
      d7 = 0.2;
      d8 = 0.8;
      d9 = 0.2;
      d10 = 0.2;
      d11 = 0.8;
      d12 = 0.8;
      d13 = 0.8;
      d14 = 0.0;
      d15 = 1.0;
      d16 = -1.0 + d5;
      d17 = n + d16;
      worldRenderer.m_90389466(7, C_90362304.f_70949019);
      worldRenderer.m_07150154(d + 0.2, d2 + n2, d3 + 0.2).m_37170459(1.0, d17).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.2, d2 + b, d3 + 0.2).m_37170459(1.0, d16).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.8, d2 + b, d3 + 0.2).m_37170459(0.0, d16).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.8, d2 + n2, d3 + 0.2).m_37170459(0.0, d17).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.8, d2 + n2, d3 + 0.8).m_37170459(1.0, d17).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.8, d2 + b, d3 + 0.8).m_37170459(1.0, d16).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.2, d2 + b, d3 + 0.8).m_37170459(0.0, d16).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.2, d2 + n2, d3 + 0.8).m_37170459(0.0, d17).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.8, d2 + n2, d3 + 0.2).m_37170459(1.0, d17).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.8, d2 + b, d3 + 0.2).m_37170459(1.0, d16).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.8, d2 + b, d3 + 0.8).m_37170459(0.0, d16).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.8, d2 + n2, d3 + 0.8).m_37170459(0.0, d17).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.2, d2 + n2, d3 + 0.8).m_37170459(1.0, d17).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.2, d2 + b, d3 + 0.8).m_37170459(1.0, d16).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.2, d2 + b, d3 + 0.2).m_37170459(0.0, d16).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      worldRenderer.m_07150154(d + 0.2, d2 + n2, d3 + 0.2).m_37170459(0.0, d17).m_01677209(f2, f3, f4, 0.125F).m_27858740();
      instance.m_70070273();
      C_37925375.m_58735801();
      C_37925375.m_33736929();
      C_37925375.m_94091499(true);
      C_37925375.m_95177463();
      if (Config.isShaderPackLoaded()) {
         Shaders.endBeaconBeam();
      }
   }
}
