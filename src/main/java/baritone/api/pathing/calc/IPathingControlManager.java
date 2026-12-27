package baritone.api.pathing.calc;

import baritone.api.process.IBaritoneProcess;
import java.util.Optional;

public interface IPathingControlManager {
   void registerProcess(IBaritoneProcess var1);

   Optional mostRecentInControl();

   Optional mostRecentCommand();
}
