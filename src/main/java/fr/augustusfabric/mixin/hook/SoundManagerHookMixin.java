package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.AugustusMod;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.client.sound.SoundList;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.resource.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * SoundHandler.onResourceManagerReload patché : enregistre les sons d'Augustus (clic de GUI, activation /
 * désactivation de module, alarme…). Sans ça : « Unable to play unknown soundEvent: augustus:sounds/… ».
 * L'original les rangeait dans une catégorie AUGUSTUS ajoutée à l'enum ; ici ils vont dans MASTER, car une
 * constante d'enum fabriquée ferait planter la table des volumes.
 */
@Mixin(SoundManager.class)
public abstract class SoundManagerHookMixin {
	@Shadow private void register(Identifier id, SoundList list) { }

	@Unique private static final String[][] AUGUSTUS_SOUNDS = {
		{"alarm"}, {"loginFailed"}, {"loginSuccessful"}, {"toggleSound"}, {"toggleSound2"}, {"welcome_to_augustus"},
		{"buttonClick"}, {"enable"}, {"halloweenToggleSound"}, {"jumpscare"}, {"disable"}, {"mlg/hitmarker"},
		{"knockknock"}, {"levelup"}, {"epsound"}
	};

	@Inject(method = "reload", at = @At("TAIL"), require = 0)
	private void augustus$registerSounds(ResourceManager manager, CallbackInfo ci) {
		int n = 0;
		for (String[] s : AUGUSTUS_SOUNDS) {
			try {
				SoundList list = new SoundList();
				list.setCategory(SoundCategory.MASTER);
				list.setReplacable(false);
				SoundList.Sound sound = new SoundList.Sound();
				sound.setName(s[0]);
				list.getSounds().add(sound);
				register(new Identifier("augustus", "sounds/" + s[0] + ".ogg"), list);
				n++;
			} catch (Throwable t) {
				AugustusMod.LOGGER.error("Son Augustus " + s[0], t);
			}
		}
		AugustusMod.LOGGER.info("Sons Augustus enregistrés : {}", n);
	}
}
