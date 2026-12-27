package baritone.api.process;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_42232651;

public interface IFollowProcess extends IBaritoneProcess {
   List<C_42232651> following();

   void follow(Predicate<C_42232651> predicate);

   default void cancel() {
      this.onLostControl();
   }

   Predicate currentFilter();
}
