package wdl.api;

import net.minecraft.unmapped.C_49122968;

public interface IWDLMessageType {
   C_49122968 getTextColor();

   C_49122968 getTitleColor();

   boolean isEnabledByDefault();

   String getDescription();

   String getDisplayName();
}
