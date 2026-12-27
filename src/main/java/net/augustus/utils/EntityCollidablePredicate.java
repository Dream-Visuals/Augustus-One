package net.augustus.utils;

import com.google.common.base.Predicate;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_42232651;

public class EntityCollidablePredicate implements Predicate {
   public final C_03140863 entityRenderer;

   public EntityCollidablePredicate(C_03140863 entityRenderer2) {
      this.entityRenderer = entityRenderer2;
   }

   public boolean apply(Object obj) {
      return this.apply2((C_42232651)obj);
   }

   public boolean apply2(C_42232651 entity) {
      return entity.m_23617273();
   }
}
