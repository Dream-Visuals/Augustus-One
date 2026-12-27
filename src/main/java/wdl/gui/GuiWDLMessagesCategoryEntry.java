package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_90932323.C_14718929;
import wdl.MessageTypeCategory;
import wdl.WDLMessages;

public class GuiWDLMessagesCategoryEntry implements C_14718929 {
   private final C_85125467 button;
   private final MessageTypeCategory category;
   public final GuiMessageTypeList parentList;

   public void m_25078459(int n, int n2, int n3) {
   }

   public void m_79286027(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      GuiElementStatics.drawCenteredString(
         GuiWDLMessages.getFontRenderer(this.parentList.parentGui),
         this.category.getDisplayName(),
         this.parentList.parentGui.f_05230747 / 2 - 40,
         n3 + n5 - GuiMessageTypeList.getMinecraftForCategoryFontHeight(this.parentList).f_21497584.f_30706543 - 1,
         16777215
      );
      this.button.f_99054304 = this.parentList.parentGui.f_05230747 / 2 + 20;
      this.button.f_24716782 = n3;
      this.button.f_35112386 = C_38554624.m_54126296("wdl.gui.messages.group." + WDLMessages.isGroupEnabled(this.category));
      this.button.f_89460239 = WDLMessages.enableAllMessages;
      this.button.m_43811351(GuiMessageTypeList.getMinecraftForCategoryButtonDraw(this.parentList), n6, n7);
   }

   public boolean m_33696468(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button.m_07260289(GuiMessageTypeList.getMinecraftForCategoryButtonPress(this.parentList), n2, n3)) {
         WDLMessages.toggleGroupEnabled(this.category);
         this.button.m_33490682(GuiMessageTypeList.getMinecraftForCategoryButtonSound(this.parentList).m_08508000());
         return true;
      } else {
         return false;
      }
   }

   public GuiWDLMessagesCategoryEntry(GuiMessageTypeList guiMessageTypeList, MessageTypeCategory messageTypeCategory) {
      this.parentList = guiMessageTypeList;
      this.category = messageTypeCategory;
      this.button = new C_85125467(0, 0, 0, 80, 20, "");
   }

   public void m_70745151(int n, int n2, int n3, int n4, int n5, int n6) {
   }
}
