package wdl.gui;

import java.io.IOException;
import net.minecraft.client.gui.screen.menu.world.CustomizeFlatWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import wdl.WDL;

public class GuiWDLGeneratorFlatProxy extends CustomizeFlatWorldScreen {
   public final GuiWDLGenerator generatorGui;

   @Override
   public void init() {
      GuiWDLGenerator generatorGui2 = this.generatorGui;
      this.minecraft.openScreen(generatorGui2);
   }

   public void setPreset(String str) {
      if (str == null) {
         str = "";
      }

      WDL.worldProps.setProperty("GeneratorOptions", str);
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
   }

   public String getPreset() {
      return WDL.worldProps.getProperty("GeneratorOptions", "");
   }

   public GuiWDLGeneratorFlatProxy(GuiWDLGenerator guiWDLGenerator) {
      super(null, WDL.worldProps.getProperty("GeneratorOptions", ""));
      this.generatorGui = guiWDLGenerator;
   }
}
