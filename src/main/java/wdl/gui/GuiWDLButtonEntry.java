package wdl.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;
import net.minecraft.client.resource.language.I18n;
import wdl.WDLPluginChannels;

public class GuiWDLButtonEntry implements Entry {
   private final ButtonWidget button;
   private final Screen toOpen;
   private final String tooltip;
   public final GuiWDLButtonList parentList;

   @Override
   public void renderOutOfBounds(int n, int n2, int n3) {
   }

   public GuiWDLButtonEntry(GuiWDLButtonList guiWDLButtonList, String str, Screen screen, boolean flag) {
      this.parentList = guiWDLButtonList;
      this.button = new ButtonWidget(0, 0, 0, I18n.translate("wdl.gui.wdl." + str + ".name", new Object[0]));
      this.toOpen = screen;
      if (flag) {
         this.button.active = WDLPluginChannels.canDownloadAtAll();
      }

      this.tooltip = I18n.translate("wdl.gui.wdl." + str + ".description", new Object[0]);
   }

   @Override
   public void render(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      this.button.x = this.parentList.parentGui.width / 2 - 100;
      this.button.y = n3;
      this.button.render(GuiWDLButtonList.getMinecraftForButtonDraw(this.parentList), n6, n7);
      if (this.button.isHovered()) {
         GuiWDL.setDisplayedTooltip(this.parentList.parentGui, this.tooltip);
      }
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   @Override
   public boolean mouseClicked(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button.mouseClicked(GuiWDLButtonList.getMinecraftForButtonPress(this.parentList), n2, n3)) {
         GuiWDLButtonList.getMinecraftForOpenScreen(this.parentList).openScreen(this.toOpen);
         this.button.playClickSound(GuiWDLButtonList.getMinecraftForButtonSound(this.parentList).getSoundManager());
         return true;
      } else {
         return false;
      }
   }
}
