package wdl.gui;

import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;
import net.minecraft.client.resource.language.I18n;
import wdl.WDL;

public class GuiWDLEntitiesCategoryEntry implements Entry {
   private final String group;
   private final int labelWidth;
   private final ButtonWidget enableGroupButton;
   private boolean groupEnabled;
   public final GuiEntityList parentList;

   public GuiWDLEntitiesCategoryEntry(GuiEntityList guiEntityList, String str) {
      this.parentList = guiEntityList;
      this.group = str;
      this.labelWidth = GuiEntityList.getMinecraftForCategoryWidth(guiEntityList).textRenderer.getWidth(str);
      this.groupEnabled = WDL.worldProps.getProperty("EntityGroup." + str + ".Enabled", "true").equals("true");
      this.enableGroupButton = new ButtonWidget(0, 0, 0, 90, 18, this.getButtonText());
   }

   @Override
   public void renderOutOfBounds(int n, int n2, int n3) {
   }

   @Override
   public void render(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      GuiEntityList.getMinecraftForCategoryDraw(this.parentList)
         .textRenderer
         .draw(
            this.group,
            n2 + 55 - this.labelWidth / 2,
            n3 + n5 - GuiEntityList.getMinecraftForCategoryFontHeight(this.parentList).textRenderer.fontHeight - 1,
            16777215
         );
      this.enableGroupButton.x = n2 + 110;
      this.enableGroupButton.y = n3;
      this.enableGroupButton.message = this.getButtonText();
      this.enableGroupButton.render(GuiEntityList.getMinecraftForCategoryButtonDraw(this.parentList), n6, n7);
   }

   public boolean isGroupEnabled() {
      return this.groupEnabled;
   }

   private String getButtonText() {
      return this.groupEnabled ? I18n.translate("wdl.gui.entities.group.enabled", new Object[0]) : I18n.translate("wdl.gui.entities.group.disabled", new Object[0]);
   }

   @Override
   public boolean mouseClicked(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.enableGroupButton.mouseClicked(GuiEntityList.getMinecraftForCategoryButtonPress(this.parentList), n2, n3)) {
         this.groupEnabled ^= true;
         this.enableGroupButton.playClickSound(GuiEntityList.getMinecraftForCategoryButtonSound(this.parentList).getSoundManager());
         this.enableGroupButton.message = this.getButtonText();
         WDL.worldProps.setProperty("EntityGroup." + this.group + ".Enabled", Boolean.toString(this.groupEnabled));
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }
}
