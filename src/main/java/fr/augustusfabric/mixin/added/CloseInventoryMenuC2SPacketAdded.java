package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_07273679;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_07273679.class)
public abstract class CloseInventoryMenuC2SPacketAdded extends C_07273679 {
   @Shadow private int f_86567578;

   public int getWindowId() {
      return this.f_86567578;
   }
}
