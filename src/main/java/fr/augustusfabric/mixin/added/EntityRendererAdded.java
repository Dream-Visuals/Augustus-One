package fr.augustusfabric.mixin.added;

import fr.augustusfabric.compat.optifine.Config;
import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.ShouldRenderEntityListener;
import net.augustus.font.FormattedUnicodeFontRenderer;
import net.augustus.font.IFontRenderer;
import net.augustus.render.RenderUtil;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_85589673;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93187338;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_53593123.class)
public abstract class EntityRendererAdded extends C_53593123 {
   protected EntityRendererAdded() {
      super((net.minecraft.unmapped.C_32232284)null);
   }

   public void renderCustomFontNameTag(
      C_42232651 entity,
      FormattedUnicodeFontRenderer renderer,
      String str,
      double d,
      double d2,
      double d3,
      double d4,
      ShaderRenderPass shaderRenderPass,
      boolean flag
   ) {
      double d5 = this.f_93698334.getRenderPosX() - (entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * MC.mc.getTimer().f_09102819);
      double d6 = this.f_93698334.getRenderPosY() - (entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * MC.mc.getTimer().f_09102819);
      double d7 = this.f_93698334.getRenderPosZ() - (entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * MC.mc.getTimer().f_09102819);
      double d8 = d5 * d5 + d6 * d6 + d7 * d7;
      if (d8 <= d * d) {
         float value = (float)ClientManagers.moduleManager.nameTags.scale.getValue();
         float f = (float)(0.016666668F * value + Math.sqrt(d8) / 850.0);
         C_37925375.m_55305366();
         C_37925375.m_89474766(
            (float)d2 + 0.0F,
            (float)d3 + entity.f_80245663 + 0.5F + f * 8.0F - 0.016666668F * value * 8.0F + ClientManagers.moduleManager.nameTags.height.getValue(),
            (float)d4
         );
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(-this.f_93698334.f_72637476, 0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(Minecraft.m_20213497().f_58088711.f_33865429 == 2 ? -this.f_93698334.f_56957493 : this.f_93698334.f_56957493, 1.0F, 0.0F, 0.0F);
         C_37925375.m_77345436(-f, -f, f);
         C_37925375.m_04437956();
         C_37925375.m_94091499(false);
         C_37925375.m_21251773();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         byte b = 0;
         if (str.equals("deadmau5")) {
            b = -10;
         }

         float f2 = renderer.getStringWidthFloat(str) / 2.0F;
         float fontHeight = renderer.getFontHeight();
         C_37925375.m_52015173();
         if (shaderRenderPass != ShaderRenderPass.NONE && !ClientManagers.moduleManager.nameTags.shadowFont.getValue()
            || !ClientManagers.moduleManager.nameTags.transparent.getValue()) {
            worldRenderer.m_90389466(7, C_90362304.f_58409821);
            worldRenderer.m_07150154(-f2 - 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(-f2 - 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            instance.m_70070273();
            if (ClientManagers.moduleManager.nameTags.outline.getValue()) {
               GL11.glLineWidth(1.0E-4F);
               worldRenderer.m_90389466(1, C_90362304.f_58409821);
               worldRenderer.m_07150154(-f2 - 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(f2 + 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(-f2 - 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(f2 + 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(-f2 - 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(-f2 - 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(f2 + 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(f2 + 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               instance.m_70070273();
            }
         }

         C_37925375.m_33736929();
         float f3 = -f2;
         float f4 = b;
         renderer.drawString(str, f3, f4, ClientManagers.moduleManager.nameTags.throughWalls.getValue() ? -1 : 553648127, false);
         if (flag) {
            this.renderNameTagInfo(entity);
         }

         C_37925375.m_55305366();
         C_37925375.m_64123799();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_04437956();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         if (flag) {
            this.renderNameTagArmor(entity);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         C_37925375.m_23590488();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         f3 = -f2;
         f4 = b;
         renderer.drawString(str, f3, f4, -1, false);
         if (flag) {
            this.renderNameTagInfo(entity);
         }

         C_37925375.m_58735801();
         C_37925375.m_72824863();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_23590488();
      }
   }

   public void renderCustomFontNameTagPass(
      C_42232651 entity,
      FormattedUnicodeFontRenderer renderer,
      String str,
      double d,
      double d2,
      double d3,
      double d4,
      int n,
      ShaderRenderPass shaderRenderPass,
      boolean flag
   ) {
      double d5 = this.f_93698334.getRenderPosX() - (entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * MC.mc.getTimer().f_09102819);
      double d6 = this.f_93698334.getRenderPosY() - (entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * MC.mc.getTimer().f_09102819);
      double d7 = this.f_93698334.getRenderPosZ() - (entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * MC.mc.getTimer().f_09102819);
      double d8 = d5 * d5 + d6 * d6 + d7 * d7;
      if (d8 <= d * d) {
         float value = (float)ClientManagers.moduleManager.nameTags.scale.getValue();
         float f = (float)(0.016666668F * value + Math.sqrt(d8) / 850.0);
         C_37925375.m_55305366();
         C_37925375.m_89474766(
            (float)d2 + 0.0F,
            (float)d3 + entity.f_80245663 + 0.5F + f * 8.0F - 0.016666668F * value * 8.0F + ClientManagers.moduleManager.nameTags.height.getValue(),
            (float)d4
         );
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(-this.f_93698334.f_72637476, 0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(Minecraft.m_20213497().f_58088711.f_33865429 == 2 ? -this.f_93698334.f_56957493 : this.f_93698334.f_56957493, 1.0F, 0.0F, 0.0F);
         C_37925375.m_77345436(-f, -f, f);
         C_37925375.m_04437956();
         C_37925375.m_94091499(false);
         C_37925375.m_21251773();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         byte b = 0;
         if (str.equals("deadmau5")) {
            b = -10;
         }

         float f2 = renderer.getStringWidthFloat(str) / 2.0F;
         float fontHeight = renderer.getFontHeight();
         C_37925375.m_52015173();
         if (n == 1
            && (
               shaderRenderPass == ShaderRenderPass.BLUR
                  || shaderRenderPass == ShaderRenderPass.SHADOW && !ClientManagers.moduleManager.nameTags.shadowFont.getValue()
                  || !ClientManagers.moduleManager.nameTags.transparent.getValue()
            )) {
            worldRenderer.m_90389466(7, C_90362304.f_58409821);
            worldRenderer.m_07150154(-f2 - 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(-f2 - 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            instance.m_70070273();
         }

         if (n == 2
            && (
               shaderRenderPass != ShaderRenderPass.NONE && !ClientManagers.moduleManager.nameTags.shadowFont.getValue()
                  || !ClientManagers.moduleManager.nameTags.transparent.getValue()
            )
            && ClientManagers.moduleManager.nameTags.outline.getValue()) {
            GL11.glLineWidth(1.0E-4F);
            worldRenderer.m_90389466(1, C_90362304.f_58409821);
            worldRenderer.m_07150154(-f2 - 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(-f2 - 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(-f2 - 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(-f2 - 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b + fontHeight, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            instance.m_70070273();
         }

         C_37925375.m_33736929();
         if (n == 2) {
            renderer.drawString(str, -f2, b, ClientManagers.moduleManager.nameTags.throughWalls.getValue() ? -1 : 553648127, false);
            if (flag) {
               this.renderNameTagInfo(entity);
            }
         }

         C_37925375.m_55305366();
         C_37925375.m_64123799();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_04437956();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         if (n == 2 && flag) {
            this.renderNameTagArmor(entity);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         C_37925375.m_23590488();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         if (n == 2) {
            renderer.drawString(str, -f2, b, -1, false);
            if (flag) {
               this.renderNameTagInfo(entity);
            }
         }

         C_37925375.m_58735801();
         C_37925375.m_72824863();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_23590488();
      }
   }

   public void renderCustomNameTag(C_42232651 entity, String str, double d, double d2, double d3, int n, boolean flag) {
      GL11.glPushMatrix();
      C_37925375.m_94088189();
      C_37925375.m_21251773();
      GL11.glNormal3d(0.0, 1.0, 0.0);
      C_37925375.m_04437956();
      C_37925375.m_94088189();
      C_37925375.m_12614319(770, 771);
      C_37925375.m_52015173();
      boolean flag2 = ClientManagers.moduleManager.nameTags.blur.getValue()
         && ClientManagers.moduleManager.blur.isToggled()
         && !Config.isShaderPackLoaded()
         && BlurShadowManager.isShadersCompatible();
      BlurShadowManager.enableOneShotPass(flag2, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      FormattedUnicodeFontRenderer customFontRenderer = ClientManagers.moduleManager.nameTags.customFontRenderer;
      if (customFontRenderer != null) {
         String str2 = MC.mc.f_21497584.applyTextFilters(str);
         if (flag2) {
            BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$renderCustomNameTag$0(entity, customFontRenderer, str2, n, d, d2, d3, flag, arg_0));
            if (ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled()) {
               BlurShadowManager.enableShadowOnce();
               BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$renderCustomNameTag$1(entity, customFontRenderer, str2, n, d, d2, d3, flag, arg_0));
            }

            BlurShadowManager.enqueuePostBlurTask(arg_0 -> this.augustusLambda$renderCustomNameTag$2(entity, customFontRenderer, str2, n, d, d2, d3, flag, arg_0));
         } else {
            BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$renderCustomNameTag$3(entity, customFontRenderer, str2, n, d, d2, d3, flag, arg_0));
         }
      } else if (flag2) {
         BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$renderCustomNameTag$4(entity, str, n, d, d2, d3, flag, arg_0));
         if (ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled()) {
            BlurShadowManager.enableShadowOnce();
            BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$renderCustomNameTag$5(entity, str, n, d, d2, d3, flag, arg_0));
         }

         BlurShadowManager.enqueuePostBlurTask(arg_0 -> this.augustusLambda$renderCustomNameTag$6(entity, str, n, d, d2, d3, flag, arg_0));
      } else {
         BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$renderCustomNameTag$7(entity, str, n, d, d2, d3, flag, arg_0));
      }

      GL11.glPopMatrix();
   }

   public int renderItemEnchantments(C_88708284 stack, int n, int n2) {
      int n3 = 0;
      Object customFontRenderer = ClientManagers.moduleManager.nameTags.customFontRenderer;
      if (customFontRenderer == null) {
         customFontRenderer = MC.mc.f_21497584;
      }

      float f = ((IFontRenderer)customFontRenderer).getFontHeight() + 1.0F;

      for (int n4 : (Iterable<Integer>)ClientManagers.moduleManager.nameTags.enchantmentAbbreviations.keySet()) {
         int enchantmentLevel = C_47465897.m_17657909(n4, stack);
         if (enchantmentLevel > 0) {
            String str = (String)ClientManagers.moduleManager.nameTags.enchantmentAbbreviations.get(n4) + enchantmentLevel;
            float f2 = n;
            float f3 = n2 - f * n3;
            int rgb = Color.white.getRGB();
            ((IFontRenderer)customFontRenderer).drawString(str, f2, f3, rgb);
            n3++;
         }
      }

      return n3;
   }

   public void renderNameTagArmor(C_42232651 entity) {
      if (entity instanceof C_40996800 && ClientManagers.moduleManager.nameTags.armor.getValue()) {
         GL11.glEnable(32823);
         GL11.glPolygonOffset(1.0F, -1100000.0F);
         float zLevel = MC.mc.m_84598725().f_33518325;
         MC.mc.m_84598725().f_33518325 = -100.0F;
         C_40996800 player = (C_40996800)entity;
         boolean value = ClientManagers.moduleManager.nameTags.armorDurability.getValue();
         if (player.m_01577449() != null) {
            RenderUtil.renderItemIntoGui(player.m_01577449(), -45, -20, value);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         if (player.m_37372558(3) != null) {
            RenderUtil.renderItemIntoGui(player.m_37372558(3), -27, -20, value);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         if (player.m_37372558(2) != null) {
            RenderUtil.renderItemIntoGui(player.m_37372558(2), -9, -20, value);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         if (player.m_37372558(1) != null) {
            RenderUtil.renderItemIntoGui(player.m_37372558(1), 9, -20, value);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         if (player.m_37372558(0) != null) {
            RenderUtil.renderItemIntoGui(player.m_37372558(0), 27, -20, value);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         MC.mc.m_84598725().f_33518325 = zLevel;
         if (GL11.glIsEnabled(32823)) {
            GL11.glDisable(32823);
            GL11.glPolygonOffset(1.0F, 1100000.0F);
         }
      }
   }

   public void renderNameTagInfo(C_42232651 entity) {
      int n = 0;
      if (entity instanceof C_40996800
         && ClientManagers.moduleManager.nameTags.armorEnchantments.getValue()
         && ClientManagers.moduleManager.nameTags.armor.getValue()) {
         C_40996800 player = (C_40996800)entity;
         int n2 = this.renderItemEnchantments(player.m_01577449(), -45, -30);
         if (n2 > n) {
            n = n2;
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         n2 = this.renderItemEnchantments(player.m_37372558(3), -27, -30);
         if (n2 > n) {
            n = n2;
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         n2 = this.renderItemEnchantments(player.m_37372558(2), -9, -30);
         if (n2 > n) {
            n = n2;
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         n2 = this.renderItemEnchantments(player.m_37372558(1), 9, -30);
         if (n2 > n) {
            n = n2;
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         n2 = this.renderItemEnchantments(player.m_37372558(0), 27, -30);
         if (n2 > n) {
            n = n2;
         }
      }

      if (entity instanceof C_40996800 && ClientManagers.moduleManager.nameTags.potionEffects.getValue()) {
         double d = 0.75;
         int n3 = -50;
         int n4 = (int)(n * -10 / d - (ClientManagers.moduleManager.nameTags.armor.getValue() ? 58 : 30));
         C_37925375.m_55521633(d, d, 1.0);

         for (C_30281404 potionEffect : ((C_40996800)entity).m_90679760()) {
            if (potionEffect.m_58936292() > 0) {
               C_26934808 potion = C_26934808.f_21633586[potionEffect.m_18765928()];
               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
               String str = C_38554624.m_54126296(potion.m_14916878());
               if (potionEffect.m_93377630() == 1) {
                  str = str + " " + C_38554624.m_54126296("enchantment.level.2");
               } else if (potionEffect.m_93377630() == 2) {
                  str = str + " " + C_38554624.m_54126296("enchantment.level.3");
               } else if (potionEffect.m_93377630() == 3) {
                  str = str + " " + C_38554624.m_54126296("enchantment.level.4");
               }

               n3 = -((MC.mc.f_21497584.m_09235706(str) + 23) / 2);
               if (potion.m_01022196()) {
                  MC.mc.m_65924382().m_69671809(C_85589673.f_16649611);
                  int statusIconIndex = potion.m_23607442();
                  MC.mc.ingameGUI.m_66359748(n3, n4 + 7, 0 + statusIconIndex % 8 * 18, 198 + statusIconIndex / 8 * 18, 18, 18);
               }

               MC.mc.f_21497584.m_27673420(str, n3 + 10 + 12, n4 + 6, 16777215);
               String durationString = C_26934808.m_87033912(potionEffect);
               MC.mc.f_21497584.m_27673420(durationString, n3 + 10 + 12, n4 + 6 + 10, 8355711);
               n4 -= 25;
            }
         }

         C_37925375.m_55521633(1.0 / d, 1.0 / d, 1.0);
      }
   }

   public void renderScaledNameTag(C_42232651 entity, String str, double d, double d2, double d3, double d4, ShaderRenderPass shaderRenderPass, boolean flag) {
      double d5 = this.f_93698334.getRenderPosX() - (entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * MC.mc.getTimer().f_09102819);
      double d6 = this.f_93698334.getRenderPosY() - (entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * MC.mc.getTimer().f_09102819);
      double d7 = this.f_93698334.getRenderPosZ() - (entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * MC.mc.getTimer().f_09102819);
      double d8 = d5 * d5 + d6 * d6 + d7 * d7;
      if (d8 <= d * d) {
         C_23014920 fontRenderer = this.m_43404092();
         float value = (float)ClientManagers.moduleManager.nameTags.scale.getValue();
         float f = (float)(0.016666668F * value + Math.sqrt(d8) / 850.0);
         C_37925375.m_55305366();
         C_37925375.m_89474766(
            (float)d2 + 0.0F,
            (float)d3 + entity.f_80245663 + 0.5F + f * 8.0F - 0.016666668F * value * 8.0F + ClientManagers.moduleManager.nameTags.height.getValue(),
            (float)d4
         );
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(-this.f_93698334.f_72637476, 0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(Minecraft.m_20213497().f_58088711.f_33865429 == 2 ? -this.f_93698334.f_56957493 : this.f_93698334.f_56957493, 1.0F, 0.0F, 0.0F);
         C_37925375.m_77345436(-f, -f, f);
         C_37925375.m_04437956();
         C_37925375.m_94091499(false);
         C_37925375.m_21251773();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         byte b = 0;
         if (str.equals("deadmau5")) {
            b = -10;
         }

         float f2 = fontRenderer.m_09235706(str) / 2.0F;
         C_37925375.m_52015173();
         if (shaderRenderPass != ShaderRenderPass.NONE && !ClientManagers.moduleManager.nameTags.shadowFont.getValue()
            || !ClientManagers.moduleManager.nameTags.transparent.getValue()) {
            worldRenderer.m_90389466(7, C_90362304.f_58409821);
            worldRenderer.m_07150154(-f2 - 1.0F, b - 1, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(-f2 - 1.0F, b + 8.5, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b + 8.5, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(f2 + 1.0F, b - 1, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            instance.m_70070273();
            if (ClientManagers.moduleManager.nameTags.outline.getValue()) {
               GL11.glLineWidth(1.0E-4F);
               worldRenderer.m_90389466(1, C_90362304.f_58409821);
               worldRenderer.m_07150154(-f2 - 1.0F, b - 1, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(f2 + 1.0F, b - 1, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(-f2 - 1.0F, b + 8.5, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(f2 + 1.0F, b + 8.5, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(-f2 - 1.0F, b - 1, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(-f2 - 1.0F, b + 8.5, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(f2 + 1.0F, b - 1, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               worldRenderer.m_07150154(f2 + 1.0F, b + 8.5, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
               instance.m_70070273();
            }
         }

         C_37925375.m_33736929();
         fontRenderer.m_11445413(str, -f2, b, ClientManagers.moduleManager.nameTags.throughWalls.getValue() ? -1 : 553648127, false);
         if (flag) {
            this.renderNameTagInfo(entity);
         }

         C_37925375.m_55305366();
         C_37925375.m_64123799();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_04437956();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         if (flag) {
            this.renderNameTagArmor(entity);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         C_37925375.m_23590488();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         fontRenderer.m_11445413(str, -f2, b, -1, false);
         if (flag) {
            this.renderNameTagInfo(entity);
         }

         C_37925375.m_58735801();
         C_37925375.m_72824863();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_23590488();
      }
   }

   public void renderScaledNameTagPass(
      C_42232651 entity, String str, double d, double d2, double d3, double d4, int n, ShaderRenderPass shaderRenderPass, boolean flag
   ) {
      double d5 = this.f_93698334.getRenderPosX() - (entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * MC.mc.getTimer().f_09102819);
      double d6 = this.f_93698334.getRenderPosY() - (entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * MC.mc.getTimer().f_09102819);
      double d7 = this.f_93698334.getRenderPosZ() - (entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * MC.mc.getTimer().f_09102819);
      double d8 = d5 * d5 + d6 * d6 + d7 * d7;
      if (d8 <= d * d) {
         C_23014920 fontRenderer = this.m_43404092();
         float value = (float)ClientManagers.moduleManager.nameTags.scale.getValue();
         float f = (float)(0.016666668F * value + Math.sqrt(d8) / 850.0);
         C_37925375.m_55305366();
         C_37925375.m_89474766(
            (float)d2 + 0.0F,
            (float)d3 + entity.f_80245663 + 0.5F + f * 8.0F - 0.016666668F * value * 8.0F + ClientManagers.moduleManager.nameTags.height.getValue(),
            (float)d4
         );
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(-this.f_93698334.f_72637476, 0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(Minecraft.m_20213497().f_58088711.f_33865429 == 2 ? -this.f_93698334.f_56957493 : this.f_93698334.f_56957493, 1.0F, 0.0F, 0.0F);
         C_37925375.m_77345436(-f, -f, f);
         C_37925375.m_04437956();
         C_37925375.m_94091499(false);
         C_37925375.m_21251773();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         byte b = 0;
         if (str.equals("deadmau5")) {
            b = -10;
         }

         int n2 = fontRenderer.m_09235706(str) / 2;
         C_37925375.m_52015173();
         if (n == 1
            && (
               shaderRenderPass == ShaderRenderPass.BLUR
                  || shaderRenderPass == ShaderRenderPass.SHADOW && !ClientManagers.moduleManager.nameTags.shadowFont.getValue()
                  || !ClientManagers.moduleManager.nameTags.transparent.getValue()
            )) {
            worldRenderer.m_90389466(7, C_90362304.f_58409821);
            worldRenderer.m_07150154(-n2 - 1, -1 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(-n2 - 1, 8.5 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(n2 + 1, 8.5 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            worldRenderer.m_07150154(n2 + 1, -1 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.5F).m_27858740();
            instance.m_70070273();
         }

         if (n == 2
            && (
               shaderRenderPass != ShaderRenderPass.NONE && !ClientManagers.moduleManager.nameTags.shadowFont.getValue()
                  || !ClientManagers.moduleManager.nameTags.transparent.getValue()
            )
            && ClientManagers.moduleManager.nameTags.outline.getValue()) {
            GL11.glLineWidth(1.0E-4F);
            worldRenderer.m_90389466(1, C_90362304.f_58409821);
            worldRenderer.m_07150154(-n2 - 1, -1 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(n2 + 1, -1 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(-n2 - 1, 8.5 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(n2 + 1, 8.5 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(-n2 - 1, -1 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(-n2 - 1, 8.5 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(n2 + 1, -1 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            worldRenderer.m_07150154(n2 + 1, 8.5 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 1.0F).m_27858740();
            instance.m_70070273();
         }

         C_37925375.m_33736929();
         if (n == 2) {
            fontRenderer.m_11445413(
               str, -fontRenderer.m_09235706(str) / 2.0F, b, ClientManagers.moduleManager.nameTags.throughWalls.getValue() ? -1 : 553648127, false
            );
            if (flag) {
               this.renderNameTagInfo(entity);
            }
         }

         C_37925375.m_55305366();
         C_37925375.m_64123799();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_04437956();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         if (n == 2 && flag) {
            this.renderNameTagArmor(entity);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         C_37925375.m_23590488();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         if (n == 2) {
            fontRenderer.m_11445413(str, -fontRenderer.m_09235706(str) / 2.0F, b, -1, false);
            if (flag) {
               this.renderNameTagInfo(entity);
            }
         }

         C_37925375.m_58735801();
         C_37925375.m_72824863();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_23590488();
      }
   }

   public void renderVanillaNameTag(C_42232651 entity, String str, double d, double d2, double d3, int n, boolean flag) {
      GL11.glPushMatrix();
      C_37925375.m_94088189();
      C_37925375.m_21251773();
      GL11.glNormal3d(0.0, 1.0, 0.0);
      C_37925375.m_04437956();
      C_37925375.m_94088189();
      C_37925375.m_12614319(770, 771);
      C_37925375.m_52015173();
      BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
      BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$renderVanillaNameTag$8(entity, str, d, d2, d3, n, flag, arg_0));
      GL11.glPopMatrix();
   }

   public void renderVanillaNameTagPass(C_42232651 entity, String str, double d, double d2, double d3, int n, ShaderRenderPass shaderRenderPass, boolean flag) {
      if (entity.m_10588239(this.f_93698334.f_95552023) <= n * n) {
         C_23014920 fontRenderer = this.m_43404092();
         float value = (float)ClientManagers.moduleManager.nameTags.scale.getValue();
         float f = 0.016666668F * value;
         C_37925375.m_55305366();
         C_37925375.m_89474766((float)d + 0.0F, (float)d2 + entity.f_80245663 + 0.5F + ClientManagers.moduleManager.nameTags.height.getValue(), (float)d3);
         GL11.glNormal3f(0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(-this.f_93698334.f_72637476, 0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(Minecraft.m_20213497().f_58088711.f_33865429 == 2 ? -this.f_93698334.f_56957493 : this.f_93698334.f_56957493, 1.0F, 0.0F, 0.0F);
         C_37925375.m_77345436(-f, -f, f);
         C_37925375.m_04437956();
         C_37925375.m_94091499(false);
         C_37925375.m_21251773();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         byte b = 0;
         if (str.equals("deadmau5")) {
            b = -10;
         }

         int n2 = fontRenderer.m_09235706(str) / 2;
         C_37925375.m_52015173();
         if (shaderRenderPass != ShaderRenderPass.NONE && !ClientManagers.moduleManager.nameTags.shadowFont.getValue()
            || !ClientManagers.moduleManager.nameTags.transparent.getValue()) {
            worldRenderer.m_90389466(7, C_90362304.f_58409821);
            worldRenderer.m_07150154(-n2 - 1, -1 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.25F).m_27858740();
            worldRenderer.m_07150154(-n2 - 1, 8 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.25F).m_27858740();
            worldRenderer.m_07150154(n2 + 1, 8 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.25F).m_27858740();
            worldRenderer.m_07150154(n2 + 1, -1 + b, 0.0).m_01677209(0.0F, 0.0F, 0.0F, 0.25F).m_27858740();
            instance.m_70070273();
         }

         C_37925375.m_33736929();
         fontRenderer.m_11445413(
            str, -fontRenderer.m_09235706(str) / 2.0F, b, ClientManagers.moduleManager.nameTags.throughWalls.getValue() ? -1 : 553648127, false
         );
         if (flag) {
            this.renderNameTagInfo(entity);
         }

         C_37925375.m_55305366();
         C_37925375.m_64123799();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_04437956();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         if (flag) {
            this.renderNameTagArmor(entity);
         }

         BlurShadowManager.enableOneShotPass(false, ClientManagers.moduleManager.nameTags.shadow.getValue() && ClientManagers.moduleManager.shadow.isToggled());
         C_37925375.m_23590488();
         C_37925375.m_62426402();
         C_37925375.m_94091499(true);
         fontRenderer.m_11445413(str, -fontRenderer.m_09235706(str) / 2.0F, b, -1, false);
         if (flag) {
            this.renderNameTagInfo(entity);
         }

         C_37925375.m_58735801();
         C_37925375.m_72824863();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_23590488();
      }
   }

   public void renderOffsetLivingLabel(C_42232651 entity, double d, double d2, double d3, String str, double d4, boolean flag) {
      boolean flag2 = false;
      if (ClientManagers.moduleManager.freelook.isToggled()) {
         C_37925375.m_96682108();
         flag2 = true;
      }

      if (ClientManagers.moduleManager.nameTags.isToggled()
         && ClientManagers.moduleManager.nameTags.isRenderableEntity(entity)
         && (
            !ClientManagers.moduleManager.nameTags.ignoreTeammates.getValue()
               || !ClientManagers.moduleManager.teams.isToggled()
               || !ClientManagers.moduleManager.teams.isTeammate(entity)
         )) {
         if (entity instanceof C_40996800 && flag) {
            if (!ClientManagers.moduleManager.nameTags.healthMode.getSelectedValue().equals("None") && str != null && !str.equals("§r§r")) {
               StringBuilder sb = new StringBuilder().append(str).append(" §c");
               C_40996800 player = (C_40996800)entity;
               str = sb.append((int)ClientManagers.moduleManager.nameTags.getPlayerHealth(player)).append("❤").toString();
            }

            if (ClientManagers.moduleManager.nameTags.isToggled() && ClientManagers.moduleManager.nameTags.ping.getValue()) {
               C_23527099 clientPlayer = (C_23527099)entity;
               int playerPing = ClientManagers.moduleManager.nameTags.getPlayerPing(clientPlayer);
               if (playerPing >= 0) {
                  str = str + "§6 " + playerPing + "ms";
               }
            }
         }

         String str2 = ClientManagers.moduleManager.nameTags.mode.getSelectedValue();
         switch (str2) {
            case "Vanilla":
               this.renderVanillaNameTag(entity, str, d, d2, d3, (int)ClientManagers.moduleManager.nameTags.maximumRenderDistance.getValue(), flag);
               break;
            case "Custom":
               this.renderCustomNameTag(entity, str, d, d2, d3, (int)ClientManagers.moduleManager.nameTags.maximumRenderDistance.getValue(), flag);
         }
      } else {
         this.m_28017159(entity, str, d, d2, d3, 64);
      }

      if (flag2) {
         C_37925375.m_15324905();
      }
   }

   public void augustus$patch$EntityRenderer$renderNameTag(C_42232651 entity, double d, double d2, double d3) {
      if (this.m_03922611(entity)
         && (
            entity instanceof C_40996800
               ? !ClientManagers.moduleManager.antiStrike.shouldHidePlayerNameTags()
               : !ClientManagers.moduleManager.antiStrike.shouldHideOtherNameTags()
         )
         && entity.isRenderNameTag()) {
         this.m_28017159(entity, entity.m_33641726().m_42269114(), d, d2, d3, 64);
      }
   }

   @Inject(method = "m_98607533(Lnet/minecraft/unmapped/C_42232651;DDD)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderNameTag$0(C_42232651 value, double d, double d2, double d3, CallbackInfo ci) {
      this.augustus$patch$EntityRenderer$renderNameTag(value, d, d2, d3);
      ci.cancel();
   }

   public boolean augustus$patch$EntityRenderer$shouldRender(C_42232651 entity, C_93187338 camera, double d, double d2, double d3) {
      if (ShouldRenderEntityListener.postShouldRenderEntity(entity)) {
         return false;
      } else {
         C_82690114 entityBoundingBox = entity.m_41837471();
         if (entityBoundingBox.m_88345813() || entityBoundingBox.m_96315807() == 0.0) {
            entityBoundingBox = new C_82690114(
               entity.f_78826675 - 2.0,
               entity.f_31030949 - 2.0,
               entity.f_97691941 - 2.0,
               entity.f_78826675 + 2.0,
               entity.f_31030949 + 2.0,
               entity.f_97691941 + 2.0
            );
         }

         return entity.m_06081097(d, d2, d3) && (entity.f_80637786 || camera.m_81792172(entityBoundingBox));
      }
   }

   @Inject(
      method = "m_89292465(Lnet/minecraft/unmapped/C_42232651;Lnet/minecraft/unmapped/C_93187338;DDD)Z",
      at = @At("HEAD"),
      cancellable = true,
      require = 1
   )
   private void augustus$replace$shouldRender$1(C_42232651 value, C_93187338 value2, double d, double d2, double d3, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$EntityRenderer$shouldRender(value, value2, d, d2, d3);
      cir.setReturnValue(result);
   }

   public void augustusLambda$renderCustomNameTag$0(C_42232651 entity, FormattedUnicodeFontRenderer customFontRenderer, String str2, int n, double d, double d2, double d3, boolean flag, ShaderRenderPass shaderRenderPass) {
      this.renderCustomFontNameTagPass(entity, customFontRenderer, str2, n, d, d2, d3, 1, shaderRenderPass, flag);
   }

   public void augustusLambda$renderCustomNameTag$1(C_42232651 entity, FormattedUnicodeFontRenderer customFontRenderer, String str2, int n, double d, double d2, double d3, boolean flag, ShaderRenderPass shaderRenderPass2) {
      this.renderCustomFontNameTagPass(entity, customFontRenderer, str2, n, d, d2, d3, 2, shaderRenderPass2, flag);
   }

   public void augustusLambda$renderCustomNameTag$2(C_42232651 entity, FormattedUnicodeFontRenderer customFontRenderer, String str2, int n, double d, double d2, double d3, boolean flag, ShaderRenderPass shaderRenderPass3) {
      this.renderCustomFontNameTagPass(entity, customFontRenderer, str2, n, d, d2, d3, 2, shaderRenderPass3, flag);
   }

   public void augustusLambda$renderCustomNameTag$3(C_42232651 entity, FormattedUnicodeFontRenderer customFontRenderer, String str2, int n, double d, double d2, double d3, boolean flag, ShaderRenderPass shaderRenderPass4) {
      this.renderCustomFontNameTag(entity, customFontRenderer, str2, n, d, d2, d3, shaderRenderPass4, flag);
   }

   public void augustusLambda$renderCustomNameTag$4(C_42232651 entity, String str, int n, double d, double d2, double d3, boolean flag, ShaderRenderPass shaderRenderPass5) {
      this.renderScaledNameTagPass(entity, str, n, d, d2, d3, 1, shaderRenderPass5, flag);
   }

   public void augustusLambda$renderCustomNameTag$5(C_42232651 entity, String str, int n, double d, double d2, double d3, boolean flag, ShaderRenderPass shaderRenderPass6) {
      this.renderScaledNameTagPass(entity, str, n, d, d2, d3, 2, shaderRenderPass6, flag);
   }

   public void augustusLambda$renderCustomNameTag$6(C_42232651 entity, String str, int n, double d, double d2, double d3, boolean flag, ShaderRenderPass shaderRenderPass7) {
      this.renderScaledNameTagPass(entity, str, n, d, d2, d3, 2, shaderRenderPass7, flag);
   }

   public void augustusLambda$renderCustomNameTag$7(C_42232651 entity, String str, int n, double d, double d2, double d3, boolean flag, ShaderRenderPass shaderRenderPass8) {
      this.renderScaledNameTag(entity, str, n, d, d2, d3, shaderRenderPass8, flag);
   }

   public void augustusLambda$renderVanillaNameTag$8(C_42232651 entity, String str, double d, double d2, double d3, int n, boolean flag, ShaderRenderPass shaderRenderPass) {
      this.renderVanillaNameTagPass(entity, str, d, d2, d3, n, shaderRenderPass, flag);
   }

}
