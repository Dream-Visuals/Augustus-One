package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import net.augustus.ClientManagers;
import net.augustus.events.EventItemPos;
import net.augustus.events.listeners.ItemPosListener;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_51467731;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_75615713;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import net.minecraft.unmapped.C_83604618.C_68196853;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_35412243.class)
public abstract class ItemInHandRendererAdded extends C_35412243 {
   protected ItemInHandRendererAdded() {
      super((net.minecraft.client.Minecraft)null);
   }

   @Shadow private float f_46631024;
   @Shadow private float f_47136511;
   @Shadow private int f_76702004;
   @Shadow @Final private net.minecraft.client.Minecraft f_80252110;
   @Shadow private net.minecraft.unmapped.C_88708284 f_85016326;
   @Shadow protected abstract void m_06143837();
   @Shadow protected abstract void m_07123217(float f, float f2);
   @Shadow protected abstract void m_12661453(net.minecraft.unmapped.C_23527099 value);
   @Shadow protected abstract void m_13316765(net.minecraft.unmapped.C_57778754 value, float f);
   @Shadow protected abstract void m_52601890(float f, net.minecraft.unmapped.C_23527099 value);
   @Shadow protected abstract void m_54573750(net.minecraft.unmapped.C_23527099 value, float f, float f2);
   @Shadow protected abstract void m_58404882(net.minecraft.unmapped.C_23527099 value, float f);
   @Shadow protected abstract void m_75389124(net.minecraft.unmapped.C_23527099 value, float f, float f2, float f3);
   @Shadow protected abstract void m_98211779(float f);

   public void rotateAroundXAndY(float f, float f2) {
      C_37925375.m_55305366();
      C_37925375.m_51248307(f, 1.0F, 0.0F, 0.0F);
      C_37925375.m_51248307(f2, 0.0F, 1.0F, 0.0F);
      C_14999373.m_00064778();
      C_37925375.m_23590488();
   }

   public void augustus$patch$ItemInHandRenderer$applyFirstPersonTransform(float f, float f2) {
      if (ClientManagers.moduleManager.legacyAnimations.shouldPlayLegacySwing()) {
         C_37925375.m_77345436(0.85F, 0.85F, 0.85F);
         C_37925375.m_36201038(-0.078F, 0.003F, 0.05F);
      }

      if (ClientManagers.moduleManager.legacyAnimations.isLegacyItemHeldEnabled()) {
         C_37925375.m_36201038(0.56F, -0.52F, -0.71999997F);
         C_37925375.m_36201038(0.0F, f * -0.6F, 0.0F);
         C_37925375.m_51248307(50.0F, 0.0F, 1.0F, 0.0F);
      } else {
         C_37925375.m_36201038(0.56F, -0.52F, -0.71999997F);
         C_37925375.m_36201038(0.0F, f * -0.6F, 0.0F);
         C_37925375.m_51248307(45.0F, 0.0F, 1.0F, 0.0F);
      }

      float f3 = C_45510667.m_61414107(f2 * f2 * (float) Math.PI);
      float f4 = C_45510667.m_61414107(C_45510667.m_51290972(f2) * (float) Math.PI);
      C_37925375.m_51248307(f3 * -20.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(f4 * -20.0F, 0.0F, 0.0F, 1.0F);
      C_37925375.m_51248307(f4 * -80.0F, 1.0F, 0.0F, 0.0F);
      C_37925375.m_77345436(0.4F, 0.4F, 0.4F);
   }

   @Inject(method = "m_07123217(FF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$applyFirstPersonTransform$0(float f, float f2, CallbackInfo ci) {
      this.augustus$patch$ItemInHandRenderer$applyFirstPersonTransform(f, f2);
      ci.cancel();
   }

   public void augustus$patch$ItemInHandRenderer$applySwordBlocking() {
      if (ClientManagers.moduleManager.legacyAnimations.isLegacyItemHeldEnabled()) {
         C_37925375.m_36201038(-0.43F, 0.2F, 0.0F);
      } else {
         C_37925375.m_36201038(-0.5F, 0.2F, 0.0F);
      }

      C_37925375.m_51248307(30.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(-80.0F, 1.0F, 0.0F, 0.0F);
      C_37925375.m_51248307(60.0F, 0.0F, 1.0F, 0.0F);
   }

   @Inject(method = "m_06143837()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$applySwordBlocking$1(CallbackInfo ci) {
      this.augustus$patch$ItemInHandRenderer$applySwordBlocking();
      ci.cancel();
   }

   public void augustus$patch$ItemInHandRenderer$tick() {
      this.f_46631024 = this.f_47136511;
      C_57778754 thePlayer = this.f_80252110.f_28396371;
      SilentSlotManager.heldItemStack = this.f_80252110.f_28396371.f_67740326.m_89372629(SilentSlotManager.realHotbarSlot + 36).m_96527510();
      C_88708284 stack = SilentSlotManager.isSilentMode() ? SilentSlotManager.heldItemStack : thePlayer.f_29439708.m_27760697();
      boolean flag = false;
      if (this.f_85016326 != null && stack != null) {
         if (!this.f_85016326.m_31383625(stack)) {
            flag = true;
         }
      } else if (this.f_85016326 == null && stack == null) {
         flag = false;
      } else {
         flag = true;
      }

      float f = 0.4F;
      float f3 = C_45510667.m_08389758((flag ? 0.0F : 1.0F) - this.f_47136511, -f, f);
      this.f_47136511 += f3;
      if (this.f_47136511 < 0.1F) {
         this.f_85016326 = stack;
         this.f_76702004 = thePlayer.f_29439708.f_13682807;
         if (Config.isShaderPackLoaded()) {
            Shaders.setItemToRenderMain(stack);
         }

         this.f_85016326 = stack;
         this.f_76702004 = thePlayer.f_29439708.f_13682807;
      }
   }

   @Inject(method = "m_99321066()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tick$2(CallbackInfo ci) {
      this.augustus$patch$ItemInHandRenderer$tick();
      ci.cancel();
   }

   public void augustus$patch$ItemInHandRenderer$renderInFirstPerson(float f) {
      if (!Config.isShaderPackLoaded() || !Shaders.isSkipRenderHandMain()) {
         float f2 = 1.0F - (this.f_46631024 + (this.f_47136511 - this.f_46631024) * f);
         C_57778754 thePlayer = this.f_80252110.f_28396371;
         float swingProgress = thePlayer.m_73829618(f);
         float f3 = thePlayer.f_45219594 + (thePlayer.f_03549461 - thePlayer.f_45219594) * f;
         this.rotateAroundXAndY(f3, thePlayer.f_74900774 + (thePlayer.f_80130373 - thePlayer.f_74900774) * f);
         this.m_12661453(thePlayer);
         this.m_13316765(thePlayer, f);
         C_37925375.m_64123799();
         C_37925375.m_55305366();
         if (ClientManagers.moduleManager.customItemPos.isToggled() && ClientManagers.moduleManager.customItemPos.leftHand.getValue()) {
            C_37925375.m_55521633(-1.0, 1.0, 1.0);
            C_37925375.m_96682108();
         }

         if (this.f_85016326 != null) {
            EventItemPos event = ItemPosListener.onItemPos(0.0, 0.0, 0.0, 1.0, 0.0, 0.0, 0.0);
            boolean flag = thePlayer.m_91163182() > 0;
            C_88708284 currentEquippedItem = this.f_80252110.f_28396371.m_01577449();
            if (currentEquippedItem != null
               && ClientManagers.moduleManager.blockAnimation.isToggled()
               && ClientManagers.moduleManager.blockAnimation.fakeBlock.getValue()
               && (
                  !ClientManagers.moduleManager.blockAnimation.onlyWhileKillAura.getValue()
                     || ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
               )
               && swingProgress > 0.0F
               && currentEquippedItem.m_23235460() instanceof C_64104387) {
               flag = true;
            }

            C_37925375.m_89474766(event.getPosX(), event.getPosY(), event.getPosZ());
            if (this.f_85016326.m_23235460() instanceof C_75615713) {
               this.m_75389124(thePlayer, f3, f2, swingProgress);
            } else if (flag) {
               C_37925375.m_89474766(-event.getPosX(), -event.getPosY(), -event.getPosZ());
               C_37925375.m_89474766(-event.getBlockX(), -event.getBlockY(), -event.getBlockZ());
               C_51467731 itemUseAction = this.f_85016326.m_34822152();
               action:
               switch (itemUseAction) {
                  case f_52374715:
                     this.m_07123217(f2, 0.0F);
                     break;
                  case f_37063333:
                  case f_28682570:
                     this.m_58404882(thePlayer, f);
                     this.m_07123217(f2, 0.0F);
                     break;
                  case f_88008583:
                     if (ClientManagers.moduleManager.blockAnimation.isToggled()) {
                        C_37925375.m_89474766(0.0, ClientManagers.moduleManager.blockAnimation.height.getValue(), 0.0);
                     }

                     if (ClientManagers.moduleManager.blockAnimation.isToggled()) {
                        String str = ClientManagers.moduleManager.blockAnimation.blockAnimations.getSelectedValue();
                        switch (str) {
                           case "1.7":
                              this.m_07123217(f2, swingProgress);
                              this.m_06143837();
                              break action;
                           case "Wiggle":
                              this.m_07123217(f2 / 3.0F, 0.0F);
                              C_37925375.m_51248307(-C_45510667.m_61414107(C_45510667.m_51290972(swingProgress) * (float) Math.PI) * 45.0F, 2.09F, 0.0F, 0.0F);
                              this.m_06143837();
                              break action;
                           case "Minimalistic":
                              float f6 = C_45510667.m_61414107(C_45510667.m_51290972(swingProgress) * (float) Math.PI);
                              C_37925375.m_36201038(0.0F, 0.0F, -f6 / 5.0F);
                              this.m_07123217(f2 / 3.0F, 0.0F);
                              this.m_06143837();
                              break action;
                           case "Swong":
                              this.m_07123217(f2 / 3.0F, 0.0F);
                              float f7 = C_45510667.m_61414107((float)(C_45510667.m_51290972(swingProgress) * Math.PI));
                              GL11.glRotatef(-f7 * 80.0F / 5.0F, f7 / 3.0F, -0.0F, 9.0F);
                              GL11.glRotatef(-f7 * 40.0F, 8.0F, f7 / 9.0F, -0.1F);
                              this.m_06143837();
                              break action;
                           case "Jello":
                              float f8 = C_45510667.m_61414107(C_45510667.m_51290972(swingProgress) * (float) Math.PI);
                              this.m_07123217(f2 / 3.0F, 0.0F);
                              C_37925375.m_77345436(0.8F, 0.8F, 0.8F);
                              C_37925375.m_36201038(0.0F, 0.1F, 0.0F);
                              this.m_06143837();
                              C_37925375.m_51248307(f8 * 35.0F / 2.0F, 0.0F, 1.0F, 1.5F);
                              C_37925375.m_51248307(-f8 * 190.0F / 4.0F, 1.0F, 0.5F, 0.0F);
                              break action;
                           case "Exhibition":
                              this.m_07123217(f2 / 3.0F, 0.0F);
                              float f9 = C_45510667.m_61414107(C_45510667.m_51290972(swingProgress) * (float) Math.PI);
                              C_37925375.m_51248307(-f9 * 36.0F, 2.09F, 0.0F, 0.0F);
                              C_37925375.m_51248307(-f9 * 25.0F, 2.09F, 0.0F, 15.0F);
                              C_37925375.m_89474766(0.0, 0.3, 0.0);
                              this.m_06143837();
                              break action;
                           case "Forward":
                              this.m_07123217(f2 / 3.0F, 0.0F);
                              C_37925375.m_89474766(0.0, 0.3, 0.0);
                              float f10 = C_45510667.m_61414107(C_45510667.m_51290972(swingProgress) * (float) Math.PI);
                              C_37925375.m_51248307(-f10 * 36.0F, 2.09F, 0.0F, 0.0F);
                              C_37925375.m_51248307(-f10 * 25.0F, 2.09F, 0.0F, 15.0F);
                              C_37925375.m_51248307(-f10 * 16.0F, 12.09F, 3.0F, 0.0F);
                              C_37925375.m_51248307(5.0F, 0.0F, -2.0F, 12.0F);
                              this.m_06143837();
                              break action;
                           case "Jigsaw":
                              this.m_07123217(f2, swingProgress + f2);
                              this.m_06143837();
                              C_37925375.m_89474766(0.1, 0.0, 0.0);
                              break action;
                           case "Violence":
                              this.m_07123217(0.0F, swingProgress);
                              this.m_06143837();
                              C_37925375.m_36201038(-0.2F, 0.2F, -0.5F);
                           case "Sigma":
                              float f11 = C_45510667.m_61414107(swingProgress * swingProgress * (float) Math.PI);
                              this.m_07123217(f2 * 0.5F, 0.0F);
                              C_37925375.m_51248307(-f11 * 55.0F / 2.0F, -8.0F, -0.0F, 9.0F);
                              C_37925375.m_51248307(-f11 * 45.0F, 1.0F, f11 / 2.0F, -0.0F);
                              this.m_06143837();
                              GL11.glTranslated(1.2, 0.3, 0.5);
                              GL11.glTranslatef(-1.0F, -0.2F, 0.2F);
                              break action;
                           case "Exhibition2":
                              float f12 = C_45510667.m_61414107(C_45510667.m_51290972(swingProgress) * (float) Math.PI);
                              this.m_07123217(f2 / 2.5F, 0.0F);
                              GL11.glTranslatef(0.1F, 0.4F, -0.1F);
                              GL11.glRotated(-f12 * 20.0F, f12 / 2.0F, 0.0, 9.0);
                              GL11.glRotated(-f12 * 50.0F, 0.8F, f12 / 2.0F, 0.0);
                              this.m_06143837();
                              break action;
                           case "Spin":
                              this.m_07123217(f2, 0.0F);
                              this.m_06143837();
                              C_37925375.m_89474766(-0.2, 1.0, 0.5);
                              C_37925375.m_51248307(90.0F, 3.0F, 1.0F, 0.0F);
                              C_37925375.m_51248307((float)Math.toDegrees(System.currentTimeMillis() / 200.0 % (Math.PI * 2)), 1.0F, 0.0F, 1.0F);
                           default:
                              this.m_07123217(f2, 0.0F);
                              this.m_06143837();
                        }
                     } else {
                        this.m_07123217(f2, 0.0F);
                        this.m_06143837();
                     }
                     break;
                  case f_91029082:
                     this.m_07123217(f2, 0.0F);
                     this.m_52601890(f, thePlayer);
               }
            } else {
               this.m_98211779(ClientManagers.moduleManager.swingAnimation.isToggled() ? 0.0F : swingProgress);
               this.m_07123217(f2, swingProgress);
            }

            C_37925375.m_55521633(event.getScale(), event.getScale(), event.getScale());
            this.m_36303312(thePlayer, this.f_85016326, C_68196853.f_27076658);
         } else if (!thePlayer.m_69151229()) {
            this.m_54573750(thePlayer, f2, swingProgress);
         }

         C_37925375.m_23590488();
         C_37925375.m_73776498();
         C_14999373.m_94129982();
      }
   }

   @Inject(method = "m_03415899(F)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderInFirstPerson$3(float f, CallbackInfo ci) {
      this.augustus$patch$ItemInHandRenderer$renderInFirstPerson(f);
      ci.cancel();
   }

   public void augustus$patch$ItemInHandRenderer$renderOnFireEffect(float f) {
      if (!ClientManagers.moduleManager.customFireHeight.isToggled() || !ClientManagers.moduleManager.customFireHeight.removeFire.getValue()) {
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 0.9F);
         C_37925375.m_85656715(519);
         C_37925375.m_94091499(false);
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         float f2 = 1.0F;
         float f3 = ClientManagers.moduleManager.customFireHeight.isToggled()
            ? (float)ClientManagers.moduleManager.customFireHeight.fireHeight.getValue()
            : -0.3F;

         for (int i = 0; i < 2; i++) {
            C_37925375.m_55305366();
            C_74688326 atlasSprite = this.f_80252110.m_62864302().m_09307214("minecraft:blocks/fire_layer_1");
            this.f_80252110.m_65924382().m_69671809(C_83717615.f_81085627);
            float minU = atlasSprite.m_69911196();
            float maxU = atlasSprite.m_53884276();
            float minV = atlasSprite.m_77620165();
            float maxV = atlasSprite.m_50184343();
            float f4 = (0.0F - f2) / 2.0F;
            float f5 = f4 + f2;
            float f6 = 0.0F - f2 / 2.0F;
            float f7 = f6 + f2;
            float f8 = -0.5F;
            C_37925375.m_36201038(-(i * 2 - 1) * 0.24F, f3, 0.0F);
            C_37925375.m_51248307((i * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
            worldRenderer.m_90389466(7, C_90362304.f_42968381);
            worldRenderer.setSprite(atlasSprite);
            worldRenderer.m_07150154(f4, f6, f8).m_37170459(maxU, maxV).m_27858740();
            worldRenderer.m_07150154(f5, f6, f8).m_37170459(minU, maxV).m_27858740();
            worldRenderer.m_07150154(f5, f7, f8).m_37170459(minU, minV).m_27858740();
            worldRenderer.m_07150154(f4, f7, f8).m_37170459(maxU, minV).m_27858740();
            instance.m_70070273();
            C_37925375.m_23590488();
         }

         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_72824863();
         C_37925375.m_94091499(true);
         C_37925375.m_85656715(515);
      }
   }

   @Inject(method = "m_71594834(F)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderOnFireEffect$4(float f, CallbackInfo ci) {
      this.augustus$patch$ItemInHandRenderer$renderOnFireEffect(f);
      ci.cancel();
   }
}
