package wdl.gui;

import fr.augustusfabric.added.GuiElementStatics;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import wdl.WDL;

public class GuiWDLMultiworldSelect extends GuiTurningCameraBase {
   private final WorldSelectionCallback callback;
   private final String title;
   private C_85125467 cancelBtn;
   private C_85125467 acceptBtn;
   private C_16178213 newNameField;
   private C_16178213 searchField;
   private C_85125467 newWorldButton;
   private boolean showNewWorldTextBox;
   private List<MultiworldInfo> linkedWorlds;
   private List linkedWorldsFiltered;
   private MultiworldInfo selectedMultiWorld;
   private int index = 0;
   private C_85125467 nextButton;
   private C_85125467 prevButton;
   private int numWorldButtons;
   private String searchText = "";

   @Override
   public void m_41805697() {
      super.m_41805697();
      this.numWorldButtons = (this.f_05230747 - 50) / 155;
      if (this.numWorldButtons < 1) {
         this.numWorldButtons = 1;
      }

      int n = (this.numWorldButtons * 155 + 45) / 2;
      int n2 = this.f_07021018 - 49;
      this.cancelBtn = new C_85125467(-1, this.f_05230747 / 2 - 155, this.f_07021018 - 25, 150, 20, C_38554624.m_54126296("gui.cancel"));
      this.f_78519977.add(this.cancelBtn);
      this.acceptBtn = new C_85125467(
         -2, this.f_05230747 / 2 + 5, this.f_07021018 - 25, 150, 20, C_38554624.m_54126296("wdl.gui.multiworldSelect.done")
      );
      this.acceptBtn.f_89460239 = this.selectedMultiWorld != null;
      this.f_78519977.add(this.acceptBtn);
      this.prevButton = new C_85125467(-4, this.f_05230747 / 2 - n, n2, 20, 20, "<");
      this.f_78519977.add(this.prevButton);

      for (int i = 0; i < this.numWorldButtons; i++) {
         this.f_78519977.add(new MultiworldSelectButton(this, i, this.f_05230747 / 2 - n + i * 155 + 25, n2, 150, 20));
      }

      this.nextButton = new C_85125467(-5, this.f_05230747 / 2 - n + 25 + this.numWorldButtons * 155, n2, 20, 20, ">");
      this.f_78519977.add(this.nextButton);
      this.newWorldButton = new C_85125467(-3, this.f_05230747 / 2 - 155, 29, 150, 20, C_38554624.m_54126296("wdl.gui.multiworldSelect.newName"));
      this.f_78519977.add(this.newWorldButton);
      this.newNameField = new C_16178213(40, this.f_11884601, this.f_05230747 / 2 - 155, 29, 150, 20);
      this.searchField = new C_16178213(41, this.f_11884601, this.f_05230747 / 2 + 5, 29, 150, 20);
      this.searchField.m_31911570(this.searchText);
   }

   private void rebuildFilteredWorlds() {
      String str = this.searchText.toLowerCase();
      this.linkedWorldsFiltered.clear();

      for (MultiworldInfo multiworldInfo : this.linkedWorlds) {
         if (multiworldInfo.displayName.toLowerCase().contains(str)) {
            this.linkedWorldsFiltered.add(multiworldInfo);
         }
      }
   }

   public GuiWDLMultiworldSelect(String str, WorldSelectionCallback worldSelectionCallback) {
      this.title = str;
      this.callback = worldSelectionCallback;
      String[] strings = WDL.baseProps.getProperty("LinkedWorlds").split("\\|");
      this.linkedWorlds = new ArrayList();

      for (String str2 : strings) {
         if (str2 != null && !str2.isEmpty()) {
            Properties properties = WDL.loadWorldProps(str2);
            if (properties.containsKey("WorldName")) {
               String property = properties.getProperty("WorldName", str2);
               this.linkedWorlds.add(new MultiworldInfo(str2, property));
            }
         }
      }

      this.linkedWorldsFiltered = new ArrayList();
      this.linkedWorldsFiltered.addAll(this.linkedWorlds);
   }

   public static List getLinkedWorldsFiltered(GuiWDLMultiworldSelect guiWDLMultiworldSelect) {
      return guiWDLMultiworldSelect.linkedWorldsFiltered;
   }

   @Override
   public void m_53520780() {
      this.newNameField.m_85307449();
      this.searchField.m_85307449();
      super.m_53520780();
   }

   public static MultiworldInfo getSelectedMultiWorld(GuiWDLMultiworldSelect guiWDLMultiworldSelect) {
      return guiWDLMultiworldSelect.selectedMultiWorld;
   }

   private void addMultiworld(String str) {
      String str2 = str;

      for (char ch : "\\/:*?\"<>|.".toCharArray()) {
         str2 = str2.replace(ch, '_');
      }

      Properties properties = new Properties(WDL.baseProps);
      properties.setProperty("WorldName", str);
      String property = WDL.baseProps.getProperty("LinkedWorlds");
      property = property + "|" + str2;
      WDL.baseProps.setProperty("LinkedWorlds", property);
      WDL.saveProps(str2, properties);
      this.linkedWorlds.add(new MultiworldInfo(str2, str));
      this.rebuildFilteredWorlds();
   }

   public static int getIndex(GuiWDLMultiworldSelect guiWDLMultiworldSelect) {
      return guiWDLMultiworldSelect.index;
   }

   public void m_29116903(char typedChar, int keyCode) {
      if (keyCode == 1) {
         this.callback.onCancel();
      }

      super.m_29116903(typedChar, keyCode);
      if (this.showNewWorldTextBox) {
         this.newNameField.m_47314154(typedChar, keyCode);
         if (keyCode == 28) {
            String text = this.newNameField.m_79292215();
            if (text != null && !text.isEmpty()) {
               this.addMultiworld(text);
               this.newNameField.m_31911570("");
               this.showNewWorldTextBox = false;
            }
         }
      }

      if (this.searchField.m_47314154(typedChar, keyCode)) {
         this.searchText = this.searchField.m_79292215();
         this.rebuildFilteredWorlds();
      }
   }

   public void m_23755539(int mouseX, int mouseY, int mouseButton) {
      super.m_23755539(mouseX, mouseY, mouseButton);
      if (this.showNewWorldTextBox) {
         this.newNameField.m_27301372(mouseX, mouseY, mouseButton);
      }

      this.searchField.m_27301372(mouseX, mouseY, mouseButton);
   }

   @Override
   public void m_93956703(int mouseX, int mouseY, float partialTicks) {
      if (this.index >= this.linkedWorlds.size() - this.numWorldButtons) {
         this.index = this.linkedWorlds.size() - this.numWorldButtons;
         this.nextButton.f_89460239 = false;
      } else {
         this.nextButton.f_89460239 = true;
      }

      if (this.index <= 0) {
         this.index = 0;
         this.prevButton.f_89460239 = false;
      } else {
         this.prevButton.f_89460239 = true;
      }

      Utils.drawBorder(53, 53, 0, 0, this.f_07021018, this.f_05230747);
      GuiElementStatics.drawCenteredString(this.f_11884601, this.title, this.f_05230747 / 2, 8, 16777215);
      GuiElementStatics.drawCenteredString(
         this.f_11884601, C_38554624.m_54126296("wdl.gui.multiworldSelect.subtitle"), this.f_05230747 / 2, 18, 16711680
      );
      if (this.showNewWorldTextBox) {
         this.newNameField.m_30049367();
      }

      this.searchField.m_30049367();
      if (this.searchField.m_79292215().isEmpty() && !this.searchField.m_88884748()) {
         this.m_62884682(
            this.f_11884601,
            C_38554624.m_54126296("wdl.gui.multiworldSelect.search"),
            this.searchField.f_62122459 + 4,
            this.searchField.f_90267608 + 6,
            9474192
         );
      }

      this.newWorldButton.f_59331544 = !this.showNewWorldTextBox;
      super.m_93956703(mouseX, mouseY, partialTicks);
      this.drawMultiworldDescription();
   }

   private void drawMultiworldDescription() {
      if (this.selectedMultiWorld != null) {
         String str = "Info about " + this.selectedMultiWorld.displayName;
         List<String> description = this.selectedMultiWorld.getDescription();
         int stringWidth = this.f_11884601.m_09235706(str);

         for (String str2 : description) {
            int stringWidth2 = this.f_11884601.m_09235706(str2);
            if (stringWidth2 > stringWidth) {
               stringWidth = stringWidth2;
            }
         }

         m_57734177(2, 61, 5 + stringWidth + 3, this.f_07021018 - 61, Integer.MIN_VALUE);
         this.m_62884682(this.f_11884601, str, 5, 64, 16777215);
         int n = 64 + this.f_11884601.f_30706543;

         for (String str3 : description) {
            this.m_62884682(this.f_11884601, str3, 5, n, 16777215);
            n += this.f_11884601.f_30706543;
         }
      }
   }

   public void m_30778170(C_85125467 button) {
      if (button.f_89460239) {
         if (button instanceof MultiworldSelectButton) {
            this.selectedMultiWorld = ((MultiworldSelectButton)button).getWorldInfo();
            if (this.selectedMultiWorld != null) {
               this.acceptBtn.f_89460239 = true;
            } else {
               this.acceptBtn.f_89460239 = false;
            }
         } else if (button.f_92999450 == -1) {
            this.callback.onCancel();
         } else if (button.f_92999450 == -2) {
            this.callback.onWorldSelected(this.selectedMultiWorld.folderName);
         } else if (button.f_92999450 == -3) {
            this.showNewWorldTextBox = true;
         } else if (button.f_92999450 == -4) {
            this.index--;
         } else if (button.f_92999450 == -5) {
            this.index++;
         }
      }
   }
}
