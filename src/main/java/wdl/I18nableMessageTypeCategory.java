package wdl;

import net.minecraft.client.resource.language.I18n;

public class I18nableMessageTypeCategory extends MessageTypeCategory {
   public final String i18nKey;

   @Override
   public String getDisplayName() {
      return I18n.translate(this.i18nKey, new Object[0]);
   }

   public I18nableMessageTypeCategory(String str, String str2) {
      super(str);
      this.i18nKey = str2;
   }
}
