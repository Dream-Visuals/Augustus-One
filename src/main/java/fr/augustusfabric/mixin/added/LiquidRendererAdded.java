package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_72211503;
import net.minecraft.unmapped.C_89604096;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_72211503.class)
public abstract class LiquidRendererAdded extends C_72211503 {
   public float getFluidHeight(C_46108969 world, int n, int n2, int n3, C_89604096 material) {
      int n4 = 0;
      float f = 0.0F;

      for (int i = 0; i < 4; i++) {
         int n5 = n - (i & 1);
         int n6 = n3 - (i >> 1 & 1);
         if (((WorldViewAdded)world).getBlockState2(n5, n2 + 1, n6).m_41958956().m_80029306() == material) {
            return 1.0F;
         }

         C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n5, n2, n6);
         C_89604096 material2 = blockState2.m_41958956().m_80029306();
         if (material2 != material) {
            if (!material2.m_16301600()) {
               f++;
               n4++;
            }
         } else {
            int value = (Integer)blockState2.m_55588988(C_13709197.f_64120905);
            if (value >= 8 || value == 0) {
               f += C_13709197.m_11761920(value) * 10.0F;
               n4 += 10;
            }

            f += C_13709197.m_11761920(value);
            n4++;
         }
      }

      return 1.0F - f / n4;
   }
}
