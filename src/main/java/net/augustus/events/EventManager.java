package net.augustus.events;

import de.florianmichael.dietrichevents2.DietrichEvents2;
import fr.augustusfabric.AugustusMod;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

public class EventManager {
   private static long lastExceptionReportTime = 0L;
   private static final DietrichEvents2 EVENT_BUS = new DietrichEvents2(32, t -> handleException(t));

   public static void reportException(Throwable t) {
      long currentTimeMs = System.currentTimeMillis();

      try {
         if (currentTimeMs - lastExceptionReportTime > 20000L) {
            StringWriter stringWriter = new StringWriter();
            PrintWriter writer = new PrintWriter(stringWriter);
            t.printStackTrace(writer);
            String str = stringWriter.toString();
            stringWriter.close();
            writer.close();
            if (str != null) {
               AugustusMod.LOGGER.error("[EventManager] Erreur dans un module :\n" + str.substring(0, Math.min(str.length(), 3000)));
            }

            lastExceptionReportTime = currentTimeMs;
         }
      } catch (IOException e) {
      }
   }

   private static void handleException(Throwable t) {
      reportException(t);
   }

   public static DietrichEvents2 getEventBus() {
      return EVENT_BUS;
   }
}
