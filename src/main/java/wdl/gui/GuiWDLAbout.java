package wdl.gui;

import java.io.IOException;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;

public class GuiWDLAbout extends Screen {
   private final Screen parent;
   private static final String FORUMS_THREAD_USAGE_LINK = null;
   private static final String COREMOD_GITHUB = null;
   private static final String LITEMOD_GITHUB = null;
   private TextList list;

   @Override
   public void mouseReleased(int mouseX, int mouseY, int state) {
      if (!this.list.mouseReleased(mouseX, mouseY, state)) {
         super.mouseReleased(mouseX, mouseY, state);
      }
   }

   @Override
   public void init() {
      try {
         this.buttons.add(new ButtonWidget(0, this.width / 2 - 155, 18, 150, 20, I18n.translate("wdl.gui.about.extensions", new Object[0])));
         this.buttons.add(new ButtonWidget(1, this.width / 2 + 5, 18, 150, 20, I18n.translate("wdl.gui.about.debugInfo", new Object[0])));
         this.buttons.add(new ButtonWidget(2, this.width / 2 - 100, this.height - 29, I18n.translate("gui.done", new Object[0])));
         String str = "1.8.9a-beta2";
         String fullMinecraftVersion = WDL.getFullMinecraftVersion();
         this.list = new TextList(this.minecraft, this.width, this.height, 39, 32);
         this.list.addLine(I18n.translate("wdl.gui.about.blurb", new Object[0]));
         this.list.addBlankLine();
         this.list.addLine(I18n.translate("wdl.gui.about.version", str, fullMinecraftVersion));
         this.list.addBlankLine();
         String str2 = WDL.mc.getLanguageManager().getLanguage().toString();
         String str3 = I18n.translate("wdl.translatorCredit", str2);
         if (str3 != null && !str3.isEmpty()) {
            this.list.addLine(str3);
            this.list.addBlankLine();
         }

         this.list.addLinkLine(I18n.translate("wdl.gui.about.forumThread", new Object[0]), "http://www.minecraftforum.net/forums/mapping-and-modding/minecraft-mods/2520465");
         this.list.addBlankLine();
         this.list.addLinkLine(I18n.translate("wdl.gui.about.coremodSrc", new Object[0]), "https://github.com/Pokechu22/WorldDownloader");
         this.list.addBlankLine();
         this.list.addLinkLine(I18n.translate("wdl.gui.about.litemodSrc", new Object[0]), "https://github.com/uyjulian/LiteModWDL/");
      } catch (NullPointerException e) {
         e.printStackTrace();
      }
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      this.list.mouseClicked(mouseX, mouseY, mouseButton);
      super.mouseClicked(mouseX, mouseY, mouseButton);
   }

   @Override
   public void handleMouse() throws IOException {
      super.handleMouse();
      this.list.handleMouse();
   }

   public GuiWDLAbout(Screen screen) {
      this.parent = screen;
   }

   @Override
   public void render(int mouseX, int mouseY, float partialTicks) {
      if (this.list != null) {
         this.list.render(mouseX, mouseY, partialTicks);
         super.render(mouseX, mouseY, partialTicks);
         drawCenteredString(this.textRenderer, I18n.translate("wdl.gui.about.title", new Object[0]), this.width / 2, 2, 16777215);
      }
   }

   @Override
   public void buttonClicked(ButtonWidget button) throws IOException {
      if (button.id == 0) {
         this.minecraft.openScreen(new GuiWDLExtensions(this));
      } else if (button.id == 1) {
         setClipboard(WDL.getDebugInfo());
         button.message = I18n.translate("wdl.gui.about.debugInfo.copied", new Object[0]);
      } else if (button.id == 2) {
         Screen parent2 = this.parent;
         this.minecraft.openScreen(parent2);
      }
   }
}
