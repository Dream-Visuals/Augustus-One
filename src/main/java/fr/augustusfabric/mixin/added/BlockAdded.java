package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.Ctors;
import java.util.List;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.modules.render.XRay;
import net.augustus.utils.rotation.FullBlockRaytraceFilter;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_81592558.class)
public abstract class BlockAdded extends C_81592558 {
   protected BlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null);
   }

   @Shadow protected abstract boolean m_30095686(net.minecraft.unmapped.C_94584382 value);
   @Shadow protected abstract boolean m_74467638(net.minecraft.unmapped.C_94584382 value);
   @Shadow protected abstract boolean m_86908180(net.minecraft.unmapped.C_94584382 value);

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return false;
   }

   public boolean canCollideCheck(C_15815210 state, boolean flag, boolean flag2) {
      return this.m_31554219();
   }

   public C_24654288 collisionRayTrace(C_64041439 world, int n, int n2, int n3, double d, double d2, double d3, double d4, double d5, double d6) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      if (!FullBlockRaytraceFilter.INSTANCE.isBlockRaytraceable(this)) {
         return null;
      } else {
         d -= n;
         d2 -= n2;
         d5 -= n3;
         d6 -= n;
         d3 -= n2;
         d4 -= n3;
         double d7 = d6 - d;
         double d8 = d3 - d2;
         double d9 = d4 - d5;
         C_94584382 intermediateWithXValue = this.getIntermediateWithXValue(d, d2, d5, this.f_74837862, d7, d8, d9);
         C_94584382 intermediateWithXValue2 = this.getIntermediateWithXValue(d, d2, d5, this.f_38964709, d7, d8, d9);
         C_94584382 intermediateWithYValue = this.getIntermediateWithYValue(d, d2, d5, this.f_00542268, d7, d8, d9);
         C_94584382 intermediateWithYValue2 = this.getIntermediateWithYValue(d, d2, d5, this.f_93913410, d7, d8, d9);
         C_94584382 intermediateWithZValue = this.getIntermediateWithZValue(d, d2, d5, this.f_37253879, d7, d8, d9);
         C_94584382 intermediateWithZValue2 = this.getIntermediateWithZValue(d, d2, d5, this.f_01628275, d7, d8, d9);
         if (!this.m_86908180(intermediateWithXValue)) {
            intermediateWithXValue = null;
         }

         if (!this.m_86908180(intermediateWithXValue2)) {
            intermediateWithXValue2 = null;
         }

         if (!this.m_74467638(intermediateWithYValue)) {
            intermediateWithYValue = null;
         }

         if (!this.m_74467638(intermediateWithYValue2)) {
            intermediateWithYValue2 = null;
         }

         if (!this.m_30095686(intermediateWithZValue)) {
            intermediateWithZValue = null;
         }

         if (!this.m_30095686(intermediateWithZValue2)) {
            intermediateWithZValue2 = null;
         }

         C_94584382 vec = null;
         if (intermediateWithXValue != null && (vec == null || intermediateWithXValue.squareDistanceTo(d, d2, d5) < vec.squareDistanceTo(d, d2, d5))) {
            vec = intermediateWithXValue;
         }

         if (intermediateWithXValue2 != null && (vec == null || intermediateWithXValue2.squareDistanceTo(d, d2, d5) < vec.squareDistanceTo(d, d2, d5))) {
            vec = intermediateWithXValue2;
         }

         if (intermediateWithYValue != null && (vec == null || intermediateWithYValue.squareDistanceTo(d, d2, d5) < vec.squareDistanceTo(d, d2, d5))) {
            vec = intermediateWithYValue;
         }

         if (intermediateWithYValue2 != null && (vec == null || intermediateWithYValue2.squareDistanceTo(d, d2, d5) < vec.squareDistanceTo(d, d2, d5))) {
            vec = intermediateWithYValue2;
         }

         if (intermediateWithZValue != null && (vec == null || intermediateWithZValue.squareDistanceTo(d, d2, d5) < vec.squareDistanceTo(d, d2, d5))) {
            vec = intermediateWithZValue;
         }

         if (intermediateWithZValue2 != null && (vec == null || intermediateWithZValue2.squareDistanceTo(d, d2, d5) < vec.squareDistanceTo(d, d2, d5))) {
            vec = intermediateWithZValue2;
         }

         if (vec == null) {
            return null;
         } else {
            C_28786548 facing = null;
            if (vec == intermediateWithXValue) {
               facing = C_28786548.f_22873477;
            }

            if (vec == intermediateWithXValue2) {
               facing = C_28786548.f_13837784;
            }

            if (vec == intermediateWithYValue) {
               facing = C_28786548.f_49145803;
            }

            if (vec == intermediateWithYValue2) {
               facing = C_28786548.f_59813843;
            }

            if (vec == intermediateWithZValue) {
               facing = C_28786548.f_85894169;
            }

            if (vec == intermediateWithZValue2) {
               facing = C_28786548.f_69435489;
            }

            vec.f_96140729 += n;
            vec.f_95060918 += n2;
            vec.f_88390642 += n3;
            return Ctors.new_HitResult(C_25850426.f_13890456, vec, facing, new C_32594356(n, n2, n3), true);
         }
      }
   }

   public C_24654288 collisionRayTraceExpanded(C_64041439 world, C_32594356 pos, double d, double d2, double d3, double d4, double d5, double d6) {
      this.setBlockBoundsBasedOnState(world, pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
      if (!FullBlockRaytraceFilter.INSTANCE.isBlockRaytraceable(this)) {
         return null;
      } else {
         d -= pos.m_32364273();
         d2 -= pos.m_62825721();
         d3 -= pos.m_23514936();
         d4 -= pos.m_32364273();
         d5 -= pos.m_62825721();
         d6 -= pos.m_23514936();
         double d7 = d4 - d;
         double d8 = d5 - d2;
         double d9 = d6 - d3;
         C_94584382 intermediateWithXValue = this.getIntermediateWithXValue(d, d2, d3, 0.0, d7, d8, d9);
         C_94584382 intermediateWithXValue2 = this.getIntermediateWithXValue(d, d2, d3, 1.0, d7, d8, d9);
         C_94584382 intermediateWithYValue = this.getIntermediateWithYValue(d, d2, d3, 0.0, d7, d8, d9);
         C_94584382 intermediateWithYValue2 = this.getIntermediateWithYValue(d, d2, d3, 1.0, d7, d8, d9);
         C_94584382 intermediateWithZValue = this.getIntermediateWithZValue(d, d2, d3, 0.0, d7, d8, d9);
         C_94584382 intermediateWithZValue2 = this.getIntermediateWithZValue(d, d2, d3, 1.0, d7, d8, d9);
         if (!this.isVecInsideExpandedYZBounds(intermediateWithXValue)) {
            intermediateWithXValue = null;
         }

         if (!this.isVecInsideExpandedYZBounds(intermediateWithXValue2)) {
            intermediateWithXValue2 = null;
         }

         if (!this.isVecInsideExpandedXZBounds(intermediateWithYValue)) {
            intermediateWithYValue = null;
         }

         if (!this.isVecInsideExpandedXZBounds(intermediateWithYValue2)) {
            intermediateWithYValue2 = null;
         }

         if (!this.isVecInsideExpandedXYBounds(intermediateWithZValue)) {
            intermediateWithZValue = null;
         }

         if (!this.isVecInsideExpandedXYBounds(intermediateWithZValue2)) {
            intermediateWithZValue2 = null;
         }

         C_94584382 vec = null;
         if (intermediateWithXValue != null && (vec == null || intermediateWithXValue.squareDistanceTo(d, d2, d3) < vec.squareDistanceTo(d, d2, d3))) {
            vec = intermediateWithXValue;
         }

         if (intermediateWithXValue2 != null && (vec == null || intermediateWithXValue2.squareDistanceTo(d, d2, d3) < vec.squareDistanceTo(d, d2, d3))) {
            vec = intermediateWithXValue2;
         }

         if (intermediateWithYValue != null && (vec == null || intermediateWithYValue.squareDistanceTo(d, d2, d3) < vec.squareDistanceTo(d, d2, d3))) {
            vec = intermediateWithYValue;
         }

         if (intermediateWithYValue2 != null && (vec == null || intermediateWithYValue2.squareDistanceTo(d, d2, d3) < vec.squareDistanceTo(d, d2, d3))) {
            vec = intermediateWithYValue2;
         }

         if (intermediateWithZValue != null && (vec == null || intermediateWithZValue.squareDistanceTo(d, d2, d3) < vec.squareDistanceTo(d, d2, d3))) {
            vec = intermediateWithZValue;
         }

         if (intermediateWithZValue2 != null && (vec == null || intermediateWithZValue2.squareDistanceTo(d, d2, d3) < vec.squareDistanceTo(d, d2, d3))) {
            vec = intermediateWithZValue2;
         }

         if (vec == null) {
            return null;
         } else {
            C_28786548 facing = null;
            if (vec == intermediateWithXValue) {
               facing = C_28786548.f_22873477;
            }

            if (vec == intermediateWithXValue2) {
               facing = C_28786548.f_13837784;
            }

            if (vec == intermediateWithYValue) {
               facing = C_28786548.f_49145803;
            }

            if (vec == intermediateWithYValue2) {
               facing = C_28786548.f_59813843;
            }

            if (vec == intermediateWithZValue) {
               facing = C_28786548.f_85894169;
            }

            if (vec == intermediateWithZValue2) {
               facing = C_28786548.f_69435489;
            }

            return new C_24654288(vec.m_88858529(pos.m_32364273(), pos.m_62825721(), pos.m_23514936()), facing, pos);
         }
      }
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return new C_82690114(
         n + this.f_74837862, n2 + this.f_00542268, n3 + this.f_37253879, n + this.f_38964709, n2 + this.f_93913410, n3 + this.f_01628275
      );
   }

   public C_94584382 getIntermediateWithXValue(double d, double d2, double d3, double d4, double d5, double d6, double d7) {
      if (d5 * d5 < 1.0E-7F) {
         return null;
      } else {
         double d8 = (d4 - d) / d5;
         return d8 >= 0.0 && d8 <= 1.0 ? new C_94584382(d + d5 * d8, d2 + d6 * d8, d3 + d7 * d8) : null;
      }
   }

   public C_94584382 getIntermediateWithYValue(double d, double d2, double d3, double d4, double d5, double d6, double d7) {
      if (d6 * d6 < 1.0E-7F) {
         return null;
      } else {
         double d8 = (d4 - d2) / d6;
         return d8 >= 0.0 && d8 <= 1.0 ? new C_94584382(d + d5 * d8, d2 + d6 * d8, d3 + d7 * d8) : null;
      }
   }

   public C_94584382 getIntermediateWithZValue(double d, double d2, double d3, double d4, double d5, double d6, double d7) {
      if (d7 * d7 < 1.0E-7F) {
         return null;
      } else {
         double d8 = (d4 - d3) / d7;
         return d8 >= 0.0 && d8 <= 1.0 ? new C_94584382(d + d5 * d8, d2 + d6 * d8, d3 + d7 * d8) : null;
      }
   }

   public boolean hasCollisionBox() {
      return true;
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return !this.f_22724416.m_99009358();
   }

   public boolean isVecInsideExpandedXYBounds(C_94584382 vec) {
      return vec != null && vec.f_96140729 >= -0.3 && vec.f_96140729 <= 1.3 && vec.f_95060918 >= -0.3 && vec.f_95060918 <= 1.3;
   }

   public boolean isVecInsideExpandedXZBounds(C_94584382 vec) {
      return vec != null && vec.f_96140729 >= -0.3 && vec.f_96140729 <= 1.3 && vec.f_88390642 >= -0.3 && vec.f_88390642 <= 1.3;
   }

   public boolean isVecInsideExpandedYZBounds(C_94584382 vec) {
      return vec != null && vec.f_95060918 >= -0.3 && vec.f_95060918 <= 1.3 && vec.f_88390642 >= -0.3 && vec.f_88390642 <= 1.3;
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return facing == C_28786548.f_49145803 && this.f_00542268 > 0.0
         || facing == C_28786548.f_59813843 && this.f_93913410 < 1.0
         || facing == C_28786548.f_85894169 && this.f_37253879 > 0.0
         || facing == C_28786548.f_69435489 && this.f_01628275 < 1.0
         || facing == C_28786548.f_22873477 && this.f_74837862 > 0.0
         || facing == C_28786548.f_13837784 && this.f_38964709 < 1.0
         || !((WorldViewAdded)world).getBlockState2(n, n2, n3).m_41958956().m_57757663();
   }

   public void setBlockBounds2(double d, double d2, double d3, double d4, double d5, double d6) {
      this.f_74837862 = d;
      this.f_00542268 = d2;
      this.f_37253879 = d3;
      this.f_38964709 = d4;
      this.f_93913410 = d5;
      this.f_01628275 = d6;
   }

   public void setBlockBounds(C_82690114 box) {
      this.f_74837862 = box.f_87518512;
      this.f_00542268 = box.f_80314167;
      this.f_37253879 = box.f_85940458;
      this.f_38964709 = box.f_89130367;
      this.f_93913410 = box.f_98553650;
      this.f_01628275 = box.f_24562106;
   }

   public float augustus$patch$Block$getAmbientOcclusionLight() {
      if (XRay.enabled) {
         return 1.0F;
      } else {
         return this.m_70034106() ? 0.2F : 1.0F;
      }
   }

   @Inject(method = "m_62524161()F", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getAmbientOcclusionLight$0(CallbackInfoReturnable cir) {
      Float result = this.augustus$patch$Block$getAmbientOcclusionLight();
      cir.setReturnValue(result);
   }

   public void augustus$patch$Block$addCollisions(C_64041439 world, C_32594356 pos, C_15815210 state, C_82690114 box, List list, C_42232651 entity) {
      C_82690114 collisionBoundingBox = this.getCollisionBoundingBox(world, state, pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
      collisionBoundingBox = BlockBoundingBoxListener.onBlockBoundingBox(collisionBoundingBox, world.m_77852500(pos).m_41958956(), pos).getBoundingBox();
      if (collisionBoundingBox != null && box.m_39770760(collisionBoundingBox)) {
         list.add(collisionBoundingBox);
      }
   }

   @Inject(
      method = "m_64404227(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_15815210;Lnet/minecraft/unmapped/C_82690114;Ljava/util/List;Lnet/minecraft/unmapped/C_42232651;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$addCollisions$1(
      C_64041439 value, C_32594356 value2, C_15815210 value3, C_82690114 value4, List list, C_42232651 value5, CallbackInfo ci
   ) {
      this.augustus$patch$Block$addCollisions(value, value2, value3, value4, list, value5);
      ci.cancel();
   }
}
