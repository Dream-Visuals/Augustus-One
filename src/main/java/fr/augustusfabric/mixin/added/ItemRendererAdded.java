package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GLXStatics;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.CustomItems;
import fr.augustusfabric.compat.optifine.Shaders;
import fr.augustusfabric.compat.optifine.ShadersRender;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventItemGlint;
import net.augustus.events.listeners.ItemGlintListener;
import net.augustus.settings.options.BlurItemOption;
import net.augustus.settings.options.CustomGlintFakeEnchantOption;
import net.augustus.settings.options.ShadowItemOption;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.unmapped.C_04107818;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_17309128;
import net.minecraft.unmapped.C_28560296;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_53672520;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_76184537;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_84615110;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import net.minecraft.unmapped.C_98888256;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.augustus.utils.render.ShaderRenderPass;

@Mixin(C_84615110.class)
public abstract class ItemRendererAdded extends C_84615110 {
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_80690875;
   protected ItemRendererAdded() {
      super((net.minecraft.unmapped.C_82920792)null, (net.minecraft.unmapped.C_04107818)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_82920792 f_56177447;
   @Shadow protected abstract void m_31699015(net.minecraft.unmapped.C_41102159 value, int n, net.minecraft.unmapped.C_88708284 value2);
   @Shadow protected abstract void m_75474391(net.minecraft.unmapped.C_41102159 value, int n);

   public C_28560296 modelLocation;
   public boolean renderItemGui;
   public boolean renderModelEmissive;
   public boolean renderModelHasEmissive;

   public void renderEffect(C_41102159 bakedModel, C_88708284 stack) {
      if ((!Config.isCustomItems() || CustomItems.isUseGlint()) && (!Config.isShaderPackLoaded() || !Shaders.isShadowPass)) {
         EventItemGlint event = ItemGlintListener.onItemGlint(stack, -8372020, 1.0);
         C_37925375.m_94091499(false);
         C_37925375.m_85656715(514);
         C_37925375.m_04437956();
         C_37925375.m_12614319(768, 1);
         GL11.glDisable(3008);
         this.f_56177447.m_69671809(f_80690875);
         if (Config.isShaderPackLoaded() && !this.renderItemGui) {
            ShadersRender.renderEnchantedGlintBegin();
         }

         C_37925375.m_76931806(5890);
         this.renderGlintModel(bakedModel, event);
         C_37925375.m_76931806(5888);
         C_37925375.m_12614319(770, 771);
         C_37925375.m_58735801();
         C_37925375.m_85656715(515);
         C_37925375.m_94091499(true);
         this.f_56177447.m_69671809(C_83717615.f_81085627);
         if (Config.isShaderPackLoaded() && !this.renderItemGui) {
            ShadersRender.renderEnchantedGlintEnd();
         }

         GL11.glEnable(3008);
      }
   }

   public void renderGlintEffect(C_41102159 bakedModel, C_88708284 stack) {
      this.renderEffect(bakedModel, stack);
      if (Augustus.getInstance().getModuleManager().customGlint.isToggled()
         && Augustus.getInstance().getModuleManager().customGlint.brighterEnchantments.getValue()) {
         this.renderEffect(bakedModel, stack);
      }
   }

   public void renderGlintModel(C_41102159 bakedModel, EventItemGlint event) {
      C_37925375.m_55305366();
      C_37925375.m_77345436(8.0F, 8.0F, 8.0F);
      long l = (long)(Sys.getTime() * 1000.0 * event.getSpeed() / Sys.getTimerResolution());
      C_37925375.m_36201038((float)(l % 3000L) / 3000.0F / 8.0F, 0.0F, 0.0F);
      C_37925375.m_51248307(-50.0F, 0.0F, 0.0F, 1.0F);
      if (!event.isCancelled()) {
         this.m_75474391(bakedModel, event.getColor());
      }

      C_37925375.m_23590488();
      C_37925375.m_55305366();
      C_37925375.m_77345436(8.0F, 8.0F, 8.0F);
      C_37925375.m_36201038(-((float)(l % 4873L) / 4873.0F / 8.0F), 0.0F, 0.0F);
      C_37925375.m_51248307(10.0F, 0.0F, 0.0F, 1.0F);
      if (!event.isCancelled()) {
         this.m_75474391(bakedModel, event.getColor());
      }

      C_37925375.m_23590488();
   }

   public void renderItem(C_88708284 stack, C_41102159 bakedModel, boolean flag, boolean flag2, boolean flag3) {
      if (stack != null) {
         C_37925375.m_55305366();
         C_37925375.m_77345436(0.5F, 0.5F, 0.5F);
         if (bakedModel.m_77851320()) {
            C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
            C_37925375.m_36201038(-0.5F, -0.5F, -0.5F);
            C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            C_37925375.m_64123799();
            C_76184537.f_06535474.m_15650289(stack);
         } else {
            C_37925375.m_36201038(-0.5F, -0.5F, -0.5F);
            if (Config.isCustomItems()) {
               bakedModel = CustomItems.getCustomItemModel(stack, bakedModel, this.modelLocation, false);
            }

            this.renderModelHasEmissive = false;
            if (!BlurShadowManager.isInRenderPass() && !BlurShadowManager.isShadowEnabled() && !BlurShadowManager.isBlurEnabled()) {
               boolean flag4 = ClientManagers.moduleManager.blur.isToggled()
                  && (
                     BlurItemOption.ITEMS_ON_GROUND.isSelected() && flag
                        || BlurItemOption.ITEMS_IN_HOTBAR.isSelected() && flag2
                        || BlurItemOption.ITEMS_IN_HAND.isSelected() && flag3
                  );
               boolean flag5 = ClientManagers.moduleManager.shadow.isToggled()
                  && (
                     ShadowItemOption.ITEMS_ON_GROUND.isSelected() && flag
                        || ShadowItemOption.ITEMS_IN_HOTBAR.isSelected() && flag2
                        || ShadowItemOption.ITEMS_IN_HAND.isSelected() && flag3
                  );
               BlurShadowManager.enableOneShotPass(flag4, flag5);
               BlurShadowManager.disableNormalPass();
               final C_41102159 model = bakedModel;
               BlurShadowManager.submitRenderTask(true, arg_0 -> this.augustusLambda$renderItem$0(model, stack, arg_0));
            }

            this.renderModel2(bakedModel, stack);
            if (this.renderModelHasEmissive) {
               float lastBrightnessX = GLXStatics.lastBrightnessX;
               float lastBrightnessY = GLXStatics.lastBrightnessY;
               C_16155876.m_37892106(C_16155876.f_37399854, 240.0F, lastBrightnessY);
               this.renderModelEmissive = true;
               this.renderModel2(bakedModel, stack);
               this.renderModelEmissive = false;
               C_16155876.m_37892106(C_16155876.f_37399854, lastBrightnessX, lastBrightnessY);
            }

            if (!stack.m_37020759() || Config.isCustomItems() && CustomItems.renderCustomEffect(this, stack, bakedModel)) {
               if (Augustus.getInstance().getModuleManager().customGlint.isToggled()) {
                  C_98888256 item = stack.m_23235460();
                  if (CustomGlintFakeEnchantOption.SWORDS.isSelected() && item instanceof C_64104387) {
                     this.renderGlintEffect(bakedModel, stack);
                  }

                  if (CustomGlintFakeEnchantOption.TOOLS.isSelected() && (item instanceof C_53672520 || item instanceof C_17309128)) {
                     this.renderGlintEffect(bakedModel, stack);
                  }

                  if (CustomGlintFakeEnchantOption.ARMOR.isSelected() && item instanceof C_97645581) {
                     this.renderGlintEffect(bakedModel, stack);
                  }

                  if (CustomGlintFakeEnchantOption.REST.isSelected()
                     && !(item instanceof C_64104387)
                     && !(item instanceof C_53672520)
                     && !(item instanceof C_17309128)
                     && !(item instanceof C_97645581)) {
                     this.renderGlintEffect(bakedModel, stack);
                  }
               }
            } else {
               this.renderGlintEffect(bakedModel, stack);
            }
         }

         C_37925375.m_23590488();
      }
   }

   public void renderModel2(C_41102159 bakedModel, C_88708284 stack) {
      this.m_31699015(bakedModel, -1, stack);
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_82920792;Lnet/minecraft/unmapped/C_04107818;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_82920792 value, C_04107818 value2, CallbackInfo ci) {
      this.modelLocation = null;
      this.renderItemGui = false;
      this.renderModelHasEmissive = false;
      this.renderModelEmissive = false;
   }

   public void augustusLambda$renderItem$0(C_41102159 bakedModel2, C_88708284 stack, ShaderRenderPass shaderRenderPass) {
      this.renderModel2(bakedModel2, stack);
   }

}
