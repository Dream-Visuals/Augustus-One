package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GuiElementStatics;
import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.render.RenderUtil;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.animation.EasingType;
import net.augustus.utils.render.ColorUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_95503740;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_85125467.class)
public abstract class ButtonWidgetAdded extends C_85125467 {
   protected ButtonWidgetAdded() {
      super((int)0, (int)0, (int)0, (java.lang.String)null);
   }

   public boolean forceVanillaStyle;
   public AnimationUtil hoverColorAnimation;
   public AnimationUtil hoverScaleAnimation;

   public int darkenColor(int n, double d) {
      return RenderUtil.adjustColorBrightness(n, d);
   }

   public int interpolateHoverColor(int n, double d) {
      int n2 = this.darkenColor(n, d);
      float f = 1.0F - (float)this.hoverColorAnimation.getEasedProgress();
      int n3 = ColorUtil.interpolateChannel(f, ColorUtil.getRed(n), ColorUtil.getRed(n2));
      int n4 = ColorUtil.interpolateChannel(f, ColorUtil.getGreen(n), ColorUtil.getGreen(n2));
      int n5 = ColorUtil.interpolateChannel(f, ColorUtil.getBlue(n), ColorUtil.getBlue(n2));
      int n6 = ColorUtil.interpolateChannel(f, ColorUtil.getAlpha(n), ColorUtil.getAlpha(n2));
      return new Color(n3, n4, n5, n6).getRGB();
   }

   public void augustus$patch$ButtonWidget$render(Minecraft mc, int n, int n2) {
      if (this.f_59331544) {
         if (!ClientManagers.moduleManager.invisMode.isToggled() && !this.forceVanillaStyle) {
            C_23014920 fontRendererObj = mc.f_21497584;
            mc.m_65924382().m_69671809(C_85125467.f_57413165);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            boolean hovered2 = this.f_58008334;
            this.f_58008334 = n >= this.f_99054304
               && n2 >= this.f_24716782
               && n < this.f_99054304 + this.f_64784750
               && n2 < this.f_24716782 + this.f_00173992;
            if (hovered2 != this.f_58008334) {
               this.hoverScaleAnimation.start(100, EasingType.easeInSine, this.f_58008334 ? 1 : 0, false);
               this.hoverColorAnimation.start(100, EasingType.easeInSine, this.f_58008334 ? 1 : 0, false);
            }

            float f = this.f_64784750 / 2.0F;
            float f2 = this.f_00173992 / 2.0F;
            float f3 = this.f_99054304 + f;
            float f4 = this.f_24716782 + f2;
            GL11.glPushMatrix();
            float f5 = (float)(1.0 - this.hoverScaleAnimation.getEasedProgress() * 0.02F);
            GL11.glScaled(f5, f5, 1.0);
            f3 /= f5;
            f4 /= f5;
            C_37925375.m_94088189();
            C_37925375.m_55656894(770, 771, 1, 0);
            C_37925375.m_12614319(770, 771);
            if (ClientManagers.moduleManager.clientSettings.roundedButtons.getValue()) {
               RenderUtil.drawRoundedRect(
                  f3 - f,
                  f4 - f2,
                  f3 + f,
                  f4 + f2,
                  (float)ClientManagers.moduleManager.clientSettings.roundFactor.getValue(),
                  1,
                  new Color(this.interpolateHoverColor(Augustus.getInstance().getClientColor(), -0.15))
               );
               C_37925375.m_94088189();
            } else {
               RenderUtil.drawRect(
                  (double)(f3 - f),
                  (double)(f4 - f2),
                  (double)(f3 + f),
                  (double)(f4 + f2),
                  this.interpolateHoverColor(Augustus.getInstance().getClientColor(), -0.15)
               );
            }

            C_37925375.m_94088189();
            GL11.glPopMatrix();
            this.m_77395853(mc, n, n2);
            int n3 = 14737632;
            if (!this.f_89460239) {
               n3 = 10526880;
            } else if (this.f_58008334) {
               n3 = 16777120;
            }

            GuiElementStatics.drawCenteredString(
               fontRendererObj, this.f_35112386, this.f_99054304 + this.f_64784750 / 2, this.f_24716782 + (this.f_00173992 - 8) / 2, n3
            );
         } else {
            C_23014920 fontRendererObj2 = mc.f_21497584;
            mc.m_65924382().m_69671809(C_85125467.f_57413165);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            this.f_58008334 = n >= this.f_99054304
               && n2 >= this.f_24716782
               && n < this.f_99054304 + this.f_64784750
               && n2 < this.f_24716782 + this.f_00173992;
            int hoverState = this.m_12559000(this.f_58008334);
            C_37925375.m_94088189();
            C_37925375.m_55656894(770, 771, 1, 0);
            C_37925375.m_12614319(770, 771);
            this.m_66359748(this.f_99054304, this.f_24716782, 0, 46 + hoverState * 20, this.f_64784750 / 2, this.f_00173992);
            this.m_66359748(
               this.f_99054304 + this.f_64784750 / 2,
               this.f_24716782,
               200 - this.f_64784750 / 2,
               46 + hoverState * 20,
               this.f_64784750 / 2,
               this.f_00173992
            );
            this.m_77395853(mc, n, n2);
            int n4 = 14737632;
            if (!this.f_89460239) {
               n4 = 10526880;
            } else if (this.f_58008334) {
               n4 = 16777120;
            }

            GuiElementStatics.drawCenteredString(
               fontRendererObj2, this.f_35112386, this.f_99054304 + this.f_64784750 / 2, this.f_24716782 + (this.f_00173992 - 8) / 2, n4
            );
         }
      }
   }

   @Inject(method = "m_43811351(Lnet/minecraft/client/Minecraft;II)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(Minecraft mc, int n, int n2, CallbackInfo ci) {
      this.augustus$patch$ButtonWidget$render(mc, n, n2);
      ci.cancel();
   }

   public void augustus$patch$ButtonWidget$playClickSound(C_95503740 soundHandler) {
      ClientSettings.playButtonClickSound();
   }

   @Inject(method = "m_33490682(Lnet/minecraft/unmapped/C_95503740;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$playClickSound$1(C_95503740 value, CallbackInfo ci) {
      this.augustus$patch$ButtonWidget$playClickSound(value);
      ci.cancel();
   }

   @Inject(method = "<init>*", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFieldsAll(CallbackInfo ci) {
      this.hoverScaleAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
      this.hoverColorAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
   }
}
