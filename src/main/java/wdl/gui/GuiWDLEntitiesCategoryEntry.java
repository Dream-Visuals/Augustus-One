package wdl.gui;

import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_90932323.C_14718929;
import wdl.WDL;

public class GuiWDLEntitiesCategoryEntry implements C_14718929 {
   private final String group;
   private final int labelWidth;
   private final C_85125467 enableGroupButton;
   private boolean groupEnabled;
   public final GuiEntityList parentList;

   public GuiWDLEntitiesCategoryEntry(GuiEntityList guiEntityList, String str) {
      this.parentList = guiEntityList;
      this.group = str;
      this.labelWidth = GuiEntityList.getMinecraftForCategoryWidth(guiEntityList).f_21497584.m_09235706(str);
      this.groupEnabled = WDL.worldProps.getProperty("EntityGroup." + str + ".Enabled", "true").equals("true");
      this.enableGroupButton = new C_85125467(0, 0, 0, 90, 18, this.getButtonText());
   }

   public void m_25078459(int n, int n2, int n3) {
   }

   public void m_79286027(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      GuiEntityList.getMinecraftForCategoryDraw(this.parentList)
         .f_21497584
         .m_72964882(
            this.group,
            n2 + 55 - this.labelWidth / 2,
            n3 + n5 - GuiEntityList.getMinecraftForCategoryFontHeight(this.parentList).f_21497584.f_30706543 - 1,
            16777215
         );
      this.enableGroupButton.f_99054304 = n2 + 110;
      this.enableGroupButton.f_24716782 = n3;
      this.enableGroupButton.f_35112386 = this.getButtonText();
      this.enableGroupButton.m_43811351(GuiEntityList.getMinecraftForCategoryButtonDraw(this.parentList), n6, n7);
   }

   public boolean isGroupEnabled() {
      return this.groupEnabled;
   }

   private String getButtonText() {
      return this.groupEnabled
         ? C_38554624.m_54126296("wdl.gui.entities.group.enabled")
         : C_38554624.m_54126296("wdl.gui.entities.group.disabled");
   }

   public boolean m_33696468(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.enableGroupButton.m_07260289(GuiEntityList.getMinecraftForCategoryButtonPress(this.parentList), n2, n3)) {
         this.groupEnabled ^= true;
         this.enableGroupButton.m_33490682(GuiEntityList.getMinecraftForCategoryButtonSound(this.parentList).m_08508000());
         this.enableGroupButton.f_35112386 = this.getButtonText();
         WDL.worldProps.setProperty("EntityGroup." + this.group + ".Enabled", Boolean.toString(this.groupEnabled));
         return true;
      } else {
         return false;
      }
   }

   public void m_70745151(int n, int n2, int n3, int n4, int n5, int n6) {
   }
}
