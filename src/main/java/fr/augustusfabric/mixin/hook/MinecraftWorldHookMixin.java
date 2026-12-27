package fr.augustusfabric.mixin.hook;

import baritone.api.BaritoneAPI;
import baritone.api.event.events.WorldEvent;
import baritone.api.event.events.type.EventState;
import fr.augustusfabric.AugustusMod;
import java.lang.reflect.Field;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.utils.WorldLoadWarmup;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_34399650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftWorldHookMixin {
   @Unique
   private static boolean augustus$argentumChecked;
   @Unique
   private int augustus$diagTicks;

   @Inject(method = "m_49232044(Lnet/minecraft/unmapped/C_34399650;Ljava/lang/String;)V", at = @At("HEAD"))
   private void augustus$setWorldHead(C_34399650 world, String message, CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      if (augustus$baritone() && (mc.f_26407825 != null || world != null)) {
         try {
            BaritoneAPI.getProvider().getPrimaryBaritone().getGameEventHandler().onWorldEvent(new WorldEvent(world, EventState.PRE));
         } catch (Throwable e) {
            AugustusMod.LOGGER.warn("Baritone (monde PRE)", e);
         }
      }

      try {
         if (world != mc.f_26407825 && mc.f_19113424 != null) {
            mc.f_19113424.m_95341307().m_36228149();
         }
      } catch (Throwable e) {
      }

      try {
         if (Augustus.getInstance().getModuleManager() != null) {
            LoadWorldListener.postLoadWorld(world);
         }
      } catch (Throwable e) {
         AugustusMod.LOGGER.warn("Événement LoadWorld", e);
      }
   }

   @Inject(
      method = "m_49232044(Lnet/minecraft/unmapped/C_34399650;Ljava/lang/String;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/unmapped/C_34267874;m_49694997(Lnet/minecraft/unmapped/C_40996800;)V", shift = Shift.AFTER)
   )
   private void augustus$setWorldWarmup(C_34399650 world, String message, CallbackInfo ci) {
      try {
         WorldLoadWarmup.warmup();
      } catch (Throwable e) {
         AugustusMod.LOGGER.warn("Préchauffage du monde", e);
      }
   }

   @Inject(method = "m_49232044(Lnet/minecraft/unmapped/C_34399650;Ljava/lang/String;)V", at = @At("TAIL"))
   private void augustus$setWorldTail(C_34399650 world, String message, CallbackInfo ci) {
      if (augustus$baritone()) {
         try {
            BaritoneAPI.getProvider().getPrimaryBaritone().getGameEventHandler().onWorldEvent(new WorldEvent(world, EventState.POST));
         } catch (Throwable e) {
            AugustusMod.LOGGER.warn("Baritone (monde POST)", e);
         }
      }
   }

   @Inject(method = "m_67975642", at = @At("HEAD"))
   private void augustus$argentumFontBatching(CallbackInfo ci) {
      if (!augustus$argentumChecked) {
         augustus$argentumChecked = true;

         try {
            Object config = Class.forName("dev.rdh.argentum.impl.Argentum").getField("CONFIG").get(null);
            Field f = config.getClass().getField("fontBatching");
            if (f.getBoolean(config)) {
               f.setBoolean(config, false);
               AugustusMod.LOGGER.info("Argentum : regroupement du texte désactivé (incompatible avec le HUD d'Augustus)");
            }
         } catch (ClassNotFoundException e) {
         } catch (Throwable e) {
            AugustusMod.LOGGER.warn("Argentum : impossible de couper le regroupement du texte", e);
         }
      }
   }

   @Inject(method = "m_67975642", at = @At("TAIL"))
   private void augustus$chunkDiag(CallbackInfo ci) {
      Minecraft mc = (Minecraft)(Object)this;
      if (Boolean.getBoolean("augustus.tracepackets")) {
         if (mc.f_26407825 != null && mc.f_48619021 != null) {
            if (++this.augustus$diagTicks % 200 == 1) {
               try {
                  AugustusMod.LOGGER
                     .info(
                        "[diag] {} | {} | joueur {} {} {}",
                        mc.f_26407825.m_92045859(),
                        mc.f_48619021.m_38481617(),
                        (int)mc.f_28396371.f_78826675,
                        (int)mc.f_28396371.f_31030949,
                        (int)mc.f_28396371.f_97691941
                     );
               } catch (Throwable e) {
                  AugustusMod.LOGGER.info("[diag] indisponible : {}", e.toString());
               }
            }
         } else {
            this.augustus$diagTicks = 0;
         }
      }
   }

   private static boolean augustus$baritone() {
      try {
         return Augustus.getInstance().getModuleManager() != null && Augustus.getInstance().getModuleManager().baritone.isToggled();
      } catch (Throwable e) {
         return false;
      }
   }

   @Inject(method = "m_67975642", at = @At("HEAD"), require = 0)
   private void augustus$zoomKey(CallbackInfo ci) {
      try {
         C_23708450 kb = ((Minecraft)(Object)this).f_58088711.ofKeyBindZoom;
         if (kb == null) {
            return;
         }

         int wanted = ClientManagers.moduleManager.customZoom.isToggled() ? kb.m_34830082() : 0;
         if (kb.m_31350030() != wanted) {
            kb.m_05281935(wanted);
            C_23708450.m_95396469();
         }
      } catch (Throwable e) {
      }
   }
}
