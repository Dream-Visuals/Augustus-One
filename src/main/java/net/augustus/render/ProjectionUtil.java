package net.augustus.render;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class ProjectionUtil implements MC {
   private static final FloatBuffer MODELVIEW_MATRIX = BufferUtils.createFloatBuffer(16);
   private static final IntBuffer VIEWPORT = BufferUtils.createIntBuffer(16);
   private static final FloatBuffer SCREEN_COORDS = BufferUtils.createFloatBuffer(4);
   private static final FloatBuffer PROJECTION_MATRIX = BufferUtils.createFloatBuffer(16);

   public static ProjectedBounds2D projectBoundingBox(C_82690114 box, C_43718703 sr) {
      double d = -1337.0;
      double d2 = -1337.0;
      double d3 = -1337.0;
      double d4 = -1337.0;

      for (C_94584382 vec : getRelativeBoxCorners(box)) {
         C_94584382 vec2 = project3DTo2D((float)vec.f_96140729, (float)vec.f_95060918, (float)vec.f_88390642, sr);
         if (vec2.f_88390642 >= 0.0 && vec2.f_88390642 <= 1.0) {
            if (d == -1337.0 || d > vec2.f_96140729) {
               d = vec2.f_96140729;
            }

            if (d2 == -1337.0 || d2 > vec2.f_95060918) {
               d2 = vec2.f_95060918;
            }

            if (d3 == -1337.0 || d3 < vec2.f_96140729) {
               d3 = vec2.f_96140729;
            }

            if (d4 == -1337.0 || d4 < vec2.f_95060918) {
               d4 = vec2.f_95060918;
            }
         }
      }

      return new ProjectedBounds2D(d, d2, d3, d4);
   }

   public static void updateMatrices() {
      GL11.glGetFloat(2982, MODELVIEW_MATRIX);
      GL11.glGetFloat(2983, PROJECTION_MATRIX);
      GL11.glGetInteger(2978, VIEWPORT);
   }

   public static C_94584382 project3DTo2D(double d, double d2, double d3, C_43718703 sr) {
      updateMatrices();
      GLU.gluProject((float)d, (float)d2, (float)d3, MODELVIEW_MATRIX, PROJECTION_MATRIX, VIEWPORT, SCREEN_COORDS);
      int scaleFactor = sr.m_51467571();
      return new C_94584382(SCREEN_COORDS.get(0) / scaleFactor, (mc.f_74192110 - SCREEN_COORDS.get(1)) / scaleFactor, SCREEN_COORDS.get(2));
   }

   private static ArrayList<C_94584382> getRelativeBoxCorners(C_82690114 box) {
      ArrayList list = new ArrayList();
      list.add(
         new C_94584382(
            box.f_87518512 - mc.m_64046137().getRenderPosX(),
            box.f_80314167 - mc.m_64046137().getRenderPosY(),
            box.f_85940458 - mc.m_64046137().getRenderPosZ()
         )
      );
      list.add(
         new C_94584382(
            box.f_89130367 - mc.m_64046137().getRenderPosX(),
            box.f_80314167 - mc.m_64046137().getRenderPosY(),
            box.f_85940458 - mc.m_64046137().getRenderPosZ()
         )
      );
      list.add(
         new C_94584382(
            box.f_89130367 - mc.m_64046137().getRenderPosX(),
            box.f_80314167 - mc.m_64046137().getRenderPosY(),
            box.f_24562106 - mc.m_64046137().getRenderPosZ()
         )
      );
      list.add(
         new C_94584382(
            box.f_87518512 - mc.m_64046137().getRenderPosX(),
            box.f_80314167 - mc.m_64046137().getRenderPosY(),
            box.f_24562106 - mc.m_64046137().getRenderPosZ()
         )
      );
      list.add(
         new C_94584382(
            box.f_87518512 - mc.m_64046137().getRenderPosX(),
            box.f_98553650 - mc.m_64046137().getRenderPosY(),
            box.f_85940458 - mc.m_64046137().getRenderPosZ()
         )
      );
      list.add(
         new C_94584382(
            box.f_89130367 - mc.m_64046137().getRenderPosX(),
            box.f_98553650 - mc.m_64046137().getRenderPosY(),
            box.f_85940458 - mc.m_64046137().getRenderPosZ()
         )
      );
      list.add(
         new C_94584382(
            box.f_89130367 - mc.m_64046137().getRenderPosX(),
            box.f_98553650 - mc.m_64046137().getRenderPosY(),
            box.f_24562106 - mc.m_64046137().getRenderPosZ()
         )
      );
      list.add(
         new C_94584382(
            box.f_87518512 - mc.m_64046137().getRenderPosX(),
            box.f_98553650 - mc.m_64046137().getRenderPosY(),
            box.f_24562106 - mc.m_64046137().getRenderPosZ()
         )
      );
      return list;
   }
}
