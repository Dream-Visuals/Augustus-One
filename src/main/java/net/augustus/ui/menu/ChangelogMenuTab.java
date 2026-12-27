package net.augustus.ui.menu;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.changelog.ChangelogEntry;
import net.augustus.render.RenderUtil;
import net.augustus.ui.widgets.ScrollBar;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_45510667;
import org.lwjgl.opengl.GL11;

public class ChangelogMenuTab extends ClientMenuTab {
   private List wrappedSections;
   private final ScrollBar scrollBar = new ScrollBar(Minecraft.m_20213497().f_21497584.f_30706543 + 1);

   @Override
   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      double d = mouseX;
      double d3 = mouseY;
      this.scrollBar.handleMouseClick(d, d3);
   }

   public void m_29921564() {
      super.m_29921564();
      this.scrollBar.handleMouseWheel();
   }

   private List<ChangeLogSection> getWrappedSections() {
      return this.wrappedSections;
   }

   public void m_52921597(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      super.m_52921597(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      double d = mouseY;
      this.scrollBar.handleMouseDrag(d);
   }

   @Override
   public void initContent() {
      super.initContent();
      this.wrappedSections = Augustus.getInstance().getChangeLogLoader().getWrappedSections(296.0);
      int n = 0;
      float f = (this.f_05230747 + 102) / 2.0F;

      for (ChangeLogSection changeLogSection : this.getWrappedSections()) {
         n += changeLogSection.calculateHeight();
      }

      int n2 = (int)(n / this.scrollBar.itemHeight);
      this.scrollBar.setItemCount(n2);
      int n3 = (int)(f + 152.0F);
      int n4 = (int)(f + 155.0F);
      int height2 = this.f_07021018;
      this.scrollBar.setBounds(n3, 52, n4, height2);
   }

   public ChangelogMenuTab() {
      super("Changelog");
      this.wrappedSections = new ArrayList();
   }

   @Override
   public void drawContent(int n, int n2, float f) {
      super.drawContent(n, n2, f);
      this.scrollBar.updateAndDraw();
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, 52.0F, 0.0F);
      int n3 = 0;

      for (ChangeLogSection changeLogSection : this.getWrappedSections()) {
         float f2 = (this.f_05230747 + 102) / 2.0F;
         float f3 = changeLogSection.calculateHeight();
         float f4 = (float)(n3 + this.scrollBar.getClampedScrollOffset());
         if (ClientManagers.moduleManager.clientSettings.roundedButtons.getValue()) {
            RenderUtil.drawRoundedRect(
               f2 - 150.0F,
               f4,
               f2 + 150.0F,
               f4 + f3 - 1.0F,
               C_45510667.m_08389758((float)ClientManagers.moduleManager.clientSettings.roundFactor.getValue(), 0.0F, 6.0F),
               1,
               Integer.MIN_VALUE
            );
         } else {
            RenderUtil.drawRect(f2 - 150.0F, f4, f2 + 150.0F, f4 + f3 - 1.0F, Integer.MIN_VALUE);
         }

         String versionTitle = changeLogSection.getVersionTitle();
         float f5 = f2 - 148.0F;
         float f6 = f4 + 2.0F;
         this.drawString(versionTitle, f5, f6);
         int n4 = 0;

         for (ChangelogEntry changelogEntry : changeLogSection.getEntries()) {
            for (int i = 0; i < changelogEntry.getLines().length; i++) {
               String str2 = changelogEntry.getLines()[i];
               float f8 = (float)(f4 + this.scrollBar.itemHeight + 6.0 + n4 * this.scrollBar.itemHeight);
               float f9 = f2 - 148.0F + (i > 0 ? 6.5F : 0.0F);
               float f10 = f8 + 2.0F;
               int rgb = changelogEntry.getType().getColor().getRGB();
               this.drawString(str2, f9, f10, rgb);
               n4++;
            }
         }

         n3 = (int)(n3 + f3);
      }

      GL11.glPopMatrix();
   }
}
