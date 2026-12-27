package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_48216712;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_48216712.class)
public abstract class EntityMoveS2CPacketAdded extends C_48216712 {
   public int getEntityId() {
      return this.f_07982948;
   }

   public byte getPosX() {
      return this.f_97618032;
   }

   public byte getPosY() {
      return this.f_41977547;
   }

   public byte getPosZ() {
      return this.f_94944364;
   }

   public boolean isRotating() {
      return this.f_16294085;
   }
}
