package fr.augustusfabric.mixin.hook;

import net.minecraft.entity.living.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * EntityPlayer.updateEntityActionState patché : rotationPitchHead (pitch de la tête que le rendu d'Augustus
 * utilise) suit le pitch. Sans ça les têtes restaient à l'horizontale en troisième personne.
 */
@Mixin(PlayerEntity.class)
public abstract class PlayerHeadHookMixin {
	@Inject(method = "serverTickAi", at = @At("TAIL"), require = 0)
	private void augustus$headPitch(CallbackInfo ci) {
		PlayerEntity p = (PlayerEntity) (Object) this;
		p.rotationPitchHead = p.pitch;
	}
}
