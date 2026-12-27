package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94218005;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_94218005.class)
public abstract class TorchBlockAdded extends C_94218005 {
   public C_24654288 collisionRayTrace(C_64041439 world, int n, int n2, int n3, double d, double d2, double d3, double d4, double d5, double d6) {
      C_28786548 value = (C_28786548)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_94218005.f_29609645);
      float f = 0.15F;
      if (value == C_28786548.f_13837784) {
         this.m_86422250(0.0F, 0.2F, 0.5F - f, f * 2.0F, 0.8F, 0.5F + f);
      } else if (value == C_28786548.f_22873477) {
         this.m_86422250(1.0F - f * 2.0F, 0.2F, 0.5F - f, 1.0F, 0.8F, 0.5F + f);
      } else if (value == C_28786548.f_69435489) {
         this.m_86422250(0.5F - f, 0.2F, 0.0F, 0.5F + f, 0.8F, f * 2.0F);
      } else if (value == C_28786548.f_85894169) {
         this.m_86422250(0.5F - f, 0.2F, 1.0F - f * 2.0F, 0.5F + f, 0.8F, 1.0F);
      } else {
         f = 0.1F;
         this.m_86422250(0.5F - f, 0.0F, 0.5F - f, 0.5F + f, 0.6F, 0.5F + f);
      }

      return super.collisionRayTrace(world, n, n2, n3, d, d2, d3, d4, d5, d6);
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public boolean hasCollisionBox() {
      return false;
   }
}
