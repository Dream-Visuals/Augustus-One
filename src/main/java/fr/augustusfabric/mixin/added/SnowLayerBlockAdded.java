package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.augustusfabric.added.SnowLayerBlockStatics;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19265696;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_19265696.class)
public abstract class SnowLayerBlockAdded extends C_19265696 {
   @Shadow public abstract void setBlockBounds(net.minecraft.unmapped.C_82690114 box);

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      int n4 = (Integer)state.m_55588988(C_19265696.f_50237665) - 1;
      float f = 0.125F;
      return new C_82690114(n + super.f_74837862, n2 + super.f_00542268, n3 + super.f_37253879, n + super.f_38964709, n2 + n4 * f, n3 + super.f_01628275);
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return (Integer)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_19265696.f_50237665) < 5;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_13)) {
         this.setBlockBounds(SnowLayerBlockStatics.SNOW_AABB[blockState2.m_55588988(C_19265696.f_50237665)]);
      } else {
         this.m_38436921((Integer)blockState2.m_55588988(C_19265696.f_50237665));
      }
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return facing == C_28786548.f_59813843 || super.shouldSideBeRendered(world, n, n2, n3, facing);
   }
}
