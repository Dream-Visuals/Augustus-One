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
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_64466043;

public class EntityTypeUtil {
   public static boolean isVillager(C_42232651 entity) {
      return entity instanceof C_56964626;
   }

   public static boolean isPlayer(C_42232651 entity) {
      return entity instanceof C_40996800;
   }

   public static boolean isAnimal(C_42232651 entity) {
      return entity instanceof C_28253310;
   }

   public static boolean isLocalPlayer(C_42232651 entity) {
      return entity instanceof C_57778754;
   }

   public static boolean isShopNpc(C_42232651 entity) {
      if (!isPlayer(entity) && !isVillager(entity) && !isMob(entity)) {
         return false;
      } else {
         String name = entity.m_98997855();
         return name.equals("§aShop")
            || name.equals("§e§lITEM SHOP")
            || name.equals("SHOP")
            || name.equals("UPGRADES")
            || name.contains("§lUpgrades")
            || name.contains("§lShop");
      }
   }

   public static boolean isArmorStand(C_42232651 entity) {
      return entity instanceof C_32974152;
   }

   public static boolean isSleepingPlayer(C_42232651 entity) {
      return isPlayer(entity) && ((C_40996800)entity).m_18110524();
   }

   public static boolean isTeammate(C_42232651 entity) {
      return isPlayer(entity) && !isLocalPlayer(entity) && ClientManagers.moduleManager.teams.isTeammate(entity);
   }

   public static boolean isInvisible(C_42232651 entity) {
      return entity.m_69151229();
   }

   public static boolean isAlertTarget(C_42232651 entity) {
      return isPlayer(entity) && Augustus.getInstance().getCommandManager().alertCommand.hasAlert(entity.m_98997855());
   }

   public static boolean isDead(C_42232651 entity) {
      return entity.f_42219270;
   }

   public static boolean isFriend(C_42232651 entity) {
      return isPlayer(entity)
         && !isLocalPlayer(entity)
         && !ClientManagers.moduleManager.midClick.autoUnfriendTriggered
         && ClientManagers.moduleManager.midClick.isFriend(entity);
   }

   public static boolean isMob(C_42232651 entity) {
      return (entity instanceof C_12192847 || entity instanceof C_30578826 || entity instanceof C_56670058 || entity instanceof C_64466043)
         && !(entity instanceof C_27321163);
   }

   public static boolean isBot(C_42232651 entity) {
      return ClientManagers.moduleManager.antiBot.isBot(entity);
   }

   public static boolean isFocusedTarget(C_42232651 entity) {
      return !ClientManagers.moduleManager.targetArea.isToggled() || ClientManagers.moduleManager.targetArea.isEntityInArea(entity);
   }
}
