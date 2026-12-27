package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventMouseMove;
import net.augustus.events.EventZoom;
import net.augustus.events.listeners.MouseMoveListener;
import net.augustus.events.listeners.ZoomListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.animation.AnimationUtil;

public class CustomZoom extends Module implements ZoomListener, MouseMoveListener {
   public final DoubleValue zoomFactor = new DoubleValue(this, "ZoomFactor", 4.0, 1.0, 10.0, 2);
   public final StringValue animationModes = new StringValue(this, "AnimationModes", "easeOutQuint", AnimationUtil.getEasingNames(true));
   public final DoubleValue animationTime;
   public final BooleanValue fastZoom;
   private final AnimationUtil zoomAnimation;
   private boolean wasZoomKeyDown;

   public CustomZoom() {
      super("CustomZoom", "EinstellbarerZoom", new Color(252, 186, 3), Categorys.RENDER);
      DoubleValue animationTimeSetting = new DoubleValue(this, "AnimationTime", 200.0, 0.0, 1000.0, 0);
      SettingVisibilityCondition condition = () -> !this.animationModes.getSelectedValue().equalsIgnoreCase("None");
      this.animationTime = animationTimeSetting.visibleWhen(condition);
      this.fastZoom = new BooleanValue(this, "FastZoom", false);
      this.zoomAnimation = new AnimationUtil(0.0F, 0.0F, 0.0F, 0.0F);
      this.wasZoomKeyDown = false;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(46);
      this.toggleEventSubscription(19);
   }

   @Override
   public void onZoom(EventZoom event) {
      float f = (float)this.zoomFactor.getValue() - 1.0F;
      if (!this.animationModes.getSelectedValue().equals("None")) {
         if (this.zoomAnimation.getLinearProgress() < 1.0) {
            f = 1.0F + (float)(f * this.zoomAnimation.getEasedProgress());
         } else {
            f++;
         }
      }

      event.setFovMultiplier(f);
   }

   @Override
   public void onMouseMove(EventMouseMove event) {
      if (mc.f_58088711.ofKeyBindZoom.m_70603120() && !this.wasZoomKeyDown) {
      }

      this.wasZoomKeyDown = mc.f_58088711.ofKeyBindZoom.m_70603120();
   }

   public AnimationUtil getZoomAnimation() {
      return this.zoomAnimation;
   }
}
