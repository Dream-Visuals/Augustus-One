package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;

public class GuiWDLWorld extends C_85740840 {
   private String title;
   private C_85740840 parent;
   private C_85125467 allowCheatsBtn;
   private C_85125467 gameModeBtn;
   private C_85125467 timeBtn;
   private C_85125467 weatherBtn;
   private C_85125467 spawnBtn;
   private C_85125467 pickSpawnBtn;
   private boolean showSpawnFields = false;
   private GuiNumericTextField spawnX;
   private GuiNumericTextField spawnY;
   private GuiNumericTextField spawnZ;
   private int spawnTextY;

   private String getWeatherText() {
      return C_38554624.m_54126296("wdl.gui.world.weather." + WDL.baseProps.getProperty("Weather"));
   }

   public void m_47002234() {
      if (this.showSpawnFields) {
         WDL.worldProps.setProperty("SpawnX", this.spawnX.m_79292215());
         WDL.worldProps.setProperty("SpawnY", this.spawnY.m_79292215());
         WDL.worldProps.setProperty("SpawnZ", this.spawnZ.m_79292215());
      }

      WDL.saveProps();
   }

   public GuiWDLWorld(C_85740840 screen) {
      this.parent = screen;
   }

   public void m_53520780() {
      this.spawnX.m_85307449();
      this.spawnY.m_85307449();
      this.spawnZ.m_85307449();
      super.m_53520780();
   }

   private String getAllowCheatsText() {
      return C_38554624.m_54126296("wdl.gui.world.allowCheats." + WDL.baseProps.getProperty("AllowCheats"));
   }

   public void m_29116903(char typedChar, int keyCode) {
      super.m_29116903(typedChar, keyCode);
      this.spawnX.m_47314154(typedChar, keyCode);
      this.spawnY.m_47314154(typedChar, keyCode);
      this.spawnZ.m_47314154(typedChar, keyCode);
   }

   private String getGameModeText() {
      return C_38554624.m_54126296("wdl.gui.world.gamemode." + WDL.baseProps.getProperty("GameType"));
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      if (this.showSpawnFields) {
         this.spawnX.m_27301372(mouseX, mouseY, mouseButton);
         this.spawnY.m_27301372(mouseX, mouseY, mouseButton);
         this.spawnZ.m_27301372(mouseX, mouseY, mouseButton);
      }
   }

   private String getSpawnText() {
      return C_38554624.m_54126296("wdl.gui.world.spawn." + WDL.worldProps.getProperty("Spawn"));
   }

   private void updateSpawnTextBoxVisibility() {
      boolean flag = WDL.worldProps.getProperty("Spawn").equals("xyz");
      this.showSpawnFields = flag;
      this.pickSpawnBtn.f_59331544 = flag;
   }

   public void m_41805697() {
      this.f_78519977.clear();
      this.title = C_38554624.m_54126296("wdl.gui.world.title", new Object[]{WDL.baseFolderName.replace('@', ':')});
      int n = this.f_07021018 / 4 - 15;
      this.gameModeBtn = new C_85125467(1, this.f_05230747 / 2 - 100, n, this.getGameModeText());
      this.f_78519977.add(this.gameModeBtn);
      n += 22;
      this.allowCheatsBtn = new C_85125467(6, this.f_05230747 / 2 - 100, n, this.getAllowCheatsText());
      this.f_78519977.add(this.allowCheatsBtn);
      n += 22;
      this.timeBtn = new C_85125467(2, this.f_05230747 / 2 - 100, n, this.getTimeText());
      this.f_78519977.add(this.timeBtn);
      n += 22;
      this.weatherBtn = new C_85125467(3, this.f_05230747 / 2 - 100, n, this.getWeatherText());
      this.f_78519977.add(this.weatherBtn);
      n += 22;
      this.spawnBtn = new C_85125467(4, this.f_05230747 / 2 - 100, n, this.getSpawnText());
      this.f_78519977.add(this.spawnBtn);
      n += 22;
      this.spawnTextY = n + 4;
      this.spawnX = new GuiNumericTextField(40, this.f_11884601, this.f_05230747 / 2 - 87, n, 50, 16);
      this.spawnY = new GuiNumericTextField(41, this.f_11884601, this.f_05230747 / 2 - 19, n, 50, 16);
      this.spawnZ = new GuiNumericTextField(42, this.f_11884601, this.f_05230747 / 2 + 48, n, 50, 16);
      this.spawnX.m_31911570(WDL.worldProps.getProperty("SpawnX"));
      this.spawnY.m_31911570(WDL.worldProps.getProperty("SpawnY"));
      this.spawnZ.m_31911570(WDL.worldProps.getProperty("SpawnZ"));
      this.spawnX.m_59977312(7);
      this.spawnY.m_59977312(7);
      this.spawnZ.m_59977312(7);
      n += 18;
      this.pickSpawnBtn = new C_85125467(5, this.f_05230747 / 2, n, 100, 20, C_38554624.m_54126296("wdl.gui.world.setSpawnToCurrentPosition"));
      this.f_78519977.add(this.pickSpawnBtn);
      this.updateSpawnTextBoxVisibility();
      this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
   }

   private void cycleTime() {
      String property = WDL.baseProps.getProperty("Time");
      if (property.equals("keep")) {
         WDL.baseProps.setProperty("Time", "23000");
      } else if (property.equals("23000")) {
         WDL.baseProps.setProperty("Time", "0");
      } else if (property.equals("0")) {
         WDL.baseProps.setProperty("Time", "6000");
      } else if (property.equals("6000")) {
         WDL.baseProps.setProperty("Time", "11500");
      } else if (property.equals("11500")) {
         WDL.baseProps.setProperty("Time", "12500");
      } else if (property.equals("12500")) {
         WDL.baseProps.setProperty("Time", "18000");
      } else {
         WDL.baseProps.setProperty("Time", "keep");
      }

      this.timeBtn.f_35112386 = this.getTimeText();
   }

   private void cycleAllowCheats() {
      if (WDL.baseProps.getProperty("AllowCheats").equals("true")) {
         WDL.baseProps.setProperty("AllowCheats", "false");
      } else {
         WDL.baseProps.setProperty("AllowCheats", "true");
      }

      this.allowCheatsBtn.f_35112386 = this.getAllowCheatsText();
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_89460239) {
         if (button.f_92999450 == 1) {
            this.cycleGameMode();
         } else if (button.f_92999450 == 2) {
            this.cycleTime();
         } else if (button.f_92999450 == 3) {
            this.cycleWeather();
         } else if (button.f_92999450 == 4) {
            this.cycleSpawn();
         } else if (button.f_92999450 == 5) {
            this.setSpawnToPlayerPosition();
         } else if (button.f_92999450 == 6) {
            this.cycleAllowCheats();
         } else if (button.f_92999450 == 100) {
            C_85740840 parent2 = this.parent;
            this.f_78495264.m_52715402(parent2);
         }
      }
   }

   private void cycleGameMode() {
      String property = WDL.baseProps.getProperty("GameType");
      if (property.equals("keep")) {
         WDL.baseProps.setProperty("GameType", "creative");
      } else if (property.equals("creative")) {
         WDL.baseProps.setProperty("GameType", "survival");
      } else if (property.equals("survival")) {
         WDL.baseProps.setProperty("GameType", "hardcore");
      } else if (property.equals("hardcore")) {
         WDL.baseProps.setProperty("GameType", "keep");
      }

      this.gameModeBtn.f_35112386 = this.getGameModeText();
   }

   private void cycleWeather() {
      String property = WDL.baseProps.getProperty("Weather");
      if (property.equals("keep")) {
         WDL.baseProps.setProperty("Weather", "sunny");
      } else if (property.equals("sunny")) {
         WDL.baseProps.setProperty("Weather", "rain");
      } else if (property.equals("rain")) {
         WDL.baseProps.setProperty("Weather", "thunderstorm");
      } else if (property.equals("thunderstorm")) {
         WDL.baseProps.setProperty("Weather", "keep");
      }

      this.weatherBtn.f_35112386 = this.getWeatherText();
   }

   private String getTimeText() {
      String str = C_38554624.m_54126296("wdl.gui.world.time." + WDL.baseProps.getProperty("Time"));
      if (str.startsWith("wdl.gui.world.time.")) {
         str = C_38554624.m_54126296("wdl.gui.world.time.custom", new Object[]{WDL.baseProps.getProperty("Time")});
      }

      return str;
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.f_07021018, this.f_05230747);
      GuiElementStatics.drawCenteredString(this.f_11884601, this.title, this.f_05230747 / 2, 8, 16777215);
      if (this.showSpawnFields) {
         this.m_62884682(this.f_11884601, "X:", this.f_05230747 / 2 - 99, this.spawnTextY, 16777215);
         this.m_62884682(this.f_11884601, "Y:", this.f_05230747 / 2 - 31, this.spawnTextY, 16777215);
         this.m_62884682(this.f_11884601, "Z:", this.f_05230747 / 2 + 37, this.spawnTextY, 16777215);
         this.spawnX.m_30049367();
         this.spawnY.m_30049367();
         this.spawnZ.m_30049367();
      }

      super.m_93956703(mouseX, mouseY, partialTicks);
      String str = null;
      if (this.allowCheatsBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.world.allowCheats.description");
      } else if (this.gameModeBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.world.gamemode.description");
      } else if (this.timeBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.world.time.description");
      } else if (this.weatherBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.world.weather.description");
      } else if (this.spawnBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.world.spawn.description");
      } else if (this.pickSpawnBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.world.setSpawnToCurrentPosition.description");
      }

      if (this.showSpawnFields) {
         if (Utils.isMouseOverTextBox(mouseX, mouseY, this.spawnX)) {
            str = C_38554624.m_54126296("wdl.gui.world.spawnPos.description", new Object[]{"X"});
         } else if (Utils.isMouseOverTextBox(mouseX, mouseY, this.spawnY)) {
            str = C_38554624.m_54126296("wdl.gui.world.spawnPos.description", new Object[]{"Y"});
         } else if (Utils.isMouseOverTextBox(mouseX, mouseY, this.spawnZ)) {
            str = C_38554624.m_54126296("wdl.gui.world.spawnPos.description", new Object[]{"Z"});
         }
      }

      Utils.drawGuiInfoBox(str, this.f_05230747, this.f_07021018, 48);
   }

   private void cycleSpawn() {
      String property = WDL.worldProps.getProperty("Spawn");
      if (property.equals("auto")) {
         WDL.worldProps.setProperty("Spawn", "player");
      } else if (property.equals("player")) {
         WDL.worldProps.setProperty("Spawn", "xyz");
      } else if (property.equals("xyz")) {
         WDL.worldProps.setProperty("Spawn", "auto");
      }

      this.spawnBtn.f_35112386 = this.getSpawnText();
      this.updateSpawnTextBoxVisibility();
   }

   private void setSpawnToPlayerPosition() {
      this.spawnX.setValue((int)WDL.thePlayer.f_78826675);
      this.spawnY.setValue((int)WDL.thePlayer.f_31030949);
      this.spawnZ.setValue((int)WDL.thePlayer.f_97691941);
   }
}
