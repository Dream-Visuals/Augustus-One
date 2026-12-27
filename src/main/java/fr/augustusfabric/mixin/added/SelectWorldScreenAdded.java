package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GuiElementStatics;
import net.augustus.modules.misc.ClientSettings;
import net.minecraft.unmapped.C_43588014;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_43588014.class)
public abstract class SelectWorldScreenAdded extends C_43588014 {
   protected SelectWorldScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null);
   }

   @Shadow private net.minecraft.unmapped.C_43588014.C_96230020 f_79922073;

   public void augustus$patch$SelectWorldScreen$render(int mouseX, int mouseY, float partialTicks) {
      this.f_79922073.m_60498464(mouseX, mouseY, partialTicks);
      GuiElementStatics.drawCenteredString(super.f_11884601, this.f_80217871, super.f_05230747 / 2, 20, 16777215);
      super.m_93956703(mouseX, mouseY, partialTicks);
      ClientSettings.renderMainMenuAccountInfo();
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$SelectWorldScreen$render(n, n2, f);
      ci.cancel();
   }
}
