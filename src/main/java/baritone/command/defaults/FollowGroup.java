package baritone.command.defaults;

import baritone.KeepName;
import java.util.function.Predicate;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;

@KeepName
public enum FollowGroup {
   ENTITIES(MobEntity.class::isInstance),
   PLAYERS(PlayerEntity.class::isInstance);

   public final Predicate filter;

   FollowGroup(Predicate predicate) {
      this.filter = predicate;
   }
}
