package net.augustus.utils.audio;

import net.augustus.utils.ClientHoliday;
import net.augustus.utils.HolidayDetector;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.resource.Identifier;

public class ClientSounds {
   public static final Identifier AUGUSTUS_TEXTURE = new Identifier("augustus", "sounds/buttonClick.ogg");
   public static final Identifier AUGUSTUS_TEXTURE2 = new Identifier("augustus", "sounds/loginSuccessful.ogg");
   public static final Identifier AUGUSTUS_TEXTURE3 = new Identifier("augustus", "sounds/welcome_to_augustus.ogg");
   public static final Identifier GUI_TEXTURE = new Identifier("gui.button.press");
   public static final Identifier AUGUSTUS_TEXTURE4 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
      ? new Identifier("augustus", "sounds/halloweenToggleSound.ogg")
      : new Identifier("augustus", "sounds/toggleSound.ogg");
   public static final Identifier AUGUSTUS_TEXTURE5 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
      ? new Identifier("augustus", "sounds/halloweenToggleSound.ogg")
      : new Identifier("augustus", "sounds/enable.ogg");
   public static final Identifier AUGUSTUS_TEXTURE6 = new Identifier("augustus", "sounds/loginFailed.ogg");
   public static final Identifier AUGUSTUS_TEXTURE7 = new Identifier("augustus", "sounds/alarm.ogg");
   public static final Identifier AUGUSTUS_TEXTURE8 = new Identifier("augustus", "sounds/epsound.ogg");
   public static final Identifier AUGUSTUS_TEXTURE9 = new Identifier("augustus", "sounds/levelup.ogg");
   public static final Identifier AUGUSTUS_TEXTURE10 = new Identifier("augustus", "sounds/mlg/hitmarker.ogg");
   public static final Identifier AUGUSTUS_TEXTURE11 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
      ? new Identifier("augustus", "sounds/halloweenToggleSound.ogg")
      : new Identifier("augustus", "sounds/toggleSound2.ogg");
   public static final Identifier AUGUSTUS_TEXTURE12 = new Identifier("augustus", "sounds/knockknock.ogg");
   public static final Identifier AUGUSTUS_TEXTURE13 = HolidayDetector.getCurrentHoliday() == ClientHoliday.HALLOWEEN
      ? new Identifier("augustus", "sounds/halloweenToggleSound.ogg")
      : new Identifier("augustus", "sounds/disable.ogg");
   public static final Identifier AUGUSTUS_TEXTURE14 = new Identifier("augustus", "sounds/jumpscare.ogg");

   public static void playSound(Identifier location) {
      if (Minecraft.getInstance() != null && Minecraft.getInstance().getSoundManager() != null) {
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.of(location));
      }
   }
}
