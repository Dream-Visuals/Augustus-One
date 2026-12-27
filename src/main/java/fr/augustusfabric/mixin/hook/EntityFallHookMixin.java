package fr.augustusfabric.mixin.hook;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Entity patché : clientFallDistance (distance de chute côté client, que NoFall lit) suit fallDistance
 * aux mêmes endroits que dans l'original. Elle n'était jamais mise à jour dans le portage.
 */
@Mixin(Entity.class)
public abstract class EntityFallHookMixin {
	@Inject(method = "baseTick", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;fallDistance:F", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER), require = 0)
	private void augustus$lavaFall(CallbackInfo ci) {
		((Entity) (Object) this).clientFallDistance *= 0.5F;
	}

	@Inject(method = "checkFallDamage", at = @At("HEAD"), require = 0)
	private void augustus$fall(double dy, boolean onGround, Block block, BlockPos pos, CallbackInfo ci) {
		Entity e = (Entity) (Object) this;
		if (onGround) {
			if (e.clientFallDistance > 0.0F) e.clientFallDistance = 0.0F;
		} else if (dy < 0.0) {
			e.clientFallDistance = (float) (e.clientFallDistance - dy);
		}
	}

	@Inject(method = "checkWaterCollisions", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;fallDistance:F", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER), require = 0)
	private void augustus$waterFall(CallbackInfoReturnable<Boolean> cir) {
		((Entity) (Object) this).clientFallDistance = 0.0F;
	}

	@Inject(method = "onCobwebCollision", at = @At("TAIL"), require = 0)
	private void augustus$cobwebFall(CallbackInfo ci) {
		((Entity) (Object) this).clientFallDistance = 0.0F;
	}

	@Inject(method = "rideTick", at = @At("TAIL"), require = 0)
	private void augustus$rideFall(CallbackInfo ci) {
		((Entity) (Object) this).clientFallDistance = 0.0F;
	}
}
