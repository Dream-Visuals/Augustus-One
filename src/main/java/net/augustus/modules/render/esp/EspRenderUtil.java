package net.augustus.modules.render.esp;

import net.augustus.render.esp.AbstractEspBox;
import net.augustus.utils.render.ColorUtil;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public class EspRenderUtil {
   public static void beginTexturedQuads() {
      C_96603444.m_23865043().m_74061400().m_90389466(7, C_90362304.f_42968381);
   }

   public static void addTexturedQuad(double d, double d2, float f, float f2, double d3, double d4, float f3, float f4) {
      float f5 = 1.0F / f3;
      float f6 = 1.0F / f4;
      C_93396801 worldRenderer = C_96603444.m_23865043().m_74061400();
      worldRenderer.m_07150154(d, d2 + d4, 0.0).m_37170459(f * f5, (f2 + (float)d4) * f6).m_27858740();
      worldRenderer.m_07150154(d + d3, d2 + d4, 0.0).m_37170459((f + (float)d3) * f5, (f2 + (float)d4) * f6).m_27858740();
      worldRenderer.m_07150154(d + d3, d2, 0.0).m_37170459((f + (float)d3) * f5, f2 * f6).m_27858740();
      worldRenderer.m_07150154(d, d2, 0.0).m_37170459(f * f5, f2 * f6).m_27858740();
   }

   public static void add2DCorners(double d, double d2, double d3, double d4, double d5, double d6, int n) {
      float redFloat = ColorUtil.getRedFloat(n);
      float greenFloat = ColorUtil.getGreenFloat(n);
      float blueFloat = ColorUtil.getBlueFloat(n);
      float alphaFloat = ColorUtil.getAlphaFloat(n);
      C_93396801 worldRenderer = C_96603444.m_23865043().m_74061400();
      double d7 = Math.abs(d - d3) / 2.0 / (100.0 / d5);
      double d8 = Math.abs(d2 - d4) / 2.0 / (100.0 / d6);
      worldRenderer.m_07150154(d, d2 + d8, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d, d2, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d, d2, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d + d7, d2, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d3, d2 + d8, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d3, d2, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d3, d2, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d3 - d7, d2, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d3, d4 - d8, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d3, d4, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d3, d4, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d3 - d7, d4, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d, d4 - d8, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d, d4, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d, d4, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
      worldRenderer.m_07150154(d + d7, d4, 0.0).m_01677209(redFloat, greenFloat, blueFloat, alphaFloat).m_27858740();
   }

   public static void addFilledBox(AbstractEspBox espBox) {
      float expandedHalfWidth = espBox.getExpandedHalfWidth();
      addBoxQuadVertices(
         espBox.x - expandedHalfWidth,
         espBox.y - espBox.getBottomExpand(),
         espBox.z - expandedHalfWidth,
         espBox.x + expandedHalfWidth,
         espBox.y + espBox.getExpandedHeight(),
         espBox.z + expandedHalfWidth,
         espBox.red,
         espBox.green,
         espBox.blue,
         espBox.alpha
      );
   }

   public static void beginColoredLines() {
      C_96603444.m_23865043().m_74061400().m_90389466(1, C_90362304.f_58409821);
   }

   public static void addOutlinedBox(AbstractEspBox espBox) {
      float expandedHalfWidth = espBox.getExpandedHalfWidth();
      addBoxOutlineVertices(
         espBox.x - expandedHalfWidth,
         espBox.y - espBox.getBottomExpand(),
         espBox.z - expandedHalfWidth,
         espBox.x + expandedHalfWidth,
         espBox.y + espBox.getExpandedHeight(),
         espBox.z + expandedHalfWidth,
         espBox.red,
         espBox.green,
         espBox.blue,
         espBox.alpha
      );
   }

   public static void addRotatedOutlinedBox(EntityEspBox entityEspBox) {
      float expandedHalfWidth = entityEspBox.getExpandedHalfWidth();
      float f = entityEspBox.y;
      float f2 = entityEspBox.y + entityEspBox.getExpandedHeight();
      float red = entityEspBox.red;
      float green = entityEspBox.green;
      float blue = entityEspBox.blue;
      float alpha = entityEspBox.alpha;
      float f4 = (float)Math.toRadians(C_45510667.m_83449261(entityEspBox.getYawHead()));
      float f5 = (float)Math.cos(f4);
      float f6 = (float)Math.sin(f4);
      float f7 = entityEspBox.x + (expandedHalfWidth * f5 - expandedHalfWidth * f6);
      float f8 = entityEspBox.z + expandedHalfWidth * f6 + expandedHalfWidth * f5;
      float f9 = entityEspBox.x + (expandedHalfWidth * f5 - -expandedHalfWidth * f6);
      float f10 = entityEspBox.z + expandedHalfWidth * f6 + -expandedHalfWidth * f5;
      float f11 = entityEspBox.x + (-expandedHalfWidth * f5 - -expandedHalfWidth * f6);
      float f12 = entityEspBox.z + -expandedHalfWidth * f6 + -expandedHalfWidth * f5;
      float f13 = entityEspBox.x + (-expandedHalfWidth * f5 - expandedHalfWidth * f6);
      float f14 = entityEspBox.z + -expandedHalfWidth * f6 + expandedHalfWidth * f5;
      C_93396801 worldRenderer = C_96603444.m_23865043().m_74061400();
      worldRenderer.m_07150154(f7, f, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f2, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f2, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f2, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f2, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f2, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f2, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f2, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f2, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f2, f8).m_01677209(red, green, blue, alpha).m_27858740();
   }

   public static void beginColoredQuads() {
      C_96603444.m_23865043().m_74061400().m_90389466(7, C_90362304.f_58409821);
   }

   private static void addBoxOutlineVertices(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
      C_93396801 worldRenderer = C_96603444.m_23865043().m_74061400();
      worldRenderer.m_07150154(f, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
   }

   public static void drawTessellator() {
      C_96603444.m_23865043().m_70070273();
   }

   private static void addBoxQuadVertices(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
      C_93396801 worldRenderer = C_96603444.m_23865043().m_74061400();
      worldRenderer.m_07150154(f, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_01677209(f7, f8, f9, f10).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_01677209(f7, f8, f9, f10).m_27858740();
   }

   public static void addRotatedFilledBox(EntityEspBox entityEspBox) {
      float expandedHalfWidth = entityEspBox.getExpandedHalfWidth();
      float f = entityEspBox.y;
      float f2 = entityEspBox.y + entityEspBox.getExpandedHeight();
      float red = entityEspBox.red;
      float green = entityEspBox.green;
      float blue = entityEspBox.blue;
      float alpha = entityEspBox.alpha;
      float f4 = (float)Math.toRadians(C_45510667.m_83449261(entityEspBox.getYawHead()));
      float f5 = (float)Math.cos(f4);
      float f6 = (float)Math.sin(f4);
      float f7 = entityEspBox.x + (expandedHalfWidth * f5 - expandedHalfWidth * f6);
      float f8 = entityEspBox.z + expandedHalfWidth * f6 + expandedHalfWidth * f5;
      float f9 = entityEspBox.x + (expandedHalfWidth * f5 - -expandedHalfWidth * f6);
      float f10 = entityEspBox.z + expandedHalfWidth * f6 + -expandedHalfWidth * f5;
      float f11 = entityEspBox.x + (-expandedHalfWidth * f5 - -expandedHalfWidth * f6);
      float f12 = entityEspBox.z + -expandedHalfWidth * f6 + -expandedHalfWidth * f5;
      float f13 = entityEspBox.x + (-expandedHalfWidth * f5 - expandedHalfWidth * f6);
      float f14 = entityEspBox.z + -expandedHalfWidth * f6 + expandedHalfWidth * f5;
      C_93396801 worldRenderer = C_96603444.m_23865043().m_74061400();
      worldRenderer.m_07150154(f7, f, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f2, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f2, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f2, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f2, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f2, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f2, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f, f14).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f7, f2, f8).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f9, f2, f10).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f11, f2, f12).m_01677209(red, green, blue, alpha).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_01677209(red, green, blue, alpha).m_27858740();
   }
}
