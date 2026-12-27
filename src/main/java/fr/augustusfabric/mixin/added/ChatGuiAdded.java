package fr.augustusfabric.mixin.added;

import java.util.List;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46155730;
import net.minecraft.unmapped.C_51094326;
import net.minecraft.unmapped.C_76333330;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_40996800.C_42934102;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;

@Mixin(C_51094326.class)
public abstract class ChatGuiAdded extends C_51094326 {
   @Shadow @Final private static org.apache.logging.log4j.Logger f_19903692;
   protected ChatGuiAdded() {
      super((net.minecraft.client.Minecraft)null);
   }

   @Shadow private int f_01826520;
   @Shadow private boolean f_37008119;
   @Shadow @Final private net.minecraft.client.Minecraft f_38089671;
   @Shadow @Final private java.util.List f_59243976;
   @Shadow @Final private java.util.List f_78710720;
   @Shadow @Final private java.util.List f_88224172;
   @Shadow protected abstract void m_83194020(net.minecraft.unmapped.C_95231345 value, int n, int n2, boolean flag);

   public void drawChatBackground(boolean flag, int n, float f, int n2, int n3, int n4) {
      int n5 = -1;
      byte b = 0;
      int n6 = 0;
      int n7 = 0;
      int n8 = 0;

      for (int i = 0; i + this.f_01826520 < this.f_88224172.size() && i < n2; i++) {
         C_46155730 chatLine = (C_46155730)this.f_88224172.get(i + this.f_01826520);
         if (chatLine != null) {
            n5++;
            if (ClientManagers.moduleManager.antiStrike.shouldHideChat()
               && !chatLine.m_15183391().m_30058393().startsWith("§6[§9" + Augustus.getInstance().getName() + "§6] ")) {
               n5--;
            } else {
               int n9 = n - chatLine.m_65631873();
               if (n9 < 200 || flag) {
                  int n10;
                  if (flag) {
                     n10 = 255;
                  } else {
                     double d = n9 / 200.0;
                     d = 1.0 - d;
                     d *= 10.0;
                     d = C_45510667.m_07556073(d, 0.0, 1.0);
                     d *= d;
                     n10 = (int)(255.0 * d);
                  }

                  n10 = (int)(n10 * f);
                  if (n10 > 3) {
                     byte b2 = 0;
                     int n11 = -n5 * 9;
                     if (i == 0) {
                        b = b2;
                        n8 = n11;
                     }

                     n6 = b2 + n3 + 4;
                     n7 = n11 - 9;
                  }
               }
            }
         }
      }

      if (n6 != 0) {
         RenderUtil.drawRect(b, n7, n6, n8, n4);
      }
   }

   public void drawChatCustom(int n, boolean flag, boolean flag2, int n2) {
      if (this.f_38089671.f_58088711.f_29432737 != C_42934102.f_03841634) {
         int lineCount = this.m_81289727();
         int n3 = 0;
         int size = this.f_88224172.size();
         float f = this.f_38089671.f_58088711.f_86306521 * 0.9F + 0.1F;
         if (size > 0) {
            boolean flag3;
            if (this.m_96530659()) {
               flag3 = true;
            } else {
               flag3 = false;
            }

            float chatScale = this.m_22474860();
            int n4 = C_45510667.m_16134950(this.m_55446995() / chatScale);
            C_37925375.m_55305366();
            C_37925375.m_36201038(2.0F, 20.0F, 0.0F);
            C_37925375.m_77345436(chatScale, chatScale, 1.0F);
            if (flag2 && ClientManagers.moduleManager.chat.isToggled()) {
               BlurShadowManager.enableOneShotPass(
                  ClientManagers.moduleManager.chat.blurShadowSettings.isBlurActive(), ClientManagers.moduleManager.chat.blurShadowSettings.isShadowActive()
               );
               if (n2 == Integer.MIN_VALUE) {
                  n2 = 2130706432;
               }

               final int backgroundColor = n2;
               BlurShadowManager.submitRenderTask(false, arg_0 -> this.drawChatBlurMask(flag3, f, lineCount, n4, backgroundColor, arg_0));
            } else if (flag2) {
               this.drawChatBackground(flag3, this.f_38089671.ingameGUI.m_76131799(), f, lineCount, n4, 2130706432);
            }

            int n7 = -1;

            for (int i = 0; i + this.f_01826520 < this.f_88224172.size() && i < lineCount; i++) {
               C_46155730 chatLine = (C_46155730)this.f_88224172.get(i + this.f_01826520);
               if (chatLine != null) {
                  n7++;
                  if (ClientManagers.moduleManager.antiStrike.shouldHideChat()
                     && !chatLine.m_15183391().m_30058393().startsWith("§6[§9" + Augustus.getInstance().getName() + "§6] ")) {
                     n7--;
                  } else {
                     int n8 = n - chatLine.m_65631873();
                     if (n8 < 200 || flag3) {
                        int n9;
                        if (flag3) {
                           n9 = 255;
                        } else {
                           double d = n8 / 200.0;
                           d = 1.0 - d;
                           d *= 10.0;
                           d = C_45510667.m_07556073(d, 0.0, 1.0);
                           d *= d;
                           n9 = (int)(255.0 * d);
                        }

                        n3++;
                        n9 = (int)(n9 * f);
                        if (n9 > 3) {
                           int n10 = -n7 * 9;
                           String formattedText = chatLine.m_15183391().m_42269114();
                           C_37925375.m_94088189();
                           this.f_38089671.f_21497584.drawStringFiltered(formattedText, 0.0F, n10 - 8, 16777215 + (n9 << 24), flag, false, false);
                           C_37925375.m_34926523();
                           C_37925375.m_72824863();
                        }
                     }
                  }
               }
            }

            if (flag3) {
               int fontheight = this.f_38089671.f_21497584.f_30706543;
               C_37925375.m_36201038(-3.0F, 0.0F, 0.0F);
               int n11 = size * fontheight + size;
               int n12 = n3 * fontheight + n3;
               int n13 = this.f_01826520 * n12 / size;
               int n14 = n12 * n12 / n11;
               if (n11 != n12) {
                  int n15 = n13 > 0 ? 170 : 96;
                  int n16 = this.f_37008119 ? 13382451 : 3355562;
                  if (flag2) {
                     C_51094326.m_57734177(0, -n13, 2, -n13 - n14, n16 + (n15 << 24));
                     C_51094326.m_57734177(2, -n13, 1, -n13 - n14, 13421772 + (n15 << 24));
                  }
               }
            }

            C_37925375.m_23590488();
         } else {
            boolean flag4 = false;
         }
      }
   }

   public void augustus$patch$ChatGui$clear() {
      if (!ClientManagers.moduleManager.chat.isToggled() || !ClientManagers.moduleManager.chat.noChatLimit.getValue()) {
         this.f_88224172.clear();
         this.f_59243976.clear();
         this.f_78710720.clear();
      }
   }

   @Inject(method = "m_41669221()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$clear$0(CallbackInfo ci) {
      this.augustus$patch$ChatGui$clear();
      ci.cancel();
   }

   public void augustus$patch$ChatGui$addMessage(C_95231345 component, int n) {
      this.m_83194020(component, n, this.f_38089671.ingameGUI.m_76131799(), false);
      f_19903692.info("[CHAT] " + component.m_30058393());
   }

   @Inject(method = "m_21304075(Lnet/minecraft/unmapped/C_95231345;I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$addMessage$1(C_95231345 value, int n, CallbackInfo ci) {
      this.augustus$patch$ChatGui$addMessage(value, n);
      ci.cancel();
   }

   public void augustus$patch$ChatGui$addMessage(C_95231345 component, int n, int n2, boolean flag) {
      if (n != 0) {
         this.m_82969905(n);
      }

      List list = C_76333330.m_07783905(component, C_45510667.m_44742066(this.m_55446995() / this.m_22474860()), this.f_38089671.f_21497584, false, false);
      boolean chatOpen = this.m_96530659();

      for (C_95231345 component2 : (Iterable<C_95231345>)list) {
         if (chatOpen && this.f_01826520 > 0) {
            this.f_37008119 = true;
            this.m_43105399(1);
         }

         this.f_88224172.add(0, new C_46155730(n2, component2, n));
      }

      if (!ClientManagers.moduleManager.chat.isToggled() || !ClientManagers.moduleManager.chat.noChatLimit.getValue()) {
         while (this.f_88224172.size() > 100) {
            this.f_88224172.remove(this.f_88224172.size() - 1);
         }

         if (!flag) {
            this.f_59243976.add(0, new C_46155730(n2, component, n));

            while (this.f_59243976.size() > 100) {
               this.f_59243976.remove(this.f_59243976.size() - 1);
            }
         }
      }
   }

   @Inject(method = "m_83194020(Lnet/minecraft/unmapped/C_95231345;IIZ)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$addMessage$2(C_95231345 value, int n, int n2, boolean flag, CallbackInfo ci) {
      this.augustus$patch$ChatGui$addMessage(value, n, n2, flag);
      ci.cancel();
   }

   public void drawChatBlurMask(boolean flag4, float f, int lineCount, int n4, int n5, ShaderRenderPass shaderRenderPass) {
      this.drawChatBackground(flag4, this.f_38089671.ingameGUI.m_76131799(), f, lineCount, n4, ClientManagers.moduleManager.chat.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor((ShaderRenderPass)shaderRenderPass, (int)n5)));
   }

}
