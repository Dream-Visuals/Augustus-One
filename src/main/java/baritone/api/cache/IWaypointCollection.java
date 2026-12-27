package baritone.api.cache;

import java.util.Set;

public interface IWaypointCollection {
   void removeWaypoint(IWaypoint var1);

   Set getByTag(WaypointTag var1);

   void addWaypoint(IWaypoint var1);

   IWaypoint getMostRecentByTag(WaypointTag var1);

   Set getAllWaypoints();
}
