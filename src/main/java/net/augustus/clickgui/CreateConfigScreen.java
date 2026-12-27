package net.augustus.clickgui;

import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.config.ModuleConfigStorage;
import net.augustus.utils.ChatUtil;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.render.Window;

public class CreateConfigScreen extends Screen {
   private Screen parentScreen;
   private boolean unprotected = true;
   private TextFieldWidget configNameField;

   private void createConfig() {
      if (!this.configNameField.getText().equals("")) {
         ChatUtil.sendChat("Config created: §c" + this.configNameField.getText());
         ModuleConfigStorage moduleConfigStorage = Augustus.getInstance().getConfigManager().moduleConfigStorage;
         String text = this.configNameField.getText();
         boolean unprotected2 = this.unprotected;
         moduleConfigStorage.saveConfig(text, "configs", unprotected2);
         this.configNameField.setText("");
      }
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      super.render(mouseX, mouseY, partialTicks);
      this.configNameField.render();
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      super.mouseReleased(mouseX, mouseY, state);
   }

   @Override
   public void tick() {
      super.tick();
      this.configNameField.tick();
   }

   public CreateConfigScreen(Screen screen) {
      this.parentScreen = screen;
   }

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
      this.configNameField.keyPressed(typedChar, keyCode);
      if (keyCode == 1) {
         Screen parentScreen22 = this.parentScreen;
         this.minecraft.openScreen(parentScreen22);
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      this.configNameField.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void init() {
      super.init();
      Window sr = new Window(this.minecraft);
      this.configNameField = new TextFieldWidget(1, this.textRenderer, sr.getWidth() / 2 - 75, sr.getHeight() / 2 - 25, 150, 20);
      this.configNameField.setMaxLength(1377);
      this.buttons.add(new ButtonWidget(2, sr.getWidth() / 2 - 50, sr.getHeight() / 2 + 5, 100, 20, "Create"));
      this.buttons
         .add(new ButtonWidget(3, sr.getWidth() / 2 - 50, sr.getHeight() / 2 + 35, 100, 20, this.unprotected ? "Protected: §cFalse" : "Protected: §aTrue"));
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      super.buttonClicked(button);
      if (button.id == 2) {
         this.createConfig();
         Screen parentScreen22 = this.parentScreen;
         this.minecraft.openScreen(parentScreen22);
      }

      if (button.id == 3) {
         this.unprotected = !this.unprotected;
         button.message = this.unprotected ? "Protected: §cFalse" : "Protected: §aTrue";
      }
   }
}
