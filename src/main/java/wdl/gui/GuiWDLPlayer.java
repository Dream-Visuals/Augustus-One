package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;

public class GuiWDLPlayer extends C_85740840 {
   private String title;
   private C_85740840 parent;
   private C_85125467 healthBtn;
   private C_85125467 hungerBtn;
   private C_85125467 playerPosBtn;
   private C_85125467 pickPosToPlayerPosBtn;
   private boolean showPosFields = false;
   private GuiNumericTextField posX;
   private GuiNumericTextField posY;
   private GuiNumericTextField posZ;
   private int posTextY;

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.f_07021018, this.f_05230747);
      GuiElementStatics.drawCenteredString(this.f_11884601, this.title, this.f_05230747 / 2, 8, 16777215);
      String str = null;
      if (this.showPosFields) {
         this.m_62884682(this.f_11884601, "X:", this.f_05230747 / 2 - 99, this.posTextY, 16777215);
         this.m_62884682(this.f_11884601, "Y:", this.f_05230747 / 2 - 31, this.posTextY, 16777215);
         this.m_62884682(this.f_11884601, "Z:", this.f_05230747 / 2 + 37, this.posTextY, 16777215);
         this.posX.m_30049367();
         this.posY.m_30049367();
         this.posZ.m_30049367();
         if (Utils.isMouseOverTextBox(mouseX, mouseY, this.posX)) {
            str = C_38554624.m_54126296("wdl.gui.player.positionTextBox.description", new Object[]{"X"});
         } else if (Utils.isMouseOverTextBox(mouseX, mouseY, this.posY)) {
            str = C_38554624.m_54126296("wdl.gui.player.positionTextBox.description", new Object[]{"Y"});
         } else if (Utils.isMouseOverTextBox(mouseX, mouseY, this.posZ)) {
            str = C_38554624.m_54126296("wdl.gui.player.positionTextBox.description", new Object[]{"Z"});
         }

         if (this.pickPosToPlayerPosBtn.m_26949167()) {
            str = C_38554624.m_54126296("wdl.gui.player.setPositionToCurrentPosition.description");
         }
      }

      if (this.healthBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.player.health.description");
      }

      if (this.hungerBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.player.hunger.description");
      }

      if (this.playerPosBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.player.position.description");
      }

      super.m_93956703(mouseX, mouseY, partialTicks);
      if (str != null) {
         Utils.drawGuiInfoBox(str, this.f_05230747, this.f_07021018, 48);
      }
   }

   private void cycleHealth() {
      String property = WDL.baseProps.getProperty("PlayerHealth");
      if (property.equals("keep")) {
         WDL.baseProps.setProperty("PlayerHealth", "20");
      } else if (property.equals("20")) {
         WDL.baseProps.setProperty("PlayerHealth", "keep");
      }

      this.healthBtn.f_35112386 = this.getHealthText();
   }

   public void m_47002234() {
      if (this.showPosFields) {
         WDL.worldProps.setProperty("PlayerX", this.posX.m_79292215());
         WDL.worldProps.setProperty("PlayerY", this.posY.m_79292215());
         WDL.worldProps.setProperty("PlayerZ", this.posZ.m_79292215());
      }

      WDL.saveProps();
   }

   private void setPlayerPosToPlayerPosition() {
      this.posX.setValue((int)WDL.thePlayer.f_78826675);
      this.posY.setValue((int)WDL.thePlayer.f_31030949);
      this.posZ.setValue((int)WDL.thePlayer.f_97691941);
   }

   private String getHungerText() {
      String str = C_38554624.m_54126296("wdl.gui.player.hunger." + WDL.baseProps.getProperty("PlayerFood"));
      if (str.startsWith("wdl.gui.player.hunger.")) {
         str = C_38554624.m_54126296("wdl.gui.player.hunger.custom", new Object[]{WDL.baseProps.getProperty("PlayerFood")});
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

      this.playerPosBtn.f_35112386 = this.getPlayerPosText();
      this.updatePlayerPosVisibility();
   }

   public void m_53520780() {
      this.posX.m_85307449();
      this.posY.m_85307449();
      this.posZ.m_85307449();
      super.m_53520780();
   }

   private void cycleHunger() {
      String property = WDL.baseProps.getProperty("PlayerFood");
      if (property.equals("keep")) {
         WDL.baseProps.setProperty("PlayerFood", "20");
      } else if (property.equals("20")) {
         WDL.baseProps.setProperty("PlayerFood", "keep");
      }

      this.hungerBtn.f_35112386 = this.getHungerText();
   }

   private void updatePlayerPosVisibility() {
      this.showPosFields = WDL.worldProps.getProperty("PlayerPos").equals("xyz");
      this.pickPosToPlayerPosBtn.f_59331544 = this.showPosFields;
   }

   public GuiWDLPlayer(C_85740840 screen) {
      this.parent = screen;
   }

   private String getHealthText() {
      String str = C_38554624.m_54126296("wdl.gui.player.health." + WDL.baseProps.getProperty("PlayerHealth"));
      if (str.startsWith("wdl.gui.player.health.")) {
         str = C_38554624.m_54126296("wdl.gui.player.health.custom", new Object[]{WDL.baseProps.getProperty("PlayerHealth")});
      }

      return str;
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_89460239) {
         if (button.f_92999450 == 1) {
            this.cycleHealth();
         } else if (button.f_92999450 == 2) {
            this.cycleHunger();
         } else if (button.f_92999450 == 3) {
            this.cyclePlayerPos();
         } else if (button.f_92999450 == 4) {
            this.setPlayerPosToPlayerPosition();
         } else if (button.f_92999450 == 100) {
            C_85740840 parent2 = this.parent;
            this.f_78495264.m_52715402(parent2);
         }
      }
   }

   public void m_41805697() {
      this.f_78519977.clear();
      this.title = C_38554624.m_54126296("wdl.gui.player.title", new Object[]{WDL.baseFolderName.replace('@', ':')});
      int n = this.f_07021018 / 4 - 15;
      this.healthBtn = new C_85125467(1, this.f_05230747 / 2 - 100, n, this.getHealthText());
      this.f_78519977.add(this.healthBtn);
      n += 22;
      this.hungerBtn = new C_85125467(2, this.f_05230747 / 2 - 100, n, this.getHungerText());
      this.f_78519977.add(this.hungerBtn);
      n += 22;
      this.playerPosBtn = new C_85125467(3, this.f_05230747 / 2 - 100, n, this.getPlayerPosText());
      this.f_78519977.add(this.playerPosBtn);
      n += 22;
      this.posTextY = n + 4;
      this.posX = new GuiNumericTextField(40, this.f_11884601, this.f_05230747 / 2 - 87, n, 50, 16);
      this.posY = new GuiNumericTextField(41, this.f_11884601, this.f_05230747 / 2 - 19, n, 50, 16);
      this.posZ = new GuiNumericTextField(42, this.f_11884601, this.f_05230747 / 2 + 48, n, 50, 16);
      this.posX.m_31911570(WDL.worldProps.getProperty("PlayerX"));
      this.posY.m_31911570(WDL.worldProps.getProperty("PlayerY"));
      this.posZ.m_31911570(WDL.worldProps.getProperty("PlayerZ"));
      this.posX.m_59977312(7);
      this.posY.m_59977312(7);
      this.posZ.m_59977312(7);
      n += 18;
      this.pickPosToPlayerPosBtn = new C_85125467(
         4, this.f_05230747 / 2 - 0, n, 100, 20, C_38554624.m_54126296("wdl.gui.player.setPositionToCurrentPosition")
      );
      this.f_78519977.add(this.pickPosToPlayerPosBtn);
      this.updatePlayerPosVisibility();
      this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      if (this.showPosFields) {
         this.posX.m_27301372(mouseX, mouseY, mouseButton);
         this.posY.m_27301372(mouseX, mouseY, mouseButton);
         this.posZ.m_27301372(mouseX, mouseY, mouseButton);
      }
   }

   private String getPlayerPosText() {
      return C_38554624.m_54126296("wdl.gui.player.position." + WDL.worldProps.getProperty("PlayerPos"));
   }

   public void m_29116903(char typedChar, int keyCode) {
      super.m_29116903(typedChar, keyCode);
      this.posX.m_47314154(typedChar, keyCode);
      this.posY.m_47314154(typedChar, keyCode);
      this.posZ.m_47314154(typedChar, keyCode);
   }
}
