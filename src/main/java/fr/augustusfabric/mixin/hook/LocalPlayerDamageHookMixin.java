package fr.augustusfabric.mixin.hook;

import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** EntityPlayerSP.setPlayerSPHealth patché : un dégât reçu du serveur arme aussi clientHurtTime / unclampedHurtTime. */
@Mixin(LocalClientPlayerEntity.class)
public abstract class LocalPlayerDamageHookMixin {
	@Inject(method = "damageTo", at = @At(value = "FIELD", target = "Lnet/minecraft/client/entity/living/player/LocalClientPlayerEntity;damagedTimer:I", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER), require = 0)
	private void augustus$hurt(float f, CallbackInfo ci) {
		LocalClientPlayerEntity p = (LocalClientPlayerEntity) (Object) this;
		p.clientHurtTime = 10;
		p.unclampedHurtTime = 10;
	}
}
