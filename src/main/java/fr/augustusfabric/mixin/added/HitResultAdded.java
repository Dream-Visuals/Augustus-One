package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_32594356;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_24654288.class)
public abstract class HitResultAdded extends C_24654288 {
   protected HitResultAdded() {
      super((net.minecraft.unmapped.C_42232651)null);
   }

   @Shadow private net.minecraft.unmapped.C_32594356 f_40347197;

   public void setBlockPos(C_32594356 pos) {
      this.f_40347197 = pos;
   }
}
