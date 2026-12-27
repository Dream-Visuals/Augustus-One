package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_63401380.C_46965160;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_46965160.class)
public interface OverworldGeneratorOptionsWidget_ControllerAdded {
   void setEntryValue(int n, String str);
}
