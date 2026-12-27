package net.augustus.ui.menu;

import java.util.List;
import net.augustus.changelog.ChangelogEntry;
import net.minecraft.client.Minecraft;

public class ChangeLogSection {
   private final String versionTitle;
   private final List<ChangelogEntry> entries;

   public int calculateHeight() {
      int n = Minecraft.m_20213497().f_21497584.f_30706543 + 1;
      int n2 = 0;
      n2 += n;
      n2 += n;

      for (ChangelogEntry changelogEntry : this.entries) {
         n2 += changelogEntry.getLines().length * n;
      }

      return n2;
   }

   public List<ChangelogEntry> getEntries() {
      return this.entries;
   }

   public String getVersionTitle() {
      return this.versionTitle;
   }

   public ChangeLogSection(String str, List list) {
      this.versionTitle = str;
      this.entries = list;
   }
}
