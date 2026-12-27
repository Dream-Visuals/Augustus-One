package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import wdl.WDLPluginChannels;

public class GuiWDLPermissionRequest extends C_85740840 {
   private static final int TOP_MARGIN = 61;
   private static final int BOTTOM_MARGIN = 32;
   private TextList list;
   private final C_85740840 parent;
   private C_16178213 requestField;
   private C_85125467 submitButton;

   public void m_53520780() {
      this.requestField.m_85307449();
      super.m_53520780();
   }

   public void m_47537840(int mouseX, int mouseY, int state) {
      if (!this.list.m_33824159(mouseX, mouseY, state)) {
         super.m_47537840(mouseX, mouseY, state);
      }
   }

   public GuiWDLPermissionRequest(C_85740840 screen) {
      this.parent = screen;
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_92999450 == 1) {
         WDLPluginChannels.sendRequests();
         button.f_35112386 = "Submitted!";
      }

      if (button.f_92999450 == 100) {
         C_85740840 parent2 = this.parent;
         this.f_78495264.m_52715402(parent2);
      }

      if (button.f_92999450 == 200) {
         this.f_78495264.m_52715402(new GuiWDLPermissions(this.parent));
      }

      if (button.f_92999450 == 201) {
      }

      if (button.f_92999450 == 202) {
         this.f_78495264.m_52715402(new GuiWDLChunkOverrides(this.parent));
      }
   }

   public void m_29116903(char typedChar, int keyCode) {
      super.m_29116903(typedChar, keyCode);
      this.requestField.m_47314154(typedChar, keyCode);
      if (this.requestField.m_88884748()) {
         String text = this.requestField.m_79292215();
         boolean flag = false;
         if (text.contains("=")) {
            String[] strings = text.split("=", 2);
            if (strings.length == 2) {
               String str = strings[0];
               String str2 = strings[1];
               flag = WDLPluginChannels.isValidRequest(str, str2);
               if (flag && keyCode == 28) {
                  this.requestField.m_31911570("");
                  flag = false;
                  WDLPluginChannels.addRequest(str, str2);
                  this.list.addLine("Requesting '" + str + "' to be '" + str2 + "'.");
                  this.submitButton.f_89460239 = true;
               }
            }
         }

         this.requestField.m_79863681(flag ? 4251712 : 14696512);
      }
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      this.requestField.m_27301372(mouseX, mouseY, mouseButton);
      this.list.m_29843171(mouseX, mouseY, mouseButton);
      super.m_23755539(mouseX, mouseY, mouseButton);
   }

   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (this.list != null) {
         this.list.m_60498464(mouseX, mouseY, partialTicks);
         this.requestField.m_30049367();
         GuiElementStatics.drawCenteredString(this.f_11884601, "Permission request", this.f_05230747 / 2, 8, 16777215);
         super.m_93956703(mouseX, mouseY, partialTicks);
      }
   }

   public void m_41805697() {
      this.list = new TextList(this.f_78495264, this.f_05230747, this.f_07021018, 61, 32);
      this.list.addLine("§c§lThis is a work in progress.");
      this.list.addLine("You can request permissions in this GUI, although it currently requires manually specifying the names.");
      this.list.addBlankLine();
      this.list.addLine("Boolean fields: " + WDLPluginChannels.BOOLEAN_REQUEST_FIELDS);
      this.list.addLine("Integer fields: " + WDLPluginChannels.INTEGER_REQUEST_FIELDS);
      this.list.addBlankLine();

      for (Entry entry : (Iterable<Entry>)WDLPluginChannels.getRequests().entrySet()) {
         this.list.addLine("Requesting '" + (String)entry.getKey() + "' to be '" + (String)entry.getValue() + "'.");
      }

      this.requestField = new C_16178213(0, this.f_11884601, this.f_05230747 / 2 - 155, 18, 150, 20);
      this.submitButton = new C_85125467(1, this.f_05230747 / 2 + 5, 18, 150, 20, "Submit request");
      this.submitButton.f_89460239 = !WDLPluginChannels.getRequests().isEmpty();
      this.f_78519977.add(this.submitButton);
      this.f_78519977.add(new C_85125467(100, this.f_05230747 / 2 - 100, this.f_07021018 - 29, C_38554624.m_54126296("gui.done")));
      this.f_78519977.add(new C_85125467(200, this.f_05230747 / 2 - 155, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.current")));
      this.f_78519977.add(new C_85125467(201, this.f_05230747 / 2 - 50, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.request")));
      this.f_78519977.add(new C_85125467(202, this.f_05230747 / 2 + 55, 39, 100, 20, C_38554624.m_54126296("wdl.gui.permissions.overrides")));
   }

   public void m_29921564() {
      super.m_29921564();
      this.list.m_97643239();
   }
}
