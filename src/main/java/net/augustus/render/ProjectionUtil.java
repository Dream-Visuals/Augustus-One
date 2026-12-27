package net.augustus.render;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.render.Window;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class ProjectionUtil implements MC {
   private static final FloatBuffer MODELVIEW_MATRIX = BufferUtils.createFloatBuffer(16);
   private static final IntBuffer VIEWPORT = BufferUtils.createIntBuffer(16);
   private static final FloatBuffer SCREEN_COORDS = BufferUtils.createFloatBuffer(4);
   private static final FloatBuffer PROJECTION_MATRIX = BufferUtils.createFloatBuffer(16);

   public static ProjectedBounds2D projectBoundingBox(Box box, Window sr) {
      double d = -1337.0;
      double d2 = -1337.0;
      double d3 = -1337.0;
      double d4 = -1337.0;

      for (Vec3d vec : (Iterable<Vec3d>)(Iterable)getRelativeBoxCorners(box)) {
         Vec3d vec2 = project3DTo2D((float)vec.x, (float)vec.y, (float)vec.z, sr);
         if (vec2.z >= 0.0 && vec2.z <= 1.0) {
            if (d == -1337.0 || d > vec2.x) {
               d = vec2.x;
            }

            if (d2 == -1337.0 || d2 > vec2.y) {
               d2 = vec2.y;
            }

            if (d3 == -1337.0 || d3 < vec2.x) {
               d3 = vec2.x;
            }

            if (d4 == -1337.0 || d4 < vec2.y) {
               d4 = vec2.y;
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

   public static Vec3d project3DTo2D(double d, double d2, double d3, Window sr) {
      updateMatrices();
      GLU.gluProject((float)d, (float)d2, (float)d3, MODELVIEW_MATRIX, PROJECTION_MATRIX, VIEWPORT, SCREEN_COORDS);
      int scaleFactor = sr.getScale();
      return new Vec3d(SCREEN_COORDS.get(0) / scaleFactor, (mc.height - SCREEN_COORDS.get(1)) / scaleFactor, SCREEN_COORDS.get(2));
   }

   private static ArrayList getRelativeBoxCorners(Box box) {
      ArrayList list = new ArrayList();
      list.add(
         new Vec3d(
            box.minX - mc.getEntityRenderDispatcher().getRenderPosX(),
            box.minY - mc.getEntityRenderDispatcher().getRenderPosY(),
            box.minZ - mc.getEntityRenderDispatcher().getRenderPosZ()
         )
      );
      list.add(
         new Vec3d(
            box.maxX - mc.getEntityRenderDispatcher().getRenderPosX(),
            box.minY - mc.getEntityRenderDispatcher().getRenderPosY(),
            box.minZ - mc.getEntityRenderDispatcher().getRenderPosZ()
         )
      );
      list.add(
         new Vec3d(
            box.maxX - mc.getEntityRenderDispatcher().getRenderPosX(),
            box.minY - mc.getEntityRenderDispatcher().getRenderPosY(),
            box.maxZ - mc.getEntityRenderDispatcher().getRenderPosZ()
         )
      );
      list.add(
         new Vec3d(
            box.minX - mc.getEntityRenderDispatcher().getRenderPosX(),
            box.minY - mc.getEntityRenderDispatcher().getRenderPosY(),
            box.maxZ - mc.getEntityRenderDispatcher().getRenderPosZ()
         )
      );
      list.add(
         new Vec3d(
            box.minX - mc.getEntityRenderDispatcher().getRenderPosX(),
            box.maxY - mc.getEntityRenderDispatcher().getRenderPosY(),
            box.minZ - mc.getEntityRenderDispatcher().getRenderPosZ()
         )
      );
      list.add(
         new Vec3d(
            box.maxX - mc.getEntityRenderDispatcher().getRenderPosX(),
            box.maxY - mc.getEntityRenderDispatcher().getRenderPosY(),
            box.minZ - mc.getEntityRenderDispatcher().getRenderPosZ()
         )
      );
      list.add(
         new Vec3d(
            box.maxX - mc.getEntityRenderDispatcher().getRenderPosX(),
            box.maxY - mc.getEntityRenderDispatcher().getRenderPosY(),
            box.maxZ - mc.getEntityRenderDispatcher().getRenderPosZ()
         )
      );
      list.add(
         new Vec3d(
            box.minX - mc.getEntityRenderDispatcher().getRenderPosX(),
            box.maxY - mc.getEntityRenderDispatcher().getRenderPosY(),
            box.maxZ - mc.getEntityRenderDispatcher().getRenderPosZ()
         )
      );
      return list;
   }
}
