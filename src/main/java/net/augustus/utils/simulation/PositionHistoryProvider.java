package net.augustus.utils.simulation;

import java.util.ArrayList;
import net.minecraft.unmapped.C_94584382;

public interface PositionHistoryProvider {
   C_94584382 getPlayerPositionAtTick(int n, int n2, int n3);

   ArrayList getPlayerTrajectory(int n);

   C_94584382 getTargetPositionAtTick(int n, int n2);

   ArrayList getTargetTrajectory(int n);
}
