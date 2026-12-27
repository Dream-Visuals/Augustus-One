package fr.augustusfabric.mixin.hook;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.client.resource.pack.BuiltInResourcePack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Domaines de ressources d'Augustus (DefaultResourcePack.defaultResourceDomains patché) :
 * « augustus » (sons, textures, cosmétiques) et « wdl », lus dans le jar du mod via le classpath.
 */
@Mixin(BuiltInResourcePack.class)
public abstract class BuiltInResourcePackHookMixin {
	private static Set<String> augustus$namespaces;

	@Inject(method = "getNamespaces", at = @At("RETURN"), cancellable = true)
	private void augustus$namespaces(CallbackInfoReturnable<Set<String>> cir) {
		if (augustus$namespaces == null) {
			augustus$namespaces = ImmutableSet.<String>builder().addAll(cir.getReturnValue()).add("augustus", "wdl").build();
		}
		cir.setReturnValue(augustus$namespaces);
	}
}
