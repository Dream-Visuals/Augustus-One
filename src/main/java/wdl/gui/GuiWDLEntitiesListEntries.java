package wdl.gui;

import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import wdl.EntityUtils;
import wdl.WDLMessageTypes;
import wdl.WDLMessages;

public class GuiWDLEntitiesListEntries extends ArrayList {
   public final GuiEntityList parentList;

   public GuiWDLEntitiesListEntries(GuiEntityList guiEntityList) throws Error {
      this.parentList = guiEntityList;

      try {
         int n = 0;
         Multimap entitiesByGroup = EntityUtils.getEntitiesByGroup();
         ArrayList<String> list = new ArrayList(entitiesByGroup.keySet());
         list.remove("Passive");
         list.remove("Hostile");
         list.remove("Other");
         Collections.sort(list);
         list.add(0, "Hostile");
         list.add(1, "Passive");
         list.add("Other");

         for (String str : list) {
            GuiWDLEntitiesCategoryEntry entry = new GuiWDLEntitiesCategoryEntry(this.parentList, str);
            this.add(entry);
            ArrayList<String> list2 = new ArrayList(entitiesByGroup.get(str));
            Collections.sort(list2);

            for (String str2 : list2) {
               this.add(new GuiWDLEntitiesEntityEntry(this.parentList, entry, str2));
               int stringWidth = GuiWDLEntities.getFontRenderer(this.parentList.parentGui).m_09235706(str2);
               if (stringWidth > n) {
                  n = stringWidth;
               }
            }
         }

         GuiEntityList.setLargestWidth(this.parentList, n);
         GuiEntityList.setTotalWidth(this.parentList, GuiEntityList.getLargestWidth(this.parentList) + 255);
      } catch (Exception e) {
         WDLMessages.chatMessageTranslated(WDLMessageTypes.ERROR, "wdl.messages.generalError.failedToSetUpEntityUI", new Object[]{e});
         Minecraft.m_20213497().m_52715402((C_85740840)null);
      }
   }
}
