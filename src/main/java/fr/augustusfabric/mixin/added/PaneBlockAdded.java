package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.augustusfabric.added.PaneBlockStatics;
import java.util.List;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_10672040;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_10672040.class)
public abstract class PaneBlockAdded extends C_10672040 {
   protected PaneBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null, false);
   }

   @Shadow public abstract void setBlockBounds(net.minecraft.unmapped.C_82690114 box);

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
         state = this.getActualState(state, world, n, n2, n3);
         C_82690114 box = PaneBlockStatics.AABB_BY_INDEX[PaneBlockStatics.getBoundingBoxIndex2(state)];
         return new C_82690114(n + box.f_87518512, n2 + box.f_80314167, n3 + box.f_85940458, n + box.f_89130367, n2 + box.f_98553650, n3 + box.f_24562106);
      } else {
         return super.getCollisionBoundingBox(world, state, n, n2, n3);
      }
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
         C_15815210 blockState2 = ((WorldViewAdded)world).getBlockState2(n, n2, n3);
         blockState2 = this.getActualState(blockState2, world, n, n2, n3);
         this.setBlockBounds(PaneBlockStatics.AABB_BY_INDEX[PaneBlockStatics.getBoundingBoxIndex2(blockState2)]);
      } else {
         float f = 0.4375F;
         float f2 = 0.5625F;
         float f3 = 0.4375F;
         float f4 = 0.5625F;
         boolean flag = this.m_50936602(((WorldViewAdded)world).getBlockState2(n, n2, n3 - 1).m_41958956());
         boolean flag2 = this.m_50936602(((WorldViewAdded)world).getBlockState2(n, n2, n3 + 1).m_41958956());
         boolean flag3 = this.m_50936602(((WorldViewAdded)world).getBlockState2(n - 1, n2, n3).m_41958956());
         boolean flag4 = this.m_50936602(((WorldViewAdded)world).getBlockState2(n + 1, n2, n3).m_41958956());
         if ((!flag3 || !flag4) && (flag3 || flag4 || flag || flag2)) {
            if (flag3) {
               f = 0.0F;
            } else if (flag4) {
               f2 = 1.0F;
            }
         } else {
            f = 0.0F;
            f2 = 1.0F;
         }

         if ((!flag || !flag2) && (flag3 || flag4 || flag || flag2)) {
            if (flag) {
               f3 = 0.0F;
            } else if (flag2) {
               f4 = 1.0F;
            }
         } else {
            f3 = 0.0F;
            f4 = 1.0F;
         }

         this.m_86422250(f, 0.0F, f3, f2, 1.0F, f4);
      }
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return ((WorldViewAdded)world).getBlockState2(n, n2, n3).m_41958956() != this && super.shouldSideBeRendered(world, n, n2, n3, facing);
   }

   public C_15815210 getActualState(C_15815210 state, C_46108969 world, int n, int n2, int n3) {
      return state.m_58033855(C_10672040.f_13411396, this.m_50936602(((WorldViewAdded)world).getBlockState2(n, n2, n3 - 1).m_41958956()))
         .m_58033855(C_10672040.f_35083202, this.m_50936602(((WorldViewAdded)world).getBlockState2(n, n2, n3 + 1).m_41958956()))
         .m_58033855(C_10672040.f_60812000, this.m_50936602(((WorldViewAdded)world).getBlockState2(n - 1, n2, n3).m_41958956()))
         .m_58033855(C_10672040.f_77979698, this.m_50936602(((WorldViewAdded)world).getBlockState2(n + 1, n2, n3).m_41958956()));
   }

   public void augustus$patch$PaneBlock$addCollisions(C_64041439 world, C_32594356 pos, C_15815210 state, C_82690114 box, List list, C_42232651 entity) {
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
         state = this.getActualState(state, world, pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
         this.setBlockBounds(PaneBlockStatics.AABB_BY_INDEX[0]);
         super.m_64404227(world, pos, state, box, list, entity);
         if ((Boolean)state.m_55588988(C_10672040.f_13411396)) {
            this.setBlockBounds(PaneBlockStatics.AABB_BY_INDEX[PaneBlockStatics.getBoundingBoxIndex(C_28786548.f_85894169)]);
            super.m_64404227(world, pos, state, box, list, entity);
         }

         if ((Boolean)state.m_55588988(C_10672040.f_35083202)) {
            this.setBlockBounds(PaneBlockStatics.AABB_BY_INDEX[PaneBlockStatics.getBoundingBoxIndex(C_28786548.f_69435489)]);
            super.m_64404227(world, pos, state, box, list, entity);
         }

         if ((Boolean)state.m_55588988(C_10672040.f_77979698)) {
            this.setBlockBounds(PaneBlockStatics.AABB_BY_INDEX[PaneBlockStatics.getBoundingBoxIndex(C_28786548.f_13837784)]);
            super.m_64404227(world, pos, state, box, list, entity);
         }

         if ((Boolean)state.m_55588988(C_10672040.f_60812000)) {
            this.setBlockBounds(PaneBlockStatics.AABB_BY_INDEX[PaneBlockStatics.getBoundingBoxIndex(C_28786548.f_22873477)]);
            super.m_64404227(world, pos, state, box, list, entity);
         }
      } else {
         boolean flag = this.m_50936602(world.m_77852500(pos.m_10876766()).m_41958956());
         boolean flag2 = this.m_50936602(world.m_77852500(pos.m_76976825()).m_41958956());
         boolean flag3 = this.m_50936602(world.m_77852500(pos.m_27527718()).m_41958956());
         boolean flag4 = this.m_50936602(world.m_77852500(pos.m_15177183()).m_41958956());
         if ((!flag3 || !flag4) && (flag3 || flag4 || flag || flag2)) {
            if (flag3) {
               this.m_86422250(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
               super.m_64404227(world, pos, state, box, list, entity);
            } else if (flag4) {
               this.m_86422250(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
               super.m_64404227(world, pos, state, box, list, entity);
            }
         } else {
            this.m_86422250(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.m_64404227(world, pos, state, box, list, entity);
         }

         if ((!flag || !flag2) && (flag3 || flag4 || flag || flag2)) {
            if (flag) {
               this.m_86422250(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
               super.m_64404227(world, pos, state, box, list, entity);
            } else if (flag2) {
               this.m_86422250(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
               super.m_64404227(world, pos, state, box, list, entity);
            }
         } else {
            this.m_86422250(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.m_64404227(world, pos, state, box, list, entity);
         }
      }
   }

   @Inject(
      method = "m_64404227(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_15815210;Lnet/minecraft/unmapped/C_82690114;Ljava/util/List;Lnet/minecraft/unmapped/C_42232651;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$addCollisions$0(
      C_64041439 value, C_32594356 value2, C_15815210 value3, C_82690114 value4, List list, C_42232651 value5, CallbackInfo ci
   ) {
      this.augustus$patch$PaneBlock$addCollisions(value, value2, value3, value4, list, value5);
      ci.cancel();
   }
}
