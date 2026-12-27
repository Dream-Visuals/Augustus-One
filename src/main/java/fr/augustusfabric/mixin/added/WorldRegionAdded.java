package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.DirectionStatics;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_92766678;
import net.minecraft.unmapped.C_97027864;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_97027864.class)
public abstract class WorldRegionAdded extends C_97027864 {
   protected WorldRegionAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (net.minecraft.unmapped.C_32594356)null, (net.minecraft.unmapped.C_32594356)null, (int)0);
   }

   public C_15815210 getBlockState2(int n, int n2, int n3) {
      if (n2 >= 0 && n2 < 256) {
         int n4 = (n >> 4) - this.f_84808165;
         int n5 = (n3 >> 4) - this.f_71892468;
         if (n4 >= 0 && n4 < this.f_76687008.length && n5 >= 0 && n5 < this.f_76687008[n4].length) {
            C_14917579 chunk = this.f_76687008[n4][n5];
            if (chunk != null) {
               return chunk.getBlockState(n, n2, n3);
            }
         }
      }

      return C_53524147.f_11276734.m_52891069();
   }

   public int getCombinedLight(int n, int n2, int n3, int n4) {
      int lightForExt = this.getLightForExt(C_92766678.f_02629467, n, n2, n3);
      int lightForExt2 = this.getLightForExt(C_92766678.f_19924308, n, n2, n3);
      if (lightForExt2 < n4) {
         lightForExt2 = n4;
      }

      return lightForExt << 20 | lightForExt2 << 4;
   }

   public int getLightFor(C_92766678 enumSkyBlock, int n, int n2, int n3) {
      if (n2 >= 0 && n2 < 256) {
         int n4 = (n >> 4) - this.f_84808165;
         int n5 = (n3 >> 4) - this.f_71892468;
         return this.f_76687008[n4][n5].getLightFor(enumSkyBlock, n, n2, n3);
      } else {
         return enumSkyBlock.f_69975077;
      }
   }

   public int getLightForExt(C_92766678 enumSkyBlock, int n, int n2, int n3) {
      if (enumSkyBlock == C_92766678.f_02629467 && this.f_13964122.f_00524883.m_24546655()) {
         return 0;
      } else if (n2 >= 0 && n2 < 256) {
         if (this.getBlockState2(n, n2, n3).m_41958956().m_48533760()) {
            int n4 = 0;

            for (C_28786548 facing : DirectionStatics.getValues()) {
               int lightFor = this.getLightFor(enumSkyBlock, n + facing.m_48689500(), n2 + facing.m_29389506(), n3 + facing.m_22521050());
               if (lightFor > n4) {
                  n4 = lightFor;
               }

               if (n4 >= 15) {
                  return n4;
               }
            }

            return n4;
         } else {
            int n5 = (n >> 4) - this.f_84808165;
            int n6 = (n3 >> 4) - this.f_71892468;
            return this.f_76687008[n5][n6].getLightFor(enumSkyBlock, n, n2, n3);
         }
      } else {
         return enumSkyBlock.f_69975077;
      }
   }
}
