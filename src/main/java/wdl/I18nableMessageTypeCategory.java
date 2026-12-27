package wdl;

import net.minecraft.unmapped.C_38554624;

public class I18nableMessageTypeCategory extends MessageTypeCategory {
   public final String i18nKey;

   @Override
   public String getDisplayName() {
      return C_38554624.m_54126296(this.i18nKey);
   }

   public I18nableMessageTypeCategory(String str, String str2) {
      super(str);
      this.i18nKey = str2;
   }
}
