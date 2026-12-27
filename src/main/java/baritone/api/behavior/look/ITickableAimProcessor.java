package baritone.api.behavior.look;

import baritone.api.utils.Rotation;

public interface ITickableAimProcessor extends IAimProcessor {
   void tick();

   Rotation nextRotation(Rotation var1);

   void advance(int var1);
}
