package wdl.gui;

import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_90932323.C_14718929;
import wdl.api.IWDLModWithGui;
import wdl.api.ModInfo;

public class GuiWDLExtensionsModEntry implements C_14718929 {
   public final ModInfo mod;
   private final String modDescription;
   private String label;
   private C_85125467 button;
   private C_85125467 disableButton;
   public final ExtensionModList parentList;

   public GuiWDLExtensionsModEntry(ExtensionModList extensionModList, ModInfo modInfo) {
      this.parentList = extensionModList;
      this.mod = modInfo;
      String displayName = modInfo.getDisplayName();
      this.modDescription = C_38554624.m_54126296("wdl.gui.extensions.modVersion", new Object[]{displayName, modInfo.version});
      if (!modInfo.isEnabled()) {
         this.label = "" + C_49122968.f_63112394 + C_49122968.f_64299428 + this.modDescription;
      } else {
         this.label = this.modDescription;
      }

      if (modInfo.mod instanceof IWDLModWithGui) {
         IWDLModWithGui mod2 = (IWDLModWithGui)modInfo.mod;
         String buttonName = mod2.getButtonName();
         if (buttonName == null || buttonName.isEmpty()) {
            buttonName = C_38554624.m_54126296("wdl.gui.extensions.defaultSettingsButtonText");
         }

         this.button = new C_85125467(0, 0, 0, 80, 20, mod2.getButtonName());
      }

      this.disableButton = new C_85125467(
         0, 0, 0, 80, 20, C_38554624.m_54126296("wdl.gui.extensions." + (modInfo.isEnabled() ? "enabled" : "disabled"))
      );
   }

   public void m_25078459(int n, int n2, int n3) {
   }

   public void m_79286027(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      if (this.button != null) {
         this.button.f_99054304 = this.parentList.parentGui.f_05230747 - 180;
         this.button.f_24716782 = n3 - 1;
         this.button.m_43811351(ExtensionModList.getMinecraftForSettingsButtonDraw(this.parentList), n6, n7);
      }

      this.disableButton.f_99054304 = this.parentList.parentGui.f_05230747 - 92;
      this.disableButton.f_24716782 = n3 - 1;
      this.disableButton.m_43811351(ExtensionModList.getMinecraftForDisableButtonDraw(this.parentList), n6, n7);
      int n8 = n3 + n5 / 2 - GuiWDLExtensions.getFontRendererForEntryHeight(this.parentList.parentGui).f_30706543 / 2;
      GuiWDLExtensions.getFontRendererForEntryDraw(this.parentList.parentGui).m_72964882(this.label, n2, n8, 16777215);
   }

   public boolean m_33696468(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button != null && this.button.m_07260289(ExtensionModList.getMinecraftForSettingsButtonPress(this.parentList), n2, n3)) {
         if (this.mod.mod instanceof IWDLModWithGui) {
            ((IWDLModWithGui)this.mod.mod).openGui(this.parentList.parentGui);
         }

         this.button.m_33490682(ExtensionModList.getMinecraftForSettingsButtonSound(this.parentList).m_08508000());
         return true;
      } else if (this.disableButton.m_07260289(ExtensionModList.getMinecraftForDisableButtonPress(this.parentList), n2, n3)) {
         this.mod.toggleEnabled();
         this.disableButton.m_33490682(ExtensionModList.getMinecraftForDisableButtonSound(this.parentList).m_08508000());
         this.disableButton.f_35112386 = C_38554624.m_54126296("wdl.gui.extensions." + (this.mod.isEnabled() ? "enabled" : "disabled"));
         if (!this.mod.isEnabled()) {
            this.label = "" + C_49122968.f_63112394 + C_49122968.f_64299428 + this.modDescription;
         } else {
            this.label = this.modDescription;
         }

         return true;
      } else if (GuiWDLExtensions.getSelectedModIndex(this.parentList.parentGui) != n) {
         GuiWDLExtensions.setSelectedModIndex(this.parentList.parentGui, n);
         ExtensionModList.getMinecraftForSelectSound(this.parentList).m_08508000().m_76360080(C_70106630.m_45291123(new C_22168528("gui.button.press"), 1.0F));
         GuiWDLExtensions.updateDetailsListFor(this.parentList.parentGui, this.mod);
         return true;
      } else {
         return false;
      }
   }

   public void m_70745151(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button != null) {
         this.button.m_77579459(n2, n3);
      }
   }
}
