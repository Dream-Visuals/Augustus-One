package fr.augustusfabric.diag;

import fr.augustusfabric.AugustusMod;

public final class DiagMenus {
   private static int lines;

   private DiagMenus() {
   }

   public static void log(String msg) {
      if (lines < 600) {
         lines++;
         AugustusMod.LOGGER.info("[diag-menus] " + msg + " (thread " + Thread.currentThread().getName() + ")");
      }
   }

   public static void logWithStack(String msg) {
      if (lines < 600) {
         StringBuilder sb = new StringBuilder(msg);
         StackTraceElement[] st = new Throwable().getStackTrace();

         for (int i = 2; i < Math.min(st.length, 14); i++) {
            sb.append("\n    at ").append(st[i]);
         }

         log(sb.toString());
      }
   }

   public static boolean isMenuPacket(Object packet) {
      if (packet == null) {
         return false;
      } else {
         String n = packet.getClass().getSimpleName();
         return n.contains("InventoryMenu") || n.contains("OpenInventory") || n.contains("Respawn") || n.contains("Login");
      }
   }
}
