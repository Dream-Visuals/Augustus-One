package net.augustus.modules.modes.stealer;

import java.util.List;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.modules.player.Stealer;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.math.Vec2d;
import net.minecraft.inventory.menu.InventoryMenu;

public abstract class AbstractStealerMouseMode extends AbstractSubMode {
   public AbstractStealerMouseMode(Stealer stealer, SettingGroup doubleValue, String str) {
      super(stealer, doubleValue, str);
   }

   public abstract Vec2d computeNextCursorPos(InventoryMenu var1, List var2);

   public abstract void resetCursorPosition();

   public void onTargetSlotChanged() {
   }
}
