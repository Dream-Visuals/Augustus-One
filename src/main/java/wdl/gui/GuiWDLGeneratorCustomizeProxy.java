package wdl.gui;

import java.io.IOException;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_90716798;
import wdl.WDL;

public class GuiWDLGeneratorCustomizeProxy extends C_90716798 {
   public final GuiWDLGenerator generatorGui;

   public GuiWDLGeneratorCustomizeProxy(GuiWDLGenerator guiWDLGenerator) {
      super(guiWDLGenerator);
      this.generatorGui = guiWDLGenerator;
      this.f_98569724 = WDL.worldProps.getProperty("GeneratorOptions", "");
   }

   public void m_41805697() {
      GuiWDLGenerator generatorGui2 = this.generatorGui;
      this.f_78495264.m_52715402(generatorGui2);
      WDL.worldProps.setProperty("GeneratorOptions", this.f_98569724);
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
   }

   public void m_30778170(C_85125467 button) {
   }
}
