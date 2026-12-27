package fr.augustusfabric.mixin.added;

import net.augustus.Augustus;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89915781;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_89915781.class)
public abstract class CobwebBlockAdded extends C_89915781 {
   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      return null;
   }

   public void augustus$patch$CobwebBlock$onEntityCollision(C_64041439 world, C_32594356 pos, C_15815210 state, C_42232651 entity) {
      if (!Augustus.getInstance().getModuleManager().noWeb.isToggled()
         || !Augustus.getInstance().getModuleManager().noWeb.modes.getSelectedValue().equals("Ignore")) {
         entity.m_93037320();
      }
   }

   @Inject(
      method = "m_36335635(Lnet/minecraft/unmapped/C_64041439;Lnet/minecraft/unmapped/C_32594356;Lnet/minecraft/unmapped/C_15815210;Lnet/minecraft/unmapped/C_42232651;)V",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$onEntityCollision$0(C_64041439 value, C_32594356 value2, C_15815210 value3, C_42232651 value4, CallbackInfo ci) {
      this.augustus$patch$CobwebBlock$onEntityCollision(value, value2, value3, value4);
      ci.cancel();
   }
}
