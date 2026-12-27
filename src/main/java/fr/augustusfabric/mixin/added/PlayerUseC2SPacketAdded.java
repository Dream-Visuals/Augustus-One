package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_18902094.class)
public abstract class PlayerUseC2SPacketAdded extends C_18902094 {
   @Shadow private float f_07504436;
   @Shadow private float f_11336649;
   @Shadow private net.minecraft.unmapped.C_32594356 f_12126557;
   @Shadow private int f_35778499;
   @Shadow private net.minecraft.unmapped.C_88708284 f_66913551;
   @Shadow private float f_95840869;

   public void setFacingX(float f) {
      this.f_07504436 = f;
   }

   public void setFacingY(float f) {
      this.f_95840869 = f;
   }

   public void setFacingZ(float f) {
      this.f_11336649 = f;
   }

   public void setPlacedBlockDirection(int n) {
      this.f_35778499 = n;
   }

   public void setPosition(C_32594356 pos) {
      this.f_12126557 = pos;
   }

   public void setStack(C_88708284 stack2) {
      this.f_66913551 = stack2;
   }
}
