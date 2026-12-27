package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_20463058;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_66111194;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;

public class GuiWDLGenerator extends C_85740840 {
   private String title;
   private C_85740840 parent;
   private C_16178213 seedField;
   private C_85125467 generatorBtn;
   private C_85125467 generateStructuresBtn;
   private C_85125467 settingsPageBtn;
   private String seedText;

   public void m_30778170(C_85125467 button) {
      if (button.f_89460239) {
         if (button.f_92999450 == 1) {
            this.cycleGenerator();
         } else if (button.f_92999450 == 2) {
            this.cycleGenerateStructures();
         } else if (button.f_92999450 == 3) {
            if (WDL.worldProps.getProperty("MapGenerator", "").equals("flat")) {
               this.f_78495264.m_52715402(new C_20463058(new GuiWDLGeneratorFlatProxy(this)));
            } else if (WDL.worldProps.getProperty("MapGenerator", "").equals("custom")) {
               this.f_78495264.m_52715402(new C_66111194(new GuiWDLGeneratorCustomizeProxy(this), WDL.worldProps.getProperty("GeneratorOptions", "")));
            }
         } else if (button.f_92999450 == 100) {
            C_85740840 parent2 = this.parent;
            this.f_78495264.m_52715402(parent2);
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

      this.generatorBtn.f_35112386 = this.getGeneratorText();
      this.updateSettingsButtonVisibility();
   }

   public GuiWDLGenerator(C_85740840 screen) {
      this.parent = screen;
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      this.seedField.m_27301372(mouseX, mouseY, mouseButton);
   }

   private String getGenerateStructuresText() {
      return C_38554624.m_54126296("wdl.gui.generator.generateStructures." + WDL.worldProps.getProperty("MapFeatures"));
   }

   private void updateSettingsButtonVisibility() {
      if (WDL.worldProps.getProperty("MapGenerator", "").equals("flat")) {
         this.settingsPageBtn.f_59331544 = true;
         this.settingsPageBtn.f_35112386 = C_38554624.m_54126296("wdl.gui.generator.flatSettings");
      } else if (WDL.worldProps.getProperty("MapGenerator", "").equals("custom")) {
         this.settingsPageBtn.f_59331544 = true;
         this.settingsPageBtn.f_35112386 = C_38554624.m_54126296("wdl.gui.generator.customSettings");
      } else {
         this.settingsPageBtn.f_59331544 = false;
      }
   }

   public void m_47002234() {
      WDL.worldProps.setProperty("RandomSeed", this.seedField.m_79292215());
      WDL.saveProps();
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.f_07021018, this.f_05230747);
      GuiElementStatics.drawCenteredString(this.f_11884601, this.title, this.f_05230747 / 2, 8, 16777215);
      this.m_62884682(this.f_11884601, this.seedText, this.f_05230747 / 2 - 100, this.f_07021018 / 4 - 10, 16777215);
      this.seedField.m_30049367();
      super.m_93956703(mouseX, mouseY, partialTicks);
      String str = null;
      if (Utils.isMouseOverTextBox(mouseX, mouseY, this.seedField)) {
         str = C_38554624.m_54126296("wdl.gui.generator.seed.description");
      } else if (this.generatorBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.generator.generator.description");
      } else if (this.generateStructuresBtn.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.generator.generateStructures.description");
      }

      Utils.drawGuiInfoBox(str, this.f_05230747, this.f_07021018, 48);
   }

   public void m_29116903(char typedChar, int keyCode) {
      super.m_29116903(typedChar, keyCode);
      this.seedField.m_47314154(typedChar, keyCode);
   }

   private String getGeneratorText() {
      return C_38554624.m_54126296("wdl.gui.generator.generator." + WDL.worldProps.getProperty("MapGenerator"));
   }

   private void cycleGenerateStructures() {
      if (WDL.worldProps.getProperty("MapFeatures").equals("true")) {
         WDL.worldProps.setProperty("MapFeatures", "false");
      } else {
         WDL.worldProps.setProperty("MapFeatures", "true");
      }

      this.generateStructuresBtn.f_35112386 = this.getGenerateStructuresText();
   }

   public void m_53520780() {
      this.seedField.m_85307449();
      super.m_53520780();
   }

   public void m_41805697() {
      this.seedText = C_38554624.m_54126296("wdl.gui.generator.seed");
      int stringWidth = this.f_11884601.m_09235706(this.seedText + " ");
      this.f_78519977.clear();
      this.title = C_38554624.m_54126296("wdl.gui.generator.title", new Object[]{WDL.baseFolderName.replace('@', ':')});
      int n = this.f_07021018 / 4 - 15;
      this.seedField = new C_16178213(40, this.f_11884601, this.f_05230747 / 2 - (100 - stringWidth), n, 200 - stringWidth, 18);
      this.seedField.m_31911570(WDL.worldProps.getProperty("RandomSeed"));
      n += 22;
      this.generatorBtn = new C_85125467(1, this.f_05230747 / 2 - 100, n, this.getGeneratorText());
      this.f_78519977.add(this.generatorBtn);
      n += 22;
      this.generateStructuresBtn = new C_85125467(2, this.f_05230747 / 2 - 100, n, this.getGenerateStructuresText());
      this.f_78519977.add(this.generateStructuresBtn);
      n += 22;
      this.settingsPageBtn = new C_85125467(3, this.f_05230747 / 2 - 100, n, "");
      this.updateSettingsButtonVisibility();
      this.f_78519977.add(this.settingsPageBtn);
      this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
   }
}
