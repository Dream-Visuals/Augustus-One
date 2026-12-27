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
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46053237;

public class StealerCubicMouseMode extends AbstractStealerMouseMode {
   private double cursorX;
   private double cursorY;
   private final RandomizedRangeSettings cubicSpeed;
   private final BooleanValue cubicIgnoreNeighbours;

   public StealerCubicMouseMode(Stealer stealer, SettingGroup doubleValue) {
      super(stealer, doubleValue, "Cubic");
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this.parentModule, "CubicSpeed", 4.0, 5.0, 1.0, 20.0, 0, this.modeSetting)
         .withoutNotInARow();
      randomizedRangeSettings = (RandomizedRangeSettings)randomizedRangeSettings.withDisplayNamePrefix("Speed");
      this.cubicSpeed = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> this.isSelected());
      this.cubicIgnoreNeighbours = (BooleanValue)((BooleanValue)new BooleanValue(this.parentModule, "CubicIgnoreNeighbours", false, this.modeSetting)
            .withDisplayName("IgnoreNeighbours"))
         .withVisibility(() -> this.isSelected());
   }

   @Override
   public Vec2d computeNextCursorPos(C_46053237 container, List list) {
      C_12356698 slot = (C_12356698)list.get(0);
      int slotCenterX = (int)ContainerUtil.getSlotCenterX(slot);
      int slotCenterY = (int)ContainerUtil.getSlotCenterY(container, slot);
      if (this.cubicIgnoreNeighbours.getValue() && InventoryUtil.getLastCursorPos().subtract(new Vec2d(slotCenterX, slotCenterY)).length() < 20.0) {
         this.cursorX = slotCenterX;
         this.cursorY = slotCenterY;
         return new Vec2d(this.cursorX, this.cursorY);
      } else {
         double d = slotCenterX - this.cursorX;
         double d2 = slotCenterY - this.cursorY;
         if (d == 0.0 && d2 == 0.0) {
            return new Vec2d(this.cursorX, this.cursorY);
         } else {
            Vec2d lastCursorPos2 = InventoryUtil.getLastCursorPos();
            Vec2d vec2d2 = new Vec2d(slotCenterX, slotCenterY);
            double d3 = C_45510667.m_07556073(1.0 / (lastCursorPos2.subtract(vec2d2).length() / 25.0), 1.0, 0.5);
            double d4 = this.cubicSpeed.nextValue() * d3;
            double d5 = Math.sqrt(d * d + d2 * d2);
            if (d5 <= 5.0) {
               this.cursorX = slotCenterX;
               this.cursorY = slotCenterY;
            } else {
               double d6 = d / d5;
               double d7 = d2 / d5;
               this.cursorX = this.cursorX + (int)Math.round(d6 * d4);
               this.cursorY = this.cursorY + (int)Math.round(d7 * d4);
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
   }

   @Override
   public void onDisable() {
   }
}
