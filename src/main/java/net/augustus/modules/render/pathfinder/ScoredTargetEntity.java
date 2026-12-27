package net.augustus.modules.render.pathfinder;

import net.augustus.modules.render.Pathfinder;
import net.minecraft.unmapped.C_42232651;

public class ScoredTargetEntity implements Comparable {
   private C_42232651 entity;
   private double distanceSq;
   public final Pathfinder pathfinder;

   public ScoredTargetEntity(Pathfinder pathfinder2, C_42232651 entity2, double d) {
      this.pathfinder = pathfinder2;
      this.entity = entity2;
      this.distanceSq = d;
   }

   public int compareByDistance(ScoredTargetEntity scoredTargetEntity) {
      return -Double.compare(this.distanceSq, scoredTargetEntity.distanceSq);
   }

   @Override
   public int compareTo(Object other) {
      return this.compareByDistance((ScoredTargetEntity)other);
   }

   public static C_42232651 getEntity(ScoredTargetEntity scoredTargetEntity) {
      return scoredTargetEntity.entity;
   }
}
