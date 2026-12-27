package net.augustus.modules.movement.helper;

import net.augustus.modules.misc.Dummy;
import net.augustus.modules.modes.motion.MotionModifierEngine;

public interface MotionModifierProvider {
   Dummy getDummy();

   MotionModifierEngine getMotionModifierEngine();
}
