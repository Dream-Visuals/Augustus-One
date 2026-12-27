package baritone.api.pathing.movement;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.unmapped.C_32594356;

public interface IMovement {
   boolean calculatedWhileLoaded();

   BetterBlockPos getSrc();

   void resetBlockCache();

   boolean safeToCancel();

   double getCost();

   C_32594356 getDirection();

   void reset();

   BetterBlockPos getDest();

   MovementStatus update();
}
