package net.augustus.modules.render.esp;

import net.augustus.render.esp.AbstractEspBox;
import net.augustus.utils.render.ColorUtil;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;

public class EspRenderUtil {
   public static void beginTexturedQuads() {
      Tesselator.getInstance().getBuffer().begin(7, DefaultVertexFormat.POSITION_TEX);
   }

   public static void addTexturedQuad(double d, double d2, float f, float f2, double d3, double d4, float f3, float f4) {
      float f5 = 1.0F / f3;
      float f6 = 1.0F / f4;
      BufferBuilder worldRenderer = Tesselator.getInstance().getBuffer();
      worldRenderer.vertex(d, d2 + d4, 0.0).texture(f * f5, (f2 + (float)d4) * f6).nextVertex();
      worldRenderer.vertex(d + d3, d2 + d4, 0.0).texture((f + (float)d3) * f5, (f2 + (float)d4) * f6).nextVertex();
      worldRenderer.vertex(d + d3, d2, 0.0).texture((f + (float)d3) * f5, f2 * f6).nextVertex();
      worldRenderer.vertex(d, d2, 0.0).texture(f * f5, f2 * f6).nextVertex();
   }

   public static void add2DCorners(double d, double d2, double d3, double d4, double d5, double d6, int n) {
      float redFloat = ColorUtil.getRedFloat(n);
      float greenFloat = ColorUtil.getGreenFloat(n);
      float blueFloat = ColorUtil.getBlueFloat(n);
      float alphaFloat = ColorUtil.getAlphaFloat(n);
      BufferBuilder worldRenderer = Tesselator.getInstance().getBuffer();
      double d7 = Math.abs(d - d3) / 2.0 / (100.0 / d5);
      double d8 = Math.abs(d2 - d4) / 2.0 / (100.0 / d6);
      worldRenderer.vertex(d, d2 + d8, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d, d2, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d, d2, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d + d7, d2, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d3, d2 + d8, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d3, d2, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d3, d2, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d3 - d7, d2, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d3, d4 - d8, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d3, d4, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d3, d4, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d3 - d7, d4, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d, d4 - d8, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d, d4, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d, d4, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
      worldRenderer.vertex(d + d7, d4, 0.0).color(redFloat, greenFloat, blueFloat, alphaFloat).nextVertex();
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
      Tesselator.getInstance().getBuffer().begin(1, DefaultVertexFormat.POSITION_COLOR);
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
      float f4 = (float)Math.toRadians(MathHelper.wrapDegrees(entityEspBox.getYawHead()));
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
      BufferBuilder worldRenderer = Tesselator.getInstance().getBuffer();
      worldRenderer.vertex(f7, f, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f2, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f2, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f2, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f2, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f2, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f2, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f2, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f2, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f2, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f2, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f2, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f2, f8).color(red, green, blue, alpha).nextVertex();
   }

   public static void beginColoredQuads() {
      Tesselator.getInstance().getBuffer().begin(7, DefaultVertexFormat.POSITION_COLOR);
   }

   private static void addBoxOutlineVertices(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
      BufferBuilder worldRenderer = Tesselator.getInstance().getBuffer();
      worldRenderer.vertex(f, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f6).color(f7, f8, f9, f10).nextVertex();
   }

   public static void drawTessellator() {
      Tesselator.getInstance().end();
   }

   private static void addBoxQuadVertices(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
      BufferBuilder worldRenderer = Tesselator.getInstance().getBuffer();
      worldRenderer.vertex(f, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f3).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f5, f6).color(f7, f8, f9, f10).nextVertex();
      worldRenderer.vertex(f4, f2, f6).color(f7, f8, f9, f10).nextVertex();
   }

   public static void addRotatedFilledBox(EntityEspBox entityEspBox) {
      float expandedHalfWidth = entityEspBox.getExpandedHalfWidth();
      float f = entityEspBox.y;
      float f2 = entityEspBox.y + entityEspBox.getExpandedHeight();
      float red = entityEspBox.red;
      float green = entityEspBox.green;
      float blue = entityEspBox.blue;
      float alpha = entityEspBox.alpha;
      float f4 = (float)Math.toRadians(MathHelper.wrapDegrees(entityEspBox.getYawHead()));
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
      BufferBuilder worldRenderer = Tesselator.getInstance().getBuffer();
      worldRenderer.vertex(f7, f, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f2, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f2, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f2, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f2, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f2, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f2, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f2, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f2, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f, f14).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f7, f2, f8).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f9, f2, f10).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f11, f2, f12).color(red, green, blue, alpha).nextVertex();
      worldRenderer.vertex(f13, f2, f14).color(red, green, blue, alpha).nextVertex();
   }
}
