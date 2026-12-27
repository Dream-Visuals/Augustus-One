package net.augustus.ui;

import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;

public class UiIconResources implements MC {
   public static final C_22168528 AUGUSTUS_TEXTURE = new C_22168528("augustus", "pictures/failed.png");
   public static final C_22168528 AUGUSTUS_TEXTURE2 = new C_22168528("augustus", "pictures/success.png");
   public static final C_22168528 AUGUSTUS_TEXTURE3 = new C_22168528("augustus", "pictures/wheel.png");
   public static final C_22168528 AUGUSTUS_TEXTURE4 = new C_22168528("augustus", "pictures/config.png");

   public static void drawIcon(C_22168528 location, int n, int n2, int n3, int n4, double d) {
      GL11.glPushMatrix();
      mc.m_65924382().m_69671809(location);
      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 1, 0);
      C_37925375.m_38257475(1.0F, 1.0F, 1.0F);
      GL11.glScaled(d, d, 1.0);
      float f = 1.0F / n3;
      float f2 = 1.0F / n4;
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(7, C_90362304.f_42968381);
      worldRenderer.m_07150154(n, n2 + n4, 0.0).m_37170459(0.0F * f, (0.0F + n4) * f2).m_27858740();
      worldRenderer.m_07150154(n + n3, n2 + n4, 0.0).m_37170459((0.0F + n3) * f, (0.0F + n4) * f2).m_27858740();
      worldRenderer.m_07150154(n + n3, n2, 0.0).m_37170459((0.0F + n3) * f, 0.0F * f2).m_27858740();
      worldRenderer.m_07150154(n, n2, 0.0).m_37170459(0.0F * f, 0.0F * f2).m_27858740();
      instance.m_70070273();
      GL11.glPopMatrix();
   }
}
