package baritone.utils;

import baritone.api.BaritoneAPI;
import baritone.api.Settings;
import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.Box;
import org.lwjgl.opengl.GL11;

public interface IRenderer {
   Tesselator tessellator = Tesselator.getInstance();
   BufferBuilder buffer = tessellator.getBuffer();
   EntityRenderDispatcher renderManager = Minecraft.getInstance().getEntityRenderDispatcher();
   TextureManager textureManager = Minecraft.getInstance().getTextureManager();
   Settings settings = BaritoneAPI.getSettings();
   float[] color = new float[]{1.0F, 1.0F, 1.0F, 255.0F};

   static void startLines(Color color2, float f, boolean flag) {
      startLines(color2, 0.4F, f, flag);
   }

   static void endLines(boolean flag) {
      tessellator.end();
      if (flag) {
         GlStateManager.enableDepthTest();
      }

      GlStateManager.depthMask(true);
      GlStateManager.enableTexture();
      GlStateManager.disableBlend();
      GlStateManager.enableLighting();
   }

   static void glColor(Color color2, float f) {
      float[] colorComponents = color2.getColorComponents(null);
      color[0] = colorComponents[0];
      color[1] = colorComponents[1];
      color[2] = colorComponents[2];
      color[3] = f;
   }

   static void drawAABB(Box box) {
      buffer.begin(1, DefaultVertexFormat.POSITION_COLOR);
      emitAABB(box);
      tessellator.end();
   }

   static void emitAABB(Box box, double d) {
      emitAABB(box.grown(d, d, d));
   }

   static void emitAABB(Box box) {
      Box box2 = box.moved(-renderManager.cameraX, -renderManager.cameraY, -renderManager.cameraZ);
      buffer.vertex(box2.minX, box2.minY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.minY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.minY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.minY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.minY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.minY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.minY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.minY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.maxY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.maxY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.maxY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.maxY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.maxY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.maxY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.maxY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.maxY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.minY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.maxY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.minY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.maxY, box2.minZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.minY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.maxX, box2.maxY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.minY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
      buffer.vertex(box2.minX, box2.maxY, box2.maxZ).color(color[0], color[1], color[2], color[3]).nextVertex();
   }

   static void startLines(Color color2, float f, float f2, boolean flag) {
      GlStateManager.enableBlend();
      GlStateManager.blendFuncSeparate(770, 771, 1, 0);
      glColor(color2, f);
      GL11.glLineWidth(f2);
      GlStateManager.disableTexture();
      GlStateManager.depthMask(false);
      GlStateManager.disableLighting();
      if (flag) {
         GlStateManager.disableDepthTest();
      }

      buffer.begin(1, DefaultVertexFormat.POSITION_COLOR);
   }
}
