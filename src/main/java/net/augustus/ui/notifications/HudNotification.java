package net.augustus.ui.notifications;

import net.augustus.Augustus;
import net.augustus.modules.render.Notifications;
import net.augustus.render.RenderUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.interfaces.MC;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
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
      Window sr = new Window(mc);
      GL11.glPushMatrix();
      GL11.glTranslatef(selectedIndex != 1 && selectedIndex != 3 ? sr.getWidth() - this.width - f : f, selectedIndex < 2 ? f2 : sr.getHeight() - 25 - f2, 0.0F);
      RenderUtil.drawRect(0, 0, this.width, 25, Integer.MIN_VALUE);
      if (this.stackCount <= 0) {
         int n2 = notifications.resolveNotificationColor(this, notifications.progressColorMode.getSelectedValue());
         RenderUtil.drawRect(0.0, 23.0, this.width / 100.0F * (float)this.elapsedTimer.getTime() * (100.0F / this.getTotalDuration()), 25.0, n2);
      }

      TextRenderer fontRendererObj = mc.textRenderer;
      String title2 = this.title;
      String selectedValue2 = notifications.groupColorMode.getSelectedValue();
      fontRendererObj.drawWithShadow(title2, 2.0F, 2.0F, notifications.resolveNotificationColor(this, selectedValue2));
      mc.textRenderer.drawWithShadow(this.description, 2.0F, 4 + mc.textRenderer.fontHeight, -1);
      if (this.stackCount > 0) {
         mc.textRenderer.drawWithShadow("x" + (this.stackCount + 1), this.width - 2 - mc.textRenderer.getWidth("x" + (this.stackCount + 1)), 2.0F, -1);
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
      return this.elapsedTimer.reached(this.getTotalDuration());
   }

   public NotificationLevel getLevel() {
      return this.level;
   }

   public HudNotification(String str, String str2, NotificationLevel notificationLevel) {
      this.title = str;
      this.description = str2;
      this.level = notificationLevel;
      this.width = Math.max(mc.textRenderer.getWidth(str), mc.textRenderer.getWidth(str2)) + 3;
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
