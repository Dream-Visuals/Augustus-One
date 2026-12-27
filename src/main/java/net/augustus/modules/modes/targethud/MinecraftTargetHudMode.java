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
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.network.PlayerInfo;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.util.math.MathHelper;

public class MinecraftTargetHudMode extends AbstractTargetHudMode {
   private final ColorSetting backGroundColor;
   private final ColorSetting healthBackGroundColor;
   private final ColorSetting healthColor;
   private final ColorSetting textColor;

   public MinecraftTargetHudMode(TargetHud targetHud, SettingGroup doubleValue) {
      super(targetHud, doubleValue, "Minecraft", true);
      String str = this.getName() + "BackGroundColor";
      Color color = new Color(0, 0, 0, 180);
      String str2 = str;
      this.backGroundColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str2, color, doubleValue).withDisplayName("BackGroundColor"))
         .withVisibility(() -> this.isSelected());
      str = this.getName() + "HealthBackGroundColor";
      color = new Color(0, 0, 0);
      str2 = str;
      this.healthBackGroundColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str2, color, doubleValue).withDisplayName("HealthBackGroundColor"))
         .withVisibility(() -> this.isSelected());
      str = this.getName() + "HealthColor";
      color = new Color(255, 0, 0);
      str2 = str;
      this.healthColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str2, color, doubleValue).withDisplayName("HealthColor"))
         .withVisibility(() -> this.isSelected());
      str = this.getName() + "TextColor";
      color = new Color(255, 255, 255);
      str2 = str;
      this.textColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str2, color, doubleValue).withDisplayName("TextColor"))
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
   public void drawHudContent(ClientPlayerEntity clientPlayer, PlayerInfo networkPlayerInfo, Window sr) {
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
         GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
         if (shaderRenderPass == ShaderRenderPass.NONE) {
            StencilUtil.initStencilToWrite();
            StencilUtil.beginStencilWrite();
            RenderUtil.drawRoundedRect(50.0F, -50.0F, 150.0F, 50.0F, 8.0F, 1, Color.white);
            StencilUtil.readStencilBuffer(1);
            this.drawPlayerHead(networkPlayerInfo.getSkinTexture(), clientPlayer, isUpsideDownPlayer, 50, -50, 100);
            StencilUtil.uninitStencilBuffer();
         }

         byte b5 = 2;
         if (shaderRenderPass == ShaderRenderPass.NONE) {
            GlStateManager.pushMatrix();
            GlStateManager.scalef(b5, b5, 1.0F);
            TextRenderer fontRendererObj = mc.textRenderer;
            String name2 = clientPlayer.getGameProfile().getName();
            int n = -145 / b5;
            fontRendererObj.draw(name2, n, -45 / b5, this.textColor.getColorInt(0));
            GlStateManager.popMatrix();
         }

         this.renderHealthBar(clientPlayer, shaderRenderPass);
         this.renderEquipment(clientPlayer, shaderRenderPass, b5);
         BlurShadowManager.enableNormalPassOnce();
      });
      GlStateManager.enableTexture();
      GlStateManager.disableBlend();
   }

   private void renderHealthBar(ClientPlayerEntity clientPlayer, ShaderRenderPass shaderRenderPass) {
      short s = 190;
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         this.updateHealthAnimation(clientPlayer, this.getPlayerHealth(clientPlayer));
      }

      float f = this.currentHealth / clientPlayer.getMaxHealth();
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         float f2 = this.previousHealth / clientPlayer.getMaxHealth();
         this.healthAnimation.setBounds(s * f2, 0.0F, s * f, 0.0F);
      }

      if (shaderRenderPass != ShaderRenderPass.BLUR
         && s * f > -150.0F
         && mc.getCurrentServerEntry() != null
         && !mc.getCurrentServerEntry().ip.contains("gommehd.net")) {
         BlurShadowSettings blurShadowSettings = ((TargetHud)this.parentModule).blurShadowSettings;
         int colorInt = this.healthBackGroundColor.getColorInt(0);
         RenderUtil.drawRoundedRect(-150.0F, -17.0F, 40.0F, 3.0F, 3.0F, 1, blurShadowSettings.resolvePassColor(shaderRenderPass, colorInt));
         float f3 = MathHelper.clamp(-150.0F + this.healthAnimation.updateX(), -150.0F, 40.0F);
         blurShadowSettings = ((TargetHud)this.parentModule).blurShadowSettings;
         int colorInt2 = this.healthColor.getColorInt(0);
         RenderUtil.drawRoundedRect(-150.0F, -17.0F, f3, 3.0F, 3.0F, 1, blurShadowSettings.resolvePassColor(shaderRenderPass, colorInt2));
      }
   }

   private void renderEquipment(ClientPlayerEntity clientPlayer, ShaderRenderPass shaderRenderPass, int n) {
      if (shaderRenderPass != ShaderRenderPass.BLUR) {
         int n2 = -2;
         if (mc.getCurrentServerEntry() != null && !mc.getCurrentServerEntry().ip.contains("gommehd.net")) {
            n2 += 10;
         }

         GlStateManager.pushMatrix();
         GlStateManager.scalef(n, n, 1.0F);
         GlStateManager.pushMatrix();
         GlStateManager.enableRescaleNormal();
         GlStateManager.enableBlend();
         GlStateManager.blendFuncSeparate(770, 771, 1, 0);
         Lighting.turnOnGui();
         if (clientPlayer.getArmor(3) != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.getArmor(3), -77, n2, false);
         }

         if (clientPlayer.getArmor(2) != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.getArmor(2), -59, n2, false);
         }

         if (clientPlayer.getArmor(1) != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.getArmor(1), -41, n2, false);
         }

         if (clientPlayer.getArmor(0) != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.getArmor(0), -23, n2, false);
         }

         if (clientPlayer.getItemInHand() != null) {
            RenderUtil.renderItemIntoGuiElevated(clientPlayer.getItemInHand(), 0, n2 - 1, false);
         }

         // Portage : l'éclairage GUI restait allumé → les HUD dessinés ensuite (OneClient) devenaient noirs.
         Lighting.turnOff();
         GlStateManager.disableRescaleNormal();
         GlStateManager.disableBlend();
         GlStateManager.popMatrix();
         GlStateManager.popMatrix();
      }
   }
}
