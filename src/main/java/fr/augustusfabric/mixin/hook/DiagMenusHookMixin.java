package fr.augustusfabric.mixin.hook;

import fr.augustusfabric.diag.DiagMenus;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37565076;
import net.minecraft.unmapped.C_43177000;
import net.minecraft.unmapped.C_78726810;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_88014908.class)
public abstract class DiagMenusHookMixin {
   @Inject(method = "m_11955618", at = @At("HEAD"), require = 0)
   private void augustus$diagOpen(C_37565076 p, CallbackInfo ci) {
      try {
         if (!Minecraft.m_20213497().m_33616981()) {
            return;
         }

         DiagMenus.log(
            "serveur ouvre le menu "
               + p.m_82298704()
               + " type="
               + p.m_08863789()
               + " taille="
               + p.m_94737356()
               + " titre="
               + (p.m_16383975() == null ? "?" : p.m_16383975().m_30058393())
         );
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_11955618", at = @At("TAIL"), require = 0)
   private void augustus$diagOpenTail(C_37565076 p, CallbackInfo ci) {
      try {
         Minecraft mc = Minecraft.m_20213497();
         DiagMenus.log(
            "après ouverture : écran="
               + (mc.f_70816363 == null ? "aucun" : mc.f_70816363.getClass().getSimpleName())
               + " menu joueur="
               + (mc.f_28396371 != null && mc.f_28396371.f_25936683 != null ? mc.f_28396371.f_25936683.f_66294390 : "?")
         );
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_59235827", at = @At("HEAD"), require = 0)
   private void augustus$diagClose(C_43177000 p, CallbackInfo ci) {
      try {
         if (Minecraft.m_20213497().m_33616981()) {
            DiagMenus.log("serveur ferme le menu");
         }
      } catch (Throwable e) {
      }
   }

   @Inject(method = "m_64567706", at = @At("HEAD"), require = 0)
   private void augustus$diagContent(C_78726810 p, CallbackInfo ci) {
      try {
         if (!Minecraft.m_20213497().m_33616981()) {
            return;
         }

         int n = 0;
         C_88708284[] items = p.m_27141843();
         if (items != null) {
            for (C_88708284 s : items) {
               if (s != null) {
                  n++;
               }
            }
         }

         Minecraft mc = Minecraft.m_20213497();
         DiagMenus.log(
            "contenu reçu menu "
               + p.m_27084298()
               + " : "
               + n
               + " objets ; joueur="
               + (mc.f_28396371 == null ? "null" : Integer.toHexString(System.identityHashCode(mc.f_28396371)))
         );
      } catch (Throwable e) {
      }
   }
}
