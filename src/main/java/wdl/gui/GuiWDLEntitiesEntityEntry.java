package wdl.gui;

import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;
import net.minecraft.client.resource.language.I18n;
import wdl.EntityUtils;
import wdl.WDL;

public class GuiWDLEntitiesEntityEntry implements Entry {
   private final GuiWDLEntitiesCategoryEntry category;
   private final String entity;
   private final ButtonWidget onOffButton;
   private final GuiSlider rangeSlider;
   private boolean entityEnabled;
   private int range;
   private String cachedMode;
   public final GuiEntityList parentList;

   private String getButtonText() {
      return this.category.isGroupEnabled() && this.entityEnabled
         ? I18n.translate("wdl.gui.entities.entity.included", new Object[0])
         : I18n.translate("wdl.gui.entities.entity.ignored", new Object[0]);
   }

   @Override
   public boolean mouseClicked(int n, int n2, int n3, int n4, int n5, int n6) {
      if (this.onOffButton.mouseClicked(GuiEntityList.getMinecraftForEntityButtonPress(this.parentList), n2, n3)) {
         this.entityEnabled ^= true;
         this.onOffButton.playClickSound(GuiEntityList.getMinecraftForEntityButtonSound(this.parentList).getSoundManager());
         this.onOffButton.message = this.getButtonText();
         WDL.worldProps.setProperty("Entity." + this.entity + ".Enabled", Boolean.toString(this.entityEnabled));
         return true;
      } else if (this.rangeSlider.mouseClicked(GuiEntityList.getMinecraftForSliderPress(this.parentList), n2, n3)) {
         this.range = this.rangeSlider.getValue();
         WDL.worldProps.setProperty("Entity." + this.entity + ".TrackDistance", Integer.toString(this.range));
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void render(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      int n8 = this.parentList.parentGui.width / 2 - GuiEntityList.getTotalWidth(this.parentList) / 2 + GuiEntityList.getLargestWidth(this.parentList) + 10;
      GuiEntityList.getMinecraftForEntityDraw(this.parentList)
         .textRenderer
         .draw(
            this.entity,
            n8 - GuiEntityList.getLargestWidth(this.parentList) - 10,
            n3 + n5 / 2 - GuiEntityList.getMinecraftForEntityFontHeight(this.parentList).textRenderer.fontHeight / 2,
            16777215
         );
      this.onOffButton.x = n8;
      this.onOffButton.y = n3;
      this.onOffButton.active = this.category.isGroupEnabled();
      this.onOffButton.message = this.getButtonText();
      this.rangeSlider.x = n8 + 85;
      this.rangeSlider.y = n3;
      if (!this.cachedMode.equals(GuiWDLEntities.getMode(this.parentList.parentGui))) {
         this.cachedMode = GuiWDLEntities.getMode(this.parentList.parentGui);
         this.rangeSlider.active = this.cachedMode.equals("user");
         this.rangeSlider.setValue(EntityUtils.getEntityTrackDistance2(this.entity));
      }

      this.onOffButton.render(GuiEntityList.getMinecraftForEntityButtonDraw(this.parentList), n6, n7);
      this.rangeSlider.render(GuiEntityList.getMinecraftForSliderDraw(this.parentList), n6, n7);
   }

   @Override
   public void mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
      this.rangeSlider.mouseReleased(n2, n3);
      if (this.cachedMode.equals("user")) {
         this.range = this.rangeSlider.getValue();
         WDL.worldProps.setProperty("Entity." + this.entity + ".TrackDistance", Integer.toString(this.range));
      }
   }

   @Override
   public void renderOutOfBounds(int n, int n2, int n3) {
   }

   public GuiWDLEntitiesEntityEntry(GuiEntityList guiEntityList, GuiWDLEntitiesCategoryEntry entry, String str) {
      this.parentList = guiEntityList;
      this.category = entry;
      this.entity = str;
      this.entityEnabled = WDL.worldProps.getProperty("Entity." + str + ".Enabled", "true").equals("true");
      this.range = EntityUtils.getEntityTrackDistance2(str);
      this.onOffButton = new ButtonWidget(0, 0, 0, 75, 18, this.getButtonText());
      this.onOffButton.active = entry.isGroupEnabled();
      this.rangeSlider = new GuiSlider(1, 0, 0, 150, 18, "wdl.gui.entities.trackDistance", this.range, 256);
      this.cachedMode = GuiWDLEntities.getMode(guiEntityList.parentGui);
      this.rangeSlider.active = this.cachedMode.equals("user");
   }
}
