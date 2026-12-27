package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.LiquidBlockStatics;
import fr.augustusfabric.compat.Ctors;
import net.augustus.Augustus;
import net.augustus.modules.ModuleManager;
import net.augustus.modules.modes.jesus.SolidJesusMode;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_13709197.class)
public abstract class LiquidBlockAdded extends C_13709197 {
   protected LiquidBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null);
   }

   public boolean canCollideCheck(C_15815210 state, boolean flag, boolean flag2) {
      return flag && (flag2 || (Integer)state.m_55588988(C_13709197.f_64120905) == 0);
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      ModuleManager moduleManager = Augustus.getInstance().getModuleManager();
      if (moduleManager.jesus.isToggled()
         && moduleManager.jesus.mode.getAbstractSubMode() instanceof SolidJesusMode
         && moduleManager.jesus.isLiquidSolidEnabled()) {
         SolidJesusMode abstractSubMode = (SolidJesusMode)moduleManager.jesus.mode.getAbstractSubMode();
         double d = n2 + super.f_93913410;
         if (abstractSubMode.userWaterBlockBounds.getValue()) {
            d -= C_13709197.m_11761920((Integer)state.m_55588988(C_13709197.f_64120905));
         }

         return C_82690114.m_74761548(n + super.f_74837862, n2 + super.f_00542268, n3 + super.f_37253879, n + super.f_38964709, d, n3 + super.f_01628275);
      } else {
         return null;
      }
   }

   public boolean hasCollisionBox() {
      return false;
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return super.f_22724416 != C_89604096.f_70482856;
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return ((WorldViewAdded)world).getBlockState2(n, n2, n3).m_41958956().m_80029306() != super.f_22724416
         && (facing == C_28786548.f_59813843 || super.shouldSideBeRendered(world, n, n2, n3, facing));
   }

   public int getEffectiveFlowDecay(C_15815210 state) {
      int level = this.getLevel(state);
      return level >= 8 ? 0 : level;
   }

   public C_94584382 getFlowVector(C_64041439 world, C_15815210 state, C_14917579 chunk, int n, int n2, int n3) {
      double d = 0.0;
      double d2 = 0.0;
      double d3 = 0.0;
      int effectiveFlowDecay = this.getEffectiveFlowDecay(state);
      int n4 = n & 15;
      int n5 = n3 & 15;
      int n6 = 0;
      int n7 = 0;
      boolean flag = true;
      if (n4 > 0 && n4 < 15 && n5 > 0 && n5 < 15) {
         flag = false;
      } else {
         n6 = n >> 15;
         n7 = n3 >> 15;
      }

      int value = (Integer)state.m_55588988(C_13709197.f_64120905);
      boolean flag2 = false;

      for (int i = 0; i < LiquidBlockStatics.HORIZONTAL_FACINGS.length; i++) {
         C_28786548 facing = LiquidBlockStatics.HORIZONTAL_FACINGS[i];
         int n8 = n + facing.m_48689500();
         int n9 = n2 + facing.m_29389506();
         int n10 = n3 + facing.m_22521050();
         if (flag) {
            int n11 = n8 >> 4;
            int n12 = n10 >> 4;
            if (n11 != n6 || n12 != n7) {
               chunk = world.m_27928573(n11, n12);
               n6 = n11;
               n7 = n12;
            }
         }

         C_15815210 blockState2 = chunk.getBlockState(n8, n9, n10);
         int effectiveFlowDecay2 = this.getEffectiveFlowDecay(blockState2);
         if (effectiveFlowDecay2 < 0) {
            if (!blockState2.m_41958956().m_80029306().m_99009358()) {
               effectiveFlowDecay2 = this.getEffectiveFlowDecay(chunk.getBlockState(n8, n9 - 1, n10));
               if (effectiveFlowDecay2 >= 0) {
                  int n13 = effectiveFlowDecay2 - (effectiveFlowDecay - 8);
                  d += (n8 - n) * n13;
                  d2 += (n9 - n2) * n13;
                  d3 += (n10 - n3) * n13;
               }
            }
         } else if (effectiveFlowDecay2 >= 0) {
            int n14 = effectiveFlowDecay2 - effectiveFlowDecay;
            d += (n8 - n) * n14;
            d2 += (n9 - n2) * n14;
            d3 += (n10 - n3) * n14;
         }

         if (value >= 8 && !flag2 && (this.isBlockSolid(blockState2, facing) || this.isBlockSolid(chunk.getBlockState(n8, n9 + 1, n10), facing))) {
            flag2 = true;
         }
      }

      if (flag2) {
         double d4 = this.vectorLength(d, d2, d3);
         if (d4 < 1.0E-4) {
            d = 0.0;
            d2 = 0.0;
            d3 = 0.0;
         } else {
            d /= d4;
            d2 /= d4;
            d3 /= d4;
         }

         d2 += -0.6;
      }

      double d5 = this.vectorLength(d, d2, d3);
      if (d5 < 1.0E-4) {
         d = 0.0;
         d2 = 0.0;
         d3 = 0.0;
      } else {
         d /= d5;
         d2 /= d5;
         d3 /= d5;
      }

      return new C_94584382(d, d2, d3);
   }

   public int getLevel(C_15815210 state) {
      return state.m_41958956().m_80029306() == super.f_22724416 ? (Integer)state.m_55588988(C_13709197.f_64120905) : -1;
   }

   public int getMixedBrightnessForBlock(C_46108969 world, int n, int n2, int n3) {
      int combinedLight = ((WorldViewAdded)world).getCombinedLight(n, n2, n3, 0);
      int combinedLight2 = ((WorldViewAdded)world).getCombinedLight(n, n2 + 1, n3, 0);
      int n4 = combinedLight & 0xFF;
      int n5 = combinedLight2 & 0xFF;
      int n6 = combinedLight >> 16 & 0xFF;
      int n7 = combinedLight2 >> 16 & 0xFF;
      return (n4 > n5 ? n4 : n5) | (n6 > n7 ? n6 : n7) << 16;
   }

   public boolean hasOpenNeighbor(C_46108969 world, int n, int n2, int n3) {
      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            C_81592558 block = ((WorldViewAdded)world).getBlockState2(n + i, n2, n3 + j).m_41958956();
            if (block.m_80029306() != super.f_22724416 && !block.m_80741346()) {
               return true;
            }
         }
      }

      return false;
   }

   public boolean isBlockSolid(C_15815210 state, C_28786548 facing) {
      C_89604096 material = state.m_41958956().m_80029306();
      return material != super.f_22724416 && (facing == C_28786548.f_59813843 || material != C_89604096.f_13130403 && material.m_16301600());
   }

   public double vectorLength(double d, double d2, double d3) {
      return C_45510667.m_14578936(d * d + d2 * d2 + d3 * d3);
   }

   public C_94584382 augustus$patch$LiquidBlock$applyMaterialDrag(C_64041439 world, C_32594356 pos, C_42232651 entity, C_94584382 vec) {
      return entity instanceof C_57778754 && Augustus.getInstance().getModuleManager().jesus.shouldIgnoreWaterFlow()
         ? Ctors.new_Vec3d(vec)
         : vec.m_88217972(this.m_81461875(world, pos));
   }

   @Inject(
      method = "m_75122135(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_42232651;Lnet/minecraft/unmapped/C_94584382;)Lnet/minecraft/unmapped/C_94584382;",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$applyMaterialDrag$0(C_64041439 value, C_32594356 value2, C_42232651 value3, C_94584382 value4, CallbackInfoReturnable cir) {
      C_94584382 value5 = this.augustus$patch$LiquidBlock$applyMaterialDrag(value, value2, value3, value4);
      cir.setReturnValue(value5);
   }
}
