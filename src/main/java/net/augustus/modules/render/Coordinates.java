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
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;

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
      final BooleanValue backGround3 = this.backGround;
      this.backgroundColor = (ColorSetting)colorSetting.withVisibility(() -> backGround3.getValue());
      BlurShadowSettings blurShadowSettings2 = new BlurShadowSettings(this, "BackGround").withCustomShadowColor(Color.black);
      final BooleanValue backGround4 = this.backGround;
      this.backGround2 = (BlurShadowSettings)blurShadowSettings2.withVisibility(() -> backGround4.getValue());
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
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      int n = ClientManagers.moduleManager.protector.isToggled()
         ? C_45510667.m_80489169(mc.f_28396371.f_78826675) + ClientManagers.moduleManager.protector.getRandomXOffset()
         : C_45510667.m_80489169(mc.f_28396371.f_78826675);
      int n2 = C_45510667.m_80489169(mc.f_28396371.f_31030949);
      int n3 = ClientManagers.moduleManager.protector.isToggled()
         ? C_45510667.m_80489169(mc.f_28396371.f_97691941) + ClientManagers.moduleManager.protector.getRandomZOffset()
         : C_45510667.m_80489169(mc.f_28396371.f_97691941);
      int n4 = this.labelColor.getColorInt(0);
      int n5 = this.valueColor.getColorInt(0);
      C_37925375.m_55305366();
      C_37925375.m_55521633(1.0 / sr.m_51467571(), 1.0 / sr.m_51467571(), 1.0);
      C_37925375.m_55521633(this.scale.getValue(), this.scale.getValue(), 1.0);
      double d = mc.f_31800787 / this.scale.getValue();
      double d2 = mc.f_74192110 / this.scale.getValue();
      int n9 = C_45510667.m_78771816(d);
      int n10 = C_45510667.m_78771816(d2);
      String str = "X: " + n + "  Y: " + n2 + "  Z: " + n3;
      float f2 = mc.f_21497584.m_09235706(str);
      int n6 = (int)((n9 - f2) * (this.posX.getValue() / 100.0));
      int n7 = (int)((n10 - mc.f_21497584.f_30706543) * (this.posY.getValue() / 100.0));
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
      C_37925375.m_23590488();
      RenderUtil.resetGlColorState();
   }

   private void renderCoordinatesPass(int n, int n2, float f, int n3, int n4, int n5, int n6, int n7, int n8, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.NONE) {
         if (this.backGround.getValue()) {
            RenderUtil.drawRect((float)(n - 1), (float)(n2 - 1), n + f + 1.0F, (float)(n2 + mc.f_21497584.f_30706543), n3);
         }

         float stringWidth = mc.f_21497584.m_09235706("" + n4);
         float stringWidth2 = mc.f_21497584.m_09235706("" + n5);
         mc.f_21497584.m_27673420("X: ", n, n2, n6);
         mc.f_21497584.m_27673420("" + n4, n + 11, n2, n7);
         mc.f_21497584.m_27673420("  Y: ", n + 11 + stringWidth, n2, n6);
         mc.f_21497584.m_27673420("" + n5, n + 11 + stringWidth + 17.0F, n2, n7);
         mc.f_21497584.m_27673420("  Z: ", n + 11 + stringWidth + 17.0F + stringWidth2, n2, n6);
         mc.f_21497584.m_27673420("" + n8, n + 11 + stringWidth + 17.0F + stringWidth2 + 17.0F, n2, n7);
      } else {
         RenderUtil.drawRect(
            (float)(n - 1),
            (float)(n2 - 1),
            n + f + 1.0F,
            (float)(n2 + mc.f_21497584.f_30706543),
            this.backGround2.resolveShadowColor(ColorUtil.resolvePassColor(shaderRenderPass, n3))
         );
      }
   }
}
