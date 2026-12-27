package net.augustus.ui.notifications;

import net.augustus.Augustus;
import net.augustus.modules.render.Notifications;
import net.augustus.render.RenderUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.interfaces.MC;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_43718703;
import org.lwjgl.opengl.GL11;

public class HudNotification implements MC {
   public final TimeHelper elapsedTimer;
   public final int slideOutStartMillis;
   public int stackCount;
   private static final int PADDING = 3;
   public static final int NOTIFICATION_HEIGHT = 25;
   public TimeHelper stackDecayTimer;
   private final NotificationLevel level;
   private final String description;
   private final int width;
   public static final int SLIDE_ANIMATION_MILLIS = 750;
   private final String title;

   public void render(int n) {
      Notifications notifications = Augustus.getInstance().getModuleManager().notifications;
      int selectedIndex = notifications.position.getSelectedIndex();
      double d = this.calculateSlideOffset();
      float f = (float)(3.0 + d - this.width);
      float f2 = 3 + n * 28;
      C_43718703 sr = new C_43718703(mc);
      GL11.glPushMatrix();
      GL11.glTranslatef(
         selectedIndex != 1 && selectedIndex != 3 ? sr.m_39119333() - this.width - f : f, selectedIndex < 2 ? f2 : sr.m_16103615() - 25 - f2, 0.0F
      );
      RenderUtil.drawRect(0, 0, this.width, 25, Integer.MIN_VALUE);
      if (this.stackCount <= 0) {
         int n2 = notifications.resolveNotificationColor(this, notifications.progressColorMode.getSelectedValue());
         RenderUtil.drawRect(0.0, 23.0, (double)(this.width / 100.0F * (float)this.elapsedTimer.getTime() * (100.0F / this.getTotalDuration())), 25.0, n2);
      }

      C_23014920 fontRendererObj = mc.f_21497584;
      String title2 = this.title;
      String selectedValue2 = notifications.groupColorMode.getSelectedValue();
      fontRendererObj.m_27673420(title2, 2.0F, 2.0F, notifications.resolveNotificationColor(this, selectedValue2));
      mc.f_21497584.m_27673420(this.description, 2.0F, 4 + mc.f_21497584.f_30706543, -1);
      if (this.stackCount > 0) {
         mc.f_21497584.m_27673420("x" + (this.stackCount + 1), this.width - 2 - mc.f_21497584.m_09235706("x" + (this.stackCount + 1)), 2.0F, -1);
      }

      GL11.glPopMatrix();
   }

   public String getTitle() {
      return this.title;
   }

   public int getTotalDuration() {
      return 750 + this.slideOutStartMillis;
   }

   public boolean isExpired() {
      return this.elapsedTimer.reached((long)this.getTotalDuration());
   }

   public NotificationLevel getLevel() {
      return this.level;
   }

   public HudNotification(String str, String str2, NotificationLevel notificationLevel) {
      this.title = str;
      this.description = str2;
      this.level = notificationLevel;
      this.width = Math.max(mc.f_21497584.m_09235706(str), mc.f_21497584.m_09235706(str2)) + 3;
      this.slideOutStartMillis = 750 + (int)(Augustus.getInstance().getModuleManager().notifications.showDuration.getValue() * 1000.0);
      this.elapsedTimer = new TimeHelper();
   }

   private double calculateSlideOffset() {
      long time = this.elapsedTimer.getTime();
      double value = Augustus.getInstance().getModuleManager().notifications.speed.getValue();
      double d;
      if (time < 750L) {
         d = Math.tanh(time / 750.0 * value) * this.width;
      } else if (time > this.slideOutStartMillis) {
         d = Math.tanh(value - (time - this.slideOutStartMillis) / 750.0 * value) * this.width;
      } else {
         d = this.width;
      }

      return d;
   }

   public String getDescription() {
      return this.description;
   }

   public void incrementStack() {
      this.stackDecayTimer = new TimeHelper();
      this.stackCount++;
   }
}
