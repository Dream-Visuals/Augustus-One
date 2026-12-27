package net.augustus.modules.render.pathfinder;

import net.augustus.modules.render.Pathfinder;
import net.augustus.utils.pathfinding.TimedAStarPathFinder;
import net.minecraft.unmapped.C_42232651;

public class EntityPathJob {
   public TimedAStarPathFinder pathFinder;
   public C_42232651 targetEntity;
   public final Pathfinder pathfinder;

   public EntityPathJob(Pathfinder pathfinder2, TimedAStarPathFinder timedAStarPathFinder, C_42232651 entity) {
      this.pathfinder = pathfinder2;
      this.pathFinder = timedAStarPathFinder;
      this.targetEntity = entity;
   }
}
