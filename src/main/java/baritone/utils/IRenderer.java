package baritone.utils;

import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;

public interface IRenderer {
   C_96603444 tessellator = C_96603444.m_23865043();
   C_93396801 buffer = tessellator.m_74061400();
   C_32232284 renderManager = Minecraft.m_20213497().m_64046137();
   C_82920792 textureManager = Minecraft.m_20213497().m_65924382();
   Settings settings = BaritoneAPI.getSettings();
   float[] color = new float[]{1.0F, 1.0F, 1.0F, 255.0F};

   static void startLines(Color color2, float f, boolean flag) {
      startLines(color2, 0.4F, f, flag);
   }

   static void endLines(boolean flag) {
      tessellator.m_70070273();
      if (flag) {
         C_37925375.m_62426402();
      }

      C_37925375.m_94091499(true);
      C_37925375.m_33736929();
      C_37925375.m_72824863();
      C_37925375.m_58735801();
   }

   static void glColor(Color color2, float f) {
      float[] colorComponents = color2.getColorComponents(null);
      color[0] = colorComponents[0];
      color[1] = colorComponents[1];
      color[2] = colorComponents[2];
      color[3] = f;
   }

   static void drawAABB(C_82690114 box) {
      buffer.m_90389466(1, C_90362304.f_58409821);
      emitAABB(box);
      tessellator.m_70070273();
   }

   static void emitAABB(C_82690114 box, double d) {
      emitAABB(box.m_76425512(d, d, d));
   }

   static void emitAABB(C_82690114 box) {
      C_82690114 box2 = box.m_64578311(-renderManager.f_38088493, -renderManager.f_85335818, -renderManager.f_51446732);
      buffer.m_07150154(box2.f_87518512, box2.f_80314167, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_80314167, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_80314167, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_80314167, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_80314167, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_80314167, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_80314167, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_80314167, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_98553650, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_98553650, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_98553650, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_98553650, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_98553650, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_98553650, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_98553650, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_98553650, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_80314167, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_98553650, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_80314167, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_98553650, box2.f_85940458).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_80314167, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_89130367, box2.f_98553650, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_80314167, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
      buffer.m_07150154(box2.f_87518512, box2.f_98553650, box2.f_24562106).m_01677209(color[0], color[1], color[2], color[3]).m_27858740();
   }

   static void startLines(Color color2, float f, float f2, boolean flag) {
      C_37925375.m_94088189();
      C_37925375.m_55656894(770, 771, 1, 0);
      glColor(color2, f);
      GL11.glLineWidth(f2);
      C_37925375.m_52015173();
      C_37925375.m_94091499(false);
      C_37925375.m_04437956();
      if (flag) {
         C_37925375.m_21251773();
      }

      buffer.m_90389466(1, C_90362304.f_58409821);
   }
}
