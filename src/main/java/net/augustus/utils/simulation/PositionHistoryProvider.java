package net.augustus.utils.simulation;

import java.util.ArrayList;
import net.minecraft.util.math.Vec3d;

public interface PositionHistoryProvider {
   Vec3d getPlayerPositionAtTick(int var1, int var2, int var3);

   ArrayList getPlayerTrajectory(int var1);

   Vec3d getTargetPositionAtTick(int var1, int var2);

   ArrayList getTargetTrajectory(int var1);
}
