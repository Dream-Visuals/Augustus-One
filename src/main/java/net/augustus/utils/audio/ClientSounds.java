package net.augustus.utils.audio;

import net.augustus.utils.ClientHoliday;
import net.augustus.utils.HolidayDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_70106630;

public class ClientSounds {
   public static final C_22168528 AUGUSTUS_TEXTURE = new C_22168528("augustus", "sounds/buttonClick.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE2 = new C_22168528("augustus", "sounds/loginSuccessful.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE3 = new C_22168528("augustus", "sounds/welcome_to_augustus.ogg");
   public static final C_22168528 GUI_TEXTURE = new C_22168528("gui.button.press");
   public static final C_22168528 AUGUSTUS_TEXTURE4 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
      ? new C_22168528("augustus", "sounds/halloweenToggleSound.ogg")
      : new C_22168528("augustus", "sounds/toggleSound.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE5 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
      ? new C_22168528("augustus", "sounds/halloweenToggleSound.ogg")
      : new C_22168528("augustus", "sounds/enable.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE6 = new C_22168528("augustus", "sounds/loginFailed.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE7 = new C_22168528("augustus", "sounds/alarm.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE8 = new C_22168528("augustus", "sounds/epsound.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE9 = new C_22168528("augustus", "sounds/levelup.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE10 = new C_22168528("augustus", "sounds/mlg/hitmarker.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE11 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
      ? new C_22168528("augustus", "sounds/halloweenToggleSound.ogg")
      : new C_22168528("augustus", "sounds/toggleSound2.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE12 = new C_22168528("augustus", "sounds/knockknock.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE13 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
      ? new C_22168528("augustus", "sounds/halloweenToggleSound.ogg")
      : new C_22168528("augustus", "sounds/disable.ogg");
   public static final C_22168528 AUGUSTUS_TEXTURE14 = new C_22168528("augustus", "sounds/jumpscare.ogg");

   public static void playSound(C_22168528 location) {
      if (Minecraft.m_20213497() != null && Minecraft.m_20213497().m_08508000() != null) {
         Minecraft.m_20213497().m_08508000().m_76360080(C_70106630.m_77889195(location));
      }
   }
}
