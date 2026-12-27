package net.augustus.modules.render;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.modes.targethud.AbstractTargetHudMode;
import net.augustus.modules.modes.targethud.LiquidGlassTargetHudMode;
import net.augustus.modules.modes.targethud.MinecraftTargetHudMode;
import net.augustus.modules.modes.targethud.ModernTargetHudMode;
import net.augustus.render.ProjectionUtil;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.ModeSetting;
import net.augustus.settings.StringValue;
import net.augustus.utils.animation.AnimationUtil;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_94584382;

public class TargetHud extends Module implements RenderListener, TickListener {
   public final ModeSetting modes;
   public final StringValue healthMode;
   public final BooleanValue trackEntity;
   public final DoubleValue trackY;
   public final DoubleValue trackX;
   public final DoubleValue xCoord;
   public final DoubleValue yCoord;
   public final StringValue toggleAnimationMode;
   public final DoubleValue animationTime;
   public final BlurShadowSettings blurShadowSettings;
   private C_23527099 displayedTarget;
   private C_23527099 lastActiveTarget;
   public C_94584382 projectedTargetPos;

   public TargetHud() {
      super("TargetHud", "Angriffszieloberfläche", new Color(50, 168, 158), Categorys.RENDER);
      BiFunction[] biFunctions = new BiFunction[]{MinecraftTargetHudMode.factory(), ModernTargetHudMode.factory(), LiquidGlassTargetHudMode.factory()};
      this.modes = new ModeSetting(this, "Modes", "LiquidGlass", biFunctions);
      this.healthMode = new StringValue(this, "HealthMode", "Entity", new String[]{"Entity", "Scoreboard", "NameTags"});
      this.trackEntity = new BooleanValue(this, "TrackEntity", true);
      DoubleValue trackYSetting = new DoubleValue(this, "TrackY", 0.0, -2.0, 2.0, 2);
      final BooleanValue trackEntity2 = this.trackEntity;
      this.trackY = trackYSetting.visibleWhen(() -> trackEntity2.getValue());
      DoubleValue trackXSetting = new DoubleValue(this, "TrackX", 0.0, -200.0, 200.0, 2);
      final BooleanValue trackEntity3 = this.trackEntity;
      this.trackX = trackXSetting.visibleWhen(() -> trackEntity3.getValue());
      this.xCoord = new DoubleValue(this, "XCoord", 60.0, 0.0, 100.0, 2).visibleWhen(() -> this.isXCoordVisible());
      this.yCoord = new DoubleValue(this, "YCoord", 50.0, 0.0, 100.0, 2).visibleWhen(() -> this.isYCoordVisible());
      this.toggleAnimationMode = new StringValue(this, "ToggleAnimation", "easeOutBack", AnimationUtil.getEasingNames(true));
      this.animationTime = new DoubleValue(this, "AnimationTime", 500.0, 0.0, 2000.0, 0).visibleWhen(() -> this.isAnimationTimeVisible());
      this.blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black);
      this.displayedTarget = null;
      this.lastActiveTarget = null;
      this.projectedTargetPos = new C_94584382(0.0, 0.0, 0.0);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.displayedTarget = null;
      this.lastActiveTarget = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEarlyTick() {
      this.setSuffix(this.modes.getSelectedValue());
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      C_23527099 activeTarget = this.getActiveTarget();
      if (activeTarget != this.lastActiveTarget && this.modes.getAbstractSubMode() != null) {
         ((AbstractTargetHudMode)this.modes.getAbstractSubMode()).onTargetChanged(activeTarget);
      }

      if (activeTarget != null) {
         this.displayedTarget = activeTarget;
      }

      if ((!this.trackEntity.getValue() || this.projectedTargetPos.f_88390642 >= 0.0 && this.projectedTargetPos.f_88390642 <= 1.0)
         && this.displayedTarget != null) {
         AbstractTargetHudMode abstractSubMode = (AbstractTargetHudMode)this.modes.getAbstractSubMode();
         if (abstractSubMode != null) {
            abstractSubMode.renderTargetHud(this.displayedTarget, activeTarget, sr);
            if (this.displayedTarget != null) {
               abstractSubMode.recordLastTarget(this.displayedTarget);
            }
         }
      }

      this.lastActiveTarget = activeTarget;
      RenderUtil.resetGlColorState();
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.trackEntity.getValue()
         && this.displayedTarget != null
         && this.modes.getAbstractSubMode() != null
         && (((AbstractTargetHudMode)this.modes.getAbstractSubMode()).toggleAnimation.getLinearProgress() != 1.0 || this.lastActiveTarget != null)) {
         C_94584382 vec = new C_94584382(
            this.displayedTarget.f_09368719
               + (this.displayedTarget.f_78826675 - this.displayedTarget.f_09368719) * mc.getTimer().f_09102819
               - mc.m_64046137().getRenderPosX(),
            this.displayedTarget.f_93723721
               + (this.displayedTarget.f_31030949 - this.displayedTarget.f_93723721) * mc.getTimer().f_09102819
               - mc.m_64046137().getRenderPosY(),
            this.displayedTarget.f_84066837
               + (this.displayedTarget.f_97691941 - this.displayedTarget.f_84066837) * mc.getTimer().f_09102819
               - mc.m_64046137().getRenderPosZ()
         );
         this.projectedTargetPos = ProjectionUtil.project3DTo2D(
            vec.f_96140729, vec.f_95060918 + this.displayedTarget.f_80245663 / 2.0F + this.trackY.getValue(), vec.f_88390642, new C_43718703(mc)
         );
      }
   }

   private C_23527099 getActiveTarget() {
      if (ClientManagers.moduleManager.killAura.target instanceof C_23527099) {
         return (C_23527099)ClientManagers.moduleManager.killAura.target;
      } else if (ClientManagers.moduleManager.aimBot.target instanceof C_23527099) {
         return (C_23527099)ClientManagers.moduleManager.aimBot.target;
      } else {
         return ClientManagers.moduleManager.aimAssist.target instanceof C_23527099 ? (C_23527099)ClientManagers.moduleManager.aimAssist.target : null;
      }
   }

   private boolean isAnimationTimeVisible() {
      return !this.toggleAnimationMode.getSelectedValue().equals("None");
   }

   private boolean isYCoordVisible() {
      return !this.trackEntity.getValue();
   }

   private boolean isXCoordVisible() {
      return !this.trackEntity.getValue();
   }
}
