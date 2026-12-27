package fr.augustusfabric.mixin.hook;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.unmapped.C_60600521;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_60600521.class)
public abstract class BuiltInResourcePackHookMixin {
   private static Set<String> augustus$namespaces;

   @Inject(method = "m_04072986", at = @At("RETURN"), cancellable = true)
   private void augustus$namespaces(CallbackInfoReturnable<Set<String>> cir) {
      if (augustus$namespaces == null) {
         augustus$namespaces = ImmutableSet.<String>builder().addAll(cir.getReturnValue()).add(new String[]{"augustus", "wdl"}).build();
      }

      cir.setReturnValue(augustus$namespaces);
   }
}
