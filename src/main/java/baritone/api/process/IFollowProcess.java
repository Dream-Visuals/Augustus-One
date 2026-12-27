package baritone.api.process;

import java.util.List;
import java.util.function.Predicate;

public interface IFollowProcess extends IBaritoneProcess {
   List following();

   void follow(Predicate var1);

   default void cancel() {
      this.onLostControl();
   }

   Predicate currentFilter();
}
