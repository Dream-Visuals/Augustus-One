package wdl.api;

import net.minecraft.text.Formatting;

public interface IWDLMessageType {
   Formatting getTextColor();

   Formatting getTitleColor();

   boolean isEnabledByDefault();

   String getDescription();

   String getDisplayName();
}
