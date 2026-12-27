package wdl.gui;

import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_90932323.C_14718929;
import wdl.MessageTypeCategory;
import wdl.WDLMessages;
import wdl.api.IWDLMessageType;

public class GuiWDLMessagesTypeEntry implements C_14718929 {
   private final C_85125467 button;
   private final IWDLMessageType type;
   private final MessageTypeCategory category;
   public final GuiMessageTypeList parentList;

   public void m_79286027(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      this.button.f_99054304 = this.parentList.parentGui.f_05230747 / 2 - 100;
      this.button.f_24716782 = n3;
      this.button.f_35112386 = C_38554624.m_54126296("wdl.gui.messages.message." + WDLMessages.isEnabled(this.type), new Object[]{this.type.getDisplayName()});
      this.button.f_89460239 = WDLMessages.enableAllMessages && WDLMessages.isGroupEnabled(this.category);
      this.button.m_43811351(GuiMessageTypeList.getMinecraftForTypeButtonDraw(this.parentList), n6, n7);
      if (this.button.m_26949167()) {
         GuiWDLMessages.setHoveredButtonDescription(this.parentList.parentGui, this.type.getDescription());
      }
   }

   public void m_70745151(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public GuiWDLMessagesTypeEntry(GuiMessageTypeList guiMessageTypeList, IWDLMessageType wdlMessageType, MessageTypeCategory messageTypeCategory) {
      this.parentList = guiMessageTypeList;
      this.type = wdlMessageType;
      this.button = new C_85125467(0, 0, 0, wdlMessageType.toString());
      this.category = messageTypeCategory;
   }

   public void m_25078459(int n, int n2, int n3) {
   }

   public boolean m_33696468(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button.m_07260289(GuiMessageTypeList.getMinecraftForTypeButtonPress(this.parentList), n2, n3)) {
         WDLMessages.toggleEnabled(this.type);
         this.button.m_33490682(GuiMessageTypeList.getMinecraftForTypeButtonSound(this.parentList).m_08508000());
         return true;
      } else {
         return false;
      }
   }
}
