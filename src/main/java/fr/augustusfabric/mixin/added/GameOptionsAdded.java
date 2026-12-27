package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.GameOptions_OptionStatics;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Lang;
import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_76792751.C_92207510;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_76792751.class)
public abstract class GameOptionsAdded extends C_76792751 {
   public int ofAaLevel;
   public int ofAfLevel;
   public float ofAoLevel;
   public float ofCloudsHeight;
   public String ofFullscreenMode;
   public C_23708450 ofKeyBindZoom;
   public int ofMipmapType;

   public void setOptionFloatValueOF(C_92207510 options, float f) {
      if (options == GameOptions_OptionStatics.CLOUD_HEIGHT) {
         this.ofCloudsHeight = f;
         this.f_40058149.f_48619021.resetClouds();
      }

      if (options == GameOptions_OptionStatics.AO_LEVEL) {
         this.ofAoLevel = f;
         this.f_40058149.f_48619021.m_12518137();
      }

      if (options == GameOptions_OptionStatics.AA_LEVEL) {
         int n = (int)f;
         if (n > 0 && Config.isShaderPackLoaded()) {
            Config.showGuiMessage(Lang.get("of.message.aa.shaders1"), Lang.get("of.message.aa.shaders2"));
            return;
         }

         int[] ints = new int[]{0, 2, 4, 6, 8, 12, 16};
         this.ofAaLevel = 0;

         for (int i = 0; i < ints.length; i++) {
            if (n >= ints[i]) {
               this.ofAaLevel = ints[i];
            }
         }

         this.ofAaLevel = Config.limit(this.ofAaLevel, 0, 16);
      }

      if (options == GameOptions_OptionStatics.AF_LEVEL) {
         int n2 = (int)f;
         if (n2 > 1 && Config.isShaderPackLoaded()) {
            Config.showGuiMessage(Lang.get("of.message.af.shaders1"), Lang.get("of.message.af.shaders2"));
            return;
         }

         this.ofAfLevel = 1;

         while (this.ofAfLevel * 2 <= n2) {
            this.ofAfLevel *= 2;
         }

         this.ofAfLevel = Config.limit(this.ofAfLevel, 1, 16);
         this.f_40058149.m_16950819();
      }

      if (options == GameOptions_OptionStatics.MIPMAP_TYPE) {
         this.ofMipmapType = Config.limit((int)f, 0, 3);
         this.f_40058149.m_16950819();
      }

      if (options == GameOptions_OptionStatics.FULLSCREEN_MODE) {
         int n4 = (int)f - 1;
         String[] fullscreenModes = Config.getFullscreenModes();
         if (n4 < 0 || n4 >= fullscreenModes.length) {
            this.ofFullscreenMode = "Default";
            return;
         }

         this.ofFullscreenMode = fullscreenModes[n4];
      }
   }

   public void updateVSync() {
      Display.setVSyncEnabled(this.f_70387569);
   }

   public void augustus$patch$GameOptions$set(C_92207510 options, float f) {
      this.setOptionFloatValueOF(options, f);
      if (options == C_92207510.f_89654893) {
         this.f_92231362 = f;
      }

      if (options == C_92207510.f_03048628) {
         this.f_24379561 = f;
      }

      if (options == C_92207510.f_54848965) {
         this.f_38408446 = f;
      }

      if (options == C_92207510.f_94800606) {
         this.f_35709851 = (int)f;
         this.f_70387569 = false;
         if (this.f_35709851 <= 0) {
            this.f_35709851 = (int)C_92207510.f_94800606.m_82024153();
            this.f_70387569 = true;
         }

         this.updateVSync();
      }

      if (options == C_92207510.f_41694255) {
         this.f_86306521 = f;
         this.f_40058149.ingameGUI.m_20387035().m_27568887();
      }

      if (options == C_92207510.f_56804239) {
         this.f_74471593 = f;
         this.f_40058149.ingameGUI.m_20387035().m_27568887();
      }

      if (options == C_92207510.f_40247870) {
         this.f_23133486 = f;
         this.f_40058149.ingameGUI.m_20387035().m_27568887();
      }

      if (options == C_92207510.f_60600949) {
         this.f_32255308 = f;
         this.f_40058149.ingameGUI.m_20387035().m_27568887();
      }

      if (options == C_92207510.f_55262087) {
         this.f_50023693 = f;
         this.f_40058149.ingameGUI.m_20387035().m_27568887();
      }

      if (options == C_92207510.f_92105073) {
         int mipmapLevels2 = this.f_91103671;
         this.f_91103671 = (int)f;
         if (mipmapLevels2 != f) {
            this.f_40058149.m_62864302().m_12798976(this.f_91103671);
            this.f_40058149.m_65924382().m_69671809(C_83717615.f_81085627);
            this.f_40058149.m_62864302().m_26516126(false, this.f_91103671 > 0);
            this.f_40058149.m_26733536();
         }
      }

      if (options == C_92207510.f_03850807) {
         this.f_14375393 = !this.f_14375393;
         this.f_40058149.f_48619021.m_12518137();
      }

      if (options == C_92207510.f_03132100) {
         this.f_97289845 = (int)f;
         this.f_40058149.f_48619021.m_75387701();
      }
   }

   @Inject(method = "m_87206674(Lnet/minecraft/unmapped/C_76792751$C_92207510;F)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$set$0(C_92207510 value, float f, CallbackInfo ci) {
      this.augustus$patch$GameOptions$set(value, f);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/client/Minecraft;Ljava/io/File;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(Minecraft mc, File file, CallbackInfo ci) {
      this.ofMipmapType = 0;
      this.ofAoLevel = 1.0F;
      this.ofAaLevel = 0;
      this.ofAfLevel = 1;
      this.ofCloudsHeight = 0.0F;
      this.ofFullscreenMode = "Default";
      this.ofKeyBindZoom = new C_23708450("of.key.zoom", 46, "key.categories.misc");
   }

   @Inject(method = "<init>()V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$1(CallbackInfo ci) {
      this.ofMipmapType = 0;
      this.ofAoLevel = 1.0F;
      this.ofAaLevel = 0;
      this.ofAfLevel = 1;
      this.ofCloudsHeight = 0.0F;
      this.ofFullscreenMode = "Default";
   }
}
