package net.augustus.ui.notification;

import net.augustus.modules.Module;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.utils.animation.AnimationUtil;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_45510667;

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
      this.startX = n > mc.m_17688331().f_18064323 / 2 ? mc.m_17688331().f_18064323 : -n3;
      this.previousY = this.currentY;
      this.currentY = this.targetY;
      this.animationDuration = C_45510667.m_42950628(n5, 0, n6 / 2);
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
      long l2 = (long)C_45510667.m_07556073(l, 0.0, this.animationDuration);
      long l3 = (long)C_45510667.m_08389758((float)l, this.displayDuration - this.animationDuration, this.displayDuration);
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
