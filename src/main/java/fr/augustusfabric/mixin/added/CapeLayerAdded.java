package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GlStateManagerStatics;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.render.WaveyCapeRenderer;
import net.augustus.render.cape.WaveyCapeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_86719536;
import net.minecraft.unmapped.C_88812351;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_86719536.class)
public abstract class CapeLayerAdded extends C_86719536 {
   protected CapeLayerAdded() {
      super((net.minecraft.unmapped.C_34859172)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_34859172 f_61519959;

   public WaveyCapeRenderer waveyCapeRenderer;

   public void augustus$patch$CapeLayer$render(C_23527099 clientPlayer, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (!ClientManagers.moduleManager.child.isToggled() || !ClientManagers.moduleManager.child.removeCapes.getValue()) {
         boolean flag = clientPlayer.m_98997855().equals(Minecraft.m_20213497().f_28396371.m_98997855()) && ClientManagers.moduleManager.customCape.isToggled();
         if (clientPlayer.m_51730379()
            && !clientPlayer.m_69151229()
            && (clientPlayer.m_05104748(C_88812351.f_22798232) && clientPlayer.m_73214921() != null || flag)) {
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            if (flag) {
               try {
                  if (ClientManagers.moduleManager.customCape.type.getSelectedValue().equals("LabyMod")) {
                     String selectedValue = ClientManagers.moduleManager.customCape.labyModCapes.getSelectedValue();
                     int n = (Integer)ClientManagers.moduleManager.customCape.customCapeTextures.get(selectedValue);
                     if (n == 0) {
                        return;
                     }

                     C_37925375.m_20466433(n);
                  } else {
                     C_22168528 location = (C_22168528)ClientManagers.moduleManager
                        .customCape
                        .mojangCapeResources
                        .get(ClientManagers.moduleManager.customCape.mojangCapes.getSelectedValue());
                     if (location == null) {
                        return;
                     }

                     this.f_61519959.m_60765443(location);
                  }
               } catch (Exception e) {
                  return;
               }
            } else {
               C_22168528 locationCape = clientPlayer.m_73214921();
               this.f_61519959.m_60765443(locationCape);
            }

            C_37925375.m_55305366();
            C_37925375.m_36201038(0.0F, 0.0F, 0.125F);
            double d = clientPlayer.f_99890177
               + (clientPlayer.f_22466577 - clientPlayer.f_99890177) * f3
               - (clientPlayer.f_59999765 + (clientPlayer.f_78826675 - clientPlayer.f_59999765) * f3);
            double d2 = clientPlayer.f_62909408
               + (clientPlayer.f_60272612 - clientPlayer.f_62909408) * f3
               - (clientPlayer.f_90348373 + (clientPlayer.f_31030949 - clientPlayer.f_90348373) * f3);
            double d3 = clientPlayer.f_49011524
               + (clientPlayer.f_22361063 - clientPlayer.f_49011524) * f3
               - (clientPlayer.f_88346412 + (clientPlayer.f_97691941 - clientPlayer.f_88346412) * f3);
            float f8 = clientPlayer.f_14416847 + (clientPlayer.f_21972499 - clientPlayer.f_14416847) * f3;
            double d4 = C_45510667.m_61414107(f8 * (float) Math.PI / 180.0F);
            double d5 = -C_45510667.m_64246150(f8 * (float) Math.PI / 180.0F);
            float f9 = (float)d2 * 10.0F;
            f9 = C_45510667.m_08389758(f9, -6.0F, 32.0F);
            float f10 = (float)(d * d4 + d3 * d5) * 100.0F;
            float f11 = (float)(d * d5 - d3 * d4) * 100.0F;
            if (f10 < 0.0F) {
               f10 = 0.0F;
            }

            if (f10 > 165.0F) {
               f10 = 165.0F;
            }

            if (f9 < -5.0F) {
               f9 = -5.0F;
            }

            float f12 = clientPlayer.f_50213638 + (clientPlayer.f_03780072 - clientPlayer.f_50213638) * f3;
            f9 += C_45510667.m_61414107((clientPlayer.f_47980428 + (clientPlayer.f_37851489 - clientPlayer.f_47980428) * f3) * 6.0F) * 32.0F * f12;
            if (clientPlayer.m_40164672()) {
               f9 += 25.0F;
               C_37925375.m_36201038(0.0F, 0.142F, -0.0178F);
            }

            if (flag && Augustus.getInstance().getModuleManager().customCape.capePhysics.getValue()) {
               if (this.waveyCapeRenderer == null) {
                  this.waveyCapeRenderer = new WaveyCapeRenderer(this.f_61519959, this.f_61519959.getPlayerModel());
               }

               WaveyCapeConfig waveyCapeConfig = ClientManagers.moduleManager.customCape.getWaveyCapeConfig();
               boolean isLightingEnabled = GlStateManagerStatics.isLightingEnabled();
               C_37925375.m_04437956();
               C_37925375.m_36201038(0.0F, 0.0F, -0.125F);
               this.waveyCapeRenderer.renderCape(clientPlayer, f3, waveyCapeConfig);
               if (isLightingEnabled) {
                  C_37925375.m_58735801();
               }
            } else {
               C_37925375.m_51248307(6.0F + f10 / 2.0F + f9, 1.0F, 0.0F, 0.0F);
               C_37925375.m_51248307(f11 / 2.0F, 0.0F, 0.0F, 1.0F);
               C_37925375.m_51248307(-f11 / 2.0F, 0.0F, 1.0F, 0.0F);
               C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
               this.f_61519959.getPlayerModel().m_43700146(0.0625F);
            }

            C_37925375.m_23590488();
         }
      }
   }

   @Inject(method = "m_07196902(Lnet/minecraft/unmapped/C_23527099;FFFFFFF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(
      C_23527099 value, float f, float f2, float f3, float f4, float f5, float f6, float f7, CallbackInfo ci
   ) {
      this.augustus$patch$CapeLayer$render(value, f, f2, f3, f4, f5, f6, f7);
      ci.cancel();
   }
}
