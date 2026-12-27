package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.animation.AnimationUtil;

public class FovModifier extends Module {
   public final AnimationUtil fovAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
   public final BooleanValue ignoreDynamicFov = new BooleanValue(this, "IgnoreDynamicFov", true);
   public final DoubleValue defaultFov = new DoubleValue(this, "DefaultFov", 85.0, 30.0, 150.0, 0);
   public final DoubleValue sprintFov = new DoubleValue(this, "SprintFov", 90.0, 30.0, 150.0, 0);
   public final DoubleValue speedFov = new DoubleValue(this, "SpeedFov", 100.0, 30.0, 150.0, 0);
   public final StringValue animationModes = new StringValue(this, "AnimationModes", "easeOutQuint", AnimationUtil.getEasingNames(true));
   public final DoubleValue animationTime = new DoubleValue(this, "AnimationTime", 200.0, 1.0, 1000.0, 0).visibleWhen(() -> this.isAnimationTimeVisible());
   public float targetFov = 70.0F;
   public float previousFov = 70.0F;
   public boolean wasSprinting;
   public boolean wasSpeedActive;

   public FovModifier() {
      super("FovModifier", "SichtfeldModifizierer", new Color(252, 186, 3), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      this.previousFov = 0.0F;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   private boolean isAnimationTimeVisible() {
      return !this.animationModes.getSelectedValue().equalsIgnoreCase("None");
   }
}
