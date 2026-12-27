package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.math.NumberFormatUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class BreakIndicator extends Module implements RenderListener {
   private final DoubleValue decimalPlaces = new DoubleValue(this, "DecimalPlaces", 1.0, 0.0, 4.0, 0);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 2);
   private final DoubleValue posX = new DoubleValue(this, "PosX", 52.0, 0.0, 100.0, 2);
   private final DoubleValue posY = new DoubleValue(this, "PosY", 50.0, 0.0, 100.0, 2);
   private final ColorSetting color2 = new ColorSetting(this, "Color", Color.white);
   private final BooleanValue backGround = new BooleanValue(this, "BackGround", true);
   private final ColorSetting backgroundColor;
   private final BlurShadowSettings blurShadowSettings;
   private final StringValue toggleAnimationMode;
   private final DoubleValue animationTime;
   private final AnimationUtil toggleAnimation;
   private float lastBlockDamage;

   public BreakIndicator() {
      super("BreakIndicator", "BlockBrechAnzeige", new Color(50, 168, 123), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "BackGroundColor", new Color(0, 0, 0, 100));
      BooleanValue backGround2 = this.backGround;
      this.backgroundColor = (ColorSetting)colorSetting.withVisibility(() -> backGround2.getValue());
      this.blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black);
      this.toggleAnimationMode = new StringValue(this, "ToggleAnimation", "easeInOutCubic", AnimationUtil.getEasingNames(true));
      this.animationTime = new DoubleValue(this, "AnimationTime", 500.0, 0.0, 1000.0, 0).visibleWhen(() -> this.isAnimationTimeVisible());
      this.toggleAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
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
      float f2 = mc.f_81460813 != null && mc.f_17639899.f_02920086 && mc.f_81460813.f_92820457 == C_25850426.f_13890456
         ? mc.f_17639899.getCurBlockDamageMP()
         : 0.0F;
      if (f2 > 0.0F && this.lastBlockDamage == 0.0F) {
         this.toggleAnimation.start((int)this.animationTime.getValue(), AnimationUtil.parseEasingType(this.toggleAnimationMode.getSelectedValue()), 1, true);
      } else if (f2 == 0.0F && this.lastBlockDamage > 0.0F) {
         this.toggleAnimation.start((int)this.animationTime.getValue(), AnimationUtil.parseEasingType(this.toggleAnimationMode.getSelectedValue()), 0, true);
      }

      this.lastBlockDamage = f2;
      if (this.toggleAnimation.getLinearProgress() != 1.0 && !this.toggleAnimationMode.getSelectedValue().equals("None") || f2 != 0.0F) {
         C_37925375.m_55305366();
         C_37925375.m_77345436(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0F);
         String str = NumberFormatUtil.formatDecimal(mc.f_17639899.getCurBlockDamageMP() * 100.0F, Math.max((int)this.decimalPlaces.getValue(), 0)) + "%";
         float f3 = (mc.f_21497584.m_09235706(str) + 4) / 2.0F;
         C_37925375.m_89474766(
            f3 * this.scale.getValue() + this.posX.getValue() / 100.0 * (mc.f_31800787 - f3 * 2.0F * this.scale.getValue()),
            6.0 * this.scale.getValue() + this.posY.getValue() / 100.0 * (mc.f_74192110 - 12.0 * this.scale.getValue()),
            0.0
         );
         C_37925375.m_55521633(this.scale.getValue(), this.scale.getValue(), 1.0);
         double easedProgress = this.toggleAnimation.getEasedProgress();
         if (this.toggleAnimation.getLinearProgress() < 1.0) {
            C_37925375.m_55521633(easedProgress, easedProgress, 1.0);
         }

         int n;
         if (this.backGround.getValue()) {
            n = this.backgroundColor.getColorInt(0);
         } else {
            n = 0;
         }

         int n2 = n;
         int colorInt = this.color2.getColorInt(0);
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> {
            if (this.backGround.getValue()) {
               double d = -f3;
               double d2 = f3;
               BlurShadowSettings blurShadowSettings2 = this.blurShadowSettings;
               int n3 = ColorUtil.resolvePassColor(shaderRenderPass, n2);
               RenderUtil.drawRect(d, -6.0, d2, 6.0, blurShadowSettings2.resolvePassColor(shaderRenderPass, n3));
            }

            if (shaderRenderPass != ShaderRenderPass.BLUR) {
               mc.f_21497584.drawStringUnfiltered(str, -f3 + 2.0F, -3.5F, colorInt);
            }
         });
         C_37925375.m_23590488();
         RenderUtil.resetGlColorState();
      }
   }

   private boolean isAnimationTimeVisible() {
      return !this.toggleAnimationMode.getSelectedValue().equals("None");
   }
}
