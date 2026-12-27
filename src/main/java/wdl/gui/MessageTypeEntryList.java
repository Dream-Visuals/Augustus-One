package wdl.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map.Entry;
import wdl.MessageTypeCategory;
import wdl.WDLMessages;
import wdl.api.IWDLMessageType;

public class MessageTypeEntryList extends ArrayList {
   public final GuiMessageTypeList parentList;

   public MessageTypeEntryList(GuiMessageTypeList guiMessageTypeList) {
      this.parentList = guiMessageTypeList;

      for (Entry entry : (Iterable<Entry>)(Iterable)WDLMessages.getTypes().asMap().entrySet()) {
         this.add(new GuiWDLMessagesCategoryEntry(this.parentList, (MessageTypeCategory)entry.getKey()));

         for (IWDLMessageType wdlMessageType : (Iterable<IWDLMessageType>)(Iterable)(Collection)entry.getValue()) {
            this.add(new GuiWDLMessagesTypeEntry(this.parentList, wdlMessageType, (MessageTypeCategory)entry.getKey()));
         }
      }
   }
}
