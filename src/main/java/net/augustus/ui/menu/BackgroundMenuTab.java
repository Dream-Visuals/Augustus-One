package net.augustus.ui.menu;

import java.io.IOException;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.render.RenderUtil;
import net.augustus.ui.widgets.ScrollBar;
import net.augustus.utils.shader.BackgroundShader;
import net.minecraft.text.Formatting;
import org.lwjgl.opengl.GL11;

public class BackgroundMenuTab extends ClientMenuTab {
   private final ScrollBar scrollBar = new ScrollBar(21);

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      this.scrollBar.handleMouseWheel();
   }

   @Override
   public void mouseDragged(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      super.mouseDragged(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      double d = mouseY;
      this.scrollBar.handleMouseDrag(d);
   }

   @Override
   public void initContent() {
      super.initContent();
      this.scrollBar.setItemCount(this.getBackgroundShaders().size());
      float f = (this.width + 102) / 2.0F;
      int n = (int)(f + 152.0F);
      int n2 = (int)(f + 155.0F);
      int height2 = this.height;
      this.scrollBar.setBounds(n, 52, n2, height2);
   }

   @Override
   public void drawContent(int n, int n2, float f) {
      super.drawContent(n, n2, f);
      this.scrollBar.updateAndDraw();
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 52.0F, 0.0F);
      int n3 = 0;
      float f2 = (this.width + 102) / 2.0F;

      for (BackgroundShader backgroundShader : (Iterable<BackgroundShader>)(Iterable)this.getBackgroundShaders()) {
         float f3 = (float)((float)(n3 * this.scrollBar.itemHeight) + this.scrollBar.getClampedScrollOffset());
         double d = this.scrollBar.itemHeight + (n3 * this.scrollBar.itemHeight - 2.0);
         if (ClientManagers.moduleManager.clientSettings.roundedButtons.getValue()) {
            RenderUtil.drawRoundedRect(
               f2 - 150.0F,
               f3,
               f2 + 150.0F,
               (float)((float)d + this.scrollBar.getClampedScrollOffset()),
               (float)ClientManagers.moduleManager.clientSettings.roundFactor.getValue(),
               1,
               Integer.MIN_VALUE
            );
         } else {
            RenderUtil.drawRect(f2 - 150.0F, f3, f2 + 150.0F, (float)((float)d + this.scrollBar.getClampedScrollOffset()), Integer.MIN_VALUE);
         }

         BackgroundShader currentShader = Augustus.getInstance().getBackgroundShaderManager().getCurrentShader();
         Object name = backgroundShader.getName();
         String str = (currentShader == backgroundShader ? Formatting.GREEN.toString() : Formatting.RESET.toString()) + name;
         float f4 = f2 / 1.5F;
         float f5 = f3 / 1.5F + 2.0F;
         float f6 = 1.5F;
         this.drawCenteredScaledString(str, f4, f5, f6);
         n3++;
      }

      GL11.glPopMatrix();
   }

   private List getBackgroundShaders() {
      return Augustus.getInstance().getBackgroundShaderManager().getSortedShaders();
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      mouseY -= 52;
      int n = 0;

      for (BackgroundShader backgroundShader : (Iterable<BackgroundShader>)(Iterable)this.getBackgroundShaders()) {
         float f = (this.width + 102) / 2.0F;
         float f2 = (float)((float)(n * this.scrollBar.itemHeight) + this.scrollBar.getClampedScrollOffset());
         if (RenderUtil.isPointInBounds(
            mouseX,
            mouseY,
            f - 150.0F,
            f2,
            f + 150.0F,
            (float)((float)(this.scrollBar.itemHeight + (n * this.scrollBar.itemHeight - 2.0)) + this.scrollBar.getClampedScrollOffset())
         )) {
            Augustus.getInstance().getBackgroundShaderManager().selectShader(backgroundShader.getName().toLowerCase());
            ClientSettings.playButtonClickSound();
         }

         n++;
      }

      double d = mouseX;
      double d3 = mouseY;
      this.scrollBar.handleMouseClick(d, d3);
   }

   public BackgroundMenuTab() {
      super("Background");
   }
}
