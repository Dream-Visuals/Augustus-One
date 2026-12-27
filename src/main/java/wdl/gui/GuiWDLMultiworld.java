package wdl.gui;

import java.io.IOException;
import java.util.List;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;

public class GuiWDLMultiworld extends Screen {
   private final MultiworldCallback callback;
   private ButtonWidget multiworldEnabledBtn;
   private boolean enableMultiworld = false;
   private int infoBoxWidth;
   private int infoBoxHeight;
   private int infoBoxX;
   private int infoBoxY;
   private List infoBoxLines;

   @Override
   public void tick() {
      super.tick();
   }

   private String getMultiworldEnabledText() {
      return I18n.translate("wdl.gui.multiworld." + this.enableMultiworld, new Object[0]);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      this.renderBackground();
      Utils.drawBorder(32, 32, 0, 0, this.height, this.width);
      drawCenteredString(this.textRenderer, I18n.translate("wdl.gui.multiworld.title", new Object[0]), this.width / 2, 8, 16777215);
      fill(this.infoBoxX, this.infoBoxY, this.infoBoxX + this.infoBoxWidth, this.infoBoxY + this.infoBoxHeight, -1342177280);
      int n = this.infoBoxX + 10;
      int n2 = this.infoBoxY + 10;

      for (String str : (Iterable<String>)(Iterable)this.infoBoxLines) {
         this.drawString(this.textRenderer, str, n, n2, 16777215);
         n2 += this.textRenderer.fontHeight;
      }

      fill(
         this.multiworldEnabledBtn.x - 2,
         this.multiworldEnabledBtn.y - 2,
         this.multiworldEnabledBtn.x + this.multiworldEnabledBtn.getWidth() + 2,
         this.multiworldEnabledBtn.y + 20 + 2,
         -65536
      );
      super.render(mouseX, mouseY, partialTicks);
   }

   @Override
   public void buttonClicked(ButtonWidget button) {
      if (button.id == 1) {
         this.toggleMultiworldEnabled();
      } else if (button.id == 100) {
         this.callback.onCancel();
      } else if (button.id == 101) {
         this.callback.onSelect(this.enableMultiworld);
      }
   }

   @Override
   public void init() {
      this.buttons.clear();
      String str = I18n.translate("wdl.gui.multiworld.descirption.requiredWhen", new Object[0]) + "\n\n" + I18n.translate("wdl.gui.multiworld.descirption.whatIs", new Object[0]);
      this.infoBoxWidth = 320;
      this.infoBoxLines = Utils.wordWrap(str, this.infoBoxWidth - 20);
      this.infoBoxHeight = this.textRenderer.fontHeight * (this.infoBoxLines.size() + 1) + 40;
      this.infoBoxX = this.width / 2 - this.infoBoxWidth / 2;
      this.infoBoxY = this.height / 2 - this.infoBoxHeight / 2;
      this.multiworldEnabledBtn = new ButtonWidget(1, this.width / 2 - 100, this.infoBoxY + this.infoBoxHeight - 30, this.getMultiworldEnabledText());
      this.buttons.add(this.multiworldEnabledBtn);
      this.buttons.add(new ButtonWidget(100, this.width / 2 - 155, this.height - 29, 150, 20, I18n.translate("gui.cancel", new Object[0])));
      this.buttons.add(new ButtonWidget(101, this.width / 2 + 5, this.height - 29, 150, 20, I18n.translate("gui.done", new Object[0])));
   }

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
      super.keyPressed(typedChar, keyCode);
   }

   private void toggleMultiworldEnabled() {
      if (this.enableMultiworld) {
         this.enableMultiworld = false;
      } else {
         this.enableMultiworld = true;
      }

      this.multiworldEnabledBtn.message = this.getMultiworldEnabledText();
   }

   public GuiWDLMultiworld(MultiworldCallback multiworldCallback) {
      this.callback = multiworldCallback;
   }
}
