package wdl.gui;

import java.awt.Desktop;
import java.net.URI;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Utils {
   private static final Minecraft mc = Minecraft.getInstance();
   private static final Logger LOGGER = LogManager.getLogger();

   public static void drawGuiInfoBox(String str, int n, int n2, int n3, int n4, int n5) {
      if (str != null) {
         int n6 = n3 / 2 - n / 2;
         int n7 = n4 - n5 - n2;
         int n8 = n7 + 5;
         Screen.fill(n6, n7, n6 + n, n7 + n2, 2130706432);

         for (String str2 : (Iterable<String>)(Iterable)wordWrap(str, n - 10)) {
            mc.textRenderer.draw(str2, n6 + 5, n8, 16777215);
            n8 += mc.textRenderer.fontHeight;
         }
      }
   }

   public static void drawDarkBackground(int n, int n2, int n3, int n4) {
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      Tesselator instance = Tesselator.getInstance();
      BufferBuilder worldRenderer = instance.getBuffer();
      mc.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      float f = 32.0F;
      worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
      worldRenderer.vertex(0.0, n3, 0.0).texture(0.0F / f, n3 / f).color(32, 32, 32, 255).nextVertex();
      worldRenderer.vertex(n4, n3, 0.0).texture(n4 / f, n3 / f).color(32, 32, 32, 255).nextVertex();
      worldRenderer.vertex(n4, n, 0.0).texture(n4 / f, n / f).color(32, 32, 32, 255).nextVertex();
      worldRenderer.vertex(n2, n, 0.0).texture(n2 / f, n / f).color(32, 32, 32, 255).nextVertex();
      instance.end();
   }

   public static void drawStringWithShadow(String str, int n, int n2, int n3) {
      mc.textRenderer.drawWithShadow(str, n, n2, n3);
   }

   public static boolean isMouseOverTextBox(int n, int n2, TextFieldWidget guiTextField) {
      int n3 = n - guiTextField.x;
      int n4 = n2 - guiTextField.y;
      return n3 >= 0 && n3 < guiTextField.getInnerWidth() && n4 >= 0 && n4 < 20;
   }

   public static List wordWrap(String str, int n) {
      str = str.replace("\r", "");
      return mc.textRenderer.split(str, n);
   }

   public static void drawListBackground(int n, int n2, int n3, int n4, int n5, int n6) {
      drawDarkBackground(n3, n4, n5, n6);
      drawBorder(n, n2, n3, n4, n5, n6);
   }

   public static void drawBorder(int n, int n2, int n3, int n4, int n5, int n6) {
      GlStateManager.disableLighting();
      GlStateManager.disableFog();
      GlStateManager.disableDepthTest();
      byte b = 4;
      mc.getTextureManager().bind(GuiElement.BACKGROUND_LOCATION);
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      float f = 32.0F;
      Tesselator instance = Tesselator.getInstance();
      BufferBuilder worldRenderer = instance.getBuffer();
      int n7 = n3 + n;
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
      worldRenderer.vertex(n4, n7, 0.0).texture(0.0, n7 / f).color(64, 64, 64, 255).nextVertex();
      worldRenderer.vertex(n6, n7, 0.0).texture(n6 / f, n7 / f).color(64, 64, 64, 255).nextVertex();
      worldRenderer.vertex(n6, n3, 0.0).texture(n6 / f, n3 / f).color(64, 64, 64, 255).nextVertex();
      worldRenderer.vertex(n4, n3, 0.0).texture(0.0, n3 / f).color(64, 64, 64, 255).nextVertex();
      instance.end();
      int n8 = n5 - n2;
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
      worldRenderer.vertex(n4, n5, 0.0).texture(0.0, n5 / f).color(64, 64, 64, 255).nextVertex();
      worldRenderer.vertex(n6, n5, 0.0).texture(n6 / f, n5 / f).color(64, 64, 64, 255).nextVertex();
      worldRenderer.vertex(n6, n8, 0.0).texture(n6 / f, n8 / f).color(64, 64, 64, 255).nextVertex();
      worldRenderer.vertex(n4, n8, 0.0).texture(0.0, n8 / f).color(64, 64, 64, 255).nextVertex();
      instance.end();
      GlStateManager.enableBlend();
      GlStateManager.blendFuncSeparate(770, 771, 0, 1);
      GlStateManager.disableAlphaTest();
      GlStateManager.shadeModel(7425);
      GlStateManager.disableTexture();
      worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
      worldRenderer.vertex(n4, n7 + b, 0.0).texture(0.0, 1.0).color(0, 0, 0, 0).nextVertex();
      worldRenderer.vertex(n6, n7 + b, 0.0).texture(1.0, 1.0).color(0, 0, 0, 0).nextVertex();
      worldRenderer.vertex(n6, n7, 0.0).texture(1.0, 0.0).color(0, 0, 0, 255).nextVertex();
      worldRenderer.vertex(n4, n7, 0.0).texture(0.0, 0.0).color(0, 0, 0, 255).nextVertex();
      instance.end();
      worldRenderer.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
      worldRenderer.vertex(n4, n8, 0.0).texture(0.0, 1.0).color(0, 0, 0, 255).nextVertex();
      worldRenderer.vertex(n6, n8, 0.0).texture(1.0, 1.0).color(0, 0, 0, 255).nextVertex();
      worldRenderer.vertex(n6, n8 - b, 0.0).texture(1.0, 0.0).color(0, 0, 0, 0).nextVertex();
      worldRenderer.vertex(n4, n8 - b, 0.0).texture(0.0, 0.0).color(0, 0, 0, 0).nextVertex();
      instance.end();
      GlStateManager.enableTexture();
      GlStateManager.shadeModel(7424);
      GlStateManager.enableAlphaTest();
      GlStateManager.disableBlend();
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
