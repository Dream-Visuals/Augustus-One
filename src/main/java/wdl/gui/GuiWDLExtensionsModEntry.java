package wdl.gui;

import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;
import wdl.api.IWDLModWithGui;
import wdl.api.ModInfo;

public class GuiWDLExtensionsModEntry implements Entry {
   public final ModInfo mod;
   private final String modDescription;
   private String label;
   private ButtonWidget button;
   private ButtonWidget disableButton;
   public final ExtensionModList parentList;

   public GuiWDLExtensionsModEntry(ExtensionModList extensionModList, ModInfo modInfo) {
      this.parentList = extensionModList;
      this.mod = modInfo;
      String displayName = modInfo.getDisplayName();
      this.modDescription = I18n.translate("wdl.gui.extensions.modVersion", displayName, modInfo.version);
      if (!modInfo.isEnabled()) {
         this.label = "" + Formatting.GRAY + Formatting.ITALIC + this.modDescription;
      } else {
         this.label = this.modDescription;
      }

      if (modInfo.mod instanceof IWDLModWithGui) {
         IWDLModWithGui mod2 = (IWDLModWithGui)modInfo.mod;
         String buttonName = mod2.getButtonName();
         if (buttonName == null || buttonName.isEmpty()) {
            buttonName = I18n.translate("wdl.gui.extensions.defaultSettingsButtonText", new Object[0]);
         }

         this.button = new ButtonWidget(0, 0, 0, 80, 20, mod2.getButtonName());
      }

      this.disableButton = new ButtonWidget(0, 0, 0, 80, 20, I18n.translate("wdl.gui.extensions." + (modInfo.isEnabled() ? "enabled" : "disabled"), new Object[0]));
   }

   @Override
   public void renderOutOfBounds(int n, int n2, int n3) {
   }

   @Override
   public void render(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      if (this.button != null) {
         this.button.x = this.parentList.parentGui.width - 180;
         this.button.y = n3 - 1;
         this.button.render(ExtensionModList.getMinecraftForSettingsButtonDraw(this.parentList), n6, n7);
      }

      this.disableButton.x = this.parentList.parentGui.width - 92;
      this.disableButton.y = n3 - 1;
      this.disableButton.render(ExtensionModList.getMinecraftForDisableButtonDraw(this.parentList), n6, n7);
      int n8 = n3 + n5 / 2 - GuiWDLExtensions.getFontRendererForEntryHeight(this.parentList.parentGui).fontHeight / 2;
      GuiWDLExtensions.getFontRendererForEntryDraw(this.parentList.parentGui).draw(this.label, n2, n8, 16777215);
   }

   @Override
   public boolean mouseClicked(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button != null && this.button.mouseClicked(ExtensionModList.getMinecraftForSettingsButtonPress(this.parentList), n2, n3)) {
         if (this.mod.mod instanceof IWDLModWithGui) {
            ((IWDLModWithGui)this.mod.mod).openGui(this.parentList.parentGui);
         }

         this.button.playClickSound(ExtensionModList.getMinecraftForSettingsButtonSound(this.parentList).getSoundManager());
         return true;
      } else if (this.disableButton.mouseClicked(ExtensionModList.getMinecraftForDisableButtonPress(this.parentList), n2, n3)) {
         this.mod.toggleEnabled();
         this.disableButton.playClickSound(ExtensionModList.getMinecraftForDisableButtonSound(this.parentList).getSoundManager());
         this.disableButton.message = I18n.translate("wdl.gui.extensions." + (this.mod.isEnabled() ? "enabled" : "disabled"), new Object[0]);
         if (!this.mod.isEnabled()) {
            this.label = "" + Formatting.GRAY + Formatting.ITALIC + this.modDescription;
         } else {
            this.label = this.modDescription;
         }

         return true;
      } else if (GuiWDLExtensions.getSelectedModIndex(this.parentList.parentGui) != n) {
         GuiWDLExtensions.setSelectedModIndex(this.parentList.parentGui, n);
         ExtensionModList.getMinecraftForSelectSound(this.parentList).getSoundManager().play(SimpleSoundInstance.of(new Identifier("gui.button.press"), 1.0F));
         GuiWDLExtensions.updateDetailsListFor(this.parentList.parentGui, this.mod);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.button != null) {
         this.button.mouseReleased(n2, n3);
      }
   }
}
