package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.florianmichael.dietrichevents2.StateTypes;
import fr.augustusfabric.AugustusMod;
import net.augustus.events.EventMouseMove;
import net.augustus.events.listeners.MouseMoveListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Événement MouseMove d'Augustus (EntityRenderer.updateCameraAndRender patché) : les modules
 * (KillAura, Freelook, AimAssist…) lisent et modifient le mouvement de la souris avant qu'il tourne
 * la caméra. Il n'était jamais déclenché dans le portage : les rotations de KillAura ne s'appliquaient pas.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererMouseHookMixin {
	@Unique private EventMouseMove augustus$mouseEvent;
	@Unique private float augustus$tickDelta;

	@Inject(method = "render(FJ)V", at = @At("HEAD"), require = 0)
	private void augustus$renderHead(float tickDelta, long nanoTime, CallbackInfo ci) {
		augustus$tickDelta = tickDelta;
		augustus$mouseEvent = null;
	}

	/**
	 * Condition de rotation à la souris (updateCameraAndRender patché) : vanilla = fenêtre active en jeu.
	 * Augustus : bloquée pendant qu'InvManager agit, et autorisée dans les écrans avec GuiMove (rotation en GUI).
	 */
	@ModifyExpressionValue(method = "render(FJ)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;focused:Z", ordinal = 1), require = 0)
	private boolean augustus$canTurn(boolean focused) {
		try {
			Minecraft mc = Minecraft.getInstance();
			net.augustus.modules.ModuleManager mm = net.augustus.ClientManagers.moduleManager;
			if (mm == null || mc.player == null) return focused;
			boolean normal = (focused || mc.screen == null) && !mm.invManager.shouldStopMouseMovement();
			boolean gui = mm.guiMove.isToggled() && mm.guiMove.canRotateInGui()
				&& (net.augustus.utils.input.MouseInputUtil.isButtonDown(1) && net.augustus.utils.input.MouseInputUtil.isButtonDown(0) || !mm.guiMove.isRotateOnlyWhileClicking());
			return (normal || gui) && mc.player != null;
		} catch (Throwable t) {
			return focused;
		}
	}

	/** PRE : à la lecture du déplacement X, avec le déplacement brut ; renvoie le X éventuellement modifié. */
	@ModifyExpressionValue(method = "render(FJ)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Mouse;x:I", ordinal = 0), require = 0)
	private int augustus$mouseX(int dx) {
		augustus$mouseEvent = null;
		try {
			Minecraft mc = Minecraft.getInstance();
			augustus$mouseEvent = MouseMoveListener.onMouseMove(dx, mc.mouse.y, augustus$tickDelta, StateTypes.PRE);
			return augustus$mouseEvent.getDeltaX();
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Événement MouseMove", t);
			return dx;
		}
	}

	@ModifyExpressionValue(method = "render(FJ)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Mouse;y:I", ordinal = 0), require = 0)
	private int augustus$mouseY(int dy) {
		return augustus$mouseEvent != null ? augustus$mouseEvent.getDeltaY() : dy;
	}

	@ModifyExpressionValue(method = "render(FJ)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;invertMouseY:Z", ordinal = 0), require = 0)
	private boolean augustus$invertMouse(boolean invert) {
		return invert && (augustus$mouseEvent == null || !augustus$mouseEvent.isIgnoreInvertMouse());
	}

	@ModifyExpressionValue(method = "render(FJ)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/options/GameOptions;smoothCamera:Z", ordinal = 0), require = 0)
	private boolean augustus$smoothCamera(boolean smooth) {
		return smooth && (augustus$mouseEvent == null || !augustus$mouseEvent.isBypassSmoothCamera());
	}

	/** EntityRenderer.orientCamera patché : copie de l'événement OrientCamera pour toute la durée de transformCamera. */
	@Unique private boolean augustus$camActive, augustus$camOverride;
	@Unique private float augustus$camYaw, augustus$camPitch;
	@Unique private double augustus$camOffX, augustus$camOffY, augustus$camOffZ;

	/** Les modules peuvent changer la hauteur des yeux, la rotation de la caméra en 3e personne (Scaffold),
	 *  forcer la rotation de la caméra (Freelook) et la décaler (CustomCamera). */
	@ModifyExpressionValue(method = "transformCamera(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getEyeHeight()F", ordinal = 0), require = 0)
	private float augustus$orientCamera(float eyeHeight) {
		augustus$camActive = false;
		try {
			net.minecraft.entity.Entity e = Minecraft.getInstance().getCamera();
			net.augustus.events.EventOrientCamera ev = net.augustus.events.listeners.OrientCameraListener.onOrientCamera(eyeHeight, e.yaw, e.pitch);
			augustus$camYaw = ev.getYaw();
			augustus$camPitch = ev.getPitch();
			augustus$camOverride = ev.isOverrideRotation();
			net.minecraft.util.math.Vec3d off = ev.getOffset();
			augustus$camOffX = off != null ? off.x : 0.0;
			augustus$camOffY = off != null ? off.y : 0.0;
			augustus$camOffZ = off != null ? off.z : 0.0;
			augustus$camActive = true;
			return ev.getEyeHeight();
		} catch (Throwable t) {
			return eyeHeight;
		}
	}

	@Inject(method = "transformCamera(F)V", at = @At("RETURN"), require = 0)
	private void augustus$cameraDone(float tickDelta, CallbackInfo ci) {
		augustus$camActive = false;
	}

	/** 3e personne : la caméra tourne autour du joueur avec la rotation de l'événement (lectures 1 à 3 du yaw). */
	@ModifyExpressionValue(method = "transformCamera(F)V", at = {
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;yaw:F", ordinal = 1),
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;yaw:F", ordinal = 2),
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;yaw:F", ordinal = 3)}, require = 0)
	private float augustus$thirdYaw(float yaw) {
		return augustus$camActive ? augustus$camYaw : yaw;
	}

	@ModifyExpressionValue(method = "transformCamera(F)V", at = {
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;pitch:F", ordinal = 1),
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;pitch:F", ordinal = 2),
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;pitch:F", ordinal = 3)}, require = 0)
	private float augustus$thirdPitch(float pitch) {
		return augustus$camActive ? augustus$camPitch : pitch;
	}

	/** Rotation finale : forcée par l'événement (Freelook) sans interpolation. */
	@ModifyExpressionValue(method = "transformCamera(F)V", at = {
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;yaw:F", ordinal = 4),
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;lastYaw:F", ordinal = 2),
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;lastYaw:F", ordinal = 3)}, require = 0)
	private float augustus$overrideYaw(float yaw) {
		return augustus$camActive && augustus$camOverride ? augustus$camYaw : yaw;
	}

	@ModifyExpressionValue(method = "transformCamera(F)V", at = {
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;pitch:F", ordinal = 4),
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;lastPitch:F", ordinal = 2),
		@At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;lastPitch:F", ordinal = 3)}, require = 0)
	private float augustus$overridePitch(float pitch) {
		return augustus$camActive && augustus$camOverride ? augustus$camPitch : pitch;
	}

	/** Décalage de la caméra (CustomCamera), juste avant la translation de la hauteur des yeux. */
	@Inject(method = "transformCamera(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/platform/GlStateManager;translatef(FFF)V", ordinal = 4), require = 0)
	private void augustus$cameraOffset(float tickDelta, CallbackInfo ci) {
		if (augustus$camActive && (augustus$camOffX != 0.0 || augustus$camOffY != 0.0 || augustus$camOffZ != 0.0))
			net.minecraft.client.render.platform.GlStateManager.translated(-augustus$camOffX, -augustus$camOffY, -augustus$camOffZ);
	}

	/** CameraNoClip : la caméra 3e personne traverse les blocs. */
	@ModifyExpressionValue(method = "transformCamera(F)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/world/ClientWorld;rayTrace(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/world/HitResult;"), require = 0)
	private net.minecraft.world.HitResult augustus$cameraNoClip(net.minecraft.world.HitResult hit) {
		try {
			if (net.augustus.ClientManagers.moduleManager != null && net.augustus.ClientManagers.moduleManager.cameraNoClip.isToggled()) return null;
		} catch (Throwable ignored) { }
		return hit;
	}

	/** EntityRenderer.renderWorldPass patché : BlockOverlay peut remplacer le contour vanilla du bloc visé (hors de l'eau). */
	@com.llamalad7.mixinextras.injector.WrapWithCondition(method = "render(IFJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/world/WorldRenderer;renderBlockOutline(Lnet/minecraft/entity/living/player/PlayerEntity;Lnet/minecraft/world/HitResult;IF)V", ordinal = 1), require = 0)
	private boolean augustus$blockOverlay(net.minecraft.client.render.world.WorldRenderer wr, net.minecraft.entity.living.player.PlayerEntity p, net.minecraft.world.HitResult hit, int mode, float tickDelta) {
		try {
			return !net.augustus.events.listeners.BlockOverlayListener.onBlockOverlay().isCancelled();
		} catch (Throwable t) {
			return true;
		}
	}

	/** POST : fin du bloc « mouse » du profileur, seulement si PRE a eu lieu dans cette image. */
	@Inject(method = "render(FJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/profiler/Profiler;pop()V", ordinal = 0), require = 0)
	private void augustus$mousePost(float tickDelta, long nanoTime, CallbackInfo ci) {
		if (augustus$mouseEvent == null) return;
		augustus$mouseEvent = null;
		try {
			Minecraft mc = Minecraft.getInstance();
			MouseMoveListener.onMouseMove(mc.mouse.x, mc.mouse.y, tickDelta, StateTypes.POST);
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Événement MouseMove (POST)", t);
		}
	}
}
