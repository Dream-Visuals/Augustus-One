package baritone.command.defaults;

import baritone.KeepName;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_40996800;

@KeepName
public enum FollowGroup {
   ENTITIES(C_21461336.class::isInstance),
   PLAYERS(C_40996800.class::isInstance);

   public final Predicate filter;

   private FollowGroup(Predicate predicate) {
      this.filter = predicate;
   }
}
