package net.augustus.ui;

import net.augustus.utils.interfaces.MC;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.resource.Identifier;
import org.lwjgl.opengl.GL11;

public class UiIconResources implements MC {
   public static final Identifier AUGUSTUS_TEXTURE = new Identifier("augustus", "pictures/failed.png");
   public static final Identifier AUGUSTUS_TEXTURE2 = new Identifier("augustus", "pictures/success.png");
   public static final Identifier AUGUSTUS_TEXTURE3 = new Identifier("augustus", "pictures/wheel.png");
   public static final Identifier AUGUSTUS_TEXTURE4 = new Identifier("augustus", "pictures/config.png");

   public static void drawIcon(Identifier location, int n, int n2, int n3, int n4, double d) {
      GL11.glPushMatrix();
      mc.getTextureManager().bind(location);
      GlStateManager.enableBlend();
      GlStateManager.blendFuncSeparate(770, 771, 1, 0);
      GlStateManager.color3f(1.0F, 1.0F, 1.0F);
      GL11.glScaled(d, d, 1.0);
      float f = 1.0F / n3;
      float f2 = 1.0F / n4;
      Tesselator instance = Tesselator.getInstance();
      BufferBuilder worldRenderer = instance.getBuffer();
      worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX);
      worldRenderer.vertex(n, n2 + n4, 0.0).texture(0.0F * f, (0.0F + n4) * f2).nextVertex();
      worldRenderer.vertex(n + n3, n2 + n4, 0.0).texture((0.0F + n3) * f, (0.0F + n4) * f2).nextVertex();
      worldRenderer.vertex(n + n3, n2, 0.0).texture((0.0F + n3) * f, 0.0F * f2).nextVertex();
      worldRenderer.vertex(n, n2, 0.0).texture(0.0F * f, 0.0F * f2).nextVertex();
      instance.end();
      GL11.glPopMatrix();
   }
}
