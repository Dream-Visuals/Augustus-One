package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.optifine.CustomLoadingScreen;
import fr.augustusfabric.compat.optifine.CustomLoadingScreens;
import net.augustus.Augustus;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.utils.render.GlStateSaver;
import net.augustus.utils.render.ResizableFramebuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_62408525;
import net.minecraft.unmapped.C_76962284;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_62408525.class)
public abstract class ProgressRendererAdded extends C_62408525 {
   protected ProgressRendererAdded() {
      super((net.minecraft.client.Minecraft)null);
   }

   @Shadow private java.lang.String f_07914042;
   @Shadow private long f_52653165;
   @Shadow private net.minecraft.client.Minecraft f_70768807;
   @Shadow private boolean f_87151968;
   @Shadow private java.lang.String f_88418599;

   public ResizableFramebuffer framebuffer;
   public GlStateSaver glStateSaver;

   public void augustus$patch$ProgressRenderer$progressStagePercentage(int n) {
      if (!this.f_70768807.f_07565246) {
         if (!this.f_87151968) {
            throw new C_76962284();
         }
      } else {
         long systemTime2 = Minecraft.m_55160953();
         if (systemTime2 - this.f_52653165 >= 100L) {
            this.f_52653165 = systemTime2;
            C_43718703 sr = new C_43718703(this.f_70768807);
            int scaleFactor = sr.m_51467571();
            int scaledWidth = sr.m_39119333();
            int scaledHeight = sr.m_16103615();
            if (C_16155876.m_16091954()) {
               this.framebuffer.m_28431709();
            } else {
               C_37925375.m_10221654(256);
            }

            this.framebuffer.m_33031986(false);
            C_37925375.m_76931806(5889);
            C_37925375.m_89802155();
            C_37925375.m_80062613(0.0, sr.m_31221441(), sr.m_98453558(), 0.0, 100.0, 300.0);
            C_37925375.m_76931806(5888);
            C_37925375.m_89802155();
            C_37925375.m_36201038(0.0F, 0.0F, -200.0F);
            if (!C_16155876.m_16091954()) {
               C_37925375.m_10221654(16640);
            }

            C_96603444 instance = C_96603444.m_23865043();
            C_93396801 worldRenderer = instance.m_74061400();
            ClientSettings augustusServer = Augustus.getInstance().getModuleManager().clientSettings;
            if (augustusServer.isToggled() && augustusServer.customBackground.getValue()) {
               this.glStateSaver.setCull(false);
               this.glStateSaver.setTexture2D(true);
               this.glStateSaver.setBlend(false);
               Augustus.getInstance().getBackgroundShaderManager().getCurrentShader().render(1800.0F);
               this.glStateSaver.restoreCull();
               this.glStateSaver.restoreTexture2D();
               this.glStateSaver.restoreBlend();
            } else {
               CustomLoadingScreen customLoadingScreen = CustomLoadingScreens.getCustomLoadingScreen();
               if (customLoadingScreen != null) {
                  customLoadingScreen.drawBackground(sr.m_39119333(), sr.m_16103615());
               } else {
                  this.f_70768807.m_65924382().m_69671809(C_29058632.f_57894672);
                  float f2 = 32.0F;
                  worldRenderer.m_90389466(7, C_90362304.f_70949019);
                  worldRenderer.m_07150154(0.0, scaledHeight, 0.0).m_37170459(0.0, scaledHeight / f2).m_78017585(64, 64, 64, 255).m_27858740();
                  worldRenderer.m_07150154(scaledWidth, scaledHeight, 0.0)
                     .m_37170459(scaledWidth / f2, scaledHeight / f2)
                     .m_78017585(64, 64, 64, 255)
                     .m_27858740();
                  worldRenderer.m_07150154(scaledWidth, 0.0, 0.0).m_37170459(scaledWidth / f2, 0.0).m_78017585(64, 64, 64, 255).m_27858740();
                  worldRenderer.m_07150154(0.0, 0.0, 0.0).m_37170459(0.0, 0.0).m_78017585(64, 64, 64, 255).m_27858740();
                  instance.m_70070273();
               }
            }

            if (n >= 0) {
               byte b = 100;
               byte b2 = 2;
               int n2 = scaledWidth / 2 - b / 2;
               int n3 = scaledHeight / 2 + 16;
               C_37925375.m_52015173();
               worldRenderer.m_90389466(7, C_90362304.f_58409821);
               worldRenderer.m_07150154(n2, n3, 0.0).m_78017585(128, 128, 128, 255).m_27858740();
               worldRenderer.m_07150154(n2, n3 + b2, 0.0).m_78017585(128, 128, 128, 255).m_27858740();
               worldRenderer.m_07150154(n2 + b, n3 + b2, 0.0).m_78017585(128, 128, 128, 255).m_27858740();
               worldRenderer.m_07150154(n2 + b, n3, 0.0).m_78017585(128, 128, 128, 255).m_27858740();
               worldRenderer.m_07150154(n2, n3, 0.0).m_78017585(128, 255, 128, 255).m_27858740();
               worldRenderer.m_07150154(n2, n3 + b2, 0.0).m_78017585(128, 255, 128, 255).m_27858740();
               worldRenderer.m_07150154(n2 + n, n3 + b2, 0.0).m_78017585(128, 255, 128, 255).m_27858740();
               worldRenderer.m_07150154(n2 + n, n3, 0.0).m_78017585(128, 255, 128, 255).m_27858740();
               instance.m_70070273();
               C_37925375.m_33736929();
            }

            C_37925375.m_94088189();
            C_37925375.m_55656894(770, 771, 1, 0);
            this.f_70768807
               .f_21497584
               .m_27673420(this.f_88418599, (scaledWidth - this.f_70768807.f_21497584.m_09235706(this.f_88418599)) / 2, scaledHeight / 2 - 4 - 16, 16777215);
            this.f_70768807
               .f_21497584
               .m_27673420(this.f_07914042, (scaledWidth - this.f_70768807.f_21497584.m_09235706(this.f_07914042)) / 2, scaledHeight / 2 - 4 + 8, 16777215);
            this.framebuffer.m_15841644();
            if (C_16155876.m_16091954()) {
               this.framebuffer.m_00265154(scaledWidth * scaleFactor, scaledHeight * scaleFactor);
            }

            this.f_70768807.m_66101954();

            try {
               Thread.yield();
            } catch (Exception e) {
            }
         }
      }
   }

   @Inject(method = "m_97310843(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$progressStagePercentage$0(int n, CallbackInfo ci) {
      this.augustus$patch$ProgressRenderer$progressStagePercentage(n);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/client/Minecraft;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(Minecraft mc, CallbackInfo ci) {
      this.glStateSaver = GlStateSaver.create();
      this.framebuffer = null;
      this.framebuffer = new ResizableFramebuffer(mc.f_31800787, mc.f_74192110, false);
   }
}
