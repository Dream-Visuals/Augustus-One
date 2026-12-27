package baritone.api.pathing.goals;

import net.minecraft.unmapped.C_32594356;

public interface Goal {
   default double heuristic(C_32594356 pos) {
      return this.heuristic(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   default boolean isInGoal(C_32594356 pos) {
      return this.isInGoal(pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   default double heuristic() {
      return 0.0;
   }

   double heuristic(int n, int n2, int n3);

   boolean isInGoal(int n, int n2, int n3);
}
