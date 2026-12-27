package fr.augustusfabric.mixin.hook;

import net.minecraft.entity.living.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * EntityLivingBase.onEntityUpdate / jump patchés : compteurs ajoutés par Augustus (clientHurtTime,
 * Ils étaient posés à 10 quand l'entité prend un coup, mais jamais décrémentés dans le portage :
 * les modules qui attendent la fin du hurtTime (KillAura, Velocity, AutoBlock…) restaient bloqués.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityTickHookMixin {
	@Inject(method = "baseTick", at = @At("HEAD"), require = 0)
	private void augustus$headPitch(CallbackInfo ci) {
		LivingEntity e = (LivingEntity) (Object) this;
		e.prevRotationPitchHead = e.rotationPitchHead;
	}

	@Inject(method = "baseTick", at = @At(value = "FIELD", target = "Lnet/minecraft/entity/living/LivingEntity;lastTilt:F", opcode = org.objectweb.asm.Opcodes.PUTFIELD, shift = At.Shift.AFTER), require = 0)
	private void augustus$hurtCounters(CallbackInfo ci) {
		LivingEntity e = (LivingEntity) (Object) this;
		e.prevHurtTime = e.damagedTimer;
		if (e.clientHurtTime > 0) e.clientHurtTime--;
		e.unclampedHurtTime--;
	}

	@Inject(method = "jump", at = @At("HEAD"), require = 0)
	private void augustus$jump(CallbackInfo ci) {
		((LivingEntity) (Object) this).ticksSinceJump = 0;
	}
}
