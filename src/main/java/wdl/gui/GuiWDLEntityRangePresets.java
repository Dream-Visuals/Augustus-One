package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import java.util.Set;
import net.minecraft.unmapped.C_03142757;
import net.minecraft.unmapped.C_22481487;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.EntityUtils;
import wdl.WDL;
import wdl.WDLPluginChannels;

public class GuiWDLEntityRangePresets extends C_85740840 implements C_03142757 {
   private final C_85740840 parent;
   private C_85125467 vanillaButton;
   private C_85125467 spigotButton;
   private C_85125467 serverButton;
   private C_85125467 cancelButton;

   public GuiWDLEntityRangePresets(C_85740840 screen) {
      this.parent = screen;
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_89460239) {
         if (button.f_92999450 < 3) {
            String str = C_38554624.m_54126296("wdl.gui.rangePresets.upperWarning");
            String str2;
            if (button.f_92999450 == 0) {
               str2 = C_38554624.m_54126296("wdl.gui.rangePresets.vanilla.warning");
            } else if (button.f_92999450 == 1) {
               str2 = C_38554624.m_54126296("wdl.gui.rangePresets.spigot.warning");
            } else {
               if (button.f_92999450 != 2) {
                  throw new Error("Button.id should never be negative.");
               }

               str2 = C_38554624.m_54126296("wdl.gui.rangePresets.server.warning");
            }

            this.f_78495264.m_52715402(new C_22481487(this, str, str2, button.f_92999450));
         }

         if (button.f_92999450 == 100) {
            C_85740840 parent2 = this.parent;
            this.f_78495264.m_52715402(parent2);
         }
      }
   }

   public void m_41805697() {
      int n = this.f_07021018 / 4;
      this.vanillaButton = new C_85125467(0, this.f_05230747 / 2 - 100, n, C_38554624.m_54126296("wdl.gui.rangePresets.vanilla"));
      n += 22;
      this.spigotButton = new C_85125467(1, this.f_05230747 / 2 - 100, n, C_38554624.m_54126296("wdl.gui.rangePresets.spigot"));
      n += 22;
      this.serverButton = new C_85125467(2, this.f_05230747 / 2 - 100, n, C_38554624.m_54126296("wdl.gui.rangePresets.server"));
      this.serverButton.f_89460239 = WDLPluginChannels.hasServerEntityRange();
      this.f_78519977.add(this.vanillaButton);
      this.f_78519977.add(this.spigotButton);
      this.f_78519977.add(this.serverButton);
      n += 28;
      this.cancelButton = new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.cancel"));
      this.f_78519977.add(this.cancelButton);
   }

   public void m_47002234() {
      WDL.saveProps();
   }

   public void m_05721067(boolean flag, int n) {
      if (flag) {
         Set<String> entityTypes = EntityUtils.getEntityTypes();
         if (n == 0) {
            for (String str : entityTypes) {
               WDL.worldProps.setProperty("Entity." + str + ".TrackDistance", Integer.toString(EntityUtils.getDefaultVanillaEntityRange2(str)));
            }
         } else if (n == 1) {
            for (String str2 : entityTypes) {
               Class clazz = (Class)EntityUtils.stringToClassMapping.get(str2);
               if (clazz != null) {
                  WDL.worldProps.setProperty("Entity." + str2 + ".TrackDistance", Integer.toString(EntityUtils.getDefaultSpigotEntityRange(clazz)));
               }
            }
         } else if (n == 2) {
            for (String str3 : entityTypes) {
               WDL.worldProps.setProperty("Entity." + str3 + ".TrackDistance", Integer.toString(WDLPluginChannels.getEntityRange(str3)));
            }
         }
      }

      C_85740840 parent2 = this.parent;
      this.f_78495264.m_52715402(parent2);
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      Utils.drawListBackground(23, 32, 0, 0, this.f_07021018, this.f_05230747);
      GuiElementStatics.drawCenteredString(
         this.f_11884601, C_38554624.m_54126296("wdl.gui.rangePresets.title"), this.f_05230747 / 2, 8, 16777215
      );
      String str = null;
      if (this.vanillaButton.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.rangePresets.vanilla.description");
      } else if (this.spigotButton.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.rangePresets.spigot.description");
      } else if (this.serverButton.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.rangePresets.server.description") + "\n\n";
         if (this.serverButton.f_89460239) {
            str = str + C_38554624.m_54126296("wdl.gui.rangePresets.server.installed");
         } else {
            str = str + C_38554624.m_54126296("wdl.gui.rangePresets.server.notInstalled");
         }
      } else if (this.cancelButton.m_26949167()) {
         str = C_38554624.m_54126296("wdl.gui.rangePresets.cancel.description");
      }

      if (str != null) {
         Utils.drawGuiInfoBox(str, this.f_05230747, this.f_07021018, 48);
      }

      super.m_93956703(mouseX, mouseY, partialTicks);
   }
}
