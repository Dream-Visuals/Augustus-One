package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;

public class Chat extends Module implements RenderListener {
   public final BooleanValue remove = new BooleanValue(this, "Remove", false);
   public final BooleanValue noChatLimit = (BooleanValue)new BooleanValue(this, "NoChatLimit", true).withVisibility(() -> this.isNoChatLimitVisible());
   public final BooleanValue fontShadow;
   public final BooleanValue backGround;
   public final BooleanValue customBackGroundColor;
   public final ColorSetting backgroundColor;
   public final BlurShadowSettings blurShadowSettings;

   public Chat() {
      super("Chat", "Plaudern", new Color(169, 3, 252), Categorys.RENDER);
      BooleanValue booleanValue2 = new BooleanValue(this, "FontShadow", true);
      SettingVisibilityCondition condition2 = () -> !this.remove.getValue();
      this.fontShadow = (BooleanValue)booleanValue2.withVisibility(condition2);
      this.backGround = (BooleanValue)new BooleanValue(this, "BackGround", true).withVisibility(() -> this.isBackgroundToggleVisible());
      this.customBackGroundColor = (BooleanValue)new BooleanValue(this, "CustomBackGroundColor", false)
         .withVisibility(() -> this.isCustomBackgroundColorToggleVisible());
      ColorSetting colorSetting = new ColorSetting(this, "BackGroundColor", new Color(0, 0, 0, 150));
      SettingVisibilityCondition condition5 = () -> !this.remove.getValue() && this.backGround.getValue() && this.customBackGroundColor.getValue();
      this.backgroundColor = (ColorSetting)colorSetting.withVisibility(condition5);
      this.blurShadowSettings = (BlurShadowSettings)new BlurShadowSettings(this)
         .withCustomShadowColor(Color.black)
         .withVisibility(() -> this.isBlurShadowVisible());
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
      if (this.isChatVisible()) {
         GlStateManager.pushMatrix();
         GlStateManager.translatef(0.0F, sr.getHeight() - 48, 0.0F);
         GlStateManager.disableBlend();
         ChatGui chatGUI = mc.ingameGUI.getChat();
         int updateCounter = mc.ingameGUI.getTicks();
         boolean value = this.fontShadow.getValue();
         boolean value2 = this.backGround.getValue();
         int n;
         if (this.customBackGroundColor.getValue() && this.backGround.getValue()) {
            n = this.backgroundColor.getColorInt(0);
         } else {
            n = Integer.MIN_VALUE;
         }

         chatGUI.drawChatCustom(updateCounter, value, value2, n);
         GlStateManager.popMatrix();
      }

      RenderUtil.resetGlColorState();
   }

   private boolean isChatVisible() {
      return !this.remove.getValue();
   }

   private boolean isBlurShadowVisible() {
      return !this.remove.getValue() && this.backGround.getValue();
   }

   private boolean isCustomBackgroundColorToggleVisible() {
      return !this.remove.getValue() && this.backGround.getValue();
   }

   private boolean isBackgroundToggleVisible() {
      return !this.remove.getValue();
   }

   private boolean isNoChatLimitVisible() {
      return !this.remove.getValue();
   }
}
