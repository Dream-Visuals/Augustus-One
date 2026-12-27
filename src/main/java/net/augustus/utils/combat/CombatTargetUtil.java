package net.augustus.utils.combat;

import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.boss.WitherEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;

public class CombatTargetUtil {
   public static LivingEntity getActiveTargetOrDefault(LivingEntity entity) {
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
      Entity entity,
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

   public static LivingEntity getActiveTarget() {
      return getActiveTargetOrDefault((LivingEntity)null);
   }

   public static boolean isValidTarget(
      Entity entity, boolean flag, boolean flag2, boolean flag3, boolean flag4, boolean flag5, boolean flag6, boolean flag7, boolean flag8, boolean flag9
   ) {
      return evaluateTarget(entity, flag, flag2, flag3, flag4, flag5, flag6, flag7, flag8, flag9, false, true, false, false, true, false, 0);
   }

   public static boolean hasProtectionEffect(PlayerEntity player) {
      return false;
   }

   private static boolean evaluateTarget(
      Entity entity,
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
      if (!(entity instanceof LivingEntity)) {
         return false;
      }

      LivingEntity entity2 = (LivingEntity)entity;
      String name = entity.getName();
      boolean validBase = (flag6 || !entity2.isInvisible())
         && (flag11 || entity2.deathTicks <= n && entity2.ticks > 1)
         && (!flag10 || !entity.removed)
         && (
            !flag12
               || !name.equals("§aShop")
                  && !name.equals("§e§lITEM SHOP")
                  && !name.equals("SHOP")
                  && !name.equals("UPGRADES")
                  && !name.contains("§lUpgrades")
                  && !name.contains("§lShop")
         );
      boolean matchesCategory = entity2 instanceof PlayerEntity
            && flag
            && (flag14 || !entity2.isSleeping())
            && (!flag7 || !ClientManagers.moduleManager.teams.isTeammate(entity2))
            && (!flag8 || ClientManagers.moduleManager.midClick.autoUnfriendTriggered || !ClientManagers.moduleManager.midClick.isFriend(entity2))
         || flag15 && Augustus.getInstance().getCommandManager().alertCommand.hasAlert(entity2.getName())
         || (entity2 instanceof MonsterEntity || entity2 instanceof IronGolemEntity || entity2 instanceof SnowGolemEntity || entity2 instanceof SquidEntity)
            && !(entity2 instanceof WitherEntity)
            && flag2
         || entity2 instanceof AnimalEntity && flag3
         || entity2 instanceof VillagerEntity && flag4
         || entity2 instanceof ArmorStandEntity && flag5;
      boolean flag16 = validBase
         && matchesCategory
         && (!flag9 || !ClientManagers.moduleManager.antiBot.isBot(entity))
         && (!flag13 || !ClientManagers.moduleManager.targetArea.isToggled() || ClientManagers.moduleManager.targetArea.isEntityInArea(entity));
      boolean flag17 = flag16;
      return flag17 && entity2 instanceof PlayerEntity && hasProtectionEffect((PlayerEntity)entity2) ? false : flag17;
   }
}
