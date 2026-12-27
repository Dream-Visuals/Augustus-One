package net.augustus.ui.widgets;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.render.RenderUtil;
import net.augustus.utils.render.GlStateSaver;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import org.lwjgl.opengl.GL11;

public class LineGraphWidget {
   private List samples;
   private int y;
   private final int height;
   private int maxSamples;
   private final int width;
   private final GlStateSaver glStateSaver = GlStateSaver.create();
   private int x;

   public void setSamples(List list) {
      this.samples = list;
   }

   public LineGraphWidget(int n, int n2) {
      this.samples = new LinkedList();
      this.maxSamples = 60;
      this.width = n;
      this.height = n2;
   }

   public List getSamples() {
      return new ArrayList(this.samples);
   }

   public void setMaxSamples(int n) {
      this.maxSamples = n;
   }

   public void addSample(float f) {
      this.samples.add(f);
   }

   public void setPosition(int n, int n2) {
      this.x = n;
      this.y = n2;
   }

   public void clearSamples() {
      this.samples.clear();
   }

   public void drawGraph(int n, int n2, float f) {
      if (!this.samples.isEmpty()) {
         float f2 = (Float)Collections.min(this.samples);
         float f3 = (Float)Collections.max(this.samples);
         if (f2 == f3) {
            f2--;
            f3++;
         }

         while (this.samples.size() > this.maxSamples) {
            this.samples.remove(0);
         }

         GL11.glPushMatrix();
         GL11.glTranslatef(this.x, this.y, 0.0F);
         RenderUtil.drawRect(0, 0, this.width, this.height, Integer.MIN_VALUE);
         float f4 = (float)Math.round(this.samples.stream().mapToDouble(obj -> ((Float)obj).floatValue()).average().orElse(0.0) * 100.0) / 100.0F;
         float f5 = (f4 - f2) / (f3 - f2) * this.height;
         RenderUtil.drawRect(0.0, this.height - f5 - 0.25, this.width, this.height - f5 + 0.25, Color.DARK_GRAY.getRGB());
         float f6 = (Float)this.samples.get(this.samples.size() - 1);
         this.glStateSaver.setTexture2D(false);
         this.glStateSaver.setLineSmooth(true);
         GL11.glHint(3154, 4354);
         float f7 = GL11.glGetFloat(2849);
         GL11.glLineWidth(2.0F);
         RenderUtil.setGlColorWithAlpha(Augustus.getInstance().getClientColor(), 1.0F);
         GL11.glShadeModel(7425);
         GL11.glBegin(3);

         for (int i = 0; i < this.samples.size(); i++) {
            float f8 = ((Float)this.samples.get(i) - f2) / (f3 - f2);
            GL11.glVertex2f((float)i / (this.samples.size() - 1) * this.width, this.height - f8 * this.height);
         }

         GL11.glEnd();
         this.glStateSaver.restoreTexture2D();
         this.glStateSaver.restoreLineSmooth();
         GL11.glLineWidth(f7);
         GL11.glPushMatrix();
         GL11.glScaled(0.5, 0.5, 0.5);
         TextRenderer fontRendererObj = Minecraft.getInstance().textRenderer;
         fontRendererObj.drawWithShadow(String.valueOf(f3), 0.0F, 0.0F, -1);
         fontRendererObj.drawWithShadow(String.valueOf(f2), 0.0F, (this.height - fontRendererObj.fontHeight / 2.0F) * 2.0F, -1);
         fontRendererObj.drawWithShadow(
            String.valueOf(f4),
            (this.width - fontRendererObj.getWidth(String.valueOf(f4)) / 2.0F) * 2.0F,
            (this.height - f5 - fontRendererObj.fontHeight / 4.0F) * 2.0F,
            -1
         );
         fontRendererObj.drawWithShadow(
            String.valueOf(f6), this.width * 2 + 2, (this.height - (f6 - f2) / (f3 - f2) * this.height - fontRendererObj.fontHeight / 4.0F) * 2.0F, -1
         );
         GL11.glPopMatrix();
         GL11.glPopMatrix();
      }
   }
}
