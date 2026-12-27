package wdl.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget.Entry;

public class TextList extends EntryListWidget {
   public final int topMargin;
   public final int bottomMargin;
   private List entries;

   public void addBlankLine() {
      this.entries.add(new TextEntry(this.minecraft, "", 16777215));
   }

   @Override
   public Entry getEntry(int n) {
      return (Entry)this.entries.get(n);
   }

   @Override
   public int getScrollbarPosition() {
      return this.width - 10;
   }

   @Override
   public int size() {
      return this.entries.size();
   }

   public TextList(Minecraft mc2, int n, int n2, int n3, int n4) {
      super(mc2, n, n2, n3, n2 - n4, mc2.textRenderer.fontHeight + 1);
      this.topMargin = n3;
      this.bottomMargin = n4;
      this.entries = new ArrayList();
   }

   public void addLine(String str) {
      for (String str2 : (Iterable<String>)(Iterable)Utils.wordWrap(str, this.getRowWidth())) {
         this.entries.add(new TextEntry(this.minecraft, str2, 16777215));
      }
   }

   public void clearLines() {
      this.entries.clear();
   }

   public void addLinkLine(String str, String str2) {
      for (String str3 : (Iterable<String>)(Iterable)Utils.wordWrap(str, this.getRowWidth())) {
         this.entries.add(new LinkEntry(this.minecraft, str3, str2));
      }
   }

   @Override
   public int getRowWidth() {
      return this.width - 18;
   }
}
