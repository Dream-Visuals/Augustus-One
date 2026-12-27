package net.augustus.ui.menu;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.augustus.ui.widgets.ScrollBar;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.text.Formatting;

public class CreditsMenuTab extends ClientMenuTab {
   public final ScrollBar scrollBar = new ScrollBar(Minecraft.getInstance().textRenderer.fontHeight + 1);
   private static final List CREDIT_SECTIONS = Arrays.asList(new DeveloperCreditsSection(), new ContributorCreditsSection());

   @Override
   public void mouseDragged(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      super.mouseDragged(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      double d = mouseY;
      this.scrollBar.handleMouseDrag(d);
   }

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      this.scrollBar.handleMouseWheel();
   }

   public CreditsMenuTab() {
      super("Credits");
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      double d = mouseX;
      double d3 = mouseY;
      this.scrollBar.handleMouseClick(d, d3);
   }

   @Override
   public void initContent() {
      super.initContent();
      int n = 0;

      for (CreditsSection creditsSection : (Iterable<CreditsSection>)(Iterable)CREDIT_SECTIONS) {
         n = (int)(n + creditsSection.calculateHeight() / this.scrollBar.itemHeight);
      }

      this.scrollBar.setItemCount(n);
      float f = (this.width + 102) / 2.0F;
      int n2 = (int)(f + 152.0F);
      int n3 = (int)(f + 155.0F);
      int height2 = this.height;
      this.scrollBar.setBounds(n2, 52, n3, height2);
   }

   @Override
   public void drawContent(int n, int n2, float f) {
      super.drawContent(n, n2, f);
      this.scrollBar.updateAndDraw();
      int n3 = 52;

      for (CreditsSection creditsSection : (Iterable<CreditsSection>)(Iterable)CREDIT_SECTIONS) {
         int n4 = (int)(n3 + this.scrollBar.getClampedScrollOffset());
         GlStateManager.pushMatrix();
         GlStateManager.translatef((this.width + 102) / 2.0F - 150.0F, n4, 0.0F);
         if (ClientManagers.moduleManager.clientSettings.roundedButtons.getValue()) {
            RenderUtil.drawRoundedRect(
               0.0F,
               0.0F,
               300.0F,
               creditsSection.calculateHeight() - 2,
               (float)ClientManagers.moduleManager.clientSettings.roundFactor.getValue(),
               1,
               Integer.MIN_VALUE
            );
         } else {
            RenderUtil.drawRect(0, 0, 300, creditsSection.calculateHeight() - 2, Integer.MIN_VALUE);
         }

         String sectionTitle = creditsSection.getSectionTitle();
         float f2 = 2.0F;
         float f3 = 2.0F;
         float f4 = 75.0F;
         this.drawCenteredScaledString(sectionTitle, f4, f3, f2);
         int n5 = 0;

         for (String str2 : (Iterable<String>)(Iterable)creditsSection.getMemberLines()) {
            float f5 = 29 + n5;
            float f6 = 3.0F;
            this.drawString(str2, f6, f5);
            n5 += this.textRenderer.fontHeight + 1;
         }

         int n6 = 39 + n5;
         String str3 = Formatting.GOLD + "Social Media ";
         float f7 = n6;
         float f8 = 3.0F;
         this.drawString(str3, f8, f7);
         int n7 = 0;

         for (String str5 : (Iterable<String>)(Iterable)creditsSection.getSocialLinks()) {
            if (str5.startsWith("Discord")) {
               str5 = Formatting.BLUE.toString() + str5;
            }

            if (str5.startsWith("GitHub")) {
               str5 = Formatting.GRAY.toString() + str5;
            }

            if (str5.startsWith("YouTube")) {
               str5 = Formatting.RED.toString() + str5;
            }

            float f9 = 10 + n6 + n7;
            float f10 = 3.0F;
            this.drawString(str5, f10, f9);
            n7 += this.textRenderer.fontHeight + 1;
         }

         GlStateManager.popMatrix();
         n3 += creditsSection.calculateHeight();
      }
   }
}
