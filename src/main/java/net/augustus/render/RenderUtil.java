package net.augustus.render;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import java.awt.Color;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.augustus.ClientManagers;
import net.augustus.settings.ColorSetting;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.GlStateSaver;
import net.augustus.utils.shader.RoundRectShader;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class RenderUtil implements MC {
   private static final GlStateSaver BATCH_GL_STATE_SAVER = GlStateSaver.create();
   private static final GlStateSaver GL_STATE_SAVER = GlStateSaver.create();

   public static void drawRect(float x, float y, float x2, float y2, float f5, float f6, float f7, float f8) {
      if (x < x2) {
         float f9 = x;
         x = x2;
         x2 = f9;
      }

      if (y < y2) {
         float f10 = y;
         y = y2;
         y2 = f10;
      }

      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      GL_STATE_SAVER.setAlpha(false);
      C_37925375.m_55656894(770, 771, 1, 771);
      C_37925375.m_64365553(f5, f6, f7, f8);
      worldRenderer.m_90389466(7, C_90362304.f_63729920);
      worldRenderer.m_07150154(x, y2, 0.0).m_27858740();
      worldRenderer.m_07150154(x2, y2, 0.0).m_27858740();
      worldRenderer.m_07150154(x2, y, 0.0).m_27858740();
      worldRenderer.m_07150154(x, y, 0.0).m_27858740();
      instance.m_70070273();
      GL_STATE_SAVER.restoreTexture2D();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreAlpha();
   }

   public static void drawRoundedRectOutline(
      float f, float f2, float f3, float f4, float f5, int n, int n2, boolean flag, boolean flag2, boolean flag3, boolean flag4, int n3
   ) {
      if (ClientManagers.moduleManager.clientSettings.useAntialiasedRoundRects.getValue()) {
         RoundRectShader.getInstance().drawRoundedOutline(f, f2, f3 - f, f4 - f2, f5, n2, flag, flag2, flag4, flag3, n3);
      } else {
         drawRoundedRectOutlineGl(f, f2, f3, f4, f5, n, n2, flag, flag2, flag3, flag4, n3);
      }
   }

   public static void drawTopRoundedRect(float f, float f2, float f3, float f4, float f5, int n, int n2) {
      drawRoundedRect(f, f2, f3, f4, f5, n, true, true, false, false, n2);
   }

   public static void drawEntityEspBox(C_74425583 entity, ColorSetting colorSetting, float f, int n, boolean flag) {
      if (mc.f_28396371.m_22973163(entity) > 1.0F) {
         double d = 1.0F - mc.f_28396371.m_22973163(entity) / 20.0F;
         if (d < 0.3) {
            d = 0.3;
         }

         f *= (float)d;
      }

      double d4;
      double d2;
      double d3;
      if (entity instanceof C_57778754) {
         if (flag) {
            d4 = mc.f_28396371.getPrevRenderServerPos().f_96140729
               + (mc.f_28396371.getRenderServerPos().f_96140729 - mc.f_28396371.getPrevRenderServerPos().f_96140729) * mc.getTimer().f_09102819;
            d2 = mc.f_28396371.getPrevRenderServerPos().f_95060918
               + (mc.f_28396371.getRenderServerPos().f_95060918 - mc.f_28396371.getPrevRenderServerPos().f_95060918) * mc.getTimer().f_09102819;
            d3 = mc.f_28396371.getPrevRenderServerPos().f_88390642
               + (mc.f_28396371.getRenderServerPos().f_88390642 - mc.f_28396371.getPrevRenderServerPos().f_88390642) * mc.getTimer().f_09102819;
         } else {
            d4 = mc.f_28396371.getServerPos().f_96140729;
            d2 = mc.f_28396371.getServerPos().f_95060918;
            d3 = mc.f_28396371.getServerPos().f_88390642;
         }
      } else if (flag && entity.interpolatedServerPos != null && entity.prevInterpolatedServerPos != null) {
         d4 = entity.prevInterpolatedServerPos.f_96140729
            + (entity.interpolatedServerPos.f_96140729 - entity.prevInterpolatedServerPos.f_96140729) * mc.getTimer().f_09102819;
         d2 = entity.prevInterpolatedServerPos.f_95060918
            + (entity.interpolatedServerPos.f_95060918 - entity.prevInterpolatedServerPos.f_95060918) * mc.getTimer().f_09102819;
         d3 = entity.prevInterpolatedServerPos.f_88390642
            + (entity.interpolatedServerPos.f_88390642 - entity.prevInterpolatedServerPos.f_88390642) * mc.getTimer().f_09102819;
      } else {
         d4 = entity.prevRawServerPos.f_96140729 + (entity.rawServerPos.f_96140729 - entity.prevRawServerPos.f_96140729) * mc.getTimer().f_09102819;
         d2 = entity.prevRawServerPos.f_95060918 + (entity.rawServerPos.f_95060918 - entity.prevRawServerPos.f_95060918) * mc.getTimer().f_09102819;
         d3 = entity.prevRawServerPos.f_88390642 + (entity.rawServerPos.f_88390642 - entity.prevRawServerPos.f_88390642) * mc.getTimer().f_09102819;
      }

      float f2 = (float)(d4 - mc.m_64046137().getRenderPosX());
      float f3 = (float)(d2 - mc.m_64046137().getRenderPosY());
      float f4 = (float)(d3 - mc.m_64046137().getRenderPosZ());
      int colorInt = colorSetting.getColorInt(0);
      setGlColor(colorInt);
      float f5 = ClientManagers.moduleManager.child.isToggled() && entity instanceof C_40996800 ? entity.f_80245663 / 1.7F : entity.f_80245663;
      double d5 = entity.f_89295741 - 0.2F;
      drawRotatedEntityBox(entity, f2, f3, f4, d5, f5 + 0.1F);
      if (f > 0.0F) {
         GL11.glLineWidth(f);
         setGlColorWithAlpha(colorInt, n);
         d5 = entity.f_89295741 - 0.2F;
         drawRotatedEntityBoxOutline(entity, f2, f3, f4, d5, f5 + 0.1F);
      }
   }

   public static void drawLine(double x1, double y1, double x2, double y2, float lineWidth, int color) {
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      C_37925375.m_55656894(770, 771, 1, 0);
      GL11.glLineWidth(lineWidth);
      setGlColor(color);
      GL11.glBegin(1);
      GL11.glVertex2d(x1, y1);
      GL11.glVertex2d(x2, y2);
      GL11.glEnd();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreTexture2D();
   }

   public static void drawRotatedEntityBox(C_42232651 entity, float f, float f2, float f3, double d, double d2) {
      float f4 = (float) (Math.PI / 180.0);
      d *= 1.5;
      float f5 = C_45510667.m_83449261(entity.m_11917745()) + 45.0F;
      float f6;
      if (f5 < 0.0F) {
         f6 = 0.0F;
         f6 += 360.0F - Math.abs(f5);
      } else {
         f6 = f5;
      }

      f6 *= -1.0F;
      f6 *= f4;
      float f7 = C_45510667.m_83449261(entity.m_11917745()) + 135.0F;
      float f8;
      if (f7 < 0.0F) {
         f8 = 0.0F;
         f8 += 360.0F - Math.abs(f7);
      } else {
         f8 = f7;
      }

      f8 *= -1.0F;
      f8 *= f4;
      float f9 = C_45510667.m_83449261(entity.m_11917745()) + 225.0F;
      float f10;
      if (f9 < 0.0F) {
         f10 = 0.0F;
         f10 += 360.0F - Math.abs(f9);
      } else {
         f10 = f9;
      }

      f10 *= -1.0F;
      f10 *= f4;
      float f11 = C_45510667.m_83449261(entity.m_11917745()) + 315.0F;
      float f12;
      if (f11 < 0.0F) {
         f12 = 0.0F;
         f12 += 360.0F - Math.abs(f11);
      } else {
         f12 = f11;
      }

      f12 *= -1.0F;
      f12 *= f4;
      float f13 = (float)(Math.sin(f6) * d + f);
      float f14 = (float)(Math.cos(f6) * d + f3);
      float f15 = (float)(Math.sin(f8) * d + f);
      float f16 = (float)(Math.cos(f8) * d + f3);
      float f17 = (float)(Math.sin(f10) * d + f);
      float f18 = (float)(Math.cos(f10) * d + f3);
      float f19 = (float)(Math.sin(f12) * d + f);
      float f20 = (float)(Math.cos(f12) * d + f3);
      float f21 = (float)(f2 + d2);
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(7, C_90362304.f_63729920);
      worldRenderer.m_07150154(f13, f2, f14).m_27858740();
      worldRenderer.m_07150154(f13, f21, f14).m_27858740();
      worldRenderer.m_07150154(f15, f21, f16).m_27858740();
      worldRenderer.m_07150154(f15, f2, f16).m_27858740();
      worldRenderer.m_07150154(f15, f2, f16).m_27858740();
      worldRenderer.m_07150154(f15, f21, f16).m_27858740();
      worldRenderer.m_07150154(f17, f21, f18).m_27858740();
      worldRenderer.m_07150154(f17, f2, f18).m_27858740();
      worldRenderer.m_07150154(f17, f2, f18).m_27858740();
      worldRenderer.m_07150154(f17, f21, f18).m_27858740();
      worldRenderer.m_07150154(f19, f21, f20).m_27858740();
      worldRenderer.m_07150154(f19, f2, f20).m_27858740();
      worldRenderer.m_07150154(f19, f2, f20).m_27858740();
      worldRenderer.m_07150154(f19, f21, f20).m_27858740();
      worldRenderer.m_07150154(f13, f21, f14).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_27858740();
      worldRenderer.m_07150154(f15, f2, f16).m_27858740();
      worldRenderer.m_07150154(f17, f2, f18).m_27858740();
      worldRenderer.m_07150154(f19, f2, f20).m_27858740();
      worldRenderer.m_07150154(f13, f21, f14).m_27858740();
      worldRenderer.m_07150154(f15, f21, f16).m_27858740();
      worldRenderer.m_07150154(f17, f21, f18).m_27858740();
      worldRenderer.m_07150154(f19, f21, f20).m_27858740();
      worldRenderer.m_27858740();
      instance.m_70070273();
   }

   public static void drawOutlinedBoundingBox(C_82690114 box) {
      drawOutlinedBoundingBox(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
   }

   public static void drawTileEntityEspBox(C_40735137 tileEntity, int n, float f, float f2, double d, boolean flag) {
      C_32594356 pos = tileEntity.m_98430793();
      double d2 = pos.m_32364273() + 0.0625F;
      double y = pos.m_62825721();
      double d3 = pos.m_23514936() + 0.0625F;
      double d4 = pos.m_32364273() + 0.9375F;
      double d5 = pos.m_62825721() + 0.875F;
      double d6 = pos.m_23514936() + 0.9375F;
      if (tileEntity instanceof C_51369719) {
         C_51369719 tileEntityChest = (C_51369719)tileEntity;
         C_51369719 tileEntityChest2 = null;
         if (tileEntityChest.f_70017841 != null) {
            tileEntityChest2 = tileEntityChest.f_70017841;
         } else if (tileEntityChest.f_39924096 != null) {
            tileEntityChest2 = tileEntityChest.f_39924096;
         }

         if (tileEntityChest2 != null) {
            C_32594356 pos2 = tileEntityChest2.m_98430793();
            d2 = Math.min(d2, (double)(pos2.m_32364273() + 0.0625F));
            y = Math.min(y, (double)pos2.m_62825721());
            d3 = Math.min(d3, (double)(pos2.m_23514936() + 0.0625F));
            d4 = Math.max(d4, (double)(pos2.m_32364273() + 0.9375F));
            d5 = Math.max(d5, (double)(pos2.m_62825721() + 0.875F));
            d6 = Math.max(d6, (double)(pos2.m_23514936() + 0.9375F));
         }
      }

      d2 -= mc.m_64046137().getRenderPosX();
      y -= mc.m_64046137().getRenderPosY();
      d3 -= mc.m_64046137().getRenderPosZ();
      d4 -= mc.m_64046137().getRenderPosX();
      d5 -= mc.m_64046137().getRenderPosY();
      d6 -= mc.m_64046137().getRenderPosZ();
      setGlColor(n);
      if (flag) {
         drawFilledBox(d2 - 0.0625, y, d3 - 0.0625, d4 + 0.0625, d5 + 0.125, d6 + 0.0625);
      } else {
         drawFilledBox(d2 - d, y - d, d3 - d, d4 + d, d5 + d, d6 + d);
      }

      if (f2 > 0.0F) {
         GL11.glLineWidth(f2);
         setGlColorWithAlpha(n, f);
         if (flag) {
            drawWireframeBox(d2 - 0.0625, y, d3 - 0.0625, d4 + 0.0625, d5 + 0.125, d6 + 0.0625);
         } else {
            drawWireframeBox(d2 - d, y - d, d3 - d, d4 + d, d5 + d, d6 + d);
         }
      }
   }

   public static void drawRect(float x, float y, float x2, float y2, int n, int n2, int n3) {
      drawRect(x, y, x2, y2, n / 255.0F, n2 / 255.0F, n3 / 255.0F, 1.0F);
   }

   public static void drawRoundedRect(float f, float f2, float f3, float f4, float f5, int n, Color color) {
      drawRoundedRect(f, f2, f3, f4, f5, n, color.getRGB());
   }

   public static void drawRect(float x, float y, float x2, float y2, int color) {
      float f5 = (color >> 24 & 0xFF) / 255.0F;
      drawRect(x, y, x2, y2, (color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, f5);
   }

   public static void drawTopRightRoundedRect(float f, float f2, float f3, float f4, float f5, int n, Color color) {
      drawRoundedRect(f, f2, f3, f4, f5, n, false, true, false, false, color);
   }

   public static void addFilledBoxVertices(double d, double d2, double d3, double d4, double d5, double d6) {
      addFilledBoxVertices((float)d, (float)d2, (float)d3, (float)d4, (float)d5, (float)d6);
   }

   public static void setGlColorWithAlpha(int n, int n2) {
      C_37925375.m_64365553((n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, n2 / 255.0F);
   }

   public static void drawRoundedRectOutlineGl(
      float f, float f2, float f3, float f4, float f5, int n, int n2, boolean flag, boolean flag2, boolean flag3, boolean flag4, int n3
   ) {
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      C_37925375.m_55656894(770, 771, 1, 0);
      setGlColor(n3);
      GL11.glLineWidth(n2);
      float f6 = n2 / 2.0F;
      float f7 = f + f6;
      float f8 = f2 + f6;
      float f9 = f3 - f6;
      float f10 = f4 - f6;
      GL11.glBegin(3);
      f5 = Math.min(Math.min(Math.abs(f10 - f8) / 2.0F, Math.abs(f9 - f7) / 2.0F), f5);
      n = Math.max(1, n - n % 3);
      if (flag4) {
         for (int i = 0; i <= 90; i += n) {
            GL11.glVertex2d(f9 - f5 + Math.sin(Math.toRadians(i)) * f5, f10 - f5 + Math.cos(Math.toRadians(i)) * f5);
         }
      } else {
         GL11.glVertex2d(f9, f10);
      }

      if (flag2) {
         for (int j = 90; j <= 180; j += n) {
            GL11.glVertex2d(f9 - f5 + Math.sin(Math.toRadians(j)) * f5, f8 + f5 + Math.cos(Math.toRadians(j)) * f5);
         }
      } else {
         GL11.glVertex2d(f9, f8);
      }

      if (flag) {
         for (int k = 180; k <= 270; k += n) {
            GL11.glVertex2d(f7 + f5 + Math.sin(Math.toRadians(k)) * f5, f8 + f5 + Math.cos(Math.toRadians(k)) * f5);
         }
      } else {
         GL11.glVertex2d(f7, f8);
      }

      if (flag3) {
         for (int m = 270; m <= 360; m += n) {
            GL11.glVertex2d(f7 + f5 + Math.sin(Math.toRadians(m)) * f5, f10 - f5 + Math.cos(Math.toRadians(m)) * f5);
         }

         GL11.glVertex2d(f9 - f5 + Math.sin(Math.toRadians(0.0)) * f5, f10 - f5 + Math.cos(Math.toRadians(0.0)) * f5);
      } else {
         GL11.glVertex2d(f7, f10);
      }

      GL11.glEnd();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreTexture2D();
   }

   public static void drawResizeCornerTriangle(float f, float f2, float f3, float f4, float f5, int n, int n2) {
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      C_37925375.m_55656894(770, 771, 1, 0);
      setGlColor(n2);
      GL11.glBegin(9);
      f5 = Math.min(Math.min(Math.abs(f4 - f2) / 2.0F, Math.abs(f3 - f) / 2.0F), f5);
      n = Math.max(1, n - n % 3);

      for (int i = 0; i <= 90; i += n) {
         GL11.glVertex2d(f3 - f5 + Math.sin(Math.toRadians(i)) * f5, f4 - f5 + Math.cos(Math.toRadians(i)) * f5);
      }

      GL11.glVertex2d(f3, f2);
      GL11.glVertex2d(f, f4);
      GL11.glEnd();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreTexture2D();
   }

   public static void drawOutlinedBoundingBox(double d, double d2, double d3, double d4, double d5, double d6) {
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(3, C_90362304.f_63729920);
      worldRenderer.m_07150154(d, d2, d3).m_27858740();
      worldRenderer.m_07150154(d, d2, d6).m_27858740();
      worldRenderer.m_07150154(d4, d2, d6).m_27858740();
      worldRenderer.m_07150154(d4, d2, d3).m_27858740();
      worldRenderer.m_07150154(d, d2, d3).m_27858740();
      worldRenderer.m_07150154(d, d5, d3).m_27858740();
      worldRenderer.m_07150154(d, d5, d6).m_27858740();
      worldRenderer.m_07150154(d4, d5, d6).m_27858740();
      worldRenderer.m_07150154(d4, d5, d3).m_27858740();
      worldRenderer.m_07150154(d, d5, d3).m_27858740();
      instance.m_70070273();
      worldRenderer.m_90389466(1, C_90362304.f_63729920);
      worldRenderer.m_07150154(d, d2, d3).m_27858740();
      worldRenderer.m_07150154(d, d5, d3).m_27858740();
      worldRenderer.m_07150154(d, d2, d6).m_27858740();
      worldRenderer.m_07150154(d, d5, d6).m_27858740();
      worldRenderer.m_07150154(d4, d2, d6).m_27858740();
      worldRenderer.m_07150154(d4, d5, d6).m_27858740();
      worldRenderer.m_07150154(d4, d2, d3).m_27858740();
      worldRenderer.m_07150154(d4, d5, d3).m_27858740();
      instance.m_70070273();
   }

   public static void drawWireframeBox(C_82690114 box) {
      drawWireframeBox(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
   }

   public static void drawWireframeBox(double d, double d2, double d3, double d4, double d5, double d6) {
      drawWireframeBox((float)d, (float)d2, (float)d3, (float)d4, (float)d5, (float)d6);
   }

   private static String getTexEnvModeName(int n) {
      switch (n) {
         case 260:
            return "GL_ADD";
         case 3042:
            return "GL_BLEND";
         case 7681:
            return "GL_REPLACE";
         case 8448:
            return "GL_MODULATE";
         case 8449:
            return "GL_DECAL";
         case 34160:
            return "GL_COMBINE";
         default:
            return "UNKNOWN (" + n + ")";
      }
   }

   public static void drawEntityCornerEsp(C_74425583 entity, int n) {
      float f = (float)(entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosX());
      float f2 = (float)(entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosY());
      float f3 = (float)(entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosZ());
      C_37925375.m_55305366();
      C_37925375.m_36201038(f, f2 + (entity.m_44255174() ? entity.f_80245663 / 3.5F : entity.f_80245663 / 2.0F), f3);
      C_37925375.m_51248307(-mc.m_64046137().f_72637476, 0.0F, 1.0F, 0.0F);
      C_37925375.m_55521633(-0.098, -0.098, 0.098);
      float f4 = (float)(26.6 * entity.f_89295741 / 2.0);
      float f5 = entity instanceof C_40996800
         ? (entity.m_44255174() ? 8.0F : 12.0F)
         : (float)(11.98 * (entity.m_44255174() ? entity.f_80245663 / 4.0F : entity.f_80245663 / 2.0F));
      setGlColorWithAlpha(n, 1.0F);
      drawRawRect(f4, f5 - 1.0F, f4 - 4.0F, f5);
      drawRawRect(-f4, f5 - 1.0F, -f4 + 4.0F, f5);
      drawRawRect(-f4, f5, -f4 + 1.0F, f5 - 4.0F);
      drawRawRect(f4, f5, f4 - 1.0F, f5 - 4.0F);
      drawRawRect(f4, -f5, f4 - 4.0F, -f5 + 1.0F);
      drawRawRect(-f4, -f5, -f4 + 4.0F, -f5 + 1.0F);
      drawRawRect(-f4, -f5 + 1.0F, -f4 + 1.0F, -f5 + 4.0F);
      drawRawRect(f4, -f5 + 1.0F, f4 - 1.0F, -f5 + 4.0F);
      C_37925375.m_38257475(0.0F, 0.0F, 0.0F);
      drawRawRect(f4, f5, f4 - 4.0F, f5 + 0.2F);
      drawRawRect(-f4, f5, -f4 + 4.0F, f5 + 0.2F);
      drawRawRect(-f4 - 0.2F, f5 + 0.2F, -f4, f5 - 4.0F);
      drawRawRect(f4 + 0.2F, f5 + 0.2F, f4, f5 - 4.0F);
      drawRawRect(f4 + 0.2F, -f5, f4 - 4.0F, -f5 - 0.2F);
      drawRawRect(-f4 - 0.2F, -f5, -f4 + 4.0F, -f5 - 0.2F);
      drawRawRect(-f4 - 0.2F, -f5, -f4, -f5 + 4.0F);
      drawRawRect(f4 + 0.2F, -f5, f4, -f5 + 4.0F);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_23590488();
   }

   public static void drawRoundedRect(float f, float f2, float f3, float f4, float f5, int n, boolean flag, boolean flag2, boolean flag3, boolean flag4, int n2) {
      if (ClientManagers.moduleManager.clientSettings.useAntialiasedRoundRects.getValue()) {
         RoundRectShader.getInstance().drawRoundedRect(f, f2, f3 - f, f4 - f2, f5, flag, flag2, flag4, flag3, n2);
      } else {
         drawRoundedRectGl(f, f2, f3, f4, f5, n, flag, flag2, flag3, flag4, n2);
      }
   }

   public static void drawRectOutline(double d, double d2, double d3, double d4, float f, int n) {
      drawRectOutline(d, d2, d3, d4, f, ColorUtil.getRedFloat(n), ColorUtil.getGreenFloat(n), ColorUtil.getBlueFloat(n), ColorUtil.getAlphaFloat(n));
   }

   public static void begin3DRender() {
      C_37925375.m_94088189();
      C_37925375.m_12614319(770, 771);
      C_37925375.m_65380947(516, 0.0F);
      GL11.glEnable(2848);
      C_37925375.m_21251773();
      C_37925375.m_52015173();
      if (Config.isShaderPackLoaded()) {
         Shaders.disableTexture2D();
      }

      C_37925375.m_96682108();
      C_37925375.m_94091499(false);
   }

   public static void drawRect(int x, int y, int x2, int y2, float f, float f2, float f3, float f4) {
      if (x < x2) {
         int n5 = x;
         x = x2;
         x2 = n5;
      }

      if (y < y2) {
         int n6 = y;
         y = y2;
         y2 = n6;
      }

      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      GL_STATE_SAVER.setAlpha(false);
      C_37925375.m_55656894(770, 771, 1, 771);
      C_37925375.m_64365553(f, f2, f3, f4);
      worldRenderer.m_90389466(7, C_90362304.f_63729920);
      worldRenderer.m_07150154(x, y2, 0.0).m_27858740();
      worldRenderer.m_07150154(x2, y2, 0.0).m_27858740();
      worldRenderer.m_07150154(x2, y, 0.0).m_27858740();
      worldRenderer.m_07150154(x, y, 0.0).m_27858740();
      instance.m_70070273();
      GL_STATE_SAVER.restoreTexture2D();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreAlpha();
   }

   public static void drawRoundedRectGl(
      float f, float f2, float f3, float f4, float f5, int n, boolean flag, boolean flag2, boolean flag3, boolean flag4, int n2
   ) {
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      C_37925375.m_55656894(770, 771, 1, 0);
      setGlColor(n2);
      GL11.glBegin(9);
      f5 = Math.min(Math.min(Math.abs(f4 - f2) / 2.0F, Math.abs(f3 - f) / 2.0F), f5);
      n = Math.max(1, n - n % 3);
      if (flag4) {
         for (int i = 0; i <= 90; i += n) {
            GL11.glVertex2d(f3 - f5 + Math.sin(Math.toRadians(i)) * f5, f4 - f5 + Math.cos(Math.toRadians(i)) * f5);
         }
      } else {
         GL11.glVertex2d(f3, f4);
      }

      if (flag2) {
         for (int j = 90; j <= 180; j += n) {
            GL11.glVertex2d(f3 - f5 + Math.sin(Math.toRadians(j)) * f5, f2 + f5 + Math.cos(Math.toRadians(j)) * f5);
         }
      } else {
         GL11.glVertex2d(f3, f2);
      }

      if (flag) {
         for (int k = 180; k <= 270; k += n) {
            GL11.glVertex2d(f + f5 + Math.sin(Math.toRadians(k)) * f5, f2 + f5 + Math.cos(Math.toRadians(k)) * f5);
         }
      } else {
         GL11.glVertex2d(f, f2);
      }

      if (flag3) {
         for (int m = 270; m <= 360; m += n) {
            GL11.glVertex2d(f + f5 + Math.sin(Math.toRadians(m)) * f5, f4 - f5 + Math.cos(Math.toRadians(m)) * f5);
         }
      } else {
         GL11.glVertex2d(f, f4);
      }

      GL11.glEnd();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreTexture2D();
   }

   public static void drawRect(float x, float y, float x2, float y2, float f5, float f6, float f7) {
      drawRect(x, y, x2, y2, f5, f6, f7, 1.0F);
   }

   public static void drawTileEntityCornerEsp(C_40735137 tileEntity, int n) {
      double d = 0.0;
      double d2 = 0.0;
      if (tileEntity instanceof C_51369719) {
         C_51369719 tileEntityChest = (C_51369719)tileEntity;
         if (tileEntityChest.f_70017841 != null) {
            d += 0.5;
         } else if (tileEntityChest.f_39924096 != null) {
            d2 += 0.5;
         }
      }

      float f = (float)(tileEntity.m_98430793().m_32364273() + d - mc.m_64046137().getRenderPosX());
      float f2 = (float)(tileEntity.m_98430793().m_62825721() - mc.m_64046137().getRenderPosY());
      float f3 = (float)(tileEntity.m_98430793().m_23514936() + d2 - mc.m_64046137().getRenderPosZ());
      C_37925375.m_55305366();
      C_37925375.m_89474766(f + 0.5, f2 + 0.47, f3 + 0.5);
      C_37925375.m_51248307(-mc.m_64046137().f_72637476, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(mc.m_64046137().f_56957493, 1.0F, 0.0F, 0.0F);
      C_37925375.m_55521633(-0.098, -0.098, 0.098);
      float f4 = d == 0.0 && d2 == 0.0 ? 8.0F : 14.0F;
      float f5 = 7.5F;
      setGlColorWithAlpha(n, 1.0F);
      drawRawRect(f4, f5 - 1.0F, f4 - 4.0F, f5);
      drawRawRect(-f4, f5 - 1.0F, -f4 + 4.0F, f5);
      drawRawRect(-f4, f5, -f4 + 1.0F, f5 - 4.0F);
      drawRawRect(f4, f5, f4 - 1.0F, f5 - 4.0F);
      drawRawRect(f4, -f5, f4 - 4.0F, -f5 + 1.0F);
      drawRawRect(-f4, -f5, -f4 + 4.0F, -f5 + 1.0F);
      drawRawRect(-f4, -f5 + 1.0F, -f4 + 1.0F, -f5 + 4.0F);
      drawRawRect(f4, -f5 + 1.0F, f4 - 1.0F, -f5 + 4.0F);
      C_37925375.m_38257475(0.0F, 0.0F, 0.0F);
      drawRawRect(f4, f5, f4 - 4.0F, f5 + 0.2F);
      drawRawRect(-f4, f5, -f4 + 4.0F, f5 + 0.2F);
      drawRawRect(-f4 - 0.2F, f5 + 0.2F, -f4, f5 - 4.0F);
      drawRawRect(f4 + 0.2F, f5 + 0.2F, f4, f5 - 4.0F);
      drawRawRect(f4 + 0.2F, -f5, f4 - 4.0F, -f5 - 0.2F);
      drawRawRect(-f4 - 0.2F, -f5, -f4 + 4.0F, -f5 - 0.2F);
      drawRawRect(-f4 - 0.2F, -f5, -f4, -f5 + 4.0F);
      drawRawRect(f4 + 0.2F, -f5, f4, -f5 + 4.0F);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_23590488();
   }

   public static void setGlColorWithAlpha(int n, float f) {
      C_37925375.m_64365553((n >> 16 & 0xFF) / 255.0F, (n >> 8 & 0xFF) / 255.0F, (n & 0xFF) / 255.0F, f);
   }

   public static void drawRect(double x, double y, double x2, double y2, int color) {
      float f = (color >> 24 & 0xFF) / 255.0F;
      drawRect(x, y, x2, y2, (color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, f);
   }

   public static void drawLine(int x1, int y1, int x2, int y2, float lineWidth, int color) {
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      C_37925375.m_55656894(770, 771, 1, 0);
      GL11.glLineWidth(lineWidth);
      setGlColor(color);
      GL11.glBegin(1);
      GL11.glVertex2f(x1, y1);
      GL11.glVertex2f(x2, y2);
      GL11.glEnd();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreTexture2D();
   }

   public static void drawRect(int x, int y, int x2, int y2, int n5, int n6, int n7) {
      drawRect(x, y, x2, y2, n5 / 255.0F, n6 / 255.0F, n7 / 255.0F, 1.0F);
   }

   public static void drawRect(int x, int y, int x2, int y2, int color) {
      float f = (color >> 24 & 0xFF) / 255.0F;
      drawRect(x, y, x2, y2, (color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, f);
   }

   public static void printGlStateDebug() {
      System.out.println("===== GL STATE DEBUG START =====");
      boolean flag = GL11.glIsEnabled(3042);
      System.out.println("GL_BLEND Enabled: " + flag);
      if (flag) {
         int n = GL11.glGetInteger(3041);
         int n2 = GL11.glGetInteger(3040);
         System.out.println("  Blend Src: " + getBlendFactorName(n) + " (" + n + ")");
         System.out.println("  Blend Dst: " + getBlendFactorName(n2) + " (" + n2 + ")");
      }

      boolean flag2 = GL11.glIsEnabled(3553);
      System.out.println("GL_TEXTURE_2D Enabled: " + flag2);
      if (flag2) {
         int n3 = GL11.glGetInteger(32873);
         System.out.println("  Bound Texture ID: " + n3);
         IntBuffer intBuffer = BufferUtils.createIntBuffer(16);
         GL11.glGetTexEnv(8960, 8704, intBuffer);
         int n4 = intBuffer.get(0);
         System.out.println("  TexEnv Mode: " + getTexEnvModeName(n4) + " (" + n4 + ")");
      }

      FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(2816, floatBuffer);
      System.out.printf("Current Color (RGBA): [%.2f, %.2f, %.2f, %.2f]%n", floatBuffer.get(0), floatBuffer.get(1), floatBuffer.get(2), floatBuffer.get(3));
      boolean flag3 = GL11.glIsEnabled(2896);
      System.out.println("GL_LIGHTING Enabled: " + flag3);
      boolean flag4 = GL11.glIsEnabled(2929);
      System.out.println("GL_DEPTH_TEST Enabled: " + flag4);
      if (flag4) {
         boolean flag5 = GL11.glGetBoolean(2930);
         System.out.println("  Depth Mask (Write): " + flag5);
      }

      boolean flag6 = GL11.glIsEnabled(3008);
      System.out.println("GL_ALPHA_TEST Enabled: " + flag6);
      System.out.println("===== GL STATE DEBUG END =====");
   }

   public static boolean isPointInBounds(int n, int n2, double d, double d2, double d3, double d4) {
      return n >= d && n2 >= d2 && n < d3 && n2 < d4;
   }

   public static int getHoveredColor(int n, double d, int n2, int n3, int n4, int n5, int n6, int n7) {
      return isHovered(n4, n5, n6, n7, n2, n3) ? adjustColorBrightness(n, d) : n;
   }

   public static void drawBlockEspBox(C_32594356 pos, int n, float f, float f2) {
      setGlColor(n);
      float f3 = (float)(pos.m_32364273() - mc.m_64046137().getRenderPosX());
      float f4 = (float)(pos.m_62825721() - mc.m_64046137().getRenderPosY());
      float f5 = (float)(pos.m_23514936() - mc.m_64046137().getRenderPosZ());
      C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
      drawFilledBox((double)f3, (double)f4, (double)f5, f3 + block.m_00876361(), f4 + block.m_34246495(), f5 + block.m_61749209());
      if (f2 > 0.0F) {
         GL11.glLineWidth(f2);
         setGlColorWithAlpha(n, f);
         drawWireframeBox((double)f3, (double)f4, (double)f5, f3 + block.m_00876361(), f4 + block.m_34246495(), f5 + block.m_61749209());
      }

      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void emitQuadVertices2D(double d, double d2, double d3, double d4) {
      if (d < d3) {
         double d5 = d;
         d = d3;
         d3 = d5;
      }

      if (d2 < d4) {
         double d6 = d2;
         d2 = d4;
         d4 = d6;
      }

      GL11.glVertex2d(d, d4);
      GL11.glVertex2d(d3, d4);
      GL11.glVertex2d(d3, d2);
      GL11.glVertex2d(d, d2);
   }

   public static void drawRect(double x, double y, double x2, double y2, float f, float f2, float f3) {
      drawRect(x, y, x2, y2, f, f2, f3, 1.0F);
   }

   public static void drawRect(double x, double y, double x2, double y2, float f, float f2, float f3, float f4) {
      if (x < x2) {
         double d5 = x;
         x = x2;
         x2 = d5;
      }

      if (y < y2) {
         double d6 = y;
         y = y2;
         y2 = d6;
      }

      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      GL_STATE_SAVER.setAlpha(false);
      C_37925375.m_55656894(770, 771, 1, 771);
      C_37925375.m_64365553(f, f2, f3, f4);
      worldRenderer.m_90389466(7, C_90362304.f_63729920);
      worldRenderer.m_07150154(x, y2, 0.0).m_27858740();
      worldRenderer.m_07150154(x2, y2, 0.0).m_27858740();
      worldRenderer.m_07150154(x2, y, 0.0).m_27858740();
      worldRenderer.m_07150154(x, y, 0.0).m_27858740();
      instance.m_70070273();
      GL_STATE_SAVER.restoreTexture2D();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreAlpha();
   }

   public static void end3DRender() {
      C_37925375.m_94091499(true);
      C_37925375.m_15324905();
      C_37925375.m_33736929();
      if (Config.isShaderPackLoaded()) {
         Shaders.enableTexture2D();
      }

      C_37925375.m_62426402();
      C_37925375.m_65380947(516, 0.2F);
      C_37925375.m_72824863();
      C_37925375.m_12614319(770, 771);
      GL11.glDisable(2848);
   }

   public static void resetGlColorState() {
      C_37925375.m_34926523();
      C_37925375.m_58735801();
      C_37925375.m_46595713();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_04437956();
   }

   public static void drawRectOutline(double d, double d2, double d3, double d4, float f, Color color) {
      drawRectOutline(d, d2, d3, d4, f, color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }

   public static void drawRect(double x, double y, double x2, double y2, int n, int n2, int n3, int n4) {
      drawRect(x, y, x2, y2, n / 255.0F, n2 / 255.0F, n3 / 255.0F, n4 / 255.0F);
   }

   public static void drawRoundedRectOutline(float f, float f2, float f3, float f4, float f5, int n, int n2, Color color) {
      drawRoundedRectOutline(f, f2, f3, f4, f5, n, n2, color.getRGB());
   }

   public static void drawRect(double x, double y, double x2, double y2, int n, int n2, int n3) {
      drawRect(x, y, x2, y2, n / 255.0F, n2 / 255.0F, n3 / 255.0F, 1.0F);
   }

   public static void drawLine(double x1, double y1, double x2, double y2, float lineWidth, Color color) {
      drawLine(x1, y1, x2, y2, lineWidth, color.getRGB());
   }

   public static void drawRoundedRect(float f, float f2, float f3, float f4, float f5, int n, int n2) {
      drawRoundedRect(f, f2, f3, f4, f5, n, true, true, true, true, n2);
   }

   public static void renderItemIntoGui(C_88708284 stack, int n, int n2, boolean flag) {
      if (stack != null) {
         GL_STATE_SAVER.setBlend(false);
         GL_STATE_SAVER.setDepth(true);
         if (flag) {
            mc.m_84598725().m_88764363(stack, n, n2);
            mc.m_84598725().m_87954625(mc.f_21497584, stack, n, n2);
            C_37925375.m_04437956();
         } else {
            mc.m_84598725().m_88764363(stack, n, n2);
         }

         GL_STATE_SAVER.restoreBlend();
         GL_STATE_SAVER.restoreDepth();
      }
   }

   public static void drawRect(int x, int y, int x2, int y2, float f, float f2, float f3) {
      drawRect(x, y, x2, y2, f, f2, f3, 1.0F);
   }

   public static void drawRoundedRect(
      float f, float f2, float f3, float f4, float f5, int n, boolean flag, boolean flag2, boolean flag3, boolean flag4, Color color
   ) {
      drawRoundedRect(f, f2, f3, f4, f5, n, flag, flag2, flag3, flag4, color.getRGB());
   }

   public static void drawTracerLine(C_74425583 entity, int n, String str) {
      float f = (float)(entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosX());
      float f2 = (float)(entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosY());
      float f3 = (float)(entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosZ());
      setGlColor(n);
      drawTracerSegment(f, f2, f3, str);
   }

   public static void drawCornerBrackets(double d, double d2, double d3, double d4, float f, double d5, double d6, int n) {
      double d7 = Math.abs(d - d3) / 2.0 / (100.0 / d5);
      double d8 = Math.abs(d2 - d4) / 2.0 / (100.0 / d6);
      GL_STATE_SAVER.setBlend(true);
      GL_STATE_SAVER.setTexture2D(false);
      C_37925375.m_55656894(770, 771, 1, 0);
      setGlColor(n);
      GL11.glLineWidth(f);
      GL11.glBegin(3);
      GL11.glVertex2d(d, d2 + d8);
      GL11.glVertex2d(d, d2);
      GL11.glVertex2d(d + d7, d2);
      GL11.glEnd();
      GL11.glBegin(3);
      GL11.glVertex2d(d3, d2 + d8);
      GL11.glVertex2d(d3, d2);
      GL11.glVertex2d(d3 - d7, d2);
      GL11.glEnd();
      GL11.glBegin(3);
      GL11.glVertex2d(d3, d4 - d8);
      GL11.glVertex2d(d3, d4);
      GL11.glVertex2d(d3 - d7, d4);
      GL11.glEnd();
      GL11.glBegin(3);
      GL11.glVertex2d(d, d4 - d8);
      GL11.glVertex2d(d, d4);
      GL11.glVertex2d(d + d7, d4);
      GL11.glEnd();
      GL_STATE_SAVER.restoreBlend();
      GL_STATE_SAVER.restoreTexture2D();
   }

   public static void drawWireframeBox(float f, float f2, float f3, float f4, float f5, float f6) {
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      C_37925375.m_55656894(770, 771, 1, 0);
      worldRenderer.m_90389466(3, C_90362304.f_63729920);
      worldRenderer.m_07150154(f, f2, f3).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_27858740();
      worldRenderer.m_07150154(f, f2, f3).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_27858740();
      worldRenderer.m_27858740();
      instance.m_70070273();
   }

   public static void drawRect(int x, int y, int x2, int y2, int n5, int n6, int n7, int n8) {
      drawRect(x, y, x2, y2, n5 / 255.0F, n6 / 255.0F, n7 / 255.0F, n8 / 255.0F);
   }

   public static void drawFilledBox(C_82690114 box) {
      drawFilledBox(box.f_87518512, box.f_80314167, box.f_85940458, box.f_89130367, box.f_98553650, box.f_24562106);
   }

   public static void drawOutlinedTriangle(float f, float f2, float f3, int n) {
      C_37925375.m_94088189();
      C_37925375.m_52015173();
      C_37925375.m_55656894(770, 771, 1, 0);
      setGlColor(n);
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(3, C_90362304.f_63729920);
      float f4 = f3 / 2.0F;
      float f5 = f + f4;
      float f6 = f - f4;
      float f7 = f2 + f4;
      float f8 = f2 - f4;
      worldRenderer.m_07150154(f5, f8, 0.0).m_27858740();
      worldRenderer.m_07150154(f6, f8, 0.0).m_27858740();
      worldRenderer.m_07150154(f, f7, 0.0).m_27858740();
      worldRenderer.m_07150154(f5, f8, 0.0).m_27858740();
      instance.m_70070273();
      C_37925375.m_33736929();
      C_37925375.m_72824863();
   }

   public static int adjustColorBrightness(int n, double d) {
      float[] floats = ColorUtil.toHsb(n);
      float f = (float)(floats[2] + d);
      if (f > 1.0F || f < 0.0F) {
         f = (float)(floats[2] - d);
      }

      if (f > 1.0F || f < 0.0F) {
         f = (float)(floats[2] + d);
      }

      if (f > 1.0F) {
         f = 1.0F;
      } else if (f < 0.0F) {
         f = 0.0F;
      }

      return Color.HSBtoRGB(floats[0], floats[1], f);
   }

   public static void setGlColorRgba(int n, int n2, int n3, int n4) {
      C_37925375.m_64365553(n / 255.0F, n2 / 255.0F, n3 / 255.0F, n4 / 255.0F);
   }

   public static void drawLine(int x1, int y1, int x2, int y2, float lineWidth, Color color) {
      drawLine(x1, y1, x2, y2, lineWidth, color.getRGB());
   }

   public static void scissorRectScaled(float f, float f2, float f3, float f4, double d) {
      int framebufferHeight = mc.m_17688331().f_76989541;
      float f5 = (float)d;
      GL11.glScissor((int)(f * f5), (int)((framebufferHeight - f4) * f5), (int)((f3 - f) * f5), (int)((f4 - f2) * f5));
   }

   public static void drawRawRect(float x, float y, float x2, float y2) {
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(7, C_90362304.f_63729920);
      worldRenderer.m_07150154(x2, y, 0.0).m_27858740();
      worldRenderer.m_07150154(x, y, 0.0).m_27858740();
      worldRenderer.m_07150154(x, y2, 0.0).m_27858740();
      worldRenderer.m_07150154(x2, y2, 0.0).m_27858740();
      instance.m_70070273();
   }

   public static void scissorRect(float x, float y, float x2, float y2) {
      C_43718703 sr = new C_43718703(mc);
      float scaleFactor = sr.m_51467571();
      GL11.glScissor((int)(x * scaleFactor), (int)((sr.m_98453558() - y2) * scaleFactor), (int)((x2 - x) * scaleFactor), (int)((y2 - y) * scaleFactor));
   }

   public static void drawFilledBox(double d, double d2, double d3, double d4, double d5, double d6) {
      drawFilledBox((float)d, (float)d2, (float)d3, (float)d4, (float)d5, (float)d6);
   }

   public static void drawBatchedRect(int n, int n2, int n3, int n4, float f, float f2, float f3, float f4, boolean flag) {
      if (n < n3) {
         int n5 = n;
         n = n3;
         n3 = n5;
      }

      if (n2 < n4) {
         int n6 = n2;
         n2 = n4;
         n4 = n6;
      }

      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      if (!worldRenderer.isDrawing()) {
         worldRenderer.m_90389466(7, C_90362304.f_58409821);
         BATCH_GL_STATE_SAVER.setBlend(true);
         BATCH_GL_STATE_SAVER.setTexture2D(false);
         BATCH_GL_STATE_SAVER.setAlpha(false);
         C_37925375.m_55656894(770, 771, 1, 771);
      }

      worldRenderer.m_07150154(n, n4, 0.0).m_01677209(f, f2, f3, f4).m_27858740();
      worldRenderer.m_07150154(n3, n4, 0.0).m_01677209(f, f2, f3, f4).m_27858740();
      worldRenderer.m_07150154(n3, n2, 0.0).m_01677209(f, f2, f3, f4).m_27858740();
      worldRenderer.m_07150154(n, n2, 0.0).m_01677209(f, f2, f3, f4).m_27858740();
      if (flag) {
         instance.m_70070273();
         BATCH_GL_STATE_SAVER.restoreBlend();
         BATCH_GL_STATE_SAVER.restoreTexture2D();
         BATCH_GL_STATE_SAVER.restoreAlpha();
      }
   }

   public static void setGlColor(Color color) {
      C_37925375.m_64365553(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, color.getAlpha() / 255.0F);
   }

   public static void drawRoundedRectOutline(float f, float f2, float f3, float f4, float f5, int n, int n2, int n3) {
      drawRoundedRectOutline(f, f2, f3, f4, f5, n, n2, true, true, true, true, n3);
   }

   private static void drawTracerSegment(float f, float f2, float f3, String str) {
      float f4 = str.equals("Feet") ? 0.0F : ClientManagers.moduleManager.tracers.cameraEyeHeight;
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(1, C_90362304.f_63729920);
      worldRenderer.m_07150154(0.0, f4, 0.0).m_27858740();
      worldRenderer.m_07150154(f, f2, f3).m_27858740();
      worldRenderer.m_27858740();
      instance.m_70070273();
   }

   public static void drawRectOutline(double d, double d2, double d3, double d4, float f, float f2, float f3, float f4, float f5) {
      if (f5 != 0.0F) {
         GL_STATE_SAVER.setBlend(true);
         GL_STATE_SAVER.setTexture2D(false);
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_64365553(f2, f3, f4, f5);
         GL11.glLineWidth(f);
         GL11.glBegin(3);
         GL11.glVertex2d(d, d2);
         GL11.glVertex2d(d3, d2);
         GL11.glVertex2d(d3, d4);
         GL11.glVertex2d(d, d4);
         GL11.glVertex2d(d, d2);
         GL11.glEnd();
         GL_STATE_SAVER.restoreBlend();
         GL_STATE_SAVER.restoreTexture2D();
      }
   }

   public static void drawRect(float x, float y, float x2, float y2, int n, int n2, int n3, int n4) {
      drawRect(x, y, x2, y2, n / 255.0F, n2 / 255.0F, n3 / 255.0F, n4 / 255.0F);
   }

   public static void addFilledBoxVertices(float f, float f2, float f3, float f4, float f5, float f6) {
      C_93396801 worldRenderer = C_96603444.m_23865043().m_74061400();
      worldRenderer.m_07150154(f, f2, f3).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_27858740();
      worldRenderer.m_07150154(f, f2, f3).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_27858740();
      worldRenderer.m_07150154(f, f5, f3).m_27858740();
      worldRenderer.m_07150154(f, f5, f6).m_27858740();
      worldRenderer.m_07150154(f4, f5, f6).m_27858740();
      worldRenderer.m_07150154(f4, f5, f3).m_27858740();
      worldRenderer.m_07150154(f4, f2, f3).m_27858740();
      worldRenderer.m_07150154(f4, f2, f6).m_27858740();
      worldRenderer.m_07150154(f, f2, f6).m_27858740();
      worldRenderer.m_07150154(f, f2, f3).m_27858740();
   }

   public static void drawFilledBox(float f, float f2, float f3, float f4, float f5, float f6) {
      C_96603444 instance = C_96603444.m_23865043();
      instance.m_74061400().m_90389466(7, C_90362304.f_63729920);
      addFilledBoxVertices(f, f2, f3, f4, f5, f6);
      instance.m_70070273();
   }

   public static void drawFilledTriangle(float f, float f2, float f3, int n) {
      C_37925375.m_94088189();
      C_37925375.m_52015173();
      C_37925375.m_55656894(770, 771, 1, 0);
      setGlColor(n);
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(4, C_90362304.f_63729920);
      float f4 = f3 / 2.0F;
      float f5 = f + f4;
      float f6 = f - f4;
      float f7 = f2 + f4;
      float f8 = f2 - f4;
      worldRenderer.m_07150154(f5, f8, 0.0).m_27858740();
      worldRenderer.m_07150154(f6, f8, 0.0).m_27858740();
      worldRenderer.m_07150154(f, f7, 0.0).m_27858740();
      instance.m_70070273();
      C_37925375.m_33736929();
      C_37925375.m_72824863();
   }

   public static void drawRotatedEntityBoxOutline(C_42232651 entity, float f, float f2, float f3, double d, double d2) {
      float f4 = (float) (Math.PI / 180.0);
      d *= 1.5;
      float f5 = C_45510667.m_83449261(entity.m_11917745()) + 45.0F;
      float f6;
      if (f5 < 0.0F) {
         f6 = 0.0F;
         f6 += 360.0F - Math.abs(f5);
      } else {
         f6 = f5;
      }

      f6 *= -1.0F;
      f6 *= f4;
      float f7 = C_45510667.m_83449261(entity.m_11917745()) + 135.0F;
      float f8;
      if (f7 < 0.0F) {
         f8 = 0.0F;
         f8 += 360.0F - Math.abs(f7);
      } else {
         f8 = f7;
      }

      f8 *= -1.0F;
      f8 *= f4;
      float f9 = C_45510667.m_83449261(entity.m_11917745()) + 225.0F;
      float f10;
      if (f9 < 0.0F) {
         f10 = 0.0F;
         f10 += 360.0F - Math.abs(f9);
      } else {
         f10 = f9;
      }

      f10 *= -1.0F;
      f10 *= f4;
      float f11 = C_45510667.m_83449261(entity.m_11917745()) + 315.0F;
      float f12;
      if (f11 < 0.0F) {
         f12 = 0.0F;
         f12 += 360.0F - Math.abs(f11);
      } else {
         f12 = f11;
      }

      f12 *= -1.0F;
      f12 *= f4;
      float f13 = (float)(Math.sin(f6) * d + f);
      float f14 = (float)(Math.cos(f6) * d + f3);
      float f15 = (float)(Math.sin(f8) * d + f);
      float f16 = (float)(Math.cos(f8) * d + f3);
      float f17 = (float)(Math.sin(f10) * d + f);
      float f18 = (float)(Math.cos(f10) * d + f3);
      float f19 = (float)(Math.sin(f12) * d + f);
      float f20 = (float)(Math.cos(f12) * d + f3);
      float f21 = (float)(f2 + d2);
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(3, C_90362304.f_63729920);
      worldRenderer.m_07150154(f13, f2, f14).m_27858740();
      worldRenderer.m_07150154(f13, f21, f14).m_27858740();
      worldRenderer.m_07150154(f15, f21, f16).m_27858740();
      worldRenderer.m_07150154(f15, f2, f16).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_27858740();
      worldRenderer.m_07150154(f19, f2, f20).m_27858740();
      worldRenderer.m_07150154(f17, f2, f18).m_27858740();
      worldRenderer.m_07150154(f17, f21, f18).m_27858740();
      worldRenderer.m_07150154(f19, f21, f20).m_27858740();
      worldRenderer.m_07150154(f19, f2, f20).m_27858740();
      worldRenderer.m_07150154(f19, f21, f20).m_27858740();
      worldRenderer.m_07150154(f17, f21, f18).m_27858740();
      worldRenderer.m_07150154(f15, f21, f16).m_27858740();
      worldRenderer.m_07150154(f15, f2, f16).m_27858740();
      worldRenderer.m_07150154(f17, f2, f18).m_27858740();
      worldRenderer.m_07150154(f19, f2, f20).m_27858740();
      worldRenderer.m_07150154(f19, f21, f20).m_27858740();
      worldRenderer.m_07150154(f13, f21, f14).m_27858740();
      worldRenderer.m_07150154(f13, f2, f14).m_27858740();
      worldRenderer.m_27858740();
      instance.m_70070273();
   }

   public static void renderItemIntoGuiElevated(C_88708284 stack, int n, int n2, boolean flag) {
      if (stack != null) {
         mc.m_84598725().f_33518325 += 50.0F;
         renderItemIntoGui(stack, n, n2, flag);
         mc.m_84598725().f_33518325 -= 50.0F;
      }
   }

   private static String getBlendFactorName(int n) {
      switch (n) {
         case 0:
            return "GL_ZERO";
         case 1:
            return "GL_ONE";
         case 768:
            return "GL_SRC_COLOR";
         case 769:
            return "GL_ONE_MINUS_SRC_COLOR";
         case 770:
            return "GL_SRC_ALPHA";
         case 771:
            return "GL_ONE_MINUS_SRC_ALPHA";
         case 772:
            return "GL_DST_ALPHA";
         case 773:
            return "GL_ONE_MINUS_DST_ALPHA";
         case 774:
            return "GL_DST_COLOR";
         case 775:
            return "GL_ONE_MINUS_DST_COLOR";
         case 776:
            return "GL_SRC_ALPHA_SATURATE";
         default:
            return "UNKNOWN (" + n + ")";
      }
   }

   public static boolean isHovered(float x, float y, float width, float height, int mouseX, int mouseY) {
      return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
   }

   public static void setGlColor(int glColor) {
      C_37925375.m_64365553((glColor >> 16 & 0xFF) / 255.0F, (glColor >> 8 & 0xFF) / 255.0F, (glColor & 0xFF) / 255.0F, (glColor >> 24 & 0xFF) / 255.0F);
   }
}
