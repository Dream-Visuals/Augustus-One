package net.augustus.utils.combat;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;

public class EntityTypeUtil {
   public static boolean isVillager(Entity entity) {
      return entity instanceof VillagerEntity;
   }

   public static boolean isPlayer(Entity entity) {
      return entity instanceof PlayerEntity;
   }

   public static boolean isAnimal(Entity entity) {
      return entity instanceof AnimalEntity;
   }

   public static boolean isLocalPlayer(Entity entity) {
      return entity instanceof LocalClientPlayerEntity;
   }

   public static boolean isShopNpc(Entity entity) {
      if (!isPlayer(entity) && !isVillager(entity) && !isMob(entity)) {
         return false;
      }

      String name = entity.getName();
      return name.equals("§aShop")
         || name.equals("§e§lITEM SHOP")
         || name.equals("SHOP")
         || name.equals("UPGRADES")
         || name.contains("§lUpgrades")
         || name.contains("§lShop");
   }

   public static boolean isArmorStand(Entity entity) {
      return entity instanceof ArmorStandEntity;
   }

   public static boolean isSleepingPlayer(Entity entity) {
      return isPlayer(entity) && ((PlayerEntity)entity).isSleeping();
   }

   public static boolean isTeammate(Entity entity) {
      return isPlayer(entity) && !isLocalPlayer(entity) && ClientManagers.moduleManager.teams.isTeammate(entity);
   }

   public static boolean isInvisible(Entity entity) {
      return entity.isInvisible();
   }

   public static boolean isAlertTarget(Entity entity) {
      return isPlayer(entity) && Augustus.getInstance().getCommandManager().alertCommand.hasAlert(entity.getName());
   }

   public static boolean isDead(Entity entity) {
      return entity.removed;
   }

   public static boolean isFriend(Entity entity) {
      return isPlayer(entity)
         && !isLocalPlayer(entity)
         && !ClientManagers.moduleManager.midClick.autoUnfriendTriggered
         && ClientManagers.moduleManager.midClick.isFriend(entity);
   }

   public static boolean isMob(Entity entity) {
      return (entity instanceof MonsterEntity || entity instanceof IronGolemEntity || entity instanceof SnowGolemEntity || entity instanceof SquidEntity)
         && !(entity instanceof WitherEntity);
   }

   public static boolean isBot(Entity entity) {
      return ClientManagers.moduleManager.antiBot.isBot(entity);
   }

   public static boolean isFocusedTarget(Entity entity) {
      return !ClientManagers.moduleManager.targetArea.isToggled() || ClientManagers.moduleManager.targetArea.isEntityInArea(entity);
   }
}
