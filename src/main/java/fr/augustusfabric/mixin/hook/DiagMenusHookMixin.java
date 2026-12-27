package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenInventoryMenuS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diagnostic seul (aucun effet sur le jeu) : menus ouverts/fermés par le serveur et contenu de l'inventaire. */
@Mixin(ClientPlayNetworkHandler.class)
public abstract class DiagMenusHookMixin {
	@Inject(method = "handleOpenInventoryMenu", at = @At("HEAD"), require = 0)
	private void augustus$diagOpen(OpenInventoryMenuS2CPacket p, CallbackInfo ci) {
		try {
			if (!Minecraft.getInstance().isOnSameThread()) return;
			DiagMenus.log("serveur ouvre le menu " + p.getMenuId() + " type=" + p.getMenuType() + " taille=" + p.getSize()
				+ " titre=" + (p.getDisplayName() == null ? "?" : p.getDisplayName().getString()));
		} catch (Throwable ignored) {
		}
	}

	@Inject(method = "handleOpenInventoryMenu", at = @At("TAIL"), require = 0)
	private void augustus$diagOpenTail(OpenInventoryMenuS2CPacket p, CallbackInfo ci) {
		try {
			Minecraft mc = Minecraft.getInstance();
			DiagMenus.log("après ouverture : écran=" + (mc.screen == null ? "aucun" : mc.screen.getClass().getSimpleName())
				+ " menu joueur=" + (mc.player == null || mc.player.menu == null ? "?" : mc.player.menu.networkId));
		} catch (Throwable ignored) {
		}
	}

	@Inject(method = "handleCloseInventoryMenu", at = @At("HEAD"), require = 0)
	private void augustus$diagClose(CloseInventoryMenuS2CPacket p, CallbackInfo ci) {
		try {
			if (Minecraft.getInstance().isOnSameThread()) DiagMenus.log("serveur ferme le menu");
		} catch (Throwable ignored) {
		}
	}

	@Inject(method = "handleInventoryMenuContent", at = @At("HEAD"), require = 0)
	private void augustus$diagContent(InventoryMenuContentS2CPacket p, CallbackInfo ci) {
		try {
			if (!Minecraft.getInstance().isOnSameThread()) return;
			int n = 0;
			ItemStack[] items = p.getItems();
			if (items != null) for (ItemStack s : items) if (s != null) n++;
			Minecraft mc = Minecraft.getInstance();
			DiagMenus.log("contenu reçu menu " + p.getMenuId() + " : " + n + " objets ; joueur=" + (mc.player == null ? "null" : Integer.toHexString(System.identityHashCode(mc.player))));
		} catch (Throwable ignored) {
		}
	}
}
