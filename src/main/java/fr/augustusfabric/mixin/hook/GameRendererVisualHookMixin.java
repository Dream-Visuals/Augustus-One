package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.augustus.ClientManagers;
import net.augustus.events.EventWorldColor;
import net.augustus.events.NightVisionPhase;
import net.augustus.events.WorldColorType;
import net.augustus.events.listeners.NightVisionListener;
import net.augustus.events.listeners.PerspectiveListener;
import net.augustus.events.listeners.WorldColorListener;
import net.augustus.modules.render.Ambiance;
import net.augustus.modules.render.NoBob;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_03140863.class)
public abstract class GameRendererVisualHookMixin {
   @Shadow
   private float f_67645408;
   @Shadow
   private float f_99338360;
   @Shadow
   private float f_36114896;
   @Shadow
   private float f_02365637;
   @Unique
   private boolean augustus$fogNightVision;

   @Inject(
      method = "m_93047407(FI)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_03140863;f_67645408:F", opcode = 181, ordinal = 0, shift = Shift.AFTER),
      require = 0
   )
   private void augustus$fogDistance(float tickDelta, int anaglyphFilter, CallbackInfo ci) {
      try {
         Ambiance a = ClientManagers.moduleManager.ambiance;
         if (a.isToggled() && a.customFogDistance.getValue()) {
            this.f_67645408 = (float)a.fogDistance.getValue();
         }
      } catch (Throwable e) {
      }
   }

   @ModifyArg(
      method = "m_93047407(FI)V",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V", remap = false),
      index = 1,
      require = 0
   )
   private float augustus$aspectRatio(float aspect) {
      try {
         return PerspectiveListener.onPerspective(aspect, false).getAspectRatio();
      } catch (Throwable e) {
         return aspect;
      }
   }

   @ModifyArg(
      method = "m_38540407(FI)V",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V", remap = false),
      index = 1,
      require = 0
   )
   private float augustus$handAspectRatio(float aspect) {
      try {
         return PerspectiveListener.onPerspective(aspect, true).getAspectRatio();
      } catch (Throwable e) {
         return aspect;
      }
   }

   @WrapWithCondition(method = "m_93047407(FI)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_03140863;m_21321075(F)V"), require = 0)
   private boolean augustus$noBob(C_03140863 self, float tickDelta) {
      try {
         NoBob n = ClientManagers.moduleManager.noBob;
         return !n.isToggled() || !n.mode.getSelectedValue().equals("NoScreenBobbing");
      } catch (Throwable e) {
         return true;
      }
   }

   @Inject(
      method = "m_71540342(F)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_03140863;f_35850235:F", opcode = 180, ordinal = 0),
      require = 0
   )
   private void augustus$worldColor(
      float tickDelta, CallbackInfo ci, @Local(index = 14) LocalFloatRef red, @Local(index = 15) LocalFloatRef green, @Local(index = 16) LocalFloatRef blue
   ) {
      try {
         EventWorldColor e = WorldColorListener.onWorldColor(red.get(), green.get(), blue.get(), WorldColorType.WORLD_COLOR);
         red.set(e.getRed());
         green.set(e.getGreen());
         blue.set(e.getBlue());
      } catch (Throwable e2) {
      }
   }

   @Inject(
      method = "m_87314042(F)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_03140863;f_02365637:F", opcode = 181, ordinal = 0, shift = Shift.AFTER),
      require = 0
   )
   private void augustus$fogColor(float tickDelta, CallbackInfo ci) {
      try {
         EventWorldColor e = WorldColorListener.onWorldColor(this.f_99338360, this.f_36114896, this.f_02365637, WorldColorType.FOG_COLOR);
         this.f_99338360 = e.getRed();
         this.f_36114896 = e.getGreen();
         this.f_02365637 = e.getBlue();
      } catch (Throwable e2) {
      }

      try {
         this.augustus$fogNightVision = NightVisionListener.onNightVision(false, NightVisionPhase.FOG_NIGHT_VISION).isEnabled();
      } catch (Throwable e2) {
         this.augustus$fogNightVision = false;
      }
   }

   @WrapOperation(
      method = "m_87314042(F)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_74425583;m_27258118(Lnet/minecraft/unmapped/C_26934808;)Z"),
      require = 0
   )
   private boolean augustus$clearColorEffect(C_74425583 entity, C_26934808 effect, Operation<Boolean> original) {
      if (effect == C_26934808.f_80991810 && augustus$antiBlind(entity)) {
         return false;
      } else {
         boolean has = (Boolean)original.call(new Object[]{entity, effect});
         return effect == C_26934808.f_03016022 && this.augustus$fogNightVision ? true : has;
      }
   }

   @WrapOperation(
      method = "m_87314042(F)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_03140863;m_36341285(Lnet/minecraft/unmapped/C_74425583;F)F"),
      require = 0
   )
   private float augustus$fogNightVisionScale(C_03140863 self, C_74425583 entity, float tickDelta, Operation<Float> original) {
      return !this.augustus$fogNightVision && entity.m_71815087(C_26934808.f_03016022) != null
         ? (Float)original.call(new Object[]{self, entity, tickDelta})
         : 1.0F;
   }

   @WrapOperation(
      method = "m_64444646(IF)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_74425583;m_27258118(Lnet/minecraft/unmapped/C_26934808;)Z"),
      require = 0
   )
   private boolean augustus$fogEffect(C_74425583 entity, C_26934808 effect, Operation<Boolean> original) {
      return effect == C_26934808.f_80991810 && augustus$antiBlind(entity) ? false : (Boolean)original.call(new Object[]{entity, effect});
   }

   @Unique
   private static boolean augustus$antiBlind(C_74425583 entity) {
      try {
         return entity == Minecraft.m_20213497().f_28396371 && ClientManagers.moduleManager.antiBlind.isToggled();
      } catch (Throwable e) {
         return false;
      }
   }
}
