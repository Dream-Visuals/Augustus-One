package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.DynamicLights;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_81669619;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_81669619.class)
public abstract class RenderChunkRegionAdded extends C_81669619 {
   @Shadow @Final private static net.minecraft.unmapped.C_15815210 f_26864168;
   protected RenderChunkRegionAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (net.minecraft.unmapped.C_32594356)null, (net.minecraft.unmapped.C_32594356)null, (int)0);
   }

   @Shadow private int[] f_60550887;
   @Shadow private net.minecraft.unmapped.C_15815210[] f_96986475;

   public int positionX;
   public int positionY;
   public int positionZ;

   public C_15815210 getBlockState2(int n, int n2, int n3) {
      int positionIndex = this.getPositionIndex(n, n2, n3);
      C_15815210 state = this.f_96986475[positionIndex];
      if (state == null) {
         state = this.getBlockStateRaw(n, n2, n3);
         this.f_96986475[positionIndex] = state;
      }

      return state;
   }

   public C_15815210 getBlockStateRaw(int n, int n2, int n3) {
      if (n2 >= 0 && n2 < 256) {
         int n4 = (n >> 4) - super.f_84808165;
         int n5 = (n3 >> 4) - super.f_71892468;
         return super.f_76687008[n4][n5].getBlockState(n, n2, n3);
      } else {
         return f_26864168;
      }
   }

   public int getPositionIndex(int n, int n2, int n3) {
      int n4 = n - this.positionX;
      int n5 = n2 - this.positionY;
      return n4 * 400 + (n3 - this.positionZ) * 20 + n5;
   }

   public int getCombinedLight(int n, int n2, int n3, int n4) {
      int positionIndex = this.getPositionIndex(n, n2, n3);
      int n5 = this.f_60550887[positionIndex];
      if (n5 == -1) {
         n5 = super.getCombinedLight(n, n2, n3, n4);
         if (Config.isDynamicLights() && !this.getBlockState2(n, n2, n3).m_41958956().m_57757663()) {
            n5 = DynamicLights.getCombinedLight(n, n2, n3, n5);
         }

         this.f_60550887[positionIndex] = n5;
      }

      return n5;
   }
}
