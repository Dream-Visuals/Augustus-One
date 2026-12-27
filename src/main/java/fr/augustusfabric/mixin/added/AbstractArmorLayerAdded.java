package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.AbstractArmorLayerStatics;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.CustomItems;
import fr.augustusfabric.compat.optifine.Shaders;
import fr.augustusfabric.compat.optifine.ShadersRender;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventItemGlint;
import net.augustus.events.listeners.ItemGlintListener;
import net.augustus.modules.render.NoArmorOverlay;
import net.augustus.render.RenderUtil;
import net.augustus.settings.options.CustomGlintFakeEnchantOption;
import net.augustus.settings.options.CustomGlintRemoveItemOption;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97645581;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_02954055.class)
public abstract class AbstractArmorLayerAdded extends C_02954055 {
   protected AbstractArmorLayerAdded() {
      super((net.minecraft.unmapped.C_71252617)null);
   }

   @Shadow private float f_09674568;
   @Shadow private float f_10098465;
   @Shadow @Final private net.minecraft.unmapped.C_71252617 f_66765125;
   @Shadow private boolean f_89017163;
   @Shadow private float f_92043181;
   @Shadow private float f_99107303;
   @Shadow protected abstract net.minecraft.unmapped.C_22168528 m_12416253(net.minecraft.unmapped.C_97645581 value, boolean flag);
   @Shadow protected abstract boolean m_15796405(int n);
   @Shadow protected abstract void m_67457619(net.minecraft.unmapped.C_74425583 value, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n);

   public C_22168528 getArmorResource(C_97645581 itemArmor, boolean flag, boolean flag2) {
      int n = itemArmor.m_71370362().ordinal();
      if (flag) {
         if (!flag2) {
            if (AbstractArmorLayerStatics.LAYER_2_TEXTURES[n] == null) {
               AbstractArmorLayerStatics.LAYER_2_TEXTURES[n] = new C_22168528("textures/models/armor/" + itemArmor.m_71370362().m_24322822() + "_layer_2.png");
            }

            return AbstractArmorLayerStatics.LAYER_2_TEXTURES[n];
         } else {
            if (AbstractArmorLayerStatics.LAYER_2_OVERLAY_TEXTURES[n] == null) {
               AbstractArmorLayerStatics.LAYER_2_OVERLAY_TEXTURES[n] = new C_22168528(
                  "textures/models/armor/" + itemArmor.m_71370362().m_24322822() + "_layer_2_overlay.png"
               );
            }

            return AbstractArmorLayerStatics.LAYER_2_OVERLAY_TEXTURES[n];
         }
      } else if (flag2) {
         if (AbstractArmorLayerStatics.LAYER_1_OVERLAY_TEXTURES[n] == null) {
            AbstractArmorLayerStatics.LAYER_1_OVERLAY_TEXTURES[n] = new C_22168528(
               "textures/models/armor/" + itemArmor.m_71370362().m_24322822() + "_layer_1_overlay.png"
            );
         }

         return AbstractArmorLayerStatics.LAYER_1_OVERLAY_TEXTURES[n];
      } else {
         if (AbstractArmorLayerStatics.LAYER_1_TEXTURES[n] == null) {
            AbstractArmorLayerStatics.LAYER_1_TEXTURES[n] = new C_22168528("textures/models/armor/" + itemArmor.m_71370362().m_24322822() + "_layer_1.png");
         }

         return AbstractArmorLayerStatics.LAYER_1_TEXTURES[n];
      }
   }

   public void renderGlint(C_74425583 entity, C_36076665 modelBase, C_88708284 stack, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if ((!Config.isCustomItems() || CustomItems.isUseGlint()) && (!Config.isShaderPackLoaded() || !Shaders.isShadowPass)) {
         EventItemGlint event = ItemGlintListener.onItemGlint(stack, -8372020, 1.0);
         float f8 = (float)(entity.f_41909716 * event.getSpeed()) + f3;
         this.f_66765125.m_60765443(C_02954055.f_82962461);
         if (Config.isShaderPackLoaded()) {
            ShadersRender.renderEnchantedGlintBegin();
         }

         C_37925375.m_94088189();
         C_37925375.m_85656715(514);
         C_37925375.m_94091499(false);
         float f9 = 0.5F;
         C_37925375.m_64365553(f9, f9, f9, 1.0F);

         for (int i = 0; i < 2; i++) {
            C_37925375.m_04437956();
            C_37925375.m_12614319(768, 1);
            RenderUtil.setGlColor(event.getColor());
            C_37925375.m_76931806(5890);
            C_37925375.m_89802155();
            float f10 = 0.33333334F;
            C_37925375.m_77345436(f10, f10, f10);
            C_37925375.m_51248307(30.0F - i * 60.0F, 0.0F, 0.0F, 1.0F);
            C_37925375.m_36201038(0.0F, f8 * (0.001F + i * 0.003F) * 20.0F, 0.0F);
            C_37925375.m_76931806(5888);
            if (!event.isCancelled()) {
               modelBase.render(entity, f, f2, f4, f5, f6, f7, true);
            }
         }

         C_37925375.m_76931806(5890);
         C_37925375.m_89802155();
         C_37925375.m_76931806(5888);
         C_37925375.m_58735801();
         C_37925375.m_94091499(true);
         C_37925375.m_85656715(515);
         C_37925375.m_72824863();
         if (Config.isShaderPackLoaded()) {
            ShadersRender.renderEnchantedGlintEnd();
         }
      }
   }

   public void renderGlintEffect(C_74425583 entity, C_36076665 modelBase, C_88708284 stack, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      this.renderGlint(entity, modelBase, stack, f, f2, f3, f4, f5, f6, f7);
      if (Augustus.getInstance().getModuleManager().customGlint.isToggled()
         && Augustus.getInstance().getModuleManager().customGlint.brighterEnchantments.getValue()) {
         this.renderGlint(entity, modelBase, stack, f, f2, f3, f4, f5, f6, f7);
      }
   }

   public void augustus$patch$AbstractArmorLayer$render(C_74425583 entity, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
      if (!ClientManagers.moduleManager.modelRenderer.shouldRenderCustomModel(entity) || ClientManagers.moduleManager.modelRenderer.renderArmor.getValue()) {
         NoArmorOverlay noArmorOverlay = ClientManagers.moduleManager.noArmorOverlay;
         boolean flag = noArmorOverlay.isToggled();
         if (flag) {
            if (!noArmorOverlay.shouldHideHelmet(entity)) {
               this.m_67457619(entity, f, f2, f3, f4, f5, f6, f7, 4);
            }
         } else {
            this.m_67457619(entity, f, f2, f3, f4, f5, f6, f7, 4);
         }

         if (!flag || !noArmorOverlay.shouldHideChestplate(entity)) {
            this.m_67457619(entity, f, f2, f3, f4, f5, f6, f7, 3);
         }

         if (!flag || !noArmorOverlay.shouldHideLeggings(entity)) {
            this.m_67457619(entity, f, f2, f3, f4, f5, f6, f7, 2);
         }

         if (!flag || !noArmorOverlay.shouldHideBoots(entity)) {
            this.m_67457619(entity, f, f2, f3, f4, f5, f6, f7, 1);
         }
      }
   }

   @Inject(method = "m_90564419(Lnet/minecraft/unmapped/C_74425583;FFFFFFF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(
      C_74425583 value, float f, float f2, float f3, float f4, float f5, float f6, float f7, CallbackInfo ci
   ) {
      this.augustus$patch$AbstractArmorLayer$render(value, f, f2, f3, f4, f5, f6, f7);
      ci.cancel();
   }

   public void augustus$patch$AbstractArmorLayer$renderArmor(C_74425583 entity, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n) {
      C_88708284 currentArmor = this.m_98519178(entity, n);
      if (currentArmor != null && currentArmor.m_23235460() instanceof C_97645581) {
         C_97645581 item = (C_97645581)currentArmor.m_23235460();
         C_36076665 armorModel = this.m_06296989(n);
         armorModel.m_64619982(this.f_66765125.m_90068197());
         armorModel.m_47190805(entity, f, f2, f3);
         this.m_22685018(armorModel, n);
         boolean isSlotForLeggings = this.m_15796405(n);
         if (!Config.isCustomItems() || !CustomItems.bindCustomArmorTexture(currentArmor, isSlotForLeggings ? 2 : 1, (String)null)) {
            this.f_66765125.m_60765443(this.m_12416253(item, isSlotForLeggings));
         }

         switch (item.m_71370362()) {
            case f_06228876:
               int color = item.m_48883782(currentArmor);
               float f8 = (color >> 16 & 0xFF) / 255.0F;
               float f9 = (color >> 8 & 0xFF) / 255.0F;
               float f10 = (color & 0xFF) / 255.0F;
               C_37925375.m_64365553(this.f_99107303 * f8, this.f_92043181 * f9, this.f_10098465 * f10, this.f_09674568);
               armorModel.render(entity, f, f2, f4, f5, f6, f7, true);
               if (!Config.isCustomItems() || !CustomItems.bindCustomArmorTexture(currentArmor, isSlotForLeggings ? 2 : 1, "overlay")) {
                  this.f_66765125.m_60765443(this.getArmorResource(item, isSlotForLeggings, true));
               }
            case f_53761550:
            case f_82512133:
            case f_55142482:
            case f_07920347:
               C_37925375.m_64365553(this.f_99107303, this.f_92043181, this.f_10098465, this.f_09674568);
               armorModel.render(entity, f, f2, f4, f5, f6, f7, true);
         }

         boolean flag = (currentArmor.m_07959487() || CustomGlintFakeEnchantOption.ARMOR.isSelected() && ClientManagers.moduleManager.customGlint.isToggled())
            && (
               !ClientManagers.moduleManager.customGlint.isToggled()
                  || !ClientManagers.moduleManager.customGlint.remove.getValue()
                  || !CustomGlintRemoveItemOption.shouldRemoveGlint(currentArmor)
            );
         if (!this.f_89017163
            && flag
            && (!Config.isCustomItems() || !CustomItems.renderCustomArmorEffect(entity, currentArmor, armorModel, f, f2, f3, f4, f5, f6, f7))) {
            this.renderGlintEffect(entity, armorModel, currentArmor, f, f2, f3, f4, f5, f6, f7);
         }
      }
   }

   @Inject(method = "m_67457619(Lnet/minecraft/unmapped/C_74425583;FFFFFFFI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderArmor$1(
      C_74425583 value, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n, CallbackInfo ci
   ) {
      this.augustus$patch$AbstractArmorLayer$renderArmor(value, f, f2, f3, f4, f5, f6, f7, n);
      ci.cancel();
   }

   public boolean augustus$patch$AbstractArmorLayer$colorsWhenDamaged() {
      return Augustus.getInstance().getModuleManager().legacyAnimations.isDamageAnimationEnabled();
   }

   @Inject(method = "m_88635831()Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$colorsWhenDamaged$2(CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$AbstractArmorLayer$colorsWhenDamaged();
      cir.setReturnValue(result);
   }
}
