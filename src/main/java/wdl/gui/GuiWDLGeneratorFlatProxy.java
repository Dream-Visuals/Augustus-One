package wdl.gui;

import java.io.IOException;
import net.minecraft.unmapped.C_16162222;
import net.minecraft.unmapped.C_85125467;
import wdl.WDL;

public class GuiWDLGeneratorFlatProxy extends C_16162222 {
   public final GuiWDLGenerator generatorGui;

   public void m_41805697() {
      GuiWDLGenerator generatorGui2 = this.generatorGui;
      this.f_78495264.m_52715402(generatorGui2);
   }

   public void setPreset(String str) {
      if (str == null) {
         str = "";
      }

      WDL.worldProps.setProperty("GeneratorOptions", str);
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
   }

   public void m_30778170(C_85125467 button) {
   }

   public String getPreset() {
      return WDL.worldProps.getProperty("GeneratorOptions", "");
   }

   public GuiWDLGeneratorFlatProxy(GuiWDLGenerator guiWDLGenerator) {
      super(null, WDL.worldProps.getProperty("GeneratorOptions", ""));
      this.generatorGui = guiWDLGenerator;
   }
}
