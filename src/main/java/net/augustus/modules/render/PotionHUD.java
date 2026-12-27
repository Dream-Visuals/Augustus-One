package net.augustus.modules.render;

import fr.augustusfabric.compat.Ctors;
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
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_85589673;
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
      List<PotionHudEffectOption> list = PotionHudEffectOption.createAllOptions();
      this.potionsToDisplay = new MultiOptionSetting(this, "PotionsToDisplay", list.toArray(new PotionHudEffectOption[0]));

      for (PotionHudEffectOption potionHudEffectOption : list) {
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
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      Collection activePotionEffects = mc.f_28396371.m_90679760();
      GL11.glPushMatrix();
      GL11.glScaled(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0);
      GL11.glScaled(this.scale.getValue(), this.scale.getValue(), 1.0);
      C_43718703 sr2 = Ctors.new_Window(
         mc.f_31800787 * (1.0 / this.scale.getValue()), mc.f_74192110 * (1.0 / this.scale.getValue()), (int)this.scale.getValue()
      );
      if (!activePotionEffects.isEmpty()) {
         byte b = 32;
         int n = (int)(b + this.margin.getValue());
         int n2 = (int)((sr2.m_39119333() - 142) * (this.xCoord.getValue() / 100.0));
         int n3 = (int)((sr2.m_16103615() - (n * (activePotionEffects.size() - 1) + b)) * (this.yCoord.getValue() / 100.0));
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         C_37925375.m_04437956();
         C_37925375.m_65692258();
         int colorInt = this.backgroundColor.getColorInt(0);
         int n4 = this.potionIcon.getValue() ? 23 : 0;
         int n5 = 119 + n4;

         for (C_30281404 potionEffect : mc.f_28396371.m_90679760()) {
            C_26934808 potion = C_26934808.f_21633586[potionEffect.m_18765928()];
            if (potion != null) {
               PotionHudEffectOption potionHudEffectOption = (PotionHudEffectOption)this.potionOptionMap.get(potion);
               if (potionHudEffectOption == null || potionHudEffectOption.isSelected()) {
                  int n6 = n3;
                  int n7 = n3;
                  BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
                  BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderEntryBackgroundPass(n2, n6, n5, n7, b, colorInt, shaderRenderPass));
                  C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
                  if (this.potionIcon.getValue() && potion.m_01022196()) {
                     mc.m_65924382().m_69671809(C_85589673.f_16649611);
                     int statusIconIndex = potion.m_23607442();
                     mc.ingameGUI.m_66359748(n2 + 6, n3 + 7, 0 + statusIconIndex % 8 * 18, 198 + statusIconIndex / 8 * 18, 18, 18);
                  }

                  String str = C_38554624.m_54126296(potion.m_14916878());
                  if (potionEffect.m_93377630() == 1) {
                     str = str + " " + C_38554624.m_54126296("enchantment.level.2");
                  } else if (potionEffect.m_93377630() == 2) {
                     str = str + " " + C_38554624.m_54126296("enchantment.level.3");
                  } else if (potionEffect.m_93377630() == 3) {
                     str = str + " " + C_38554624.m_54126296("enchantment.level.4");
                  }

                  mc.f_21497584.m_27673420(str, n2 + 5 + n4, n3 + 6, 16777215);
                  String durationString = C_26934808.m_87033912(potionEffect);
                  mc.f_21497584.m_27673420(durationString, n2 + 5 + n4, n3 + 6 + 10, 8355711);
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
