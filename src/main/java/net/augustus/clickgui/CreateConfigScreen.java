package net.augustus.clickgui;

import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.config.ModuleConfigStorage;
import net.augustus.utils.ChatUtil;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;

public class CreateConfigScreen extends C_85740840 {
   private C_85740840 parentScreen;
   private boolean unprotected = true;
   private C_16178213 configNameField;

   private void createConfig() {
      if (!this.configNameField.m_79292215().equals("")) {
         ChatUtil.sendChat("Config created: §c" + this.configNameField.m_79292215());
         ModuleConfigStorage moduleConfigStorage = Augustus.getInstance().getConfigManager().moduleConfigStorage;
         String text = this.configNameField.m_79292215();
         boolean unprotected2 = this.unprotected;
         moduleConfigStorage.saveConfig(text, "configs", unprotected2);
         this.configNameField.m_31911570("");
      }
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      super.m_93956703(mouseX, mouseY, partialTicks);
      this.configNameField.m_30049367();
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      super.m_47537840(mouseX, mouseY, state);
   }

   public void m_53520780() {
      super.m_53520780();
      this.configNameField.m_85307449();
   }

   public CreateConfigScreen(C_85740840 screen) {
      this.parentScreen = screen;
   }

   public void m_29116903(char typedChar, int keyCode) {
      this.configNameField.m_47314154(typedChar, keyCode);
      if (keyCode == 1) {
         C_85740840 parentScreen22 = this.parentScreen;
         this.f_78495264.m_52715402(parentScreen22);
      }
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      this.configNameField.m_27301372(mouseX, mouseY, mouseButton);
   }

   public void m_41805697() {
      super.m_41805697();
      C_43718703 sr = new C_43718703(this.f_78495264);
      this.configNameField = new C_16178213(1, this.f_11884601, sr.m_39119333() / 2 - 75, sr.m_16103615() / 2 - 25, 150, 20);
      this.configNameField.m_59977312(1377);
      this.f_78519977.add(new C_85125467(2, sr.m_39119333() / 2 - 50, sr.m_16103615() / 2 + 5, 100, 20, "Create"));
      this.f_78519977
         .add(new C_85125467(3, sr.m_39119333() / 2 - 50, sr.m_16103615() / 2 + 35, 100, 20, this.unprotected ? "Protected: §cFalse" : "Protected: §aTrue"));
   }

   public void m_30778170(C_85125467 button) {
      super.m_30778170(button);
      if (button.f_92999450 == 2) {
         this.createConfig();
         C_85740840 parentScreen22 = this.parentScreen;
         this.f_78495264.m_52715402(parentScreen22);
      }

      if (button.f_92999450 == 3) {
         this.unprotected = !this.unprotected;
         button.f_35112386 = this.unprotected ? "Protected: §cFalse" : "Protected: §aTrue";
      }
   }
}
