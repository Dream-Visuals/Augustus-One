package wdl.gui;

import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;
import net.minecraft.client.resource.language.I18n;
import wdl.MessageTypeCategory;
import wdl.WDLMessages;

public class GuiWDLMessagesCategoryEntry implements Entry {
   private final ButtonWidget button;
   private final MessageTypeCategory category;
   public final GuiMessageTypeList parentList;

   @Override
   public void renderOutOfBounds(int n, int n2, int n3) {
   }

   @Override
   public void render(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      GuiElement.drawCenteredString(
         GuiWDLMessages.getFontRenderer(this.parentList.parentGui),
         this.category.getDisplayName(),
         this.parentList.parentGui.width / 2 - 40,
         n3 + n5 - GuiMessageTypeList.getMinecraftForCategoryFontHeight(this.parentList).textRenderer.fontHeight - 1,
         16777215
      );
      this.button.x = this.parentList.parentGui.width / 2 + 20;
      this.button.y = n3;
      this.button.message = I18n.translate("wdl.gui.messages.group." + WDLMessages.isGroupEnabled(this.category), new Object[0]);
      this.button.active = WDLMessages.enableAllMessages;
      this.button.render(GuiMessageTypeList.getMinecraftForCategoryButtonDraw(this.parentList), n6, n7);
   }

   @Override
   public boolean mouseClicked(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button.mouseClicked(GuiMessageTypeList.getMinecraftForCategoryButtonPress(this.parentList), n2, n3)) {
         WDLMessages.toggleGroupEnabled(this.category);
         this.button.playClickSound(GuiMessageTypeList.getMinecraftForCategoryButtonSound(this.parentList).getSoundManager());
         return true;
      } else {
         return false;
      }
   }

   public GuiWDLMessagesCategoryEntry(GuiMessageTypeList guiMessageTypeList, MessageTypeCategory messageTypeCategory) {
      this.parentList = guiMessageTypeList;
      this.category = messageTypeCategory;
      this.button = new ButtonWidget(0, 0, 0, 80, 20, "");
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }
}
