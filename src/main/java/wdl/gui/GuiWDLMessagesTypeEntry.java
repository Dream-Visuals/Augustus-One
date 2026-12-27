package wdl.gui;

import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;
import net.minecraft.client.resource.language.I18n;
import wdl.MessageTypeCategory;
import wdl.WDLMessages;
import wdl.api.IWDLMessageType;

public class GuiWDLMessagesTypeEntry implements Entry {
   private final ButtonWidget button;
   private final IWDLMessageType type;
   private final MessageTypeCategory category;
   public final GuiMessageTypeList parentList;

   @Override
   public void render(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      this.button.x = this.parentList.parentGui.width / 2 - 100;
      this.button.y = n3;
      this.button.message = I18n.translate("wdl.gui.messages.message." + WDLMessages.isEnabled(this.type), this.type.getDisplayName());
      this.button.active = WDLMessages.enableAllMessages && WDLMessages.isGroupEnabled(this.category);
      this.button.render(GuiMessageTypeList.getMinecraftForTypeButtonDraw(this.parentList), n6, n7);
      if (this.button.isHovered()) {
         GuiWDLMessages.setHoveredButtonDescription(this.parentList.parentGui, this.type.getDescription());
      }
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public GuiWDLMessagesTypeEntry(GuiMessageTypeList guiMessageTypeList, IWDLMessageType wdlMessageType, MessageTypeCategory messageTypeCategory) {
      this.parentList = guiMessageTypeList;
      this.type = wdlMessageType;
      this.button = new ButtonWidget(0, 0, 0, wdlMessageType.toString());
      this.category = messageTypeCategory;
   }

   @Override
   public void renderOutOfBounds(int n, int n2, int n3) {
   }

   @Override
   public boolean mouseClicked(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button.mouseClicked(GuiMessageTypeList.getMinecraftForTypeButtonPress(this.parentList), n2, n3)) {
         WDLMessages.toggleEnabled(this.type);
         this.button.playClickSound(GuiMessageTypeList.getMinecraftForTypeButtonSound(this.parentList).getSoundManager());
         return true;
      } else {
         return false;
      }
   }
}
