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
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ajouts visuels d'Augustus dans EntityRenderer qui n'étaient pas portés :
 * distance du brouillard (Ambiance), balancement de l'écran (NoBob), format d'image (événement Perspective),
 * couleur du brouillard (événement WorldColor), AntiBlind et vision nocturne forcée dans le brouillard.
 * Toutes les injections sont facultatives (require = 0) : un autre mod qui réécrit ces lignes ne fait pas planter le jeu.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererVisualHookMixin {
	@Shadow private float renderDistance;
	@Shadow private float fogRed;
	@Shadow private float fogGreen;
	@Shadow private float fogBlue;

	@Unique private boolean augustus$fogNightVision;

	// ---- setupCamera ----

	@Inject(method = "setupCamera(FI)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;renderDistance:F",
		opcode = org.objectweb.asm.Opcodes.PUTFIELD, ordinal = 0, shift = At.Shift.AFTER), require = 0)
	private void augustus$fogDistance(float tickDelta, int anaglyphFilter, CallbackInfo ci) {
		try {
			Ambiance a = ClientManagers.moduleManager.ambiance;
			if (a.isToggled() && a.customFogDistance.getValue()) renderDistance = (float) a.fogDistance.getValue();
		} catch (Throwable ignored) {
		}
	}

	@ModifyArg(method = "setupCamera(FI)V", at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V", remap = false), index = 1, require = 0)
	private float augustus$aspectRatio(float aspect) {
		try {
			return PerspectiveListener.onPerspective(aspect, false).getAspectRatio();
		} catch (Throwable t) {
			return aspect;
		}
	}

	@ModifyArg(method = "renderItemInHand(FI)V", at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V", remap = false), index = 1, require = 0)
	private float augustus$handAspectRatio(float aspect) {
		try {
			return PerspectiveListener.onPerspective(aspect, true).getAspectRatio();
		} catch (Throwable t) {
			return aspect;
		}
	}

	/** NoBob en mode « NoScreenBobbing » : pas de balancement de la caméra. */
	@WrapWithCondition(method = "setupCamera(FI)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;applyViewBobbing(F)V"), require = 0)
	private boolean augustus$noBob(GameRenderer self, float tickDelta) {
		try {
			NoBob n = ClientManagers.moduleManager.noBob;
			return !(n.isToggled() && n.mode.getSelectedValue().equals("NoScreenBobbing"));
		} catch (Throwable t) {
			return true;
		}
	}

	// ---- updateLightMap (couleur du monde) ----

	/**
	 * Événement WorldColor WORLD_COLOR (Ambiance « CustomWorldColor »), au même endroit que l'original :
	 * juste après le « * 0.96F + 0.03F » des trois canaux de la lightmap, avant l'assombrissement du ciel.
	 */
	@Inject(method = "updateLightMap(F)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;skyDarkness:F",
		opcode = org.objectweb.asm.Opcodes.GETFIELD, ordinal = 0), require = 0)
	private void augustus$worldColor(float tickDelta, CallbackInfo ci,
			@Local(index = 14) LocalFloatRef red, @Local(index = 15) LocalFloatRef green, @Local(index = 16) LocalFloatRef blue) {
		try {
			EventWorldColor e = WorldColorListener.onWorldColor(red.get(), green.get(), blue.get(), WorldColorType.WORLD_COLOR);
			red.set(e.getRed());
			green.set(e.getGreen());
			blue.set(e.getBlue());
		} catch (Throwable ignored) {
		}
	}

	// ---- setupClearColor (couleur du brouillard) ----

	/** Événement WorldColor FOG_COLOR, juste après la couleur de brouillard du monde. */
	@Inject(method = "setupClearColor(F)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/render/GameRenderer;fogBlue:F",
		opcode = org.objectweb.asm.Opcodes.PUTFIELD, ordinal = 0, shift = At.Shift.AFTER), require = 0)
	private void augustus$fogColor(float tickDelta, CallbackInfo ci) {
		try {
			EventWorldColor e = WorldColorListener.onWorldColor(fogRed, fogGreen, fogBlue, WorldColorType.FOG_COLOR);
			fogRed = e.getRed();
			fogGreen = e.getGreen();
			fogBlue = e.getBlue();
		} catch (Throwable ignored) {
		}
		try {
			augustus$fogNightVision = NightVisionListener.onNightVision(false, NightVisionPhase.FOG_NIGHT_VISION).isEnabled();
		} catch (Throwable t) {
			augustus$fogNightVision = false;
		}
	}

	/** AntiBlind (pas de brouillard de cécité pour le joueur) et vision nocturne forcée dans la couleur du brouillard. */
	@WrapOperation(method = "setupClearColor(F)V", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/entity/living/LivingEntity;hasStatusEffect(Lnet/minecraft/entity/living/effect/StatusEffect;)Z"), require = 0)
	private boolean augustus$clearColorEffect(LivingEntity entity, StatusEffect effect, Operation<Boolean> original) {
		if (effect == StatusEffect.BLINDNESS && augustus$antiBlind(entity)) return false;
		boolean has = original.call(entity, effect);
		if (effect == StatusEffect.NIGHTVISION && augustus$fogNightVision) return true;
		return has;
	}

	@WrapOperation(method = "setupClearColor(F)V", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/render/GameRenderer;getNightVisionScale(Lnet/minecraft/entity/living/LivingEntity;F)F"), require = 0)
	private float augustus$fogNightVisionScale(GameRenderer self, LivingEntity entity, float tickDelta, Operation<Float> original) {
		// Vision nocturne forcée, ou effet absent : getNightVisionScale lirait un effet null (plantage).
		if (augustus$fogNightVision || entity.getEffectInstance(StatusEffect.NIGHTVISION) == null) return 1.0F;
		return original.call(self, entity, tickDelta);
	}

	@WrapOperation(method = "setupFog(IF)V", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/entity/living/LivingEntity;hasStatusEffect(Lnet/minecraft/entity/living/effect/StatusEffect;)Z"), require = 0)
	private boolean augustus$fogEffect(LivingEntity entity, StatusEffect effect, Operation<Boolean> original) {
		if (effect == StatusEffect.BLINDNESS && augustus$antiBlind(entity)) return false;
		return original.call(entity, effect);
	}

	@Unique
	private static boolean augustus$antiBlind(LivingEntity entity) {
		try {
			return entity == Minecraft.getInstance().player && ClientManagers.moduleManager.antiBlind.isToggled();
		} catch (Throwable t) {
			return false;
		}
	}
}
