package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64694414;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_64694414.class)
public abstract class PistonHeadBlockAdded extends C_64694414 {
   @Shadow public abstract void setBlockBounds2(double d, double d2, double d3, double d4, double d5, double d6);

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      this.m_00565922(((WorldViewAdded)world).getBlockState2(n, n2, n3));
   }

   public boolean shouldSideBeRendered(C_46108969 world, int n, int n2, int n3, C_28786548 facing) {
      return true;
   }

   public void augustus$patch$PistonHeadBlock$setArmShapeForCollisions(C_15815210 state) {
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_9)) {
         switch (((C_28786548)state.m_55588988(C_64694414.f_94741731))) {
            case f_49145803:
               this.setBlockBounds2(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
               break;
            case f_59813843:
               this.setBlockBounds2(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
               break;
            case f_85894169:
               this.setBlockBounds2(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
               break;
            case f_69435489:
               this.setBlockBounds2(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
               break;
            case f_22873477:
               this.setBlockBounds2(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
               break;
            case f_13837784:
               this.setBlockBounds2(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
         }
      } else {
         switch (((C_28786548)state.m_55588988(C_64694414.f_94741731))) {
            case f_49145803:
               this.m_86422250(0.375F, 0.25F, 0.375F, 0.625F, 1.0F, 0.625F);
               break;
            case f_59813843:
               this.m_86422250(0.375F, 0.0F, 0.375F, 0.625F, 0.75F, 0.625F);
               break;
            case f_85894169:
               this.m_86422250(0.25F, 0.375F, 0.25F, 0.75F, 0.625F, 1.0F);
               break;
            case f_69435489:
               this.m_86422250(0.25F, 0.375F, 0.0F, 0.75F, 0.625F, 0.75F);
               break;
            case f_22873477:
               this.m_86422250(0.375F, 0.25F, 0.25F, 0.625F, 0.75F, 1.0F);
               break;
            case f_13837784:
               this.m_86422250(0.0F, 0.375F, 0.25F, 0.75F, 0.625F, 0.75F);
         }
      }
   }

   @Inject(method = "m_72256818(Lnet/minecraft/unmapped/C_15815210;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setArmShapeForCollisions$0(C_15815210 value, CallbackInfo ci) {
      this.augustus$patch$PistonHeadBlock$setArmShapeForCollisions(value);
      ci.cancel();
   }

   public void augustus$patch$PistonHeadBlock$setHeadShapeForCollisions(C_15815210 state) {
      float f = 0.25F;
      C_28786548 value = (C_28786548)state.m_55588988(C_64694414.f_94741731);
      if (value != null) {
         if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_13)) {
            switch (value) {
               case f_49145803:
                  this.setBlockBounds2(0.375, 0.25, 0.375, 0.625, 1.25, 0.625);
                  break;
               case f_59813843:
                  this.setBlockBounds2(0.375, -0.25, 0.375, 0.625, 0.75, 0.625);
                  break;
               case f_85894169:
                  this.setBlockBounds2(0.375, 0.375, 0.25, 0.625, 0.625, 1.25);
                  break;
               case f_69435489:
                  this.setBlockBounds2(0.375, 0.375, -0.25, 0.625, 0.625, 0.75);
                  break;
               case f_22873477:
                  this.setBlockBounds2(0.25, 0.375, 0.375, 1.25, 0.625, 0.625);
                  break;
               case f_13837784:
                  this.setBlockBounds2(-0.25, 0.375, 0.375, 0.75, 0.625, 0.625);
            }
         } else {
            switch (value) {
               case f_49145803:
                  this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);
                  break;
               case f_59813843:
                  this.m_86422250(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);
                  break;
               case f_85894169:
                  this.m_86422250(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);
                  break;
               case f_69435489:
                  this.m_86422250(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);
                  break;
               case f_22873477:
                  this.m_86422250(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);
                  break;
               case f_13837784:
                  this.m_86422250(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }
   }

   @Inject(method = "m_00565922(Lnet/minecraft/unmapped/C_15815210;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setHeadShapeForCollisions$1(C_15815210 value, CallbackInfo ci) {
      this.augustus$patch$PistonHeadBlock$setHeadShapeForCollisions(value);
      ci.cancel();
   }
}
