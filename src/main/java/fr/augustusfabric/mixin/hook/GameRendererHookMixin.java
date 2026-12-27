package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.augustus.ClientManagers;
import net.augustus.events.NightVisionPhase;
import net.augustus.events.RenderPassType;
import net.augustus.events.listeners.NightVisionListener;
import net.augustus.events.listeners.RenderListener;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * GameRenderer : rendu 3D d'Augustus, et ses ajouts à la secousse de dégâts et à la vision nocturne,
 * par injections (ces méthodes restent vanilla pour Argentum/Polydium).
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererHookMixin {
	@Inject(method = "render(IFJ)V", at = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiler/Profiler;swap(Ljava/lang/String;)V", args = "ldc=hand"))
	private void augustus$render3d(int pass, float tickDelta, long limit, CallbackInfo ci) {
		GlStateManager.enableBlend();
		RenderListener.postRender(tickDelta, null, RenderPassType.RENDER3D);
		GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	// ---- CustomHurtCam ----
	/** Rotation de mort : supprimée si le module le demande. */
	@ModifyArg(method = "applyHurtCam", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;rotatef(FFFF)V", ordinal = 0), index = 0, require = 0)
	private float augustus$deathCam(float angle) {
		try {
			if (ClientManagers.moduleManager.customHurtCam.shouldRemoveHurtCamAtDeath()) return 0.0F;
		} catch (Throwable ignored) {
		}
		return angle;
	}

	/** Secousse de dégâts : force réglable (vanilla = 14). */
	@ModifyArg(method = "applyHurtCam", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;rotatef(FFFF)V", ordinal = 2), index = 0, require = 0)
	private float augustus$hurtCam(float angle) {
		try {
			return angle / 14.0F * ClientManagers.moduleManager.customHurtCam.getHurtCamStrength();
		} catch (Throwable ignored) {
			return angle;
		}
	}

	// ---- vision nocturne (FullBright mode NightVision) ----
	@Unique private boolean augustus$forcedNightVision;

	@ModifyExpressionValue(method = "updateLightMap", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/entity/living/player/LocalClientPlayerEntity;hasStatusEffect(Lnet/minecraft/entity/living/effect/StatusEffect;)Z"), require = 0)
	private boolean augustus$nightVision(boolean has) {
		try {
			this.augustus$forcedNightVision = NightVisionListener.onNightVision(false, NightVisionPhase.NIGHT_VISION).isEnabled();
		} catch (Throwable t) {
			this.augustus$forcedNightVision = false;
		}
		return has || this.augustus$forcedNightVision;
	}

	/** Vision nocturne forcée : pas d'appel à getNightVisionScale (pas d'effet réel → getEffectInstance null → NPE). */
	@com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(method = "updateLightMap", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;getNightVisionScale(Lnet/minecraft/entity/living/LivingEntity;F)F"), require = 0)
	private float augustus$nightVisionScale(GameRenderer self, net.minecraft.entity.living.LivingEntity entity, float tickDelta, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Float> original) {
		if (this.augustus$forcedNightVision || entity.getEffectInstance(net.minecraft.entity.living.effect.StatusEffect.NIGHTVISION) == null) return 1.0F;
		return original.call(self, entity, tickDelta);
	}
}
