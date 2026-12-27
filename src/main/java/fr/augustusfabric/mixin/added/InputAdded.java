package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_54206210;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_54206210.class)
public abstract class InputAdded extends C_54206210 {
   public float rawMoveForward;
   public float rawMoveStrafe;

   public void updatePlayerMoveState(float f, float f2) {
   }
}
