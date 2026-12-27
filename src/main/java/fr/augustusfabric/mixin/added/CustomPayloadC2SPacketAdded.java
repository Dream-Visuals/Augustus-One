package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_19596493;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_19596493.class)
public abstract class CustomPayloadC2SPacketAdded extends C_19596493 {
   @Shadow private net.minecraft.unmapped.C_04635774 f_46904753;

   public void setData(C_04635774 buf) {
      this.f_46904753 = buf;
   }
}
