package wdl.gui;

import java.io.IOException;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;

public class GuiWDLPlayer extends Screen {
   private String title;
   private Screen parent;
   private ButtonWidget healthBtn;
   private ButtonWidget hungerBtn;
   private ButtonWidget playerPosBtn;
   private ButtonWidget pickPosToPlayerPosBtn;
   private boolean showPosFields = false;
   private GuiNumericTextField posX;
   private GuiNumericTextField posY;
   private GuiNumericTextField posZ;
   private int posTextY;

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.height, this.width);
      drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
      String str = null;
      if (this.showPosFields) {
         this.drawString(this.textRenderer, "X:", this.width / 2 - 99, this.posTextY, 16777215);
         this.drawString(this.textRenderer, "Y:", this.width / 2 - 31, this.posTextY, 16777215);
         this.drawString(this.textRenderer, "Z:", this.width / 2 + 37, this.posTextY, 16777215);
         this.posX.render();
         this.posY.render();
         this.posZ.render();
         if (Utils.isMouseOverTextBox(mouseX, mouseY, this.posX)) {
            str = I18n.translate("wdl.gui.player.positionTextBox.description", "X");
         } else if (Utils.isMouseOverTextBox(mouseX, mouseY, this.posY)) {
            str = I18n.translate("wdl.gui.player.positionTextBox.description", "Y");
         } else if (Utils.isMouseOverTextBox(mouseX, mouseY, this.posZ)) {
            str = I18n.translate("wdl.gui.player.positionTextBox.description", "Z");
         }

         if (this.pickPosToPlayerPosBtn.isHovered()) {
            str = I18n.translate("wdl.gui.player.setPositionToCurrentPosition.description", new Object[0]);
         }
      }

      if (this.healthBtn.isHovered()) {
         str = I18n.translate("wdl.gui.player.health.description", new Object[0]);
      }

      if (this.hungerBtn.isHovered()) {
         str = I18n.translate("wdl.gui.player.hunger.description", new Object[0]);
      }

      if (this.playerPosBtn.isHovered()) {
         str = I18n.translate("wdl.gui.player.position.description", new Object[0]);
      }

      super.render(mouseX, mouseY, partialTicks);
      if (str != null) {
         Utils.drawGuiInfoBox(str, this.width, this.height, 48);
      }
   }

   private void cycleHealth() {
      String property = WDL.baseProps.getProperty("PlayerHealth");
      if (property.equals("keep")) {
         WDL.baseProps.setProperty("PlayerHealth", "20");
      } else if (property.equals("20")) {
         WDL.baseProps.setProperty("PlayerHealth", "keep");
      }

      this.healthBtn.message = this.getHealthText();
   }

   @Override
   public void removed() {
      if (this.showPosFields) {
         WDL.worldProps.setProperty("PlayerX", this.posX.getText());
         WDL.worldProps.setProperty("PlayerY", this.posY.getText());
         WDL.worldProps.setProperty("PlayerZ", this.posZ.getText());
      }

      WDL.saveProps();
   }

   private void setPlayerPosToPlayerPosition() {
      this.posX.setValue((int)WDL.thePlayer.x);
      this.posY.setValue((int)WDL.thePlayer.y);
      this.posZ.setValue((int)WDL.thePlayer.z);
   }

   private String getHungerText() {
      String str = I18n.translate("wdl.gui.player.hunger." + WDL.baseProps.getProperty("PlayerFood"), new Object[0]);
      if (str.startsWith("wdl.gui.player.hunger.")) {
         str = I18n.translate("wdl.gui.player.hunger.custom", WDL.baseProps.getProperty("PlayerFood"));
      }

      return str;
   }

   private void cyclePlayerPos() {
      String property = WDL.worldProps.getProperty("PlayerPos");
      if (property.equals("keep")) {
         WDL.worldProps.setProperty("PlayerPos", "xyz");
      } else if (property.equals("xyz")) {
         WDL.worldProps.setProperty("PlayerPos", "keep");
      }

      this.playerPosBtn.message = this.getPlayerPosText();
      this.updatePlayerPosVisibility();
   }

   @Override
   public void tick() {
      this.posX.tick();
      this.posY.tick();
      this.posZ.tick();
      super.tick();
   }

   private void cycleHunger() {
      String property = WDL.baseProps.getProperty("PlayerFood");
      if (property.equals("keep")) {
         WDL.baseProps.setProperty("PlayerFood", "20");
      } else if (property.equals("20")) {
         WDL.baseProps.setProperty("PlayerFood", "keep");
      }

      this.hungerBtn.message = this.getHungerText();
   }

   private void updatePlayerPosVisibility() {
      this.showPosFields = WDL.worldProps.getProperty("PlayerPos").equals("xyz");
      this.pickPosToPlayerPosBtn.visible = this.showPosFields;
   }

   public GuiWDLPlayer(Screen screen) {
      this.parent = screen;
   }

   private String getHealthText() {
      String str = I18n.translate("wdl.gui.player.health." + WDL.baseProps.getProperty("PlayerHealth"), new Object[0]);
      if (str.startsWith("wdl.gui.player.health.")) {
         str = I18n.translate("wdl.gui.player.health.custom", WDL.baseProps.getProperty("PlayerHealth"));
      }

      return str;
   }

   @Override
   public void buttonClicked(ButtonWidget button) {
      if (button.active) {
         if (button.id == 1) {
            this.cycleHealth();
         } else if (button.id == 2) {
            this.cycleHunger();
         } else if (button.id == 3) {
            this.cyclePlayerPos();
         } else if (button.id == 4) {
            this.setPlayerPosToPlayerPosition();
         } else if (button.id == 100) {
            Screen parent2 = this.parent;
            this.minecraft.openScreen(parent2);
         }
      }
   }

   @Override
   public void init() {
      this.buttons.clear();
      this.title = I18n.translate("wdl.gui.player.title", WDL.baseFolderName.replace('@', ':'));
      int n = this.height / 4 - 15;
      this.healthBtn = new ButtonWidget(1, this.width / 2 - 100, n, this.getHealthText());
      this.buttons.add(this.healthBtn);
      n += 22;
      this.hungerBtn = new ButtonWidget(2, this.width / 2 - 100, n, this.getHungerText());
      this.buttons.add(this.hungerBtn);
      n += 22;
      this.playerPosBtn = new ButtonWidget(3, this.width / 2 - 100, n, this.getPlayerPosText());
      this.buttons.add(this.playerPosBtn);
      n += 22;
      this.posTextY = n + 4;
      this.posX = new GuiNumericTextField(40, this.textRenderer, this.width / 2 - 87, n, 50, 16);
      this.posY = new GuiNumericTextField(41, this.textRenderer, this.width / 2 - 19, n, 50, 16);
      this.posZ = new GuiNumericTextField(42, this.textRenderer, this.width / 2 + 48, n, 50, 16);
      this.posX.setText(WDL.worldProps.getProperty("PlayerX"));
      this.posY.setText(WDL.worldProps.getProperty("PlayerY"));
      this.posZ.setText(WDL.worldProps.getProperty("PlayerZ"));
      this.posX.setMaxLength(7);
      this.posY.setMaxLength(7);
      this.posZ.setMaxLength(7);
      n += 18;
      this.pickPosToPlayerPosBtn = new ButtonWidget(4, this.width / 2 - 0, n, 100, 20, I18n.translate("wdl.gui.player.setPositionToCurrentPosition", new Object[0]));
      this.buttons.add(this.pickPosToPlayerPosBtn);
      this.updatePlayerPosVisibility();
      this.buttons.add(new ButtonWidget(100, this.width / 2 - 100, this.height - 29, I18n.translate("gui.done", new Object[0])));
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      if (this.showPosFields) {
         this.posX.mouseClicked(mouseX, mouseY, mouseButton);
         this.posY.mouseClicked(mouseX, mouseY, mouseButton);
         this.posZ.mouseClicked(mouseX, mouseY, mouseButton);
      }
   }

   private String getPlayerPosText() {
      return I18n.translate("wdl.gui.player.position." + WDL.worldProps.getProperty("PlayerPos"), new Object[0]);
   }

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
      super.keyPressed(typedChar, keyCode);
      this.posX.keyPressed(typedChar, keyCode);
      this.posY.keyPressed(typedChar, keyCode);
      this.posZ.keyPressed(typedChar, keyCode);
   }
}
