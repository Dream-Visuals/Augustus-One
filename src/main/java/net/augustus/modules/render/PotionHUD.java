package net.augustus.modules.render;

import net.augustus.settings.SelectableOption;
import java.awt.Color;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.PotionHudEffectOption;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.gui.screen.game.inventory.SurvivalInventoryScreen;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import org.lwjgl.opengl.GL11;

public class PotionHUD extends Module implements RenderListener {
   private final DoubleValue xCoord = new DoubleValue(this, "X-Coord", 0.0, 0.0, 100.0, 2);
   private final DoubleValue yCoord = new DoubleValue(this, "Y-Coord", 0.0, 0.0, 100.0, 2);
   private final DoubleValue scale = new DoubleValue(this, "Scale", 2.0, 0.5, 4.0, 2);
   private final DoubleValue margin = new DoubleValue(this, "Margin", 1.0, 0.0, 10.0, 0);
   private final ColorSetting backgroundColor = new ColorSetting(this, "BackgroundColor", new Color(0, 0, 0, 150));
   private final BooleanValue potionIcon = new BooleanValue(this, "PotionIcon", true);
   private final BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black);
   private final MultiOptionSetting potionsToDisplay;
   private final Map potionOptionMap = new HashMap();

   public PotionHUD() {
      super("PotionHUD", "Tränke-ÜberlagerungsElemente", new Color(123, 252, 3), Categorys.RENDER);
      List list = PotionHudEffectOption.createAllOptions();
      this.potionsToDisplay = new MultiOptionSetting(this, "PotionsToDisplay", (SelectableOption[])list.toArray(new PotionHudEffectOption[0]));

      for (PotionHudEffectOption potionHudEffectOption : (Iterable<PotionHudEffectOption>)(Iterable)list) {
         this.potionOptionMap.put(potionHudEffectOption.getPotion(), potionHudEffectOption);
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
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      Collection activePotionEffects = mc.player.getStatusEffects();
      GL11.glPushMatrix();
      GL11.glScaled(1.0F / sr.getScale(), 1.0F / sr.getScale(), 1.0);
      GL11.glScaled(this.scale.getValue(), this.scale.getValue(), 1.0);
      Window sr2 = new Window(mc.width * (1.0 / this.scale.getValue()), mc.height * (1.0 / this.scale.getValue()), (int)this.scale.getValue());
      if (!activePotionEffects.isEmpty()) {
         byte b = 32;
         int n = (int)(b + this.margin.getValue());
         int n2 = (int)((sr2.getWidth() - 142) * (this.xCoord.getValue() / 100.0));
         int n3 = (int)((sr2.getHeight() - (n * (activePotionEffects.size() - 1) + b)) * (this.yCoord.getValue() / 100.0));
         GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableLighting();
         GlStateManager.enableAlphaTest();
         int colorInt = this.backgroundColor.getColorInt(0);
         int n4 = this.potionIcon.getValue() ? 23 : 0;
         int n5 = 119 + n4;

         for (StatusEffectInstance potionEffect : (Iterable<StatusEffectInstance>)(Iterable)mc.player.getStatusEffects()) {
            StatusEffect potion = StatusEffect.BY_ID[potionEffect.getId()];
            if (potion != null) {
               PotionHudEffectOption potionHudEffectOption = (PotionHudEffectOption)this.potionOptionMap.get(potion);
               if (potionHudEffectOption == null || potionHudEffectOption.isSelected()) {
                  int n6 = n3;
                  int n7 = n3;
                  BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
                  BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderEntryBackgroundPass(n2, n6, n5, n7, b, colorInt, shaderRenderPass));
                  GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                  if (this.potionIcon.getValue() && potion.hasIcon()) {
                     mc.getTextureManager().bind(SurvivalInventoryScreen.MENU_LOCATION);
                     int statusIconIndex = potion.getIconIndex();
                     mc.ingameGUI.drawTexture(n2 + 6, n3 + 7, 0 + statusIconIndex % 8 * 18, 198 + statusIconIndex / 8 * 18, 18, 18);
                  }

                  String str = I18n.translate(potion.getTranslationKey(), new Object[0]);
                  if (potionEffect.getAmplifier() == 1) {
                     str = str + " " + I18n.translate("enchantment.level.2", new Object[0]);
                  } else if (potionEffect.getAmplifier() == 2) {
                     str = str + " " + I18n.translate("enchantment.level.3", new Object[0]);
                  } else if (potionEffect.getAmplifier() == 3) {
                     str = str + " " + I18n.translate("enchantment.level.4", new Object[0]);
                  }

                  mc.textRenderer.drawWithShadow(str, n2 + 5 + n4, n3 + 6, 16777215);
                  String durationString = StatusEffect.getDurationString(potionEffect);
                  mc.textRenderer.drawWithShadow(durationString, n2 + 5 + n4, n3 + 6 + 10, 8355711);
                  n3 += n;
               }
            }
         }
      }

      GL11.glPopMatrix();
      RenderUtil.resetGlColorState();
   }

   private void renderEntryBackgroundPass(int n, int n2, int n3, int n4, int n5, int n6, ShaderRenderPass shaderRenderPass) {
      RenderUtil.drawRect(n, n2, n + n3, n4 + n5, this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n6)));
   }
}
