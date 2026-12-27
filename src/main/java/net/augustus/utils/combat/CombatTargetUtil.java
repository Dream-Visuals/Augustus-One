package net.augustus.utils.combat;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.minecraft.unmapped.C_12192847;
import net.minecraft.unmapped.C_27321163;
import net.minecraft.unmapped.C_28253310;
import net.minecraft.unmapped.C_30578826;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_56670058;
import net.minecraft.unmapped.C_56964626;
import net.minecraft.unmapped.C_64466043;
import net.minecraft.unmapped.C_74425583;

public class CombatTargetUtil {
   public static C_74425583 getActiveTargetOrDefault(C_74425583 entity) {
      return ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null
         ? ClientManagers.moduleManager.killAura.target
         : (
            ClientManagers.moduleManager.aimBot.isToggled() && ClientManagers.moduleManager.aimBot.target != null
               ? ClientManagers.moduleManager.aimBot.target
               : (
                  ClientManagers.moduleManager.aimAssist.isToggled() && ClientManagers.moduleManager.aimAssist.target != null
                     ? ClientManagers.moduleManager.aimAssist.target
                     : entity
               )
         );
   }

   public static boolean isValidTarget(
      C_42232651 entity,
      boolean flag,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      boolean flag6,
      boolean flag7,
      boolean flag8,
      boolean flag9,
      boolean flag10,
      boolean flag11
   ) {
      return evaluateTarget(entity, flag, flag2, flag3, flag4, flag5, flag6, flag7, flag8, flag9, flag10, false, flag11, true, true, false, 0);
   }

   public static C_74425583 getActiveTarget() {
      return getActiveTargetOrDefault((C_74425583)null);
   }

   public static boolean isValidTarget(
      C_42232651 entity, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, boolean flag8, boolean flag9
   ) {
      return evaluateTarget(entity, flag, flag2, flag3, flag4, flag5, flag6, flag7, flag8, flag9, false, true, false, false, true, false, 0);
   }

   public static boolean hasProtectionEffect(C_40996800 player) {
      return false;
   }

   private static boolean evaluateTarget(
      C_42232651 entity,
      boolean flag,
      boolean flag2,
      boolean flag3,
      boolean flag4,
      boolean flag5,
      boolean flag6,
      boolean flag7,
      boolean flag8,
      boolean flag9,
      boolean flag10,
      boolean flag11,
      boolean flag12,
      boolean flag13,
      boolean flag14,
      boolean flag15,
      int n
   ) {
      if (!(entity instanceof C_74425583)) {
         return false;
      } else {
         C_74425583 entity2 = (C_74425583)entity;
         String name = entity.m_98997855();
         boolean validBase = (flag6 || !entity2.m_69151229())
            && (flag11 || entity2.f_74213954 <= n && entity2.f_41909716 > 1)
            && (!flag10 || !entity.f_42219270)
            && (
               !flag12
                  || !name.equals("§aShop")
                     && !name.equals("§e§lITEM SHOP")
                     && !name.equals("SHOP")
                     && !name.equals("UPGRADES")
                     && !name.contains("§lUpgrades")
                     && !name.contains("§lShop")
            );
         boolean matchesCategory = entity2 instanceof C_40996800
               && flag
               && (flag14 || !entity2.m_18110524())
               && (!flag7 || !ClientManagers.moduleManager.teams.isTeammate(entity2))
               && (!flag8 || ClientManagers.moduleManager.midClick.autoUnfriendTriggered || !ClientManagers.moduleManager.midClick.isFriend(entity2))
            || flag15 && Augustus.getInstance().getCommandManager().alertCommand.hasAlert(entity2.m_98997855())
            || (entity2 instanceof C_12192847 || entity2 instanceof C_30578826 || entity2 instanceof C_56670058 || entity2 instanceof C_64466043)
               && !(entity2 instanceof C_27321163)
               && flag2
            || entity2 instanceof C_28253310 && flag3
            || entity2 instanceof C_56964626 && flag4
            || entity2 instanceof C_32974152 && flag5;
         boolean flag16 = validBase
            && matchesCategory
            && (!flag9 || !ClientManagers.moduleManager.antiBot.isBot(entity))
            && (!flag13 || !ClientManagers.moduleManager.targetArea.isToggled() || ClientManagers.moduleManager.targetArea.isEntityInArea(entity));
         return flag16 && entity2 instanceof C_40996800 && hasProtectionEffect((C_40996800)entity2) ? false : flag16;
      }
   }
}
