package wdl.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_90932323;
import net.minecraft.unmapped.C_90932323.C_14718929;

public class TextList extends C_90932323 {
   public final int topMargin;
   public final int bottomMargin;
   private List entries;

   public void addBlankLine() {
      this.entries.add(new TextEntry(this.f_42297045, "", 16777215));
   }

   public C_14718929 m_35436980(int n) {
      return (C_14718929)this.entries.get(n);
   }

   public int m_11670522() {
      return this.f_32805192 - 10;
   }

   public int m_87897431() {
      return this.entries.size();
   }

   public TextList(Minecraft mc2, int n, int n2, int n3, int n4) {
      super(mc2, n, n2, n3, n2 - n4, mc2.f_21497584.f_30706543 + 1);
      this.topMargin = n3;
      this.bottomMargin = n4;
      this.entries = new ArrayList();
   }

   public void addLine(String str) {
      for (String str2 : Utils.wordWrap(str, this.m_77111189())) {
         this.entries.add(new TextEntry(this.f_42297045, str2, 16777215));
      }
   }

   public void clearLines() {
      this.entries.clear();
   }

   public void addLinkLine(String str, String str2) {
      for (String str3 : Utils.wordWrap(str, this.m_77111189())) {
         this.entries.add(new LinkEntry(this.f_42297045, str3, str2));
      }
   }

   public int m_77111189() {
      return this.f_32805192 - 18;
   }
}
