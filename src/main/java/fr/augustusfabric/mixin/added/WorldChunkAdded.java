package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_92766678;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_14917579.class)
public abstract class WorldChunkAdded extends C_14917579 {
   protected WorldChunkAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (int)0, (int)0);
   }

   @Shadow @Final private int[] f_38116353;
   @Shadow @Final private net.minecraft.unmapped.C_64041439 f_46737896;
   @Shadow @Final private net.minecraft.unmapped.C_56057114[] f_71215043;
   @Shadow @Final private int[] f_71852505;

   public boolean canSeeSky(int n, int n2, int n3) {
      int n4 = n & 15;
      int n5 = n3 & 15;
      return n2 >= this.f_71852505[n5 << 4 | n4];
   }

   public C_15815210 getBlockState(int n, int n2, int n3) {
      if (n2 >= 0 && n2 >> 4 < this.f_71215043.length) {
         C_56057114 extendedBlockStorage = this.f_71215043[n2 >> 4];
         if (extendedBlockStorage != null) {
            return extendedBlockStorage.m_37951978(n & 15, n2 & 15, n3 & 15);
         }
      }

      return C_53524147.f_11276734.m_52891069();
   }

   public int getLightFor(C_92766678 enumSkyBlock, int n, int n2, int n3) {
      int n4 = n & 15;
      int n5 = n3 & 15;
      C_56057114 extendedBlockStorage = this.f_71215043[n2 >> 4];
      return extendedBlockStorage == null
         ? (this.canSeeSky(n, n2, n3) ? enumSkyBlock.f_69975077 : 0)
         : (
            enumSkyBlock == C_92766678.f_02629467
               ? (this.f_46737896.f_00524883.m_24546655() ? 0 : extendedBlockStorage.m_36216340(n4, n2 & 15, n5))
               : (enumSkyBlock == C_92766678.f_19924308 ? extendedBlockStorage.m_76538626(n4, n2 & 15, n5) : enumSkyBlock.f_69975077)
         );
   }

   public int getPrecipitationHeightY(int n, int n2) {
      int n5 = n & 15 | (n2 & 15) << 4;
      int n6 = this.f_38116353[n5];
      if (n6 == -999) {
         n6 = this.m_53229737() + 15;
         int n7 = -1;

         while (n6 > 0 && n7 == -1) {
            C_89604096 material = this.m_91143625(n, n6, n2).m_80029306();
            if (!material.m_99009358() && !material.m_50164437()) {
               n6--;
            } else {
               n7 = n6 + 1;
            }
         }

         this.f_38116353[n5] = n7;
      }

      return this.f_38116353[n5];
   }
}
