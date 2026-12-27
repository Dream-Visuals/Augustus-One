package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_11134548;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_11134548.class)
public abstract class EntityEventS2CPacketAdded extends C_11134548 {
   @Shadow private int f_56026007;

   public int getEntityId() {
      return this.f_56026007;
   }
}
