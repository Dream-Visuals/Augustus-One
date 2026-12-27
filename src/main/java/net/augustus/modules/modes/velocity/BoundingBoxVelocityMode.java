package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingGroup;
import net.minecraft.block.AirBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class BoundingBoxVelocityMode extends VelocityMode implements BlockBoundingBoxListener {
   private final RangeSetting endBoundingBoxHurtTime;
   private final DoubleValue boundingBoxHeight;

   public BoundingBoxVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "BoundingBox");
      RangeSetting rangeSetting = new RangeSetting(
         this.parentModule, "EndBoundingBoxHurtTime", "StartBoundingBoxHurtTime", 0.0, 10.0, 0.0, 10.0, 0, this.modeSetting
      );
      String str = "StartHurtTime";
      this.endBoundingBoxHurtTime = rangeSetting.withBoundNames("EndHurtTime", str).withMaxFirst().visibleWhen(() -> this.isSelected());
      this.boundingBoxHeight = new DoubleValue(this.parentModule, "BoundingBoxHeight", 1.0, 0.0, 1.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(3);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new BoundingBoxVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.canApplyVelocity()
         && mc.player != null
         && !(mc.player.damagedTimer > this.endBoundingBoxHurtTime.getMaxValue())
         && !(mc.player.damagedTimer < this.endBoundingBoxHurtTime.getMinValue() + 1.0)
         && event.getBlock() instanceof AirBlock) {
         BlockPos blockPos = event.getBlockPos();
         if (blockPos.getY() == (int)mc.player.y + 1) {
            Box box = new Box(
               blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + this.boundingBoxHeight.getValue(), blockPos.getZ() + 1
            );
            event.setBoundingBox(box);
         }
      }
   }
}
