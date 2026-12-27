package net.augustus.ui.menu;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.ui.AugustusGuiScreen;
import net.augustus.utils.audio.ClientSounds;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85740840;

public class AbstractMainMenuScreen extends AugustusGuiScreen {
   public final String optionsLabel;
   private static final int CORNER_PADDING = 2;
   public final String multiplayerLabel;
   public final String quitLabel;
   public final String singleplayerLabel = C_38554624.m_54126296("menu.singleplayer");

   @Override
   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (Augustus.getInstance().firstStart) {
         if (ClientManagers.moduleManager.clientSettings.welcomeSound.getValue()) {
            ClientSounds.playSound(ClientSounds.AUGUSTUS_TEXTURE3);
         }

         Augustus.getInstance().getTimeHelper().reset();
         Augustus.getInstance().firstStart = false;
      }

      super.m_93956703(mouseX, mouseY, partialTicks);
      Augustus instance = Augustus.getInstance();
      String str = ClientManagers.moduleManager.getModules().size() + " modules and " + instance.getSettingManager().getSettings().size() + " settings loaded";
      float f = this.f_05230747 - this.getStringWidth(str) - 2;
      this.drawString(str, f, 2.0F);
      String str2 = "§e" + Augustus.getInstance().getUsername();
      this.drawString(str2, 2.0F, 2.0F);
      String str3 = "Created by " + instance.getAuthors();
      f = this.f_05230747 - this.getStringWidth(str3) - 2;
      this.drawString(str3, f, this.f_07021018 - this.f_11884601.f_30706543 - 2);
      String version = instance.getVersion();
      float f8 = this.f_07021018 - this.f_11884601.f_30706543 - 2;
      this.drawString(version, 2.0F, f8);
   }

   public AbstractMainMenuScreen() {
      this.multiplayerLabel = C_38554624.m_54126296("menu.multiplayer");
      this.optionsLabel = C_38554624.m_54126296("menu.options");
      this.quitLabel = C_38554624.m_54126296("menu.quit");
   }

   public static C_85740840 createMainMenuScreen() {
      return (C_85740840)(Augustus.getInstance().getModuleManager().clientSettings.sideMainMenu.getValue()
         ? new SideMainMenuScreen()
         : new ClassicMainMenuScreen());
   }
}
