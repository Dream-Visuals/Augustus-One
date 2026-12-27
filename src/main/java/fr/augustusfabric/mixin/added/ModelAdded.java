package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_36076665.class)
public abstract class ModelAdded extends C_36076665 {
   public void render(C_42232651 entity, float f, float f2, float f3, float f4, float f5, float f6, boolean flag) {
   }
}
