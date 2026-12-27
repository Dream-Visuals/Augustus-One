package net.augustus.ui.notification;

import net.augustus.modules.Module;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.interfaces.MC;
import net.minecraft.util.math.MathHelper;

public class AbstractNotification implements MC {
   public AnimationUtil slideAnimation;
   public int height;
   public int startX;
   public int currentX;
   public int targetY;
   public int animationDuration;
   public int displayDuration;
   public long createdTime;
   public int width;
   public int targetX;
   public int currentY;
   public int previousY;
   public Module module;

   public AbstractNotification(int n, int n2, int n3, int n4, Module module2, int n5, int n6) {
      this.targetX = n;
      this.targetY = n2;
      this.width = n3;
      this.height = n4;
      this.module = module2;
      this.createdTime = System.currentTimeMillis();
      this.startX = n > mc.getRenderTarget().viewWidth / 2 ? mc.getRenderTarget().viewWidth : -n3;
      this.previousY = this.currentY;
      this.currentY = this.targetY;
      this.animationDuration = MathHelper.clamp(n5, 0, n6 / 2);
      this.displayDuration = n6;
   }

   public long getCreatedTime() {
      return this.createdTime;
   }

   public int getDisplayDuration() {
      return this.displayDuration;
   }

   public void render(float f, BlurShadowSettings blurShadowSettings) {
      long l = Math.abs(System.currentTimeMillis() - this.createdTime);
      long l2 = (long)MathHelper.clamp(l, 0.0, this.animationDuration);
      long l3 = (long)MathHelper.clamp(l, this.displayDuration - this.animationDuration, this.displayDuration);
      int n = this.targetX - this.startX;
      if (l <= this.animationDuration) {
         this.currentX = (int)(this.startX + (double)n / this.animationDuration * l2);
      } else if (l >= this.displayDuration - this.animationDuration) {
         this.currentX = (int)(this.startX + n - (double)n / this.animationDuration * (l3 - (this.displayDuration - this.animationDuration)));
      } else {
         this.currentX = this.targetX;
      }
   }
}
