package wdl.gui;

import java.io.IOException;
import net.minecraft.client.gui.screen.menu.world.CreateWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import wdl.WDL;

public class GuiWDLGeneratorCustomizeProxy extends CreateWorldScreen {
   public final GuiWDLGenerator generatorGui;

   public GuiWDLGeneratorCustomizeProxy(GuiWDLGenerator guiWDLGenerator) {
      super(guiWDLGenerator);
      this.generatorGui = guiWDLGenerator;
      this.generatorOptions = WDL.worldProps.getProperty("GeneratorOptions", "");
   }

   @Override
   public void init() {
      GuiWDLGenerator generatorGui2 = this.generatorGui;
      this.minecraft.openScreen(generatorGui2);
      WDL.worldProps.setProperty("GeneratorOptions", this.generatorOptions);
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
   }
}
