package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_20099658;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_20099658.class)
public abstract class PlayerMoveC2SPacketAdded extends C_20099658 {
   public void setOnGround(boolean flag) {
      this.f_21335956 = flag;
   }

   public void setPositionX(double d) {
      this.f_10368271 = d;
   }

   public void setPositionY(double d) {
      this.f_17855840 = d;
   }

   public void setPositionZ(double d) {
      this.f_05982420 = d;
   }
}
