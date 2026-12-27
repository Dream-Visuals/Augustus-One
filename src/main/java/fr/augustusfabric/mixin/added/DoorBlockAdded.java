package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.DoorBlockStatics;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_23969718.C_62326222;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_23969718.class)
public abstract class DoorBlockAdded extends C_23969718 {
   protected DoorBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null);
   }

   @Shadow protected abstract void m_28797192(int n);

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      if (super.f_22724416 == C_89604096.f_16486116) {
         return true;
      } else {
         C_32594356 pos2 = state.m_55588988(C_23969718.f_61646023) == C_62326222.f_74484695 ? pos : pos.m_23145905();
         return (pos.equals(pos2) ? state : world.m_77852500(pos2)).m_41958956() == this;
      }
   }

   public C_24654288 collisionRayTrace(C_64041439 world, int n, int n2, int n3, double d, double d2, double d3, double d4, double d5, double d6) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      return super.collisionRayTrace(world, n, n2, n3, d, d2, d3, d4, d5, d6);
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      return super.getCollisionBoundingBox(world, state, n, n2, n3);
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return C_23969718.m_38973409(DoorBlockStatics.combineMetadata(world, n, n2, n3));
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      this.m_28797192(DoorBlockStatics.combineMetadata(world, n, n2, n3));
   }
}
