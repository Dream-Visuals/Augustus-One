package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_64823218;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_64823218.class)
public abstract class CakeBlockAdded extends C_64823218 {
   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return true;
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      float f = 0.0625F;
      float f2 = (1 + (Integer)state.m_55588988(C_64823218.f_56599278) * 2) / 16.0F;
      float f3 = 0.5F;
      return new C_82690114(n + f2, n2, n3 + f, n + 1 - f, n2 + f3, n3 + 1 - f);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      float f = 0.0625F;
      float f2 = (1 + (Integer)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_64823218.f_56599278) * 2) / 16.0F;
      float f3 = 0.5F;
      this.m_86422250(f2, 0.0F, f, 1.0F - f, f3, 1.0F - f);
   }
}
