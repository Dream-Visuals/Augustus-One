package net.augustus.utils.combat;

import java.util.function.Predicate;
import net.augustus.settings.options.EntityTargetFilterOption;
import net.augustus.utils.target.TargetConditionOperator;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;

public class EntityTargetFilter {
   private final EntityTargetFilterOption[] options;
   private Predicate predicate;

   private Predicate combineAnd(Predicate predicate2) {
      return this.predicate == null ? predicate2 : this.predicate.and(predicate2);
   }

   public Predicate getPredicate() {
      return this.predicate;
   }

   public boolean matches(C_42232651 entity) {
      return this.predicate.test(entity) && (!(entity instanceof C_40996800) || !CombatTargetUtil.hasProtectionEffect((C_40996800)entity));
   }

   private Predicate combineOr(Predicate predicate2) {
      return this.predicate == null ? predicate2 : this.predicate.or(predicate2);
   }

   public EntityTargetFilterOption[] getOptions() {
      return this.options;
   }

   public EntityTargetFilter(EntityTargetFilterOption[] entityTargetFilterOptions) {
      this.options = entityTargetFilterOptions;

      for (EntityTargetFilterOption entityTargetFilterOption : entityTargetFilterOptions) {
         if (entityTargetFilterOption.operator == TargetConditionOperator.OR) {
            this.predicate = this.combineOr(obj -> entityTargetFilterOption.matches((C_42232651)obj));
         } else {
            this.predicate = this.combineAnd(obj2 -> entityTargetFilterOption.matches((C_42232651)obj2));
         }
      }
   }
}
