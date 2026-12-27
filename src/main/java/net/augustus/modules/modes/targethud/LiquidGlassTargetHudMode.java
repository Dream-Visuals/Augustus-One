package net.augustus.modules.modes.targethud;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.font.FontManager;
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
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class LiquidGlassTargetHudMode extends AbstractTargetHudMode {
   private final ColorSetting glassColor;
   private final ColorSetting borderColor;
   private final ColorSetting healthGradientStart;
   private final ColorSetting healthGradientEnd;
   private final ColorSetting healthBackGroundColor;
   private final ColorSetting textColor;
   private final ColorSetting glowColor;

   public LiquidGlassTargetHudMode(TargetHud targetHud, SettingGroup doubleValue) {
      super(targetHud, doubleValue, "LiquidGlass", false);
      String str = this.getName() + "GlassColor";
      Color color = new Color(255, 255, 255, 40);
      String str2 = str;
      this.glassColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str2, color, doubleValue).withDisplayName("GlassColor"))
         .withVisibility(() -> this.isSelected());
      str = this.getName() + "BorderColor";
      color = new Color(255, 255, 255, 80);
      str2 = str;
      this.borderColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str2, color, doubleValue).withDisplayName("BorderColor"))
         .withVisibility(() -> this.isSelected());
      String str5 = this.getName() + "HealthGradientStart";
      color = new Color(0, 122, 255);
      str2 = str5;
      ColorSetting colorSetting5 = new ColorSetting(targetHud, str2, color, doubleValue);
      colorSetting5 = (ColorSetting)colorSetting5.withDisplayName("HealthGradientStart");
      this.healthGradientStart = (ColorSetting)colorSetting5.withVisibility(() -> this.isSelected());
      str5 = this.getName() + "HealthGradientEnd";
      color = new Color(52, 199, 89);
      str2 = str5;
      colorSetting5 = new ColorSetting(targetHud, str2, color, doubleValue);
      colorSetting5 = (ColorSetting)colorSetting5.withDisplayName("HealthGradientEnd");
      this.healthGradientEnd = (ColorSetting)colorSetting5.withVisibility(() -> this.isSelected());
      str5 = this.getName() + "HealthBackGroundColor";
      color = new Color(255, 255, 255, 30);
      str2 = str5;
      colorSetting5 = new ColorSetting(targetHud, str2, color, doubleValue);
      colorSetting5 = (ColorSetting)colorSetting5.withDisplayName("HealthBackGroundColor");
      this.healthBackGroundColor = (ColorSetting)colorSetting5.withVisibility(() -> this.isSelected());
      str = this.getName() + "TextColor";
      color = new Color(255, 255, 255, 230);
      str2 = str;
      this.textColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str2, color, doubleValue).withDisplayName("TextColor"))
         .withVisibility(() -> this.isSelected());
      str = this.getName() + "GlowColor";
      color = new Color(0, 122, 255, 100);
      str2 = str;
      this.glowColor = (ColorSetting)((ColorSetting)new ColorSetting(targetHud, str2, color, doubleValue).withDisplayName("GlowColor"))
         .withVisibility(() -> this.isSelected());
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new LiquidGlassTargetHudMode((TargetHud)obj, (SettingGroup)obj2);
   }

   @Override
   public int getHalfWidth() {
      return 130;
   }

   @Override
   public int getHalfHeight() {
      return 50;
   }

   @Override
   public void drawHudContent(ClientPlayerEntity clientPlayer, PlayerInfo networkPlayerInfo, Window sr) {
      boolean isUpsideDownPlayer = this.isUpsideDownPlayer(clientPlayer);
      int halfWidth = this.getHalfWidth();
      int halfHeight = this.getHalfHeight();
      int colorInt = this.glassColor.getColorInt(0);
      BlurShadowManager.enableOneShotPass(true, ((TargetHud)this.parentModule).blurShadowSettings.isShadowActive());
      BlurShadowManager.submitRenderTask(
         true, shaderRenderPass -> this.renderGlassCard(colorInt, halfWidth, halfHeight, clientPlayer, networkPlayerInfo, isUpsideDownPlayer, shaderRenderPass)
      );
      this.renderPlayerName(clientPlayer);
   }

   private void renderBorder(int n, int n2) {
      int colorInt = this.borderColor.getColorInt(0);
      RenderUtil.drawRoundedRectOutline(-n, -n2, n, n2, 25.0F, 1, 2, colorInt);
   }

   private void renderAvatar(ClientPlayerEntity clientPlayer, PlayerInfo networkPlayerInfo, boolean flag) {
      int hurtTime = clientPlayer.damagedTimer;
      byte b = 70;
      byte b2 = -115;
      byte b3 = -35;
      if (hurtTime > 0) {
         Color color = new Color(255, 59, 48, Math.min(30 * hurtTime, 255));
         int n = b2 - 5;
         int n2 = b3 - 5;
         RenderUtil.drawRoundedRect(n, n2, n + b + 10, n2 + b + 10, 20.0F, 1, color);
      } else {
         int colorInt = this.glowColor.getColorInt(0);
         int n3 = b2 - 3;
         int n4 = b3 - 3;
         RenderUtil.drawRoundedRect(n3, n4, n3 + b + 6, n4 + b + 6, 18.0F, 1, colorInt);
      }

      StencilUtil.initStencilToWrite();
      StencilUtil.beginStencilWrite();
      RenderUtil.drawRoundedRectGl(b2, b3, b2 + b, b3 + b, 15.0F, 1, true, true, true, true, Color.white.getRGB());
      StencilUtil.readStencilBuffer(1);
      GlStateManager.clearColor();
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.drawPlayerHead(networkPlayerInfo.getSkinTexture(), clientPlayer, flag, b2, b3, b);
      StencilUtil.uninitStencilBuffer();
      if (hurtTime > 0) {
         float f = 1.0F + hurtTime / 20.0F * 0.1F;
         GL11.glPushMatrix();
         GL11.glTranslatef(b2 + b / 2.0F, b3 + b / 2.0F, 0.0F);
         GL11.glScalef(f, f, 1.0F);
         GL11.glTranslatef(-(b2 + b / 2.0F), -(b3 + b / 2.0F), 0.0F);
         Color color2 = new Color(255, 59, 48, 15 * hurtTime);
         RenderUtil.drawRoundedRect(b2, b3, b2 + b, b3 + b, 15.0F, 1, color2);
         GL11.glPopMatrix();
      }
   }

   private void renderHealthBar(ClientPlayerEntity clientPlayer, ShaderRenderPass shaderRenderPass) {
      int halfWidth = this.getHalfWidth();
      this.getHalfHeight();
      int n = (int)(halfWidth * 2 * 0.55);
      byte b = 8;
      byte b2 = -25;
      byte b3 = 15;
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         this.updateHealthAnimation(clientPlayer, this.getPlayerHealth(clientPlayer));
      }

      float f = this.currentHealth / clientPlayer.getMaxHealth();
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         float f2 = this.previousHealth / clientPlayer.getMaxHealth();
         f2 = MathHelper.clamp(f2, 0.0F, 1.0F);
         this.healthAnimation.setBounds(n * f2, 0.0F, n * f, 0.0F);
      }

      if (shaderRenderPass != ShaderRenderPass.BLUR) {
         int n2 = ((TargetHud)this.parentModule).blurShadowSettings.resolvePassColor(shaderRenderPass, this.healthBackGroundColor.getColorInt(0));
         RenderUtil.drawRoundedRect(b2, b3, b2 + n, b3 + b, 4.0F, 1, n2);
         float f3 = MathHelper.clamp(this.healthAnimation.updateX(), 0.0F, n);
         if (f3 > 1.0F) {
            this.drawGradientHealthFill(b2, b3, f3, b, shaderRenderPass);
         }
      }
   }

   private void drawGradientHealthFill(int n, int n2, float f, int n3, ShaderRenderPass shaderRenderPass) {
      BlurShadowSettings blurShadowSettings = ((TargetHud)this.parentModule).blurShadowSettings;
      int n4 = blurShadowSettings.resolvePassColor(shaderRenderPass, this.healthGradientStart.getColorInt(0));
      blurShadowSettings = ((TargetHud)this.parentModule).blurShadowSettings;
      int n5 = blurShadowSettings.resolvePassColor(shaderRenderPass, this.healthGradientEnd.getColorInt(0));
      GlStateManager.enableBlend();
      GlStateManager.disableTexture();
      GlStateManager.blendFuncSeparate(770, 771, 1, 0);
      GlStateManager.shadeModel(7425);
      float f2 = (n4 >> 16 & 0xFF) / 255.0F;
      float f3 = (n4 >> 8 & 0xFF) / 255.0F;
      float f4 = (n4 & 0xFF) / 255.0F;
      float f5 = (n4 >> 24 & 0xFF) / 255.0F;
      float f6 = (n5 >> 16 & 0xFF) / 255.0F;
      float f7 = (n5 >> 8 & 0xFF) / 255.0F;
      float f8 = (n5 & 0xFF) / 255.0F;
      float f9 = (n5 >> 24 & 0xFF) / 255.0F;
      GL11.glBegin(7);
      GlStateManager.color4f(f2, f3, f4, f5);
      GL11.glVertex2d(n, n2);
      GL11.glVertex2d(n, n2 + n3);
      GlStateManager.color4f(f6, f7, f8, f9);
      GL11.glVertex2d(n + f, n2 + n3);
      GL11.glVertex2d(n + f, n2);
      GL11.glEnd();
      GlStateManager.shadeModel(7424);
      GlStateManager.enableTexture();
      GlStateManager.disableBlend();
   }

   private void renderPlayerName(ClientPlayerEntity clientPlayer) {
      GlStateManager.blendFuncSeparate(770, 771, 1, 1);
      String name2 = clientPlayer.getGameProfile().getName();
      int stringWidth = (int)FontManager.rubikBold32.getStringWidth(name2);
      FontManager.rubikBold32.drawString(name2, -25.0, -35.0, this.textColor.getColorInt(0));
   }

   private void renderGlassCard(
      int n, int n2, int n3, ClientPlayerEntity clientPlayer, PlayerInfo networkPlayerInfo, boolean flag, ShaderRenderPass shaderRenderPass
   ) {
      int n5 = ((TargetHud)this.parentModule).blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n));
      RenderUtil.drawRoundedRect(-n2, -n3, n2, n3, 25.0F, 1, n5);
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         this.renderBorder(n2, n3);
      }

      if (shaderRenderPass == ShaderRenderPass.NONE) {
         this.renderAvatar(clientPlayer, networkPlayerInfo, flag);
      }

      this.renderHealthBar(clientPlayer, shaderRenderPass);
   }
}
