package wdl.gui;

import java.util.ArrayList;
import wdl.api.ModInfo;
import wdl.api.WDLApi;

public class ExtensionModEntryList extends ArrayList {
   public final ExtensionModList parentList;

   public ExtensionModEntryList(ExtensionModList extensionModList) {
      this.parentList = extensionModList;

      for (ModInfo modInfo : (Iterable<ModInfo>)(Iterable)WDLApi.getWDLMods().values()) {
         this.add(new GuiWDLExtensionsModEntry(this.parentList, modInfo));
      }
   }
}
