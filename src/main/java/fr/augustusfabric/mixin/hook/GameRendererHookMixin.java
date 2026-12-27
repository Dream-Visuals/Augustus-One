package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.augustus.ClientManagers;
import net.augustus.events.NightVisionPhase;
import net.augustus.events.RenderPassType;
import net.augustus.events.listeners.NightVisionListener;
import net.augustus.events.listeners.RenderListener;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_03140863.class)
public abstract class GameRendererHookMixin {
   @Unique
   private boolean augustus$forcedNightVision;

   @Inject(
      method = "m_63866511(IFJ)V",
      at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/unmapped/C_27154081;m_00042816(Ljava/lang/String;)V", args = "ldc=hand")
   )
   private void augustus$render3d(int pass, float tickDelta, long limit, CallbackInfo ci) {
      C_37925375.m_94088189();
      RenderListener.postRender(tickDelta, null, RenderPassType.RENDER3D);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @ModifyArg(
      method = "m_51533744",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_37925375;m_51248307(FFFF)V", ordinal = 0),
      index = 0,
      require = 0
   )
   private float augustus$deathCam(float angle) {
      try {
         if (ClientManagers.moduleManager.customHurtCam.shouldRemoveHurtCamAtDeath()) {
            return 0.0F;
         }
      } catch (Throwable e) {
      }

      return angle;
   }

   @ModifyArg(
      method = "m_51533744",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_37925375;m_51248307(FFFF)V", ordinal = 2),
      index = 0,
      require = 0
   )
   private float augustus$hurtCam(float angle) {
      try {
         return angle / 14.0F * ClientManagers.moduleManager.customHurtCam.getHurtCamStrength();
      } catch (Throwable e) {
         return angle;
      }
   }

   @ModifyExpressionValue(
      method = "m_71540342",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_57778754;m_27258118(Lnet/minecraft/unmapped/C_26934808;)Z"),
      require = 0
   )
   private boolean augustus$nightVision(boolean has) {
      try {
         this.augustus$forcedNightVision = NightVisionListener.onNightVision(false, NightVisionPhase.NIGHT_VISION).isEnabled();
      } catch (Throwable e) {
         this.augustus$forcedNightVision = false;
      }

      return has || this.augustus$forcedNightVision;
   }

   @WrapOperation(
      method = "m_71540342",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_03140863;m_36341285(Lnet/minecraft/unmapped/C_74425583;F)F"),
      require = 0
   )
   private float augustus$nightVisionScale(C_03140863 self, C_74425583 entity, float tickDelta, Operation<Float> original) {
      return !this.augustus$forcedNightVision && entity.m_71815087(C_26934808.f_03016022) != null
         ? (Float)original.call(new Object[]{self, entity, tickDelta})
         : 1.0F;
   }
}
