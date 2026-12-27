package net.augustus.modules.render;

import fr.augustusfabric.compat.Ctors;
import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97595263;

public class Scoreboard extends Module implements RenderListener {
   public final BooleanValue remove = new BooleanValue(this, "Remove", false);
   public final BooleanValue stick = (BooleanValue)new BooleanValue(this, "Stick", false).withVisibility(() -> this.isStickVisible());
   public final BooleanValue transparent = (BooleanValue)new BooleanValue(this, "Transparent", false).withVisibility(() -> this.isTransparentVisible());
   public final BooleanValue fontShadow = (BooleanValue)new BooleanValue(this, "FontShadow", false).withVisibility(() -> this.isFontShadowVisible());
   public final BooleanValue rounded = (BooleanValue)new BooleanValue(this, "Rounded", false).withVisibility(() -> this.isRoundedVisible());
   public final DoubleValue roundFactor = new DoubleValue(this, "RoundFactor", 3.0, 0.0, 8.0, 1).visibleWhen(() -> this.isRoundFactorVisible());
   public final DoubleValue positionX = new DoubleValue(this, "PositionX", 100.0, 0.0, 100.0, 1).visibleWhen(() -> this.isPositionXVisible());
   public final DoubleValue positionY;
   public final DoubleValue scale;
   public final BlurShadowSettings blurShadowSettings;

   public Scoreboard() {
      super("Scoreboard", "Spielstandanzeige", new Color(34, 162, 162), Categorys.RENDER);
      DoubleValue positionYSetting = new DoubleValue(this, "PositionY", 60.0, 0.0, 100.0, 1);
      SettingVisibilityCondition condition7 = () -> !this.remove.getValue() && !this.stick.getValue();
      this.positionY = positionYSetting.visibleWhen(condition7);
      this.scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 2).visibleWhen(() -> this.isScaleVisible());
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
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      if (!this.remove.getValue() && !ClientManagers.moduleManager.antiStrike.shouldHideScoreboard()) {
         C_37925375.m_55305366();
         C_43718703 sr2 = new C_43718703(mc);
         C_37925375.m_77345436(1.0F / sr2.m_51467571(), 1.0F / sr2.m_51467571(), 1.0F);
         C_37925375.m_55521633(this.scale.getValue(), this.scale.getValue(), 1.0);
         C_37925375.m_65692258();
         C_37925375.m_65380947(516, 0.0F);
         C_43718703 sr3 = Ctors.new_Window(
            mc.f_31800787 * (1.0 / this.scale.getValue()), mc.f_74192110 * (1.0 / this.scale.getValue()), (int)this.scale.getValue()
         );
         C_73166169 scoreboard = mc.f_26407825.m_63054104();
         if (scoreboard != null) {
            C_30593188 scoreObjective = null;
            C_97595263 playersTeam = scoreboard.m_42132668(mc.f_28396371.m_98997855());
            if (playersTeam != null) {
               int colorIndex = playersTeam.m_88062935().m_13275291();
               if (colorIndex >= 0) {
                  scoreObjective = scoreboard.m_63794212(3 + colorIndex);
               }
            }

            C_30593188 scoreObjective2 = scoreObjective != null ? scoreObjective : scoreboard.m_63794212(1);
            if (scoreObjective2 != null) {
               mc.ingameGUI.renderScoreboard(scoreObjective2, sr3, this.transparent.getValue(), this.fontShadow.getValue());
            }
         }

         C_37925375.m_23590488();
         RenderUtil.resetGlColorState();
      }
   }

   private boolean isBlurShadowVisible() {
      return !this.remove.getValue();
   }

   private boolean isScaleVisible() {
      return !this.remove.getValue();
   }

   private boolean isPositionXVisible() {
      return !this.remove.getValue();
   }

   private boolean isRoundFactorVisible() {
      return !this.remove.getValue() && this.rounded.getValue();
   }

   private boolean isRoundedVisible() {
      return !this.remove.getValue();
   }

   private boolean isFontShadowVisible() {
      return !this.remove.getValue();
   }

   private boolean isTransparentVisible() {
      return !this.remove.getValue();
   }

   private boolean isStickVisible() {
      return !this.remove.getValue();
   }
}
