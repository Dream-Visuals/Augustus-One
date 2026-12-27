package wdl.gui;

import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_90932323.C_14718929;
import wdl.WDLPluginChannels;

public class GuiWDLButtonEntry implements C_14718929 {
   private final C_85125467 button;
   private final C_85740840 toOpen;
   private final String tooltip;
   public final GuiWDLButtonList parentList;

   public void m_25078459(int n, int n2, int n3) {
   }

   public GuiWDLButtonEntry(GuiWDLButtonList guiWDLButtonList, String str, C_85740840 screen, boolean flag) {
      this.parentList = guiWDLButtonList;
      this.button = new C_85125467(0, 0, 0, C_38554624.m_54126296("wdl.gui.wdl." + str + ".name"));
      this.toOpen = screen;
      if (flag) {
         this.button.f_89460239 = WDLPluginChannels.canDownloadAtAll();
      }

      this.tooltip = C_38554624.m_54126296("wdl.gui.wdl." + str + ".description");
   }

   public void m_79286027(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      this.button.f_99054304 = this.parentList.parentGui.f_05230747 / 2 - 100;
      this.button.f_24716782 = n3;
      this.button.m_43811351(GuiWDLButtonList.getMinecraftForButtonDraw(this.parentList), n6, n7);
      if (this.button.m_26949167()) {
         GuiWDL.setDisplayedTooltip(this.parentList.parentGui, this.tooltip);
      }
   }

   public void m_70745151(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   public boolean m_33696468(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button.m_07260289(GuiWDLButtonList.getMinecraftForButtonPress(this.parentList), n2, n3)) {
         GuiWDLButtonList.getMinecraftForOpenScreen(this.parentList).m_52715402(this.toOpen);
         this.button.m_33490682(GuiWDLButtonList.getMinecraftForButtonSound(this.parentList).m_08508000());
         return true;
      } else {
         return false;
      }
   }
}
