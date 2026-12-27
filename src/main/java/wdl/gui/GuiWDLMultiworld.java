package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import java.util.List;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;

public class GuiWDLMultiworld extends C_85740840 {
   private final MultiworldCallback callback;
   private C_85125467 multiworldEnabledBtn;
   private boolean enableMultiworld = false;
   private int infoBoxWidth;
   private int infoBoxHeight;
   private int infoBoxX;
   private int infoBoxY;
   private List<String> infoBoxLines;

   public void m_53520780() {
      super.m_53520780();
   }

   private String getMultiworldEnabledText() {
      return C_38554624.m_54126296("wdl.gui.multiworld." + this.enableMultiworld);
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      Utils.drawBorder(32, 32, 0, 0, this.f_07021018, this.f_05230747);
      GuiElementStatics.drawCenteredString(this.f_11884601, C_38554624.m_54126296("wdl.gui.multiworld.title"), this.f_05230747 / 2, 8, 16777215);
      m_57734177(this.infoBoxX, this.infoBoxY, this.infoBoxX + this.infoBoxWidth, this.infoBoxY + this.infoBoxHeight, -1342177280);
      int n = this.infoBoxX + 10;
      int n2 = this.infoBoxY + 10;

      for (String str : this.infoBoxLines) {
         this.m_62884682(this.f_11884601, str, n, n2, 16777215);
         n2 += this.f_11884601.f_30706543;
      }

      m_57734177(
         this.multiworldEnabledBtn.f_99054304 - 2,
         this.multiworldEnabledBtn.f_24716782 - 2,
         this.multiworldEnabledBtn.f_99054304 + this.multiworldEnabledBtn.m_28570376() + 2,
         this.multiworldEnabledBtn.f_24716782 + 20 + 2,
         -65536
      );
      super.m_93956703(mouseX, mouseY, partialTicks);
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_92999450 == 1) {
         this.toggleMultiworldEnabled();
      } else if (button.f_92999450 == 100) {
         this.callback.onCancel();
      } else if (button.f_92999450 == 101) {
         this.callback.onSelect(this.enableMultiworld);
      }
   }

   public void m_41805697() {
      this.f_78519977.clear();
      String str = C_38554624.m_54126296("wdl.gui.multiworld.descirption.requiredWhen")
         + "\n\n"
         + C_38554624.m_54126296("wdl.gui.multiworld.descirption.whatIs");
      this.infoBoxWidth = 320;
      this.infoBoxLines = Utils.wordWrap(str, this.infoBoxWidth - 20);
      this.infoBoxHeight = this.f_11884601.f_30706543 * (this.infoBoxLines.size() + 1) + 40;
      this.infoBoxX = this.f_05230747 / 2 - this.infoBoxWidth / 2;
      this.infoBoxY = this.f_07021018 / 2 - this.infoBoxHeight / 2;
      this.multiworldEnabledBtn = new C_85125467(1, this.f_05230747 / 2 - 100, this.infoBoxY + this.infoBoxHeight - 30, this.getMultiworldEnabledText());
      this.f_78519977.add(this.multiworldEnabledBtn);
      this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 155, this.f_07021018 - 29, 150, 20, C_38554624.m_54126296("gui.cancel")));
      this.f_78519977.add(new C_85125467(101, this.f_05230747 / 2 + 5, this.f_07021018 - 29, 150, 20, C_38554624.m_54126296("gui.done")));
   }

   public void m_29116903(char typedChar, int keyCode) {
      super.m_29116903(typedChar, keyCode);
   }

   private void toggleMultiworldEnabled() {
      if (this.enableMultiworld) {
         this.enableMultiworld = false;
      } else {
         this.enableMultiworld = true;
      }

      this.multiworldEnabledBtn.f_35112386 = this.getMultiworldEnabledText();
   }

   public GuiWDLMultiworld(MultiworldCallback multiworldCallback) {
      this.callback = multiworldCallback;
   }
}
