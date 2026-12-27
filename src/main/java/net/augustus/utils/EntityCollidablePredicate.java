package net.augustus.utils;

import com.google.common.base.Predicate;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;

public class EntityCollidablePredicate implements Predicate {
   public final GameRenderer entityRenderer;

   public EntityCollidablePredicate(GameRenderer entityRenderer2) {
      this.entityRenderer = entityRenderer2;
   }

   @Override
   public boolean apply(Object obj) {
      return this.apply2((Entity)obj);
   }

   public boolean apply2(Entity entity) {
      return entity.hasCollision();
   }
}
