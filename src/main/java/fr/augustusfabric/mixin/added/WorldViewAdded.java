package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_46108969;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_46108969.class)
public interface WorldViewAdded {
   C_15815210 getBlockState2(int n, int n2, int n3);

   int getCombinedLight(int n, int n2, int n3, int n4);
}
