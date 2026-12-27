package fr.augustusfabric.mixin.added;

import net.augustus.Augustus;
import net.augustus.render.RenderUtil;
import net.augustus.ui.AugustusGuiScreen;
import net.augustus.utils.input.MouseInputUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_76575783;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.augustus.utils.render.ShaderRenderPass;

@Mixin(C_76575783.class)
public abstract class ListWidgetAdded extends C_76575783 {
   protected ListWidgetAdded() {
      super((net.minecraft.client.Minecraft)null, (int)0, (int)0, (int)0, (int)0, (int)0);
   }

   public void clickedHeader(int n, int n2) {
   }

   public void augustus$patch$ListWidget$handleMouse() {
      if (this.m_71837473(this.f_57370134)) {
         if (Mouse.getEventButton() == 0 && Mouse.getEventButtonState() && this.f_57370134 >= this.f_44335015 && this.f_57370134 <= this.f_46226834) {
            int n = (this.f_32805192 - this.m_77111189()) / 2;
            int n2 = (this.f_32805192 + this.m_77111189()) / 2;
            int n3 = this.f_57370134 - this.f_44335015 - this.f_89983388 + (int)this.f_41255119 - 4;
            int n4 = n3 / this.f_40190548;
            if (n4 < this.m_87897431() && this.f_15763193 >= n && this.f_15763193 <= n2 && n4 >= 0 && n3 >= 0) {
               this.m_07503748(n4, false, this.f_15763193, this.f_57370134);
               this.f_72107745 = n4;
            } else if (this.f_15763193 >= n && this.f_15763193 <= n2 && n3 < 0) {
               this.clickedHeader(this.f_15763193 - n, this.f_57370134 - this.f_44335015 + (int)this.f_41255119 - 4);
            }
         }

         if (!MouseInputUtil.isButtonDown(0) || !this.m_26666518()) {
            this.f_77022662 = -1;
         } else if (this.f_77022662 == -1) {
            boolean flag = true;
            if (this.f_57370134 >= this.f_44335015 && this.f_57370134 <= this.f_46226834) {
               int n5 = (this.f_32805192 - this.m_77111189()) / 2;
               int n6 = (this.f_32805192 + this.m_77111189()) / 2;
               int n7 = this.f_57370134 - this.f_44335015 - this.f_89983388 + (int)this.f_41255119 - 4;
               int n8 = n7 / this.f_40190548;
               if (n8 < this.m_87897431() && this.f_15763193 >= n5 && this.f_15763193 <= n6 && n8 >= 0 && n7 >= 0) {
                  this.m_07503748(n8, n8 == this.f_72107745 && Minecraft.m_55160953() - this.f_29068797 < 250L, this.f_15763193, this.f_57370134);
                  this.f_72107745 = n8;
                  this.f_29068797 = Minecraft.m_55160953();
               } else if (this.f_15763193 >= n5 && this.f_15763193 <= n6 && n7 < 0) {
                  this.clickedHeader(this.f_15763193 - n5, this.f_57370134 - this.f_44335015 + (int)this.f_41255119 - 4);
                  flag = false;
               }

               int scrollBarX = this.m_11670522();
               int n9 = scrollBarX + 6;
               if (this.f_15763193 >= scrollBarX && this.f_15763193 <= n9) {
                  this.f_00565913 = -1.0F;
                  int maxScroll = this.m_40548658();
                  if (maxScroll < 1) {
                     maxScroll = 1;
                  }

                  int n10 = (int)((float)((this.f_46226834 - this.f_44335015) * (this.f_46226834 - this.f_44335015)) / this.m_40144889());
                  n10 = C_45510667.m_42950628(n10, 32, this.f_46226834 - this.f_44335015 - 8);
                  this.f_00565913 = this.f_00565913 / ((float)(this.f_46226834 - this.f_44335015 - n10) / maxScroll);
               } else {
                  this.f_00565913 = 1.0F;
               }

               if (flag) {
                  this.f_77022662 = this.f_57370134;
               } else {
                  this.f_77022662 = -2;
               }
            } else {
               this.f_77022662 = -2;
            }
         } else if (this.f_77022662 >= 0) {
            this.f_41255119 = this.f_41255119 - (this.f_57370134 - this.f_77022662) * this.f_00565913;
            this.f_77022662 = this.f_57370134;
         }

         int eventDWheel = Mouse.getEventDWheel();
         if (eventDWheel != 0) {
            if (eventDWheel > 0) {
               eventDWheel = -1;
            } else if (eventDWheel < 0) {
               eventDWheel = 1;
            }

            this.f_41255119 = this.f_41255119 + eventDWheel * this.f_40190548 / 2;
         }
      }
   }

   @Inject(method = "m_97643239()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleMouse$0(CallbackInfo ci) {
      this.augustus$patch$ListWidget$handleMouse();
      ci.cancel();
   }

   public void augustus$patch$ListWidget$render(int mouseX2, int mouseY2, float partialTicks) {
      if (this.f_13423962) {
         if (Minecraft.m_20213497().f_70816363 instanceof C_84978437) {
            RenderUtil.drawRect(
               this.f_75523779 + (this.f_32805192 / 2 - this.m_77111189() / 2) - 2,
               0,
               this.f_75523779 + this.f_32805192 / 2 + this.m_77111189() / 2 + 2,
               this.f_41056205,
               Integer.MIN_VALUE
            );
         }

         this.f_15763193 = mouseX2;
         this.f_57370134 = mouseY2;
         this.m_73025081();
         int scrollBarX = this.m_11670522();
         int n3 = scrollBarX + 6;
         this.m_54436362();
         C_37925375.m_04437956();
         C_37925375.m_31619385();
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         float f = 32.0F;
         if (this.f_42297045.f_92501186) {
            worldRenderer.m_90389466(7, C_90362304.f_70949019);
            worldRenderer.m_07150154(this.f_75523779, this.f_46226834, 0.0)
               .m_37170459(this.f_75523779 / f, (this.f_46226834 + (int)this.f_41255119) / f)
               .m_78017585(32, 32, 32, 255)
               .m_27858740();
            worldRenderer.m_07150154(this.f_07002451, this.f_46226834, 0.0)
               .m_37170459(this.f_07002451 / f, (this.f_46226834 + (int)this.f_41255119) / f)
               .m_78017585(32, 32, 32, 255)
               .m_27858740();
            worldRenderer.m_07150154(this.f_07002451, this.f_44335015, 0.0)
               .m_37170459(this.f_07002451 / f, (this.f_44335015 + (int)this.f_41255119) / f)
               .m_78017585(32, 32, 32, 255)
               .m_27858740();
            worldRenderer.m_07150154(this.f_75523779, this.f_44335015, 0.0)
               .m_37170459(this.f_75523779 / f, (this.f_44335015 + (int)this.f_41255119) / f)
               .m_78017585(32, 32, 32, 255)
               .m_27858740();
            instance.m_70070273();
         }

         int n4 = this.f_75523779 + this.f_32805192 / 2 - this.m_77111189() / 2 + 2;
         int n5 = this.f_44335015 + 4 - (int)this.f_41255119;
         if (this.f_79744005) {
            this.m_32293131(n4, n5, instance);
         }

         AugustusGuiScreen.enableScissor(this.f_75523779, this.f_44335015, this.f_07002451, this.f_46226834);
         this.m_16182345(n4, n5, mouseX2, mouseY2);
         AugustusGuiScreen.disableScissor();
         C_37925375.m_21251773();
         byte b = 4;
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 0, 1);
         C_37925375.m_34926523();
         C_37925375.m_10475227(7425);
         C_37925375.m_52015173();
         worldRenderer.m_90389466(7, C_90362304.f_70949019);
         worldRenderer.m_07150154(this.f_75523779, this.f_44335015 + b, 0.0).m_37170459(0.0, 1.0).m_78017585(0, 0, 0, 0).m_27858740();
         worldRenderer.m_07150154(this.f_07002451, this.f_44335015 + b, 0.0).m_37170459(1.0, 1.0).m_78017585(0, 0, 0, 0).m_27858740();
         worldRenderer.m_07150154(this.f_07002451, this.f_44335015, 0.0).m_37170459(1.0, 0.0).m_78017585(0, 0, 0, 255).m_27858740();
         worldRenderer.m_07150154(this.f_75523779, this.f_44335015, 0.0).m_37170459(0.0, 0.0).m_78017585(0, 0, 0, 255).m_27858740();
         instance.m_70070273();
         worldRenderer.m_90389466(7, C_90362304.f_70949019);
         worldRenderer.m_07150154(this.f_75523779, this.f_46226834, 0.0).m_37170459(0.0, 1.0).m_78017585(0, 0, 0, 255).m_27858740();
         worldRenderer.m_07150154(this.f_07002451, this.f_46226834, 0.0).m_37170459(1.0, 1.0).m_78017585(0, 0, 0, 255).m_27858740();
         worldRenderer.m_07150154(this.f_07002451, this.f_46226834 - b, 0.0).m_37170459(1.0, 0.0).m_78017585(0, 0, 0, 0).m_27858740();
         worldRenderer.m_07150154(this.f_75523779, this.f_46226834 - b, 0.0).m_37170459(0.0, 0.0).m_78017585(0, 0, 0, 0).m_27858740();
         instance.m_70070273();
         int maxScroll = this.m_40548658();
         if (maxScroll > 0) {
            int n6 = (this.f_46226834 - this.f_44335015) * (this.f_46226834 - this.f_44335015) / this.m_40144889();
            n6 = C_45510667.m_42950628(n6, 32, this.f_46226834 - this.f_44335015 - 8);
            int n7 = (int)this.f_41255119 * (this.f_46226834 - this.f_44335015 - n6) / maxScroll + this.f_44335015;
            if (n7 < this.f_44335015) {
               n7 = this.f_44335015;
            }

            worldRenderer.m_90389466(7, C_90362304.f_70949019);
            worldRenderer.m_07150154(scrollBarX, this.f_46226834, 0.0).m_37170459(0.0, 1.0).m_78017585(0, 0, 0, 255).m_27858740();
            worldRenderer.m_07150154(n3, this.f_46226834, 0.0).m_37170459(1.0, 1.0).m_78017585(0, 0, 0, 255).m_27858740();
            worldRenderer.m_07150154(n3, this.f_44335015, 0.0).m_37170459(1.0, 0.0).m_78017585(0, 0, 0, 255).m_27858740();
            worldRenderer.m_07150154(scrollBarX, this.f_44335015, 0.0).m_37170459(0.0, 0.0).m_78017585(0, 0, 0, 255).m_27858740();
            instance.m_70070273();
            worldRenderer.m_90389466(7, C_90362304.f_70949019);
            worldRenderer.m_07150154(scrollBarX, n7 + n6, 0.0).m_37170459(0.0, 1.0).m_78017585(128, 128, 128, 255).m_27858740();
            worldRenderer.m_07150154(n3, n7 + n6, 0.0).m_37170459(1.0, 1.0).m_78017585(128, 128, 128, 255).m_27858740();
            worldRenderer.m_07150154(n3, n7, 0.0).m_37170459(1.0, 0.0).m_78017585(128, 128, 128, 255).m_27858740();
            worldRenderer.m_07150154(scrollBarX, n7, 0.0).m_37170459(0.0, 0.0).m_78017585(128, 128, 128, 255).m_27858740();
            instance.m_70070273();
            worldRenderer.m_90389466(7, C_90362304.f_70949019);
            worldRenderer.m_07150154(scrollBarX, n7 + n6 - 1, 0.0).m_37170459(0.0, 1.0).m_78017585(192, 192, 192, 255).m_27858740();
            worldRenderer.m_07150154(n3 - 1, n7 + n6 - 1, 0.0).m_37170459(1.0, 1.0).m_78017585(192, 192, 192, 255).m_27858740();
            worldRenderer.m_07150154(n3 - 1, n7, 0.0).m_37170459(1.0, 0.0).m_78017585(192, 192, 192, 255).m_27858740();
            worldRenderer.m_07150154(scrollBarX, n7, 0.0).m_37170459(0.0, 0.0).m_78017585(192, 192, 192, 255).m_27858740();
            instance.m_70070273();
         }

         BlurShadowManager.enableBlurOnce();
         BlurShadowManager.enableNormalPassOnce();
         BlurShadowManager.submitRenderTask(false, this::augustusLambda$drawScreen$0);
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 0, 1);
         C_37925375.m_34926523();
         C_37925375.m_10475227(7425);
         C_37925375.m_52015173();
         this.m_62145593(mouseX2, mouseY2);
         C_37925375.m_33736929();
         C_37925375.m_10475227(7424);
         C_37925375.m_65692258();
         C_37925375.m_72824863();
         BlurShadowManager.flushRenderQueues(new C_43718703(this.f_42297045), true);
         if (Augustus.getInstance().getModuleManager().notifications.isToggled()) {
            Augustus.getInstance().getModuleManager().notifications.renderNotifications(true);
         }
      }
   }

   @Inject(method = "m_60498464(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$1(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$ListWidget$render(n, n2, f);
      ci.cancel();
   }

   public void augustusLambda$drawScreen$0(ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawRect((int)this.f_75523779, (int)this.f_46226834, (int)this.f_07002451, (int)(this.f_46226834 + this.f_41056205), (int)Integer.MIN_VALUE);
      RenderUtil.drawRect((int)this.f_75523779, (int)0, (int)this.f_07002451, (int)this.f_44335015, (int)Integer.MIN_VALUE);
   }

}
