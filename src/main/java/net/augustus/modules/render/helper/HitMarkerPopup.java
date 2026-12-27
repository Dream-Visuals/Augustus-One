package net.augustus.modules.render.helper;

import net.minecraft.unmapped.C_94584382;

public class HitMarkerPopup {
   private final String text;
   private final C_94584382 position;
   private final long createdAtMs;

   public HitMarkerPopup(String str, C_94584382 vec, long l) {
      this.text = str;
      this.position = vec;
      this.createdAtMs = l;
   }

   public static long getCreatedAtMs(HitMarkerPopup hitMarkerPopup) {
      return hitMarkerPopup.createdAtMs;
   }

   public static C_94584382 getPosition(HitMarkerPopup hitMarkerPopup) {
      return hitMarkerPopup.position;
   }

   public static String getText(HitMarkerPopup hitMarkerPopup) {
      return hitMarkerPopup.text;
   }
}
