package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.AugustusMod;
import net.augustus.Augustus;
import net.augustus.utils.rotation.YawPitchHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Caméra réelle (EntityRenderer.renderWorld et updateCameraAndRender patchés) : Augustus garde deux rotations,
 * celle envoyée au serveur (player.yaw/pitch, que KillAura & co. modifient) et celle de la souris
 * (YawPitchHelper.realYaw/realPitch). Le monde est dessiné avec la rotation réelle, puis la rotation serveur
 * est remise en fin d'image. Sans ce hook, l'écran montrait la rotation serveur.
 */
@Mixin(GameRenderer.class)
public abstract class RotationCameraHookMixin {
	@Unique private Entity augustus$swappedCamera;
	@Unique private static boolean augustus$announced;
	@Unique private float augustus$serverYaw, augustus$serverPitch, augustus$serverLastYaw, augustus$serverLastPitch;

	@Inject(method = "renderWorld(FJ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/GameRenderer;pick(F)V", shift = At.Shift.AFTER), require = 0)
	private void augustus$useRealCamera(float tickDelta, long limit, CallbackInfo ci) {
		try {
			Minecraft mc = Minecraft.getInstance();
			Entity cam = mc.getCamera();
			if (cam == null || cam != mc.player) return;
			if (augustus$swappedCamera == null) {
				augustus$serverYaw = cam.yaw;
				augustus$serverPitch = cam.pitch;
				augustus$serverLastYaw = cam.lastYaw;
				augustus$serverLastPitch = cam.lastPitch;
				augustus$swappedCamera = cam;
			}
			YawPitchHelper h = Augustus.getInstance().getYawPitchHelper();
			cam.yaw = h.realYaw;
			cam.pitch = h.realPitch;
			cam.lastYaw = h.realLastYaw;
			cam.lastPitch = h.realLastPitch;
			if (!augustus$announced) { augustus$announced = true; fr.augustusfabric.diag.DiagRot.log("caméra réelle active"); }
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Caméra réelle", t);
		}
	}

	@Inject(method = "render(FJ)V", at = @At("RETURN"), require = 0)
	private void augustus$restoreServerRotation(float tickDelta, long nanoTime, CallbackInfo ci) {
		Entity cam = augustus$swappedCamera;
		if (cam == null) return;
		augustus$swappedCamera = null;
		cam.yaw = augustus$serverYaw;
		cam.pitch = augustus$serverPitch;
		cam.lastYaw = augustus$serverLastYaw;
		cam.lastPitch = augustus$serverLastPitch;
	}
}
