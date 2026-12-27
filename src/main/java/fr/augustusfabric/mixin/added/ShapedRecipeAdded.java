package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_55756098;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_55756098.class)
public abstract class ShapedRecipeAdded extends C_55756098 {
   protected ShapedRecipeAdded() {
      super((int)0, (int)0, (net.minecraft.unmapped.C_88708284[])null, (net.minecraft.unmapped.C_88708284)null);
   }

   @Shadow @Final private int f_28520497;
   @Shadow @Final private net.minecraft.unmapped.C_88708284[] f_56782558;

   public C_88708284[] getRecipeItems() {
      return this.f_56782558;
   }

   public int getRecipeWidth() {
      return this.f_28520497;
   }
}
