package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.AugustusMod;
import net.augustus.Augustus;
import net.augustus.modules.ModuleManager;
import net.augustus.modules.player.NoRotationSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NetHandlerPlayClient.handlePlayerPosLook patché : après une téléportation du serveur (connexion, respawn,
 * changement de monde, setback), la rotation réelle et celle du RotationController sont recalées sur
 * celle du joueur. Sans ce hook, la rotation réelle n'était jamais initialisée (0/0 au démarrage) ni recalée.
 */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class RotationSyncHookMixin {
	@Inject(method = "handlePlayerMove", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/living/player/PlayerEntity;updatePositionAndAngles(DDDFF)V", shift = At.Shift.AFTER), require = 0)
	private void augustus$syncRotation(PlayerMoveS2CPacket packet, CallbackInfo ci) {
		try {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null) return;
			ModuleManager mm = Augustus.getInstance().getModuleManager();
			if (!mm.noRotationSet.isToggled() || !mm.noRotationSet.mode.getSelectedValue().equalsIgnoreCase("Default")) {
				Augustus.getInstance().getYawPitchHelper().syncPlayerAngles(mc.player, NoRotationSet.isRelativeZeroTeleport(packet));
				fr.augustusfabric.diag.DiagRot.log("téléportation serveur : rotation réelle recalée sur " + mc.player.yaw + " / " + mc.player.pitch);
			}
		} catch (Throwable t) {
			AugustusMod.LOGGER.error("Recalage de la rotation", t);
		}
	}
}
