package net.augustus.modules.modes.targethud;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.modules.render.TargetHud;
import net.augustus.render.RenderUtil;
import net.augustus.render.StencilUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_97147141;

public class MinecraftTargetHudMode extends AbstractTargetHudMode {
   private final ColorSetting backGroundColor;
   private final ColorSetting healthBackGroundColor;
   private final ColorSetting healthColor;
   private final ColorSetting textColor;

   public MinecraftTargetHudMode(TargetHud targetHud, SettingGroup doubleValue) {
      super(targetHud, doubleValue, "Minecraft", true);
      String str = this.getName() + "BackGroundColor";
      Color color = new Color(0, 0, 0, 180);
      this.backGroundColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str, color, doubleValue).withDisplayName("BackGroundColor"))
         .withVisibility(() -> this.isSelected());
      str = this.getName() + "HealthBackGroundColor";
      color = new Color(0, 0, 0);
      this.healthBackGroundColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str, color, doubleValue).withDisplayName("HealthBackGroundColor"))
         .withVisibility(() -> this.isSelected());
      str = this.getName() + "HealthColor";
      color = new Color(255, 0, 0);
      this.healthColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str, color, doubleValue).withDisplayName("HealthColor"))
         .withVisibility(() -> this.isSelected());
      str = this.getName() + "TextColor";
      color = new Color(255, 255, 255);
      this.textColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str, color, doubleValue).withDisplayName("TextColor"))
         .withVisibility(() -> this.isSelected());
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new MinecraftTargetHudMode((TargetHud)obj, (SettingGroup)obj2);
   }

   @Override
   public int getHalfWidth() {
      return 156;
   }

   @Override
   public int getHalfHeight() {
      return 56;
   }

   @Override
   public void drawHudContent(C_23527099 clientPlayer, C_97147141 networkPlayerInfo, C_43718703 sr) {
      boolean isUpsideDownPlayer = this.isUpsideDownPlayer(clientPlayer);
      int colorInt = this.backGroundColor.getColorInt(0);
      BlurShadowManager.enableOneShotPass(
         ((TargetHud)this.parentModule).blurShadowSettings.isBlurActive(), ((TargetHud)this.parentModule).blurShadowSettings.isShadowActive()
      );
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> {
         float f = -this.getHalfWidth();
         float f2 = -this.getHalfHeight();
         float halfWidth = this.getHalfWidth();
         float halfHeight = this.getHalfHeight();
         BlurShadowSettings blurShadowSettings = ((TargetHud)this.parentModule).blurShadowSettings;
         int n2 = ColorUtil.resolvePassColor(shaderRenderPass, colorInt);
         RenderUtil.drawRoundedRect(f, f2, halfWidth, halfHeight, 10.0F, 1, blurShadowSettings.resolvePassColor(shaderRenderPass, n2));
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         if (shaderRenderPass == ShaderRenderPass.NONE) {
            StencilUtil.initStencilToWrite();
            StencilUtil.beginStencilWrite();
            RenderUtil.drawRoundedRect(50.0F, -50.0F, 150.0F, 50.0F, 8.0F, 1, Color.white);
            StencilUtil.readStencilBuffer(1);
            this.drawPlayerHead(networkPlayerInfo.m_29959732(), clientPlayer, isUpsideDownPlayer, 50, -50, 100);
            StencilUtil.uninitStencilBuffer();
         }

         byte b5 = 2;
         if (shaderRenderPass == ShaderRenderPass.NONE) {
            C_37925375.m_55305366();
            C_37925375.m_77345436(b5, b5, 1.0F);
            C_23014920 fontRendererObj = mc.f_21497584;
            String name2 = clientPlayer.m_37763343().getName();
            int n = -145 / b5;
            fontRendererObj.m_72964882(name2, n, -45 / b5, this.textColor.getColorInt(0));
            C_37925375.m_23590488();
         }

         this.renderHealthBar(clientPlayer, shaderRenderPass);
         this.renderEquipment(clientPlayer, shaderRenderPass, b5);
         BlurShadowManager.enableNormalPassOnce();
      });
      C_37925375.m_33736929();
      C_37925375.m_72824863();
   }

   private void renderHealthBar(C_23527099 clientPlayer, ShaderRenderPass shaderRenderPass) {
      short s = 190;
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         this.updateHealthAnimation(clientPlayer, this.getPlayerHealth(clientPlayer));
      }

      float f = this.currentHealth / clientPlayer.m_42484344();
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         float f2 = this.previousHealth / clientPlayer.m_42484344();
         this.healthAnimation.setBounds(s * f2, 0.0F, s * f, 0.0F);
      }

      if (shaderRenderPass != ShaderRenderPass.BLUR && s * f > -150.0F && mc.m_73689431() != null && !mc.m_73689431().f_01631523.contains("gommehd.net")) {
         BlurShadowSettings blurShadowSettings = ((TargetHud)this.parentModule).blurShadowSettings;
         int colorInt = this.healthBackGroundColor.getColorInt(0);
         RenderUtil.drawRoundedRect(-150.0F, -17.0F, 40.0F, 3.0F, 3.0F, 1, blurShadowSettings.resolvePassColor(shaderRenderPass, colorInt));
         float f3 = C_45510667.m_08389758(-150.0F + this.healthAnimation.updateX(), -150.0F, 40.0F);
         blurShadowSettings = ((TargetHud)this.parentModule).blurShadowSettings;
         int colorInt2 = this.healthColor.getColorInt(0);
         RenderUtil.drawRoundedRect(-150.0F, -17.0F, f3, 3.0F, 3.0F, 1, blurShadowSettings.resolvePassColor(shaderRenderPass, colorInt2));
      }
   }

   private void renderEquipment(C_23527099 clientPlayer, ShaderRenderPass shaderRenderPass, int n) {
      if (shaderRenderPass != ShaderRenderPass.BLUR) {
         int n2 = -2;
         if (mc.m_73689431() != null && !mc.m_73689431().f_01631523.contains("gommehd.net")) {
            n2 += 10;
         }

         C_37925375.m_55305366();
         C_37925375.m_77345436(n, n, 1.0F);
         C_37925375.m_55305366();
         C_37925375.m_64123799();
         C_37925375.m_94088189();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_14999373.m_28358909();
         if (clientPlayer.m_37372558(3) != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.m_37372558(3), -77, n2, false);
         }

         if (clientPlayer.m_37372558(2) != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.m_37372558(2), -59, n2, false);
         }

         if (clientPlayer.m_37372558(1) != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.m_37372558(1), -41, n2, false);
         }

         if (clientPlayer.m_37372558(0) != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.m_37372558(0), -23, n2, false);
         }

         if (clientPlayer.m_01577449() != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.m_01577449(), 0, n2 - 1, false);
         }

         C_14999373.m_94129982();
         C_37925375.m_73776498();
         C_37925375.m_72824863();
         C_37925375.m_23590488();
         C_37925375.m_23590488();
      }
   }
}
