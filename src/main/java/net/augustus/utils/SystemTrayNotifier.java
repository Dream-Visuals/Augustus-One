package net.augustus.utils;

import java.awt.AWTException;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.TrayIcon.MessageType;
import java.io.IOException;
import java.util.Objects;
import javax.imageio.ImageIO;
import net.augustus.Augustus;
import net.augustus.ui.UiIconResources;

public class SystemTrayNotifier {
   private static TrayIcon trayIcon;

   public static void displayNotification(String str, String str2) {
      // Port Fabric : la zone de notification peut être indisponible (Java en mode headless dans OneClient).
      if (trayIcon != null) {
         try {
            trayIcon.displayMessage(str, str2, MessageType.INFO);
         } catch (Throwable ignored) {
         }
      }
   }

   public static void init() {
      try {
         trayIcon = new TrayIcon(
            ImageIO.read(Objects.requireNonNull(UiIconResources.class.getClassLoader().getResourceAsStream("assets/augustus/pictures/logoWindows.png"))),
            "Augustus Message"
         );
      } catch (Throwable var2) {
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
      } catch (Throwable var1) {
      }
   }
}
