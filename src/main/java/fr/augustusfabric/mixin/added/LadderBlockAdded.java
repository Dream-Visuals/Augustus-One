package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_22534799.class)
public abstract class LadderBlockAdded extends C_22534799 {
   @Shadow public abstract void setBlockBounds2(double d, double d2, double d3, double d4, double d5, double d6);

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      return super.getCollisionBoundingBox(world, state, n, n2, n3);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      if (blockState2.m_41958956() == this) {
         if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8)) {
            float f = 0.125F;
            switch (((C_28786548)blockState2.m_55588988(C_22534799.f_29282944))) {
               case f_85894169:
                  this.m_86422250(0.0F, 0.0F, 1.0F - f, 1.0F, 1.0F, 1.0F);
                  break;
               case f_69435489:
                  this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, f);
                  break;
               case f_22873477:
                  this.m_86422250(1.0F - f, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                  break;
               case f_13837784:
               default:
                  this.m_86422250(0.0F, 0.0F, 0.0F, f, 1.0F, 1.0F);
            }
         } else {
            switch (((C_28786548)blockState2.m_55588988(C_22534799.f_29282944))) {
               case f_85894169:
                  this.setBlockBounds2(0.0, 0.0, 0.8125, 1.0, 1.0, 1.0);
                  break;
               case f_69435489:
                  this.setBlockBounds2(0.0, 0.0, 0.0, 1.0, 1.0, 0.1875);
                  break;
               case f_22873477:
                  this.setBlockBounds2(0.8125, 0.0, 0.0, 1.0, 1.0, 1.0);
                  break;
               case f_13837784:
               default:
                  this.setBlockBounds2(0.0, 0.0, 0.0, 0.1875, 1.0, 1.0);
            }
         }
      }
   }
}
