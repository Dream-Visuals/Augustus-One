package net.augustus.utils.combat;

import net.augustus.settings.options.EntityTargetFilterOption;
import net.augustus.utils.target.TargetConditionOperator;
import net.augustus.utils.target.TargetFilterPreset;

public class TargetFilterPresets {
   public static EntityTargetFilter createRenderFilter() {
      EntityTargetFilterOption[] entityTargetFilterOptions = new EntityTargetFilterOption[]{
         TargetFilterPreset.MYSELF.createOption(false),
         TargetFilterPreset.PLAYER.createOption(true),
         TargetFilterPreset.MOB.createOption(true),
         TargetFilterPreset.ANIMAL.createOption(false),
         TargetFilterPreset.VILLAGER.createOption(true),
         TargetFilterPreset.ARMOR_STAND.createOption(false),
         TargetFilterPreset.TEAMMATE.createOption(true),
         TargetFilterPreset.FRIEND.createOption(true),
         TargetFilterPreset.ANTI_BOT.createOption(false),
         TargetFilterPreset.INVISIBLE.createOption(true),
         TargetFilterPreset.SLEEPING.createOption(true)
      };
      return createFilter(entityTargetFilterOptions);
   }

   public static EntityTargetFilter createRenderFilterWithSelf() {
      EntityTargetFilterOption[] entityTargetFilterOptions = new EntityTargetFilterOption[]{
         TargetFilterPreset.MYSELF.createOption(false).withVisible(true),
         TargetFilterPreset.PLAYER.createOption(true),
         TargetFilterPreset.MOB.createOption(true),
         TargetFilterPreset.ANIMAL.createOption(false),
         TargetFilterPreset.VILLAGER.createOption(true),
         TargetFilterPreset.ARMOR_STAND.createOption(false),
         TargetFilterPreset.TEAMMATE.createOption(true),
         TargetFilterPreset.FRIEND.createOption(true),
         TargetFilterPreset.ANTI_BOT.createOption(false),
         TargetFilterPreset.INVISIBLE.createOption(true),
         TargetFilterPreset.SLEEPING.createOption(true)
      };
      return createFilter(entityTargetFilterOptions);
   }

   public static EntityTargetFilter createFilter(EntityTargetFilterOption[] entityTargetFilterOptions) {
      EntityTargetFilterOption[] entityTargetFilterOptions2 = new EntityTargetFilterOption[entityTargetFilterOptions.length];
      TargetConditionOperator or = TargetConditionOperator.OR;

      for (int i = 0; i < entityTargetFilterOptions.length; i++) {
         EntityTargetFilterOption entityTargetFilterOption = entityTargetFilterOptions[i];
         if (entityTargetFilterOption.operator == TargetConditionOperator.OR && or == TargetConditionOperator.AND) {
            throw new RuntimeException("Wrong init order for the targets. Or conditions have to be first!");
         }

         entityTargetFilterOptions2[i] = entityTargetFilterOption;
         or = entityTargetFilterOption.operator;
      }

      return new EntityTargetFilter(entityTargetFilterOptions2);
   }

   public static EntityTargetFilter createCombatFilter() {
      EntityTargetFilterOption[] entityTargetFilterOptions = new EntityTargetFilterOption[]{
         TargetFilterPreset.MYSELF.createOption(false),
         TargetFilterPreset.PLAYER.createOption(true),
         TargetFilterPreset.MOB.createOption(true),
         TargetFilterPreset.ANIMAL.createOption(false),
         TargetFilterPreset.VILLAGER.createOption(false),
         TargetFilterPreset.ARMOR_STAND.createOption(false),
         TargetFilterPreset.TEAMMATE.createOption(false),
         TargetFilterPreset.FRIEND.createOption(false),
         TargetFilterPreset.SHOP.createOption(false),
         TargetFilterPreset.ANTI_BOT.createOption(false),
         TargetFilterPreset.INVISIBLE.createOption(true),
         TargetFilterPreset.SLEEPING.createOption(true),
         TargetFilterPreset.DEAD.createOption(true)
      };
      return createFilter(entityTargetFilterOptions);
   }
}
