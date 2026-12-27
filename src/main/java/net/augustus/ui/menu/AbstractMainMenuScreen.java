package net.augustus.ui.menu;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.ui.AugustusGuiScreen;
import net.augustus.utils.audio.ClientSounds;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;

public class AbstractMainMenuScreen extends AugustusGuiScreen {
   public final String optionsLabel;
   private static final int CORNER_PADDING = 2;
   public final String multiplayerLabel;
   public final String quitLabel;
   public final String singleplayerLabel = I18n.translate("menu.singleplayer", new Object[0]);

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      if (Augustus.getInstance().firstStart) {
         if (ClientManagers.moduleManager.clientSettings.welcomeSound.getValue()) {
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE3);
         }

         Augustus.getInstance().getTimeHelper().reset();
         Augustus.getInstance().firstStart = false;
      }

      super.render(mouseX, mouseY, partialTicks);
      Augustus instance = Augustus.getInstance();
      String str = ClientManagers.moduleManager.getModules().size() + " modules and " + instance.getSettingManager().getSettings().size() + " settings loaded";
      float f = this.width - this.getStringWidth(str) - 2;
      this.drawString(str, f, 2.0F);
      String str2 = "§e" + Augustus.getInstance().getUsername();
      this.drawString(str2, 2.0F, 2.0F);
      String str3 = "Created by " + instance.getAuthors();
      f = this.width - this.getStringWidth(str3) - 2;
      this.drawString(str3, f, this.height - this.textRenderer.fontHeight - 2);
      String version = instance.getVersion();
      float f8 = this.height - this.textRenderer.fontHeight - 2;
      this.drawString(version, 2.0F, f8);
   }

   public AbstractMainMenuScreen() {
      this.multiplayerLabel = I18n.translate("menu.multiplayer", new Object[0]);
      this.optionsLabel = I18n.translate("menu.options", new Object[0]);
      this.quitLabel = I18n.translate("menu.quit", new Object[0]);
   }

   public static Screen createMainMenuScreen() {
      return Augustus.getInstance().getModuleManager().clientSettings.sideMainMenu.getValue() ? new SideMainMenuScreen() : new ClassicMainMenuScreen();
   }
}
