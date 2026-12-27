package net.augustus.utils;

public class HolidayDetector {
   private static ClientHoliday detectedHoliday = null;
   private static boolean checked = false;

   private static ClientHoliday detectHoliday() {
      for (ClientHoliday clientHoliday : ClientHoliday.values()) {
         if (clientHoliday.active) {
            return clientHoliday;
         }
      }

      return null;
   }

   public static ClientHoliday getCurrentHoliday() {
      if (!checked) {
         detectedHoliday = detectHoliday();
         checked = true;
      }

      return detectedHoliday;
   }
}
