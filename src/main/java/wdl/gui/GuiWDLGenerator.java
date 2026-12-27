package wdl.gui;

import java.io.IOException;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.world.CustomizeWorldScreen;
import net.minecraft.client.gui.screen.menu.world.FlatWorldPresetsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;

public class GuiWDLGenerator extends Screen {
   private String title;
   private Screen parent;
   private TextFieldWidget seedField;
   private ButtonWidget generatorBtn;
   private ButtonWidget generateStructuresBtn;
   private ButtonWidget settingsPageBtn;
   private String seedText;

   @Override
   public void buttonClicked(ButtonWidget button) {
      if (button.active) {
         if (button.id == 1) {
            this.cycleGenerator();
         } else if (button.id == 2) {
            this.cycleGenerateStructures();
         } else if (button.id == 3) {
            if (WDL.worldProps.getProperty("MapGenerator", "").equals("flat")) {
               this.minecraft.openScreen(new FlatWorldPresetsScreen(new GuiWDLGeneratorFlatProxy(this)));
            } else if (WDL.worldProps.getProperty("MapGenerator", "").equals("custom")) {
               this.minecraft.openScreen(new CustomizeWorldScreen(new GuiWDLGeneratorCustomizeProxy(this), WDL.worldProps.getProperty("GeneratorOptions", "")));
            }
         } else if (button.id == 100) {
            Screen parent2 = this.parent;
            this.minecraft.openScreen(parent2);
         }
      }
   }

   private void cycleGenerator() {
      String property = WDL.worldProps.getProperty("MapGenerator");
      if (property.equals("void")) {
         WDL.worldProps.setProperty("MapGenerator", "default");
         WDL.worldProps.setProperty("GeneratorName", "default");
         WDL.worldProps.setProperty("GeneratorVersion", "1");
         WDL.worldProps.setProperty("GeneratorOptions", "");
      } else if (property.equals("default")) {
         WDL.worldProps.setProperty("MapGenerator", "flat");
         WDL.worldProps.setProperty("GeneratorName", "flat");
         WDL.worldProps.setProperty("GeneratorVersion", "0");
         WDL.worldProps.setProperty("GeneratorOptions", "");
      } else if (property.equals("flat")) {
         WDL.worldProps.setProperty("MapGenerator", "largeBiomes");
         WDL.worldProps.setProperty("GeneratorName", "largeBiomes");
         WDL.worldProps.setProperty("GeneratorVersion", "0");
         WDL.worldProps.setProperty("GeneratorOptions", "");
      } else if (property.equals("largeBiomes")) {
         WDL.worldProps.setProperty("MapGenerator", "amplified");
         WDL.worldProps.setProperty("GeneratorName", "amplified");
         WDL.worldProps.setProperty("GeneratorVersion", "0");
         WDL.worldProps.setProperty("GeneratorOptions", "");
      } else if (property.equals("amplified")) {
         WDL.worldProps.setProperty("MapGenerator", "custom");
         WDL.worldProps.setProperty("GeneratorName", "custom");
         WDL.worldProps.setProperty("GeneratorVersion", "0");
         WDL.worldProps.setProperty("GeneratorOptions", "");
      } else if (property.equals("custom")) {
         WDL.worldProps.setProperty("MapGenerator", "legacy");
         WDL.worldProps.setProperty("GeneratorName", "default_1_1");
         WDL.worldProps.setProperty("GeneratorVersion", "0");
         WDL.worldProps.setProperty("GeneratorOptions", "");
      } else {
         WDL.worldProps.setProperty("MapGenerator", "void");
         WDL.worldProps.setProperty("GeneratorName", "flat");
         WDL.worldProps.setProperty("GeneratorVersion", "0");
         WDL.worldProps.setProperty("GeneratorOptions", ";0");
      }

      this.generatorBtn.message = this.getGeneratorText();
      this.updateSettingsButtonVisibility();
   }

   public GuiWDLGenerator(Screen screen) {
      this.parent = screen;
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      this.seedField.mouseClicked(mouseX, mouseY, mouseButton);
   }

   private String getGenerateStructuresText() {
      return I18n.translate("wdl.gui.generator.generateStructures." + WDL.worldProps.getProperty("MapFeatures"), new Object[0]);
   }

   private void updateSettingsButtonVisibility() {
      if (WDL.worldProps.getProperty("MapGenerator", "").equals("flat")) {
         this.settingsPageBtn.visible = true;
         this.settingsPageBtn.message = I18n.translate("wdl.gui.generator.flatSettings", new Object[0]);
      } else if (WDL.worldProps.getProperty("MapGenerator", "").equals("custom")) {
         this.settingsPageBtn.visible = true;
         this.settingsPageBtn.message = I18n.translate("wdl.gui.generator.customSettings", new Object[0]);
      } else {
         this.settingsPageBtn.visible = false;
      }
   }

   @Override
   public void removed() {
      WDL.worldProps.setProperty("RandomSeed", this.seedField.getText());
      WDL.saveProps();
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.height, this.width);
      drawCenteredString(this.textRenderer, this.title, this.width / 2, 8, 16777215);
      this.drawString(this.textRenderer, this.seedText, this.width / 2 - 100, this.height / 4 - 10, 16777215);
      this.seedField.render();
      super.render(mouseX, mouseY, partialTicks);
      String str = null;
      if (Utils.isMouseOverTextBox(mouseX, mouseY, this.seedField)) {
         str = I18n.translate("wdl.gui.generator.seed.description", new Object[0]);
      } else if (this.generatorBtn.isHovered()) {
         str = I18n.translate("wdl.gui.generator.generator.description", new Object[0]);
      } else if (this.generateStructuresBtn.isHovered()) {
         str = I18n.translate("wdl.gui.generator.generateStructures.description", new Object[0]);
      }

      Utils.drawGuiInfoBox(str, this.width, this.height, 48);
   }

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
      super.keyPressed(typedChar, keyCode);
      this.seedField.keyPressed(typedChar, keyCode);
   }

   private String getGeneratorText() {
      return I18n.translate("wdl.gui.generator.generator." + WDL.worldProps.getProperty("MapGenerator"), new Object[0]);
   }

   private void cycleGenerateStructures() {
      if (WDL.worldProps.getProperty("MapFeatures").equals("true")) {
         WDL.worldProps.setProperty("MapFeatures", "false");
      } else {
         WDL.worldProps.setProperty("MapFeatures", "true");
      }

      this.generateStructuresBtn.message = this.getGenerateStructuresText();
   }

   @Override
   public void tick() {
      this.seedField.tick();
      super.tick();
   }

   @Override
   public void init() {
      this.seedText = I18n.translate("wdl.gui.generator.seed", new Object[0]);
      int stringWidth = this.textRenderer.getWidth(this.seedText + " ");
      this.buttons.clear();
      this.title = I18n.translate("wdl.gui.generator.title", WDL.baseFolderName.replace('@', ':'));
      int n = this.height / 4 - 15;
      this.seedField = new TextFieldWidget(40, this.textRenderer, this.width / 2 - (100 - stringWidth), n, 200 - stringWidth, 18);
      this.seedField.setText(WDL.worldProps.getProperty("RandomSeed"));
      n += 22;
      this.generatorBtn = new ButtonWidget(1, this.width / 2 - 100, n, this.getGeneratorText());
      this.buttons.add(this.generatorBtn);
      n += 22;
      this.generateStructuresBtn = new ButtonWidget(2, this.width / 2 - 100, n, this.getGenerateStructuresText());
      this.buttons.add(this.generateStructuresBtn);
      n += 22;
      this.settingsPageBtn = new ButtonWidget(3, this.width / 2 - 100, n, "");
      this.updateSettingsButtonVisibility();
      this.buttons.add(this.settingsPageBtn);
      this.buttons.add(new ButtonWidget(100, this.width / 2 - 100, this.height - 29, I18n.translate("gui.done", new Object[0])));
   }
}
