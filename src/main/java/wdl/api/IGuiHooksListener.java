package wdl.api;

import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_46053237;

public interface IGuiHooksListener extends IWDLMod {
   boolean onEntityGuiClosed(C_34399650 value, C_42232651 value2, C_46053237 value3);

   boolean onBlockGuiClosed(C_34399650 value, C_32594356 value2, C_46053237 value3);
}
