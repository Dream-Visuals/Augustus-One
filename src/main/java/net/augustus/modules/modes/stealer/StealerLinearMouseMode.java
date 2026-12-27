package net.augustus.modules.modes.stealer;

import java.util.List;
import net.augustus.modules.player.Stealer;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.math.Vec2d;
import net.augustus.utils.player.ContainerUtil;
import net.augustus.utils.player.InventoryUtil;
import net.minecraft.unmapped.C_12356698;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_46053237;

public class StealerLinearMouseMode extends AbstractStealerMouseMode {
   private int cursorX;
   private int cursorY;
   private final RandomizedRangeSettings linearSpeed;
   private final BooleanValue linearIgnoreNeighbours;

   public StealerLinearMouseMode(Stealer stealer, SettingGroup doubleValue) {
      super(stealer, doubleValue, "Linear");
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this.parentModule, "LinearSpeed", 4.0, 5.0, 1.0, 20.0, 0, this.modeSetting)
         .withoutNotInARow();
      randomizedRangeSettings = (RandomizedRangeSettings)randomizedRangeSettings.withDisplayNamePrefix("Speed");
      this.linearSpeed = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> this.isSelected());
      this.linearIgnoreNeighbours = (BooleanValue)((BooleanValue)new BooleanValue(this.parentModule, "LinearIgnoreNeighbours", false, this.modeSetting)
            .withDisplayName("IgnoreNeighbours"))
         .withVisibility(() -> this.isSelected());
   }

   @Override
   public Vec2d computeNextCursorPos(C_46053237 container, List list) {
      C_12356698 slot = (C_12356698)list.get(0);
      int slotCenterX = (int)ContainerUtil.getSlotCenterX(slot);
      int slotCenterY = (int)ContainerUtil.getSlotCenterY(container, slot);
      if (this.linearIgnoreNeighbours.getValue() && InventoryUtil.getLastCursorPos().subtract(new Vec2d(slotCenterX, slotCenterY)).length() < 20.0) {
         this.cursorX = slotCenterX;
         this.cursorY = slotCenterY;
         return new Vec2d(this.cursorX, this.cursorY);
      } else {
         int n = slotCenterX - this.cursorX;
         int n2 = slotCenterY - this.cursorY;
         if (n == 0 && n2 == 0) {
            return new Vec2d(this.cursorX, this.cursorY);
         } else {
            this.linearSpeed.nextValue();
            double d = Math.sqrt(n * n + n2 * n2);
            if (d <= 5.0) {
               this.cursorX = slotCenterX;
               this.cursorY = slotCenterY;
            } else {
               double d2 = n / d;
               double d3 = n2 / d;
               this.cursorX = this.cursorX + (int)Math.round(d2 * this.linearSpeed.getLastIntValue());
               this.cursorY = this.cursorY + (int)Math.round(d3 * this.linearSpeed.getLastIntValue());
            }

            return new Vec2d(this.cursorX, this.cursorY);
         }
      }
   }

   @Override
   public void resetCursorPosition() {
      C_43718703 sr = new C_43718703(mc);
      this.cursorX = sr.m_39119333() / 2;
      this.cursorY = sr.m_16103615() / 2;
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
