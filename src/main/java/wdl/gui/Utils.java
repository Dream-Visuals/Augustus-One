package wdl.gui;

import java.awt.Desktop;
import java.net.URI;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Utils {
   private static final Minecraft mc = Minecraft.m_20213497();
   private static final Logger LOGGER = LogManager.getLogger();

   public static void drawGuiInfoBox(String str, int n, int n2, int n3, int n4, int n5) {
      if (str != null) {
         int n6 = n3 / 2 - n / 2;
         int n7 = n4 - n5 - n2;
         int n8 = n7 + 5;
         C_85740840.m_57734177(n6, n7, n6 + n, n7 + n2, 2130706432);

         for (String str2 : wordWrap(str, n - 10)) {
            mc.f_21497584.m_72964882(str2, n6 + 5, n8, 16777215);
            n8 += mc.f_21497584.f_30706543;
         }
      }
   }

   public static void drawDarkBackground(int n, int n2, int n3, int n4) {
      C_37925375.m_04437956();
      C_37925375.m_31619385();
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      mc.m_65924382().m_69671809(C_29058632.f_57894672);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      float f = 32.0F;
      worldRenderer.m_90389466(7, C_90362304.f_70949019);
      worldRenderer.m_07150154(0.0, n3, 0.0).m_37170459(0.0F / f, n3 / f).m_78017585(32, 32, 32, 255).m_27858740();
      worldRenderer.m_07150154(n4, n3, 0.0).m_37170459(n4 / f, n3 / f).m_78017585(32, 32, 32, 255).m_27858740();
      worldRenderer.m_07150154(n4, n, 0.0).m_37170459(n4 / f, n / f).m_78017585(32, 32, 32, 255).m_27858740();
      worldRenderer.m_07150154(n2, n, 0.0).m_37170459(n2 / f, n / f).m_78017585(32, 32, 32, 255).m_27858740();
      instance.m_70070273();
   }

   public static void drawStringWithShadow(String str, int n, int n2, int n3) {
      mc.f_21497584.m_27673420(str, n, n2, n3);
   }

   public static boolean isMouseOverTextBox(int n, int n2, C_16178213 guiTextField) {
      int n3 = n - guiTextField.f_62122459;
      int n4 = n2 - guiTextField.f_90267608;
      return n3 >= 0 && n3 < guiTextField.m_91553814() && n4 >= 0 && n4 < 20;
   }

   public static List<String> wordWrap(String str, int n) {
      str = str.replace("\r", "");
      return mc.f_21497584.m_99776868(str, n);
   }

   public static void drawListBackground(int n, int n2, int n3, int n4, int n5, int n6) {
      drawDarkBackground(n3, n4, n5, n6);
      drawBorder(n, n2, n3, n4, n5, n6);
   }

   public static void drawBorder(int n, int n2, int n3, int n4, int n5, int n6) {
      C_37925375.m_04437956();
      C_37925375.m_31619385();
      C_37925375.m_21251773();
      byte b = 4;
      mc.m_65924382().m_69671809(C_29058632.f_57894672);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      float f = 32.0F;
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      int n7 = n3 + n;
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      worldRenderer.m_90389466(7, C_90362304.f_70949019);
      worldRenderer.m_07150154(n4, n7, 0.0).m_37170459(0.0, n7 / f).m_78017585(64, 64, 64, 255).m_27858740();
      worldRenderer.m_07150154(n6, n7, 0.0).m_37170459(n6 / f, n7 / f).m_78017585(64, 64, 64, 255).m_27858740();
      worldRenderer.m_07150154(n6, n3, 0.0).m_37170459(n6 / f, n3 / f).m_78017585(64, 64, 64, 255).m_27858740();
      worldRenderer.m_07150154(n4, n3, 0.0).m_37170459(0.0, n3 / f).m_78017585(64, 64, 64, 255).m_27858740();
      instance.m_70070273();
      int n8 = n5 - n2;
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      worldRenderer.m_90389466(7, C_90362304.f_70949019);
      worldRenderer.m_07150154(n4, n5, 0.0).m_37170459(0.0, n5 / f).m_78017585(64, 64, 64, 255).m_27858740();
      worldRenderer.m_07150154(n6, n5, 0.0).m_37170459(n6 / f, n5 / f).m_78017585(64, 64, 64, 255).m_27858740();
      worldRenderer.m_07150154(n6, n8, 0.0).m_37170459(n6 / f, n8 / f).m_78017585(64, 64, 64, 255).m_27858740();
      worldRenderer.m_07150154(n4, n8, 0.0).m_37170459(0.0, n8 / f).m_78017585(64, 64, 64, 255).m_27858740();
      instance.m_70070273();
      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 0, 1);
      C_37925375.m_34926523();
      C_37925375.m_10475227(7425);
      C_37925375.m_52015173();
      worldRenderer.m_90389466(7, C_90362304.f_70949019);
      worldRenderer.m_07150154(n4, n7 + b, 0.0).m_37170459(0.0, 1.0).m_78017585(0, 0, 0, 0).m_27858740();
      worldRenderer.m_07150154(n6, n7 + b, 0.0).m_37170459(1.0, 1.0).m_78017585(0, 0, 0, 0).m_27858740();
      worldRenderer.m_07150154(n6, n7, 0.0).m_37170459(1.0, 0.0).m_78017585(0, 0, 0, 255).m_27858740();
      worldRenderer.m_07150154(n4, n7, 0.0).m_37170459(0.0, 0.0).m_78017585(0, 0, 0, 255).m_27858740();
      instance.m_70070273();
      worldRenderer.m_90389466(7, C_90362304.f_70949019);
      worldRenderer.m_07150154(n4, n8, 0.0).m_37170459(0.0, 1.0).m_78017585(0, 0, 0, 255).m_27858740();
      worldRenderer.m_07150154(n6, n8, 0.0).m_37170459(1.0, 1.0).m_78017585(0, 0, 0, 255).m_27858740();
      worldRenderer.m_07150154(n6, n8 - b, 0.0).m_37170459(1.0, 0.0).m_78017585(0, 0, 0, 0).m_27858740();
      worldRenderer.m_07150154(n4, n8 - b, 0.0).m_37170459(0.0, 0.0).m_78017585(0, 0, 0, 0).m_27858740();
      instance.m_70070273();
      C_37925375.m_33736929();
      C_37925375.m_10475227(7424);
      C_37925375.m_65692258();
      C_37925375.m_72824863();
   }

   public static void drawGuiInfoBox(String str, int n, int n2, int n3) {
      drawGuiInfoBox(str, 300, 100, n, n2, n3);
   }

   public static void openLink(String str) {
      try {
         Desktop.getDesktop().browse(new URI(str));
      } catch (Throwable e) {
         LOGGER.error("Couldn't open link", e);
      }
   }
}
