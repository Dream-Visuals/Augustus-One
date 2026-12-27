package fr.augustusfabric.mixin.hook;

import net.minecraft.inventory.menu.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Container.putStacksInSlots patché : marque le menu comme rempli par le serveur. Stealer attend ce
 * drapeau avant de vider un coffre ; il n'était jamais mis à vrai dans le portage, donc Stealer ne prenait rien.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuReceivedHookMixin {
	@Inject(method = "setItems", at = @At("TAIL"), require = 0)
	private void augustus$received(net.minecraft.item.ItemStack[] stacks, CallbackInfo ci) {
		((InventoryMenu) (Object) this).receivedItems = true;
	}
}
