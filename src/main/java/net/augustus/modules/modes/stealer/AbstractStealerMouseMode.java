package net.augustus.modules.modes.stealer;

import java.util.List;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.player.Stealer;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.math.Vec2d;
import net.minecraft.unmapped.C_46053237;

public abstract class AbstractStealerMouseMode extends AbstractSubMode {
   public AbstractStealerMouseMode(Stealer stealer, SettingGroup doubleValue, String str) {
      super(stealer, doubleValue, str);
   }

   public abstract Vec2d computeNextCursorPos(C_46053237 value, List list);

   public abstract void resetCursorPosition();

   public void onTargetSlotChanged() {
   }
}
