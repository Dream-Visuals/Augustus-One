package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.AugustusMod;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_65971603;
import net.minecraft.unmapped.C_95503740;
import net.minecraft.unmapped.C_65971603.C_46966919;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_95503740.class)
public abstract class SoundManagerHookMixin {
   @Unique
   private static final String[][] AUGUSTUS_SOUNDS = new String[][]{
      {"alarm"},
      {"loginFailed"},
      {"loginSuccessful"},
      {"toggleSound"},
      {"toggleSound2"},
      {"welcome_to_augustus"},
      {"buttonClick"},
      {"enable"},
      {"halloweenToggleSound"},
      {"jumpscare"},
      {"disable"},
      {"mlg/hitmarker"},
      {"knockknock"},
      {"levelup"},
      {"epsound"}
   };

   @Shadow
   private void m_01109380(C_22168528 id, C_65971603 list) {
   }

   @Inject(method = "m_94505059", at = @At("TAIL"), require = 0)
   private void augustus$registerSounds(C_52500310 manager, CallbackInfo ci) {
      int n = 0;

      for (String[] s : AUGUSTUS_SOUNDS) {
         try {
            C_65971603 list = new C_65971603();
            list.m_28260083(C_28706180.f_07609830);
            list.m_83380775(false);
            C_46966919 sound = new C_46966919();
            sound.m_02282618(s[0]);
            list.m_37593501().add(sound);
            this.m_01109380(new C_22168528("augustus", "sounds/" + s[0] + ".ogg"), list);
            n++;
         } catch (Throwable e) {
            AugustusMod.LOGGER.error("Son Augustus " + s[0], e);
         }
      }

      AugustusMod.LOGGER.info("Sons Augustus enregistrés : {}", n);
   }
}
