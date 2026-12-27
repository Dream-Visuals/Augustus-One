package fr.augustusfabric.mixin.hook;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import fr.augustusfabric.compat.XRayHook;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev/rdh/argentum/impl/render/terrain/compile/pipeline/FastBlockRenderer")
public abstract class ArgentumXRayMixin {
   @WrapOperation(
      method = "*",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/unmapped/C_81592558;m_28922194(Lnet/minecraft/unmapped/C_46108969;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_28786548;)Z"
      ),
      require = 0
   )
   private boolean augustus$xray(C_81592558 block, C_46108969 world, C_32594356 pos, C_28786548 face, Operation<Boolean> original) {
      Boolean forced = XRayHook.faceVisible(block, world, pos, face);
      return forced != null ? forced : (Boolean)original.call(new Object[]{block, world, pos, face});
   }
}
