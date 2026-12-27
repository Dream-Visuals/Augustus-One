package net.augustus.modules.render;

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
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.team.Team;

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
   public void onRender2DPost(float partialTicks, Window sr) {
      if (!this.remove.getValue() && !ClientManagers.moduleManager.antiStrike.shouldHideScoreboard()) {
         GlStateManager.pushMatrix();
         Window sr2 = new Window(mc);
         GlStateManager.scalef(1.0F / sr2.getScale(), 1.0F / sr2.getScale(), 1.0F);
         GlStateManager.scaled(this.scale.getValue(), this.scale.getValue(), 1.0);
         GlStateManager.enableAlphaTest();
         GlStateManager.alphaFunc(516, 0.0F);
         Window sr3 = new Window(mc.width * (1.0 / this.scale.getValue()), mc.height * (1.0 / this.scale.getValue()), (int)this.scale.getValue());
         net.minecraft.scoreboard.Scoreboard scoreboard = mc.world.getScoreboard();
         if (scoreboard != null) {
            ScoreboardObjective scoreObjective = null;
            Team playersTeam = scoreboard.getTeamOfMember(mc.player.getName());
            if (playersTeam != null) {
               int colorIndex = playersTeam.getColor().getId();
               if (colorIndex >= 0) {
                  scoreObjective = scoreboard.getDisplayObjective(3 + colorIndex);
               }
            }

            ScoreboardObjective scoreObjective2 = scoreObjective != null ? scoreObjective : scoreboard.getDisplayObjective(1);
            if (scoreObjective2 != null) {
               mc.ingameGUI.renderScoreboard(scoreObjective2, sr3, this.transparent.getValue(), this.fontShadow.getValue());
            }
         }

         GlStateManager.popMatrix();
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
