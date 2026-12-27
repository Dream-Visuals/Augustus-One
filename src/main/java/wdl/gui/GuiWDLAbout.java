package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDL;

public class GuiWDLAbout extends C_85740840 {
   private final C_85740840 parent;
   private static final String FORUMS_THREAD_USAGE_LINK = null;
   private static final String COREMOD_GITHUB = null;
   private static final String LITEMOD_GITHUB = null;
   private TextList list;

   public void m_47537840(int mouseX, int mouseY, int state) {
      if (!this.list.m_33824159(mouseX, mouseY, state)) {
         super.m_47537840(mouseX, mouseY, state);
      }
   }

   public void m_41805697() {
      try {
         this.f_78519977.add(new C_85125467(0, this.f_05230747 / 2 - 155, 18, 150, 20, C_38554624.m_54126296("wdl.gui.about.extensions")));
         this.f_78519977.add(new C_85125467(1, this.f_05230747 / 2 + 5, 18, 150, 20, C_38554624.m_54126296("wdl.gui.about.debugInfo")));
         this.f_78519977.add(new C_85125467(2, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
         String str = "1.8.9a-beta2";
         String fullMinecraftVersion = WDL.getFullMinecraftVersion();
         this.list = new TextList(this.f_78495264, this.f_05230747, this.f_07021018, 39, 32);
         this.list.addLine(C_38554624.m_54126296("wdl.gui.about.blurb"));
         this.list.addBlankLine();
         this.list.addLine(C_38554624.m_54126296("wdl.gui.about.version", new Object[]{str, fullMinecraftVersion}));
         this.list.addBlankLine();
         String str2 = WDL.mc.m_38958848().m_84254318().toString();
         String str3 = C_38554624.m_54126296("wdl.translatorCredit", new Object[]{str2});
         if (str3 != null && !str3.isEmpty()) {
            this.list.addLine(str3);
            this.list.addBlankLine();
         }

         this.list
            .addLinkLine(
               C_38554624.m_54126296("wdl.gui.about.forumThread"),
               "http://www.minecraftforum.net/forums/mapping-and-modding/minecraft-mods/2520465"
            );
         this.list.addBlankLine();
         this.list.addLinkLine(C_38554624.m_54126296("wdl.gui.about.coremodSrc"), "https://github.com/Pokechu22/WorldDownloader");
         this.list.addBlankLine();
         this.list.addLinkLine(C_38554624.m_54126296("wdl.gui.about.litemodSrc"), "https://github.com/uyjulian/LiteModWDL/");
      } catch (NullPointerException e) {
         e.printStackTrace();
      }
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      this.list.m_29843171(mouseX, mouseY, mouseButton);
      super.m_23755539(mouseX, mouseY, mouseButton);
   }

   public void m_29921564() {
      super.m_29921564();
      this.list.m_97643239();
   }

   public GuiWDLAbout(C_85740840 screen) {
      this.parent = screen;
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (this.list != null) {
         this.list.m_60498464(mouseX, mouseY, partialTicks);
         super.m_93956703(mouseX, mouseY, partialTicks);
         GuiElementStatics.drawCenteredString(this.f_11884601, C_38554624.m_54126296("wdl.gui.about.title"), this.f_05230747 / 2, 2, 16777215);
      }
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_92999450 == 0) {
         this.f_78495264.m_52715402(new GuiWDLExtensions(this));
      } else if (button.f_92999450 == 1) {
         m_80874759(WDL.getDebugInfo());
         button.f_35112386 = C_38554624.m_54126296("wdl.gui.about.debugInfo.copied");
      } else if (button.f_92999450 == 2) {
         C_85740840 parent2 = this.parent;
         this.f_78495264.m_52715402(parent2);
      }
   }
}
