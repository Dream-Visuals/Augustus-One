package fr.augustusfabric.mixin.added;

import net.augustus.ClientManagers;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_51467731;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_88812351;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_34859172.class)
public abstract class PlayerRendererAdded extends C_34859172 {
   protected PlayerRendererAdded() {
      super((net.minecraft.unmapped.C_32232284)null);
   }

   @Shadow protected abstract void m_21812092(net.minecraft.unmapped.C_23527099 value);

   public void renderOffsetLivingLabel(C_42232651 entity, double d, double d2, double d3, String str, double d4, boolean flag) {
      this.renderOffsetLivingLabel2((C_23527099)entity, d, d2, d3, str, d4, flag);
   }

   public C_06682593 getPlayerModel() {
      return (C_06682593)this.m_90068197();
   }

   public void renderOffsetLivingLabel2(C_23527099 clientPlayer, double d, double d2, double d3, String str, double d4, boolean flag) {
      double d5;
      double d6;
      if (ClientManagers.moduleManager.nameTags.isToggled()) {
         if (ClientManagers.moduleManager.nameTags.showExtraServerNametag.getValue()) {
            d5 = ClientManagers.moduleManager.nameTags.maximumRenderDistance.getValue();
            d6 = d5 * d5;
         } else {
            d5 = -100.0;
            d6 = -100.0;
         }
      } else {
         d5 = 64.0;
         d6 = 100.0;
      }

      if (d4 < d6) {
         C_73166169 worldScoreboard = clientPlayer.m_73078432();
         C_30593188 objectiveInDisplaySlot = worldScoreboard.m_63794212(2);
         if (objectiveInDisplaySlot != null) {
            super.renderOffsetLivingLabel(
               clientPlayer,
               d,
               d2,
               d3,
               worldScoreboard.m_82461954(clientPlayer.m_98997855(), objectiveInDisplaySlot).m_68168285() + " " + objectiveInDisplaySlot.m_42112106(),
               d5,
               false
            );
            if (ClientManagers.moduleManager.nameTags.isToggled() && ClientManagers.moduleManager.nameTags.mode.getSelectedValue().equals("Custom")) {
               float renderPartialTicks2 = Minecraft.m_20213497().getTimer().f_09102819;
               double d7 = super.f_93698334.getRenderPosX()
                  - (clientPlayer.f_09368719 + (clientPlayer.f_78826675 - clientPlayer.f_09368719) * renderPartialTicks2);
               double d8 = super.f_93698334.getRenderPosY()
                  - (clientPlayer.f_93723721 + (clientPlayer.f_31030949 - clientPlayer.f_93723721) * renderPartialTicks2);
               double d9 = super.f_93698334.getRenderPosZ()
                  - (clientPlayer.f_84066837 + (clientPlayer.f_97691941 - clientPlayer.f_84066837) * renderPartialTicks2);
               double d10 = d7 * d7 + d8 * d8 + d9 * d9;
               float value = (float)ClientManagers.moduleManager.nameTags.scale.getValue();
               float f = (float)(0.016666668F * value + Math.sqrt(d10) / 850.0);
               float f2;
               if (ClientManagers.moduleManager.nameTags.customFontRenderer != null) {
                  f2 = ClientManagers.moduleManager.nameTags.customFontRenderer.getFontHeight();
               } else {
                  f2 = 9.5F;
               }

               d2 += (f2 + 0.5F) * f;
            } else if (ClientManagers.moduleManager.nameTags.isToggled() && ClientManagers.moduleManager.nameTags.mode.getSelectedValue().equals("Vanilla")) {
               float value2 = (float)ClientManagers.moduleManager.nameTags.scale.getValue();
               float f3 = 0.016666668F * value2;
               d2 += 9.5F * f3;
            } else {
               d2 += this.m_43404092().f_30706543 * 1.15F * 0.02666667F;
            }
         }
      }

      super.renderOffsetLivingLabel(clientPlayer, d, d2, d3, str, d4, true);
   }

   public void augustus$patch$PlayerRenderer$setModelStatus(C_23527099 clientPlayer) {
      C_06682593 playerModel = this.getPlayerModel();
      if (clientPlayer.m_13836848()) {
         playerModel.m_30104325(false);
         playerModel.f_82157217.f_44206281 = true;
         playerModel.f_30250628.f_44206281 = true;
      } else {
         C_88708284 stack = clientPlayer instanceof C_57778754 ? SilentSlotManager.heldItemStack : clientPlayer.f_29439708.m_27760697();
         playerModel.m_30104325(true);
         playerModel.f_30250628.f_44206281 = clientPlayer.m_05104748(C_88812351.f_90857227);
         playerModel.f_08571954.f_44206281 = clientPlayer.m_05104748(C_88812351.f_02891954);
         playerModel.f_35872832.f_44206281 = clientPlayer.m_05104748(C_88812351.f_13646127);
         playerModel.f_41496863.f_44206281 = clientPlayer.m_05104748(C_88812351.f_62305292);
         playerModel.f_22594474.f_44206281 = clientPlayer.m_05104748(C_88812351.f_02177208);
         playerModel.f_44236273.f_44206281 = clientPlayer.m_05104748(C_88812351.f_08744226);
         playerModel.f_42635055 = 0;
         playerModel.f_73607057 = false;
         playerModel.f_60604394 = clientPlayer.m_40164672();
         if (stack == null) {
            playerModel.f_91462512 = 0;
         } else {
            playerModel.f_91462512 = 1;
            if (clientPlayer.m_91163182() > 0) {
               C_51467731 itemUseAction = stack.m_34822152();
               if (itemUseAction == C_51467731.f_88008583) {
                  playerModel.f_91462512 = 3;
               } else if (itemUseAction == C_51467731.f_91029082) {
                  playerModel.f_73607057 = true;
               }
            }
         }
      }
   }

   @Inject(method = "m_21812092(Lnet/minecraft/unmapped/C_23527099;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setModelStatus$0(C_23527099 value, CallbackInfo ci) {
      this.augustus$patch$PlayerRenderer$setModelStatus(value);
      ci.cancel();
   }

   public void augustus$patch$PlayerRenderer$render(C_23527099 clientPlayer, double d, double d2, double d3, float f, float f2) {
      if (!clientPlayer.m_53361337() || super.f_93698334.f_95552023 == clientPlayer) {
         if (ClientManagers.moduleManager.brightPlayers.isToggled()) {
            C_37925375.m_04437956();
         }

         double d4 = d2;
         if (clientPlayer.m_40164672() && !(clientPlayer instanceof C_57778754)) {
            d4 = d2 - 0.125;
         }

         this.m_21812092(clientPlayer);
         this.m_91367739(clientPlayer, d, d4, d3, f, f2);
      }
   }

   @Inject(method = "m_69546567(Lnet/minecraft/unmapped/C_23527099;DDDFF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$1(C_23527099 value, double d, double d2, double d3, float f, float f2, CallbackInfo ci) {
      this.augustus$patch$PlayerRenderer$render(value, d, d2, d3, f, f2);
      ci.cancel();
   }
}
