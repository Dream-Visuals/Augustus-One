package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.util.math.MathHelper;

public class Coordinates extends Module implements RenderListener {
   private final DoubleValue posX = new DoubleValue(this, "PosX", 0.0, 0.0, 100.0, 2);
   private final DoubleValue posY = new DoubleValue(this, "PosY", 0.0, 0.0, 100.0, 2);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 1);
   private final ColorSetting labelColor = new ColorSetting(this, "Color1", new Color(85, 85, 85));
   private final ColorSetting valueColor = new ColorSetting(this, "Color2", new Color(-1));
   private final BooleanValue backGround = new BooleanValue(this, "BackGround", true);
   private final ColorSetting backgroundColor;
   private final BlurShadowSettings backGround2;

   public Coordinates() {
      super("Coordinates", "Koordinaten", new Color(209, 69, 81), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "BackGroundColor", new Color(0, 0, 0, 100));
      BooleanValue backGround3 = this.backGround;
      BooleanValue booleanValue = backGround3;
      this.backgroundColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue.getValue());
      BlurShadowSettings blurShadowSettings2 = new BlurShadowSettings(this, "BackGround").withCustomShadowColor(Color.black);
      backGround3 = this.backGround;
      BooleanValue booleanValue2 = backGround3;
      this.backGround2 = (BlurShadowSettings)blurShadowSettings2.withVisibility(() -> booleanValue2.getValue());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      int n = ClientManagers.moduleManager.protector.isToggled()
         ? MathHelper.floor(mc.player.x) + ClientManagers.moduleManager.protector.getRandomXOffset()
         : MathHelper.floor(mc.player.x);
      int n2 = MathHelper.floor(mc.player.y);
      int n3 = ClientManagers.moduleManager.protector.isToggled()
         ? MathHelper.floor(mc.player.z) + ClientManagers.moduleManager.protector.getRandomZOffset()
         : MathHelper.floor(mc.player.z);
      int n4 = this.labelColor.getColorInt(0);
      int n5 = this.valueColor.getColorInt(0);
      GlStateManager.pushMatrix();
      GlStateManager.scaled(1.0 / sr.getScale(), 1.0 / sr.getScale(), 1.0);
      GlStateManager.scaled(this.scale.getValue(), this.scale.getValue(), 1.0);
      double d = mc.width / this.scale.getValue();
      double d2 = mc.height / this.scale.getValue();
      int n9 = MathHelper.ceil(d);
      int n10 = MathHelper.ceil(d2);
      String str = "X: " + n + "  Y: " + n2 + "  Z: " + n3;
      float f2 = mc.textRenderer.getWidth(str);
      int n6 = (int)((n9 - f2) * (this.posX.getValue() / 100.0));
      int n7 = (int)((n10 - mc.textRenderer.fontHeight) * (this.posY.getValue() / 100.0));
      int n8 = this.backgroundColor.getColorInt(0);
      boolean flag = this.backGround.getValue() && this.backGround2.isBlurActive();
      boolean flag2;
      if (this.backGround.getValue()) {
         if (this.backGround2.isShadowActive()) {
            flag2 = true;
         } else {
            flag2 = false;
         }
      } else {
         flag2 = false;
      }

      BlurShadowManager.enableOneShotPass(flag, flag2);
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderCoordinatesPass(n6, n7, f2, n8, n, n2, n4, n5, n3, shaderRenderPass));
      GlStateManager.popMatrix();
      RenderUtil.resetGlColorState();
   }

   private void renderCoordinatesPass(int n, int n2, float f, int n3, int n4, int n5, int n6, int n7, int n8, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         if (this.backGround.getValue()) {
            RenderUtil.drawRect(n - 1, n2 - 1, n + f + 1.0F, n2 + mc.textRenderer.fontHeight, n3);
         }

         float stringWidth = mc.textRenderer.getWidth("" + n4);
         float stringWidth2 = mc.textRenderer.getWidth("" + n5);
         mc.textRenderer.drawWithShadow("X: ", n, n2, n6);
         mc.textRenderer.drawWithShadow("" + n4, n + 11, n2, n7);
         mc.textRenderer.drawWithShadow("  Y: ", n + 11 + stringWidth, n2, n6);
         mc.textRenderer.drawWithShadow("" + n5, n + 11 + stringWidth + 17.0F, n2, n7);
         mc.textRenderer.drawWithShadow("  Z: ", n + 11 + stringWidth + 17.0F + stringWidth2, n2, n6);
         mc.textRenderer.drawWithShadow("" + n8, n + 11 + stringWidth + 17.0F + stringWidth2 + 17.0F, n2, n7);
      } else {
         RenderUtil.drawRect(
            n - 1, n2 - 1, n + f + 1.0F, n2 + mc.textRenderer.fontHeight, this.backGround2.resolveShadowColor(ColorUtil.resolvePassColor(shaderRenderPass, n3))
         );
      }
   }
}
