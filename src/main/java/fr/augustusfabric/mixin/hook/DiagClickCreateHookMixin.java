package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Diagnostic seul : création d'un clic droit sur bloc (avec la pile d'appels). */
@Mixin(PlayerUseC2SPacket.class)
public abstract class DiagClickCreateHookMixin {
	@Inject(method = "<init>(Lnet/minecraft/util/math/BlockPos;ILnet/minecraft/item/ItemStack;FFF)V", at = @At("RETURN"), require = 0)
	private void augustus$diagCreate(BlockPos pos, int face, ItemStack stack, float x, float y, float z, CallbackInfo ci) {
		if (face != 255) DiagMenus.logWithStack("création clic droit bloc " + pos + " face=" + face);
	}
}
