package net.augustus.utils;

import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.TrayIcon.MessageType;
import java.util.Objects;
import javax.imageio.ImageIO;
import net.augustus.Augustus;
import net.augustus.ui.UiIconResources;

public class SystemTrayNotifier {
   private static TrayIcon trayIcon;

   public static void displayNotification(String str, String str2) {
      if (trayIcon != null) {
         try {
            trayIcon.displayMessage(str, str2, MessageType.INFO);
         } catch (Throwable e) {
         }
      }
   }

   public static void init() {
      try {
         trayIcon = new TrayIcon(
            ImageIO.read(Objects.requireNonNull(UiIconResources.class.getClassLoader().getResourceAsStream("assets/augustus/pictures/logoWindows.png"))),
            "Augustus Message"
         );
      } catch (Throwable e) {
         trayIcon = null;
         return;
      }

      try {
         SystemTray systemTray = SystemTray.getSystemTray();
         trayIcon.setImageAutoSize(true);
         trayIcon.setToolTip("Message from " + Augustus.getInstance().getName() + " hack client");
         if (SystemTray.isSupported()) {
            systemTray.add(trayIcon);
         }
      } catch (Throwable e) {
      }
   }
}
