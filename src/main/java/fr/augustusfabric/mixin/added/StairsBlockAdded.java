package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.StairsBlockStatics;
import java.util.Arrays;
import net.minecraft.unmapped.C_13231860;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_13231860.C_00718292;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_13231860.class)
public abstract class StairsBlockAdded extends C_13231860 {
   protected StairsBlockAdded() {
      super((net.minecraft.unmapped.C_15815210)null);
   }

   @Shadow private int f_20084933;
   @Shadow @Final private net.minecraft.unmapped.C_81592558 f_56188284;
   @Shadow private boolean f_99551803;

   public boolean canCollideCheck(C_15815210 state, boolean flag, boolean flag2) {
      return this.f_56188284.m_73649196(state, flag);
   }

   public C_24654288 collisionRayTrace(C_64041439 world, int n, int n2, int n3, double d, double d2, double d3, double d4, double d5, double d6) {
      C_24654288[] hits = new C_24654288[8];
      C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
      int horizontalIndex = ((C_28786548)blockState2.m_55588988(C_13231860.f_22052834)).m_41789645();
      boolean flag = blockState2.m_55588988(C_13231860.f_02318049) == C_00718292.f_55119542;
      int[] ints = StairsBlockStatics.RAYTRACE_INDEX_MAP[horizontalIndex + (flag ? 4 : 0)];
      this.f_99551803 = true;

      for (int i = 0; i < 8; i++) {
         this.f_20084933 = i;
         if (Arrays.binarySearch(ints, i) < 0) {
            hits[i] = super.collisionRayTrace(world, n, n2, n3, d, d2, d3, d4, d5, d6);
         }
      }

      for (int n4 : ints) {
         hits[n4] = null;
      }

      C_24654288 hit = null;
      double d7 = 0.0;

      for (C_24654288 hit2 : hits) {
         if (hit2 != null) {
            double d8 = hit2.f_94083482.squareDistanceTo(d6, d3, d4);
            if (d8 > d7) {
               hit = hit2;
               d7 = d8;
            }
         }
      }

      return hit;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      if (this.f_99551803) {
         this.m_86422250(
            0.5F * (this.f_20084933 % 2),
            0.5F * (this.f_20084933 / 4 % 2),
            0.5F * (this.f_20084933 / 2 % 2),
            0.5F + 0.5F * (this.f_20084933 % 2),
            0.5F + 0.5F * (this.f_20084933 / 4 % 2),
            0.5F + 0.5F * (this.f_20084933 / 2 % 2)
         );
      } else {
         this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
