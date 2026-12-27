package baritone.api.behavior;

import baritone.api.behavior.look.IAimProcessor;
import baritone.api.utils.Rotation;

public interface ILookBehavior extends IBehavior {
   IAimProcessor getAimProcessor();

   void updateTarget(Rotation rotation, boolean flag);
}
