package fr.augustusfabric.mixin.added;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23234924;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_23234924.class)
public abstract class OptionSliderWidgetAdded extends C_23234924 {
   protected OptionSliderWidgetAdded() {
      super((int)0, (int)0, (int)0, (net.minecraft.unmapped.C_76792751.C_92207510)null);
   }

   @Shadow private net.minecraft.unmapped.C_76792751.C_92207510 f_36304226;
   @Shadow private float f_96577240;
   @Shadow private boolean forceVanillaStyle;
   @Shadow public abstract int darkenColor(int n, double d);

   public void augustus$patch$OptionSliderWidget$renderBackground(Minecraft mc, int n, int n2) {
      if (super.f_59331544) {
         if (this.f_73479383) {
            this.f_96577240 = (float)(n - (super.f_99054304 + 4)) / (super.f_64784750 - 8);
            this.f_96577240 = C_45510667.m_08389758(this.f_96577240, 0.0F, 1.0F);
            float f = this.f_36304226.m_40677516(this.f_96577240);
            mc.f_58088711.m_87206674(this.f_36304226, f);
            this.f_96577240 = this.f_36304226.m_19047989(f);
            super.f_35112386 = mc.f_58088711.m_40348875(this.f_36304226);
         }

         if (!ClientManagers.moduleManager.invisMode.isToggled() && !this.forceVanillaStyle) {
            int n3 = super.f_99054304 + (int)(this.f_96577240 * (super.f_64784750 - 8));
            int yPosition2 = super.f_24716782;
            byte b = 8;
            byte b2 = 20;
            int n4 = this.darkenColor(Augustus.getInstance().getClientColor(), -0.3);
            if (ClientManagers.moduleManager.clientSettings.roundedButtons.getValue()) {
               RenderUtil.drawRoundedRect(
                  n3, yPosition2, n3 + b, yPosition2 + b2, (float)ClientManagers.moduleManager.clientSettings.roundFactor.getValue(), 1, new Color(n4)
               );
               C_37925375.m_94088189();
            } else {
               RenderUtil.drawRect(n3, yPosition2, n3 + b, yPosition2 + b2, n4);
            }
         } else {
            mc.m_65924382().m_69671809(C_23234924.f_57413165);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.m_66359748(super.f_99054304 + (int)(this.f_96577240 * (super.f_64784750 - 8)), super.f_24716782, 0, 66, 4, 20);
            this.m_66359748(super.f_99054304 + (int)(this.f_96577240 * (super.f_64784750 - 8)) + 4, super.f_24716782, 196, 66, 4, 20);
         }
      }
   }

   @Inject(method = "m_77395853(Lnet/minecraft/client/Minecraft;II)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderBackground$0(Minecraft mc, int n, int n2, CallbackInfo ci) {
      this.augustus$patch$OptionSliderWidget$renderBackground(mc, n, n2);
      ci.cancel();
   }
}
