package wdl.gui;

import java.io.IOException;
import java.util.Map.Entry;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import wdl.WDLPluginChannels;

public class GuiWDLPermissionRequest extends Screen {
   private static final int TOP_MARGIN = 61;
   private static final int BOTTOM_MARGIN = 32;
   private TextList list;
   private final Screen parent;
   private TextFieldWidget requestField;
   private ButtonWidget submitButton;

   @Override
   public void tick() {
      this.requestField.tick();
      super.tick();
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (!this.list.mouseReleased(mouseX, mouseY, state)) {
         super.mouseReleased(mouseX, mouseY, state);
      }
   }

   public GuiWDLPermissionRequest(Screen screen) {
      this.parent = screen;
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      if (button.id == 1) {
         WDLPluginChannels.sendRequests();
         button.message = "Submitted!";
      }

      if (button.id == 100) {
         Screen parent2 = this.parent;
         this.minecraft.openScreen(parent2);
      }

      if (button.id == 200) {
         this.minecraft.openScreen(new GuiWDLPermissions(this.parent));
      }

      if (button.id == 201) {
      }

      if (button.id == 202) {
         this.minecraft.openScreen(new GuiWDLChunkOverrides(this.parent));
      }
   }

   @Override
   public void keyPressed(char typedChar, int keyCode) throws IOException {
      super.keyPressed(typedChar, keyCode);
      this.requestField.keyPressed(typedChar, keyCode);
      if (this.requestField.isFocused()) {
         String text = this.requestField.getText();
         boolean flag = false;
         if (text.contains("=")) {
            String[] strings = text.split("=", 2);
            if (strings.length == 2) {
               String str = strings[0];
               String str2 = strings[1];
               flag = WDLPluginChannels.isValidRequest(str, str2);
               if (flag && keyCode == 28) {
                  this.requestField.setText("");
                  flag = false;
                  WDLPluginChannels.addRequest(str, str2);
                  this.list.addLine("Requesting '" + str + "' to be '" + str2 + "'.");
                  this.submitButton.active = true;
               }
            }
         }

         this.requestField.setEditableColor(flag ? 4251712 : 14696512);
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      this.requestField.mouseClicked(mouseX, mouseY, mouseButton);
      this.list.mouseClicked(mouseX, mouseY, mouseButton);
      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      if (this.list != null) {
         this.list.render(mouseX, mouseY, partialTicks);
         this.requestField.render();
         drawCenteredString(this.textRenderer, "Permission request", this.width / 2, 8, 16777215);
         super.render(mouseX, mouseY, partialTicks);
      }
   }

   @Override
   public void init() {
      this.list = new TextList(this.minecraft, this.width, this.height, 61, 32);
      this.list.addLine("§c§lThis is a work in progress.");
      this.list.addLine("You can request permissions in this GUI, although it currently requires manually specifying the names.");
      this.list.addBlankLine();
      this.list.addLine("Boolean fields: " + WDLPluginChannels.BOOLEAN_REQUEST_FIELDS);
      this.list.addLine("Integer fields: " + WDLPluginChannels.INTEGER_REQUEST_FIELDS);
      this.list.addBlankLine();

      for (Entry entry : (Iterable<Entry>)(Iterable)WDLPluginChannels.getRequests().entrySet()) {
         this.list.addLine("Requesting '" + (String)entry.getKey() + "' to be '" + (String)entry.getValue() + "'.");
      }

      this.requestField = new TextFieldWidget(0, this.textRenderer, this.width / 2 - 155, 18, 150, 20);
      this.submitButton = new ButtonWidget(1, this.width / 2 + 5, 18, 150, 20, "Submit request");
      this.submitButton.active = !WDLPluginChannels.getRequests().isEmpty();
      this.buttons.add(this.submitButton);
      this.buttons.add(new ButtonWidget(100, this.width / 2 - 100, this.height - 29, I18n.translate("gui.done", new Object[0])));
      this.buttons.add(new ButtonWidget(200, this.width / 2 - 155, 39, 100, 20, I18n.translate("wdl.gui.permissions.current", new Object[0])));
      this.buttons.add(new ButtonWidget(201, this.width / 2 - 50, 39, 100, 20, I18n.translate("wdl.gui.permissions.request", new Object[0])));
      this.buttons.add(new ButtonWidget(202, this.width / 2 + 55, 39, 100, 20, I18n.translate("wdl.gui.permissions.overrides", new Object[0])));
   }

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      this.list.handleMouse();
   }
}
