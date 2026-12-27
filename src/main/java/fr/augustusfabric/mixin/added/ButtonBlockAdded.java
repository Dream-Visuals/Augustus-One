package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_66522575;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_66522575.class)
public abstract class ButtonBlockAdded extends C_66522575 {
   protected ButtonBlockAdded() {
      super(false);
   }

   @Shadow protected abstract void m_12932203(net.minecraft.unmapped.C_15815210 value);

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return true;
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public boolean hasCollisionBox() {
      return false;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      this.m_12932203(((WorldViewAdded)world).getBlockState2(n, n2, n3));
   }
}
