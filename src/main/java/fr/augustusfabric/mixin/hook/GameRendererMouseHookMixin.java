package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import de.florianmichael.dietrichevents2.StateTypes;
import fr.augustusfabric.AugustusMod;
import net.augustus.ClientManagers;
import net.augustus.events.EventMouseMove;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.listeners.BlockOverlayListener;
import net.augustus.events.listeners.MouseMoveListener;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.modules.ModuleManager;
import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_03140863.class)
public abstract class GameRendererMouseHookMixin {
   @Unique
   private EventMouseMove augustus$mouseEvent;
   @Unique
   private float augustus$tickDelta;
   @Unique
   private boolean augustus$camActive;
   @Unique
   private boolean augustus$camOverride;
   @Unique
   private float augustus$camYaw;
   @Unique
   private float augustus$camPitch;
   @Unique
   private double augustus$camOffX;
   @Unique
   private double augustus$camOffY;
   @Unique
   private double augustus$camOffZ;

   @Inject(method = "m_08357947(FJ)V", at = @At("HEAD"), require = 0)
   private void augustus$renderHead(float tickDelta, long nanoTime, CallbackInfo ci) {
      this.augustus$tickDelta = tickDelta;
      this.augustus$mouseEvent = null;
   }

   @ModifyExpressionValue(
      method = "m_08357947(FJ)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;f_92501186:Z", ordinal = 1),
      require = 0
   )
   private boolean augustus$canTurn(boolean focused) {
      try {
         Minecraft mc = Minecraft.m_20213497();
         ModuleManager mm = ClientManagers.moduleManager;
         if (mm != null && mc.f_28396371 != null) {
            boolean normal = (focused || mc.f_70816363 == null) && !mm.invManager.shouldStopMouseMovement();
            boolean gui = mm.guiMove.isToggled()
               && mm.guiMove.canRotateInGui()
               && (MouseInputUtil.isButtonDown(1) && MouseInputUtil.isButtonDown(0) || !mm.guiMove.isRotateOnlyWhileClicking());
            return (normal || gui) && mc.f_28396371 != null;
         } else {
            return focused;
         }
      } catch (Throwable e) {
         return focused;
      }
   }

   @ModifyExpressionValue(
      method = "m_08357947(FJ)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_49760106;f_95796491:I", ordinal = 0),
      require = 0
   )
   private int augustus$mouseX(int dx) {
      this.augustus$mouseEvent = null;

      try {
         Minecraft mc = Minecraft.m_20213497();
         this.augustus$mouseEvent = MouseMoveListener.onMouseMove(dx, mc.f_50256989.f_78011092, this.augustus$tickDelta, StateTypes.PRE);
         return this.augustus$mouseEvent.getDeltaX();
      } catch (Throwable e) {
         AugustusMod.LOGGER.error("Événement MouseMove", e);
         return dx;
      }
   }

   @ModifyExpressionValue(
      method = "m_08357947(FJ)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_49760106;f_78011092:I", ordinal = 0),
      require = 0
   )
   private int augustus$mouseY(int dy) {
      return this.augustus$mouseEvent != null ? this.augustus$mouseEvent.getDeltaY() : dy;
   }

   @ModifyExpressionValue(
      method = "m_08357947(FJ)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_76792751;f_86849288:Z", ordinal = 0),
      require = 0
   )
   private boolean augustus$invertMouse(boolean invert) {
      return invert && (this.augustus$mouseEvent == null || !this.augustus$mouseEvent.isIgnoreInvertMouse());
   }

   @ModifyExpressionValue(
      method = "m_08357947(FJ)V",
      at = @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_76792751;f_49392766:Z", ordinal = 0),
      require = 0
   )
   private boolean augustus$smoothCamera(boolean smooth) {
      return smooth && (this.augustus$mouseEvent == null || !this.augustus$mouseEvent.isBypassSmoothCamera());
   }

   @ModifyExpressionValue(
      method = "m_30033001(F)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_42232651;m_75246573()F", ordinal = 0),
      require = 0
   )
   private float augustus$orientCamera(float eyeHeight) {
      this.augustus$camActive = false;

      try {
         C_42232651 e = Minecraft.m_20213497().m_67314413();
         EventOrientCamera ev = OrientCameraListener.onOrientCamera(eyeHeight, e.f_80130373, e.f_03549461);
         this.augustus$camYaw = ev.getYaw();
         this.augustus$camPitch = ev.getPitch();
         this.augustus$camOverride = ev.isOverrideRotation();
         C_94584382 off = ev.getOffset();
         this.augustus$camOffX = off != null ? off.f_96140729 : 0.0;
         this.augustus$camOffY = off != null ? off.f_95060918 : 0.0;
         this.augustus$camOffZ = off != null ? off.f_88390642 : 0.0;
         this.augustus$camActive = true;
         return ev.getEyeHeight();
      } catch (Throwable e2) {
         return eyeHeight;
      }
   }

   @Inject(method = "m_30033001(F)V", at = @At("RETURN"), require = 0)
   private void augustus$cameraDone(float tickDelta, CallbackInfo ci) {
      this.augustus$camActive = false;
   }

   @ModifyExpressionValue(
      method = "m_30033001(F)V",
      at = {
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_80130373:F", ordinal = 1),
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_80130373:F", ordinal = 2),
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_80130373:F", ordinal = 3)
      },
      require = 0
   )
   private float augustus$thirdYaw(float yaw) {
      return this.augustus$camActive ? this.augustus$camYaw : yaw;
   }

   @ModifyExpressionValue(
      method = "m_30033001(F)V",
      at = {
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_03549461:F", ordinal = 1),
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_03549461:F", ordinal = 2),
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_03549461:F", ordinal = 3)
      },
      require = 0
   )
   private float augustus$thirdPitch(float pitch) {
      return this.augustus$camActive ? this.augustus$camPitch : pitch;
   }

   @ModifyExpressionValue(
      method = "m_30033001(F)V",
      at = {
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_80130373:F", ordinal = 4),
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_74900774:F", ordinal = 2),
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_74900774:F", ordinal = 3)
      },
      require = 0
   )
   private float augustus$overrideYaw(float yaw) {
      return this.augustus$camActive && this.augustus$camOverride ? this.augustus$camYaw : yaw;
   }

   @ModifyExpressionValue(
      method = "m_30033001(F)V",
      at = {
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_03549461:F", ordinal = 4),
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_45219594:F", ordinal = 2),
            @At(value = "FIELD", target = "Lnet/minecraft/unmapped/C_42232651;f_45219594:F", ordinal = 3)
      },
      require = 0
   )
   private float augustus$overridePitch(float pitch) {
      return this.augustus$camActive && this.augustus$camOverride ? this.augustus$camPitch : pitch;
   }

   @Inject(method = "m_30033001(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_37925375;m_36201038(FFF)V", ordinal = 4), require = 0)
   private void augustus$cameraOffset(float tickDelta, CallbackInfo ci) {
      if (this.augustus$camActive && (this.augustus$camOffX != 0.0 || this.augustus$camOffY != 0.0 || this.augustus$camOffZ != 0.0)) {
         C_37925375.m_89474766(-this.augustus$camOffX, -this.augustus$camOffY, -this.augustus$camOffZ);
      }
   }

   @ModifyExpressionValue(
      method = "m_30033001(F)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/unmapped/C_34399650;m_82559274(Lnet/minecraft/unmapped/C_94584382;Lnet/minecraft/unmapped/C_94584382;)Lnet/minecraft/unmapped/C_24654288;"
      ),
      require = 0
   )
   private C_24654288 augustus$cameraNoClip(C_24654288 hit) {
      try {
         if (ClientManagers.moduleManager != null && ClientManagers.moduleManager.cameraNoClip.isToggled()) {
            return null;
         }
      } catch (Throwable e) {
      }

      return hit;
   }

   @WrapWithCondition(
      method = "m_63866511(IFJ)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/unmapped/C_24384787;m_89199588(Lnet/minecraft/unmapped/C_40996800;Lnet/minecraft/unmapped/C_24654288;IF)V",
         ordinal = 1
      ),
      require = 0
   )
   private boolean augustus$blockOverlay(C_24384787 wr, C_40996800 p, C_24654288 hit, int mode, float tickDelta) {
      try {
         return !BlockOverlayListener.onBlockOverlay().isCancelled();
      } catch (Throwable e) {
         return true;
      }
   }

   @Inject(method = "m_08357947(FJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_27154081;m_05582507()V", ordinal = 0), require = 0)
   private void augustus$mousePost(float tickDelta, long nanoTime, CallbackInfo ci) {
      if (this.augustus$mouseEvent != null) {
         this.augustus$mouseEvent = null;

         try {
            Minecraft mc = Minecraft.m_20213497();
            MouseMoveListener.onMouseMove(mc.f_50256989.f_95796491, mc.f_50256989.f_78011092, tickDelta, StateTypes.POST);
         } catch (Throwable e) {
            AugustusMod.LOGGER.error("Événement MouseMove (POST)", e);
         }
      }
   }
}
