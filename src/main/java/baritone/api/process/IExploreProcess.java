package baritone.api.process;

import java.nio.file.Path;

public interface IExploreProcess extends IBaritoneProcess {
   void applyJsonFilter(Path var1, boolean var2) throws Exception;

   void explore(int var1, int var2);
}
