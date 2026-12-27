package wdl;

import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_49122968;
import wdl.api.IWDLMessageType;

public enum WDLMessageTypes implements IWDLMessageType {
   INFO("wdl.messages.message.info", C_49122968.f_40250287, C_49122968.f_37684650, true, MessageTypeCategory.CORE_RECOMMENDED),
   ERROR("wdl.messages.message.error", C_49122968.f_19513190, C_49122968.f_10222237, true, MessageTypeCategory.CORE_RECOMMENDED),
   UPDATES("wdl.messages.message.updates", C_49122968.f_40250287, C_49122968.f_37684650, true, MessageTypeCategory.CORE_RECOMMENDED),
   LOAD_TILE_ENTITY(3, "wdl.messages.message.loadingTileEntity", false),
   ON_WORLD_LOAD(4, "wdl.messages.message.onWorldLoad", false),
   ON_BLOCK_EVENT(5, "wdl.messages.message.blockEvent", true),
   ON_MAP_SAVED(6, "wdl.messages.message.mapDataSaved", false),
   ON_CHUNK_NO_LONGER_NEEDED(7, "wdl.messages.message.chunkUnloaded", false),
   ON_GUI_CLOSED_INFO(8, "wdl.messages.message.guiClosedInfo", true),
   ON_GUI_CLOSED_WARNING(9, "wdl.messages.message.guiClosedWarning", true),
   SAVING(10, "wdl.messages.message.saving", true),
   REMOVE_ENTITY(11, "wdl.messages.message.removeEntity", false),
   PLUGIN_CHANNEL_MESSAGE(12, "wdl.messages.message.pluginChannel", false),
   UPDATE_DEBUG(13, "wdl.messages.message.updateDebug", false);

   private final String displayTextKey;
   private final C_49122968 titleColor;
   private final C_49122968 textColor;
   private final String descriptionKey;
   private final boolean enabledByDefault;

   private WDLMessageTypes(String str, C_49122968 enumChatFormatting, C_49122968 enumChatFormatting2, boolean flag, MessageTypeCategory messageTypeCategory) {
      this.displayTextKey = str + ".text";
      this.titleColor = enumChatFormatting;
      this.textColor = enumChatFormatting2;
      this.descriptionKey = str + ".description";
      this.enabledByDefault = flag;
      WDLMessages.registerMessage(this.name(), this, messageTypeCategory);
   }

   @Override
   public boolean isEnabledByDefault() {
      return this.enabledByDefault;
   }

   private WDLMessageTypes(int param3, String str, boolean flag) {
      this(str, C_49122968.f_19513190, C_49122968.f_37684650, flag, MessageTypeCategory.CORE_DEBUG);
   }

   @Override
   public C_49122968 getTitleColor() {
      return this.titleColor;
   }

   @Override
   public String getDisplayName() {
      return C_38554624.m_54126296(this.displayTextKey);
   }

   @Override
   public String getDescription() {
      return C_38554624.m_54126296(this.descriptionKey);
   }

   @Override
   public C_49122968 getTextColor() {
      return this.textColor;
   }
}
