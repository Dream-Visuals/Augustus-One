package net.augustus.modules.render;

import fr.augustusfabric.added.GlStateManagerStatics;
import java.awt.Color;
import net.augustus.events.EventRenderGuiBackground;
import net.augustus.events.listeners.RenderGuiBackgroundListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.options.CustomGuiBgScreenOption;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_85740840;

public class CustomGuiBGColor extends Module implements RenderGuiBackgroundListener {
   public CustomGuiBGColor() {
      super("CustomGuiBGColor", "EinstellbareFenserHintergrundfarbe", new Color(235, 190, 127), Categorys.RENDER);
      new MultiOptionSetting(this, "Guis", CustomGuiBgScreenOption.values());

      for (CustomGuiBgScreenOption customGuiBgScreenOption : CustomGuiBgScreenOption.values()) {
         SettingGroup settingGroup = new SettingGroup(this, customGuiBgScreenOption.getName(), true);
         String str = customGuiBgScreenOption.getName() + "Color";
         Color color2 = new Color(0, 0, 0, 50);
         CustomGuiBgScreenOption.setBackgroundColorSetting(
            customGuiBgScreenOption, (ColorSetting)new ColorSetting(this, str, color2, settingGroup).withDisplayName("Color")
         );
         CustomGuiBgScreenOption.setBlurSetting(
            customGuiBgScreenOption,
            (BooleanValue)new BooleanValue(this, customGuiBgScreenOption.getName() + "Blur", false, settingGroup).withDisplayName("Blur")
         );
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(54);
   }

   @Override
   public void onRenderGuiBackground(EventRenderGuiBackground event) {
      C_85740840 guiScreen = event.getGuiScreen();

      for (CustomGuiBgScreenOption customGuiBgScreenOption : CustomGuiBgScreenOption.values()) {
         if (customGuiBgScreenOption.isSelected() && (Boolean)CustomGuiBgScreenOption.getScreenMatcher(customGuiBgScreenOption).apply(guiScreen)) {
            boolean isGuiLayerEnabled = BlurShadowManager.isGuiLayerEnabled();
            BlurShadowManager.disableGuiLayer();
            int alphaFunc = GlStateManagerStatics.getAlphaFunc();
            float alphaRef = GlStateManagerStatics.getAlphaRef();
            C_37925375.m_65380947(alphaFunc, 0.0F);
            BlurShadowManager.enableOneShotPass(CustomGuiBgScreenOption.getBlurSetting(customGuiBgScreenOption).getValue(), false);
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> renderGuiBackgroundPass(guiScreen, customGuiBgScreenOption, shaderRenderPass));
            C_37925375.m_65380947(alphaFunc, alphaRef);
            if (isGuiLayerEnabled) {
               BlurShadowManager.enableGuiLayer();
            }

            event.cancel();
            return;
         }
      }
   }

   private static void renderGuiBackgroundPass(C_85740840 screen, CustomGuiBgScreenOption customGuiBgScreenOption, ShaderRenderPass shaderRenderPass) {
      if (shaderRenderPass == ShaderRenderPass.BLUR) {
         RenderUtil.drawRect(0, 0, screen.f_05230747, screen.f_07021018, -1);
      } else {
         RenderUtil.drawRect(
            0, 0, screen.f_05230747, screen.f_07021018, CustomGuiBgScreenOption.getBackgroundColorSetting(customGuiBgScreenOption).getColorInt(0)
         );
      }
   }
}
