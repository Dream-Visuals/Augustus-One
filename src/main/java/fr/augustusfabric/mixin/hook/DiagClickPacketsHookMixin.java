package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diagnostic seul : paquets de clic (coffre, PNJ, coup) réellement écrits sur le réseau. */
@Mixin(PacketEncoder.class)
public abstract class DiagClickPacketsHookMixin {
	@Inject(method = "encode(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;Lio/netty/buffer/ByteBuf;)V", at = @At("HEAD"), require = 0)
	private void augustus$diagEncode(ChannelHandlerContext ctx, Packet packet, ByteBuf buf, CallbackInfo ci) {
		try {
			if (packet instanceof PlayerUseC2SPacket) {
				PlayerUseC2SPacket p = (PlayerUseC2SPacket) packet;
				if (p.getFace() != 255) DiagMenus.log("RÉSEAU envoie clic droit bloc " + p.getPos() + " face=" + p.getFace());
			} else if (packet instanceof PlayerInteractEntityC2SPacket) {
				DiagMenus.log("RÉSEAU envoie interaction entité " + ((PlayerInteractEntityC2SPacket) packet).getAction());
			}
		} catch (Throwable ignored) {
		}
	}
}
