package net.augustus.modules.modes.stealer;

import java.util.List;
import net.augustus.modules.player.Stealer;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.math.Vec2d;
import net.augustus.utils.player.ContainerUtil;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.slot.InventorySlot;

public class StealerNoneMouseMode extends AbstractStealerMouseMode {
   public StealerNoneMouseMode(Stealer stealer, SettingGroup doubleValue) {
      super(stealer, doubleValue, "None");
   }

   @Override
   public Vec2d computeNextCursorPos(InventoryMenu container, List list) {
      InventorySlot slot = (InventorySlot)list.get(0);
      int slotCenterX = (int)ContainerUtil.getSlotCenterX(slot);
      int slotCenterY = (int)ContainerUtil.getSlotCenterY(container, slot);
      return new Vec2d(slotCenterX, slotCenterY);
   }

   @Override
   public void resetCursorPosition() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEnable() {
      this.resetCursorPosition();
   }

   @Override
   public void onDisable() {
   }
}
