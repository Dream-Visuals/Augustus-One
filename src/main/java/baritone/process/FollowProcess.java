package baritone.process;

import baritone.Baritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalNear;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.process.IFollowProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.utils.BaritoneProcessHelper;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;

public final class FollowProcess extends BaritoneProcessHelper implements IFollowProcess {
   private Predicate<C_42232651> filter;
   private List<C_42232651> cache;

   @Override
   public Predicate currentFilter() {
      return this.filter;
   }

   @Override
   public void onLostControl() {
      this.filter = null;
      this.cache = null;
   }

   public FollowProcess(Baritone baritone2) {
      super(baritone2);
   }

   @Override
   public boolean isActive() {
      if (this.filter == null) {
         return false;
      } else {
         this.scanWorld();
         return !this.cache.isEmpty();
      }
   }

   @Override
   public String displayName0() {
      return "Following " + this.cache;
   }

   @Override
   public List<C_42232651> following() {
      return this.cache;
   }

   @Override
   public PathingCommand onTick(boolean flag, boolean flag2) {
      this.scanWorld();
      GoalComposite goalComposite = new GoalComposite(
         this.cache
            .stream()
            .map(
               obj -> {
                  C_32594356 pos;
                  if ((Double)Baritone.settings().followOffsetDistance.value == 0.0) {
                     pos = new C_32594356((C_42232651)obj);
                  } else {
                     GoalXZ goalXZ = GoalXZ.fromDirection(
                        ((C_42232651)obj).m_22446477(),
                        (Float)Baritone.settings().followOffsetDirection.value,
                        (Double)Baritone.settings().followOffsetDistance.value
                     );
                     pos = new C_32594356(goalXZ.getX(), ((C_42232651)obj).f_31030949, goalXZ.getZ());
                  }

                  return new GoalNear(pos, (Integer)Baritone.settings().followRadius.value);
               }
            )
            .toArray(size -> new Goal[size])
      );
      return new PathingCommand(goalComposite, PathingCommandType.REVALIDATE_GOAL_AND_PATH);
   }

   @Override
   public void follow(Predicate<C_42232651> predicate) {
      this.filter = predicate;
   }

   private void scanWorld() {
      this.cache = Stream.concat(this.ctx.world().f_97717459.stream(), this.ctx.world().f_51003174.stream()).filter(obj -> {
         if (obj == null) {
            return false;
         } else if (((C_42232651)obj).f_42219270) {
            return false;
         } else {
            return obj.equals(this.ctx.player()) ? false : this.ctx.world().f_97717459.contains(obj);
         }
      }).filter(this.filter).distinct().collect(Collectors.toList());
   }
}
