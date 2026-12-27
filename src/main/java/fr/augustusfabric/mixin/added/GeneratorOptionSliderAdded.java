package fr.augustusfabric.mixin.added;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_98399068;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_98399068.class)
public abstract class GeneratorOptionSliderAdded extends C_98399068 {
   protected GeneratorOptionSliderAdded() {
      super((net.minecraft.unmapped.C_63401380.C_46965160)null, (int)0, (int)0, (int)0, (java.lang.String)null, 0.0F, 0.0F, 0.0F, (net.minecraft.unmapped.C_98399068.C_71697550)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_63401380.C_46965160 f_02820657;
   @Shadow @Final private float f_46826759;
   @Shadow private float f_89841361;
   @Shadow @Final private float f_93904982;
   @Shadow private boolean forceVanillaStyle;
   @Shadow public abstract int darkenColor(int n, double d);
   @Shadow protected abstract java.lang.String m_71570838();

   public float getSliderValue() {
      return this.f_46826759 + (this.f_93904982 - this.f_46826759) * this.f_89841361;
   }

   public void setSliderValue(float f, boolean flag) {
      this.f_89841361 = (f - this.f_46826759) / (this.f_93904982 - this.f_46826759);
      super.f_35112386 = this.m_71570838();
      if (flag) {
         this.f_02820657.m_46743616(super.f_92999450, this.getSliderValue());
      }
   }

   public void augustus$patch$GeneratorOptionSlider$renderBackground(Minecraft mc, int n, int n2) {
      if (super.f_59331544) {
         if (this.f_19156849) {
            this.f_89841361 = (float)(n - (super.f_99054304 + 4)) / (super.f_64784750 - 8);
            if (this.f_89841361 < 0.0F) {
               this.f_89841361 = 0.0F;
            }

            if (this.f_89841361 > 1.0F) {
               this.f_89841361 = 1.0F;
            }

            super.f_35112386 = this.m_71570838();
            this.f_02820657.m_46743616(super.f_92999450, this.getSliderValue());
         }

         if (!ClientManagers.moduleManager.invisMode.isToggled() && !this.forceVanillaStyle) {
            int n3 = super.f_99054304 + (int)(this.f_89841361 * (super.f_64784750 - 8));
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
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.m_66359748(super.f_99054304 + (int)(this.f_89841361 * (super.f_64784750 - 8)), super.f_24716782, 0, 66, 4, 20);
            this.m_66359748(super.f_99054304 + (int)(this.f_89841361 * (super.f_64784750 - 8)) + 4, super.f_24716782, 196, 66, 4, 20);
         }
      }
   }

   @Inject(method = "m_77395853(Lnet/minecraft/client/Minecraft;II)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderBackground$0(Minecraft mc, int n, int n2, CallbackInfo ci) {
      this.augustus$patch$GeneratorOptionSlider$renderBackground(mc, n, n2);
      ci.cancel();
   }
}
