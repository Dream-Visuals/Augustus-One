package net.augustus.modules.render;

import fr.augustusfabric.compat.optifine.Config;
import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.StringValue;
import net.augustus.settings.options.NotificationCategoryOption;
import net.augustus.ui.notifications.HudNotification;
import net.augustus.ui.notifications.NotificationManager;
import net.augustus.utils.render.BlurShaderRenderer;
import net.augustus.utils.render.ColorUtil;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;

public class Notifications extends Module implements RenderListener {
   private static final BlurShaderRenderer BLUR_RENDERER = new BlurShaderRenderer();
   private static final String[] COLOR_MODES = new String[]{"Client color", "Notification type", "Fade", "Blank"};
   public final BooleanValue blur = new BooleanValue(this, "Blur", true);
   public final BooleanValue avoidDuplications = new BooleanValue(this, "AvoidDuplications", true);
   public final StringValue position = new StringValue(this, "Position", "Bottom right", new String[]{"Top right", "Top left", "Bottom right", "Bottom left"});
   public final DoubleValue duplicateTime = new DoubleValue(this, "DuplicateTime", 0.2F, 0.0, 1.0, 1);
   public final DoubleValue showDuration = new DoubleValue(this, "ShowDuration", 2.5, 0.0, 10.0, 1);
   public final DoubleValue speed = new DoubleValue(this, "Speed", 5.0, 1.0, 10.0, 0);
   public final StringValue groupColorMode = new StringValue(this, "GroupColorMode", "Blank", COLOR_MODES);
   public final StringValue progressColorMode = new StringValue(this, "ProgressColorMode", "Notification type", COLOR_MODES);
   public final MultiOptionSetting notificationTypes = new MultiOptionSetting(this, "NotificationTypes", NotificationCategoryOption.values());

   public Notifications() {
      super("Notifications", "Benachrichtigungen", Color.WHITE, Categorys.RENDER);
      this.setToggled(true, false);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32, Integer.MAX_VALUE);
   }

   @Override
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      this.renderNotifications(false);
      RenderUtil.resetGlColorState();
   }

   public void renderNotifications(boolean flag) {
      if (!NotificationManager.isEmpty()) {
         NotificationManager.updateNotifications();
         if (this.blur.getValue() && !Config.isFastRender() && !Config.isAntialiasing() && !Config.isAnisotropicFiltering()) {
            BLUR_RENDERER.beginMaskCapture(true, flag);
            NotificationManager.renderNotifications();
            BLUR_RENDERER.endMaskCapture();
            BLUR_RENDERER.renderBlurPass(flag, (int)ClientManagers.moduleManager.blur.sigma.getValue());
         }

         NotificationManager.renderNotifications();
      }
   }

   public int resolveNotificationColor(HudNotification hudNotification, String str) {
      switch (str) {
         case "Client color":
            return Augustus.getInstance().getClientColor();
         case "Notification type":
            return hudNotification.getLevel().getColor().getRGB();
         case "Fade":
            long time = hudNotification.elapsedTimer.getTime();
            return ColorUtil.blendColors(Color.RED, Color.GREEN, 1.0F - C_45510667.m_08389758((float)time / hudNotification.getTotalDuration(), 0.0F, 1.0F));
         default:
            return Color.GRAY.getRGB();
      }
   }
}
