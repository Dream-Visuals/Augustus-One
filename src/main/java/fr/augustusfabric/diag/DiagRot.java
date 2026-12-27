package fr.augustusfabric.diag;

import fr.augustusfabric.AugustusMod;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.utils.rotation.YawPitchHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;

public final class DiagRot {
   private static int lines;
   private static int lastLoggedTick = -1;
   public static boolean lastCanAttack;
   public static int lastClickCount;
   public static int attacksSinceLog;
   public static int combatClicksSinceLog;

   private DiagRot() {
   }

   public static void log(String msg) {
      if (lines < 800) {
         lines++;
         AugustusMod.LOGGER.info("[diag-rot] " + msg);
      }
   }

   public static void killAuraTick(C_42232651 target, boolean rotationControl, boolean canOperate) {
      try {
         Minecraft mc = Minecraft.m_20213497();
         if (mc.f_28396371 == null || lines >= 800) {
            return;
         }

         int t = mc.f_28396371.f_41909716;
         if (t == lastLoggedTick) {
            return;
         }

         boolean due = target != null ? t % 10 == 0 : t % 100 == 0;
         if (!due) {
            return;
         }

         lastLoggedTick = t;
         YawPitchHelper h = Augustus.getInstance().getYawPitchHelper();
         String cross = mc.f_81460813 == null
            ? "null"
            : mc.f_81460813.f_92820457 + (mc.f_81460813.f_38514196 != null ? "(" + mc.f_81460813.f_38514196.m_98997855() + ")" : "");
         log(
            "KillAura cible="
               + (target == null ? "aucune" : target.m_98997855() + " à " + String.format("%.2f", mc.f_28396371.m_22973163(target)))
               + " contrôleRot="
               + rotationControl
               + " peutAgir="
               + canOperate
               + " maître="
               + ClientManagers.rotationController.getOwnerName()
               + " prio="
               + ClientManagers.rotationController.getCurrentPriority()
               + " vise="
               + cross
               + " peutFrapper="
               + lastCanAttack
               + " clics="
               + lastClickCount
               + " passagesCombat="
               + combatClicksSinceLog
               + " attaques="
               + attacksSinceLog
               + " cooldown="
               + mc.f_12143847
               + " écran="
               + (mc.f_70816363 == null ? "-" : mc.f_70816363.getClass().getSimpleName())
               + String.format(" rotServeur=%.1f/%.1f rotRéelle=%.1f/%.1f", mc.f_28396371.f_80130373, mc.f_28396371.f_03549461, h.realYaw, h.realPitch)
         );
         attacksSinceLog = 0;
         combatClicksSinceLog = 0;
      } catch (Throwable e) {
      }
   }
}
