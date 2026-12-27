package wdl.gui;

import java.io.IOException;
import java.util.Set;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import wdl.EntityUtils;
import wdl.WDL;
import wdl.WDLPluginChannels;

public class GuiWDLEntityRangePresets extends Screen implements ConfirmationListener {
   private final Screen parent;
   private ButtonWidget vanillaButton;
   private ButtonWidget spigotButton;
   private ButtonWidget serverButton;
   private ButtonWidget cancelButton;

   public GuiWDLEntityRangePresets(Screen screen) {
      this.parent = screen;
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      if (button.active) {
         if (button.id < 3) {
            String str = I18n.translate("wdl.gui.rangePresets.upperWarning", new Object[0]);
            String str2;
            if (button.id == 0) {
               str2 = I18n.translate("wdl.gui.rangePresets.vanilla.warning", new Object[0]);
            } else if (button.id == 1) {
               str2 = I18n.translate("wdl.gui.rangePresets.spigot.warning", new Object[0]);
            } else {
               if (button.id != 2) {
                  throw new Error("Button.id should never be negative.");
               }

               str2 = I18n.translate("wdl.gui.rangePresets.server.warning", new Object[0]);
            }

            this.minecraft.openScreen(new ConfirmScreen(this, str, str2, button.id));
         }

         if (button.id == 100) {
            Screen parent2 = this.parent;
            this.minecraft.openScreen(parent2);
         }
      }
   }

   @Override
   public void init() {
      int n = this.height / 4;
      this.vanillaButton = new ButtonWidget(0, this.width / 2 - 100, n, I18n.translate("wdl.gui.rangePresets.vanilla", new Object[0]));
      n += 22;
      this.spigotButton = new ButtonWidget(1, this.width / 2 - 100, n, I18n.translate("wdl.gui.rangePresets.spigot", new Object[0]));
      n += 22;
      this.serverButton = new ButtonWidget(2, this.width / 2 - 100, n, I18n.translate("wdl.gui.rangePresets.server", new Object[0]));
      this.serverButton.active = WDLPluginChannels.hasServerEntityRange();
      this.buttons.add(this.vanillaButton);
      this.buttons.add(this.spigotButton);
      this.buttons.add(this.serverButton);
      n += 28;
      this.cancelButton = new ButtonWidget(100, this.width / 2 - 100, this.height - 29, I18n.translate("gui.cancel", new Object[0]));
      this.buttons.add(this.cancelButton);
   }

   @Override
   public void removed() {
      WDL.saveProps();
   }

   @Override
   public void confirmResult(boolean flag, int n) {
      if (flag) {
         Set entityTypes = EntityUtils.getEntityTypes();
         if (n == 0) {
            for (String str : (Iterable<String>)(Iterable)entityTypes) {
               WDL.worldProps.setProperty("Entity." + str + ".TrackDistance", Integer.toString(EntityUtils.getDefaultVanillaEntityRange2(str)));
            }
         } else if (n == 1) {
            for (String str2 : (Iterable<String>)(Iterable)entityTypes) {
               Class clazz = (Class)EntityUtils.stringToClassMapping.get(str2);
               if (clazz != null) {
                  WDL.worldProps.setProperty("Entity." + str2 + ".TrackDistance", Integer.toString(EntityUtils.getDefaultSpigotEntityRange(clazz)));
               }
            }
         } else if (n == 2) {
            for (String str3 : (Iterable<String>)(Iterable)entityTypes) {
               WDL.worldProps.setProperty("Entity." + str3 + ".TrackDistance", Integer.toString(WDLPluginChannels.getEntityRange(str3)));
            }
         }
      }

      Screen parent2 = this.parent;
      this.minecraft.openScreen(parent2);
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.height, this.width);
      drawCenteredString(this.textRenderer, I18n.translate("wdl.gui.rangePresets.title", new Object[0]), this.width / 2, 8, 16777215);
      String str = null;
      if (this.vanillaButton.isHovered()) {
         str = I18n.translate("wdl.gui.rangePresets.vanilla.description", new Object[0]);
      } else if (this.spigotButton.isHovered()) {
         str = I18n.translate("wdl.gui.rangePresets.spigot.description", new Object[0]);
      } else if (this.serverButton.isHovered()) {
         str = I18n.translate("wdl.gui.rangePresets.server.description", new Object[0]) + "\n\n";
         if (this.serverButton.active) {
            str = str + I18n.translate("wdl.gui.rangePresets.server.installed", new Object[0]);
         } else {
            str = str + I18n.translate("wdl.gui.rangePresets.server.notInstalled", new Object[0]);
         }
      } else if (this.cancelButton.isHovered()) {
         str = I18n.translate("wdl.gui.rangePresets.cancel.description", new Object[0]);
      }

      if (str != null) {
         Utils.drawGuiInfoBox(str, this.width, this.height, 48);
      }

      super.render(mouseX, mouseY, partialTicks);
   }
}
