package net.augustus.modules.modes.spider;

import java.util.function.BiFunction;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.Spider;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.SettingGroup;

public class BoundingBoxSpiderMode extends AbstractSpiderMode implements BlockBoundingBoxListener, TickListener {
   private final BooleanValue customMotion = (BooleanValue)new BooleanValue(this.parentModule, "Custom Motion", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   private final RandomizedRangeSettings motion = (RandomizedRangeSettings)new RandomizedRangeSettings(
         this.parentModule, "Motion", 0.6, 0.6, 0.0, 1.0, 4, this.modeSetting
      )
      .withVisibility(() -> this.isMotionVisible());
   private final DoubleValue motionTickDelay = new DoubleValue(this.parentModule, "MotionTickDelay", 0.0, 0.0, 10.0, 0, this.modeSetting)
      .visibleWhen(() -> this.isMotionTickDelayVisible());
   private int motionTickCounter = 0;

   public BoundingBoxSpiderMode(Spider spider, SettingGroup doubleValue) {
      super(spider, doubleValue, "BoundingBox");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(3);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new BoundingBoxSpiderMode((Spider)obj, (SettingGroup)obj2);
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.canShrinkBoundingBox() && event.getBoundingBox() != null && event.getBlockPos().m_62825721() >= mc.f_28396371.f_31030949) {
         event.setBoundingBox(event.getBoundingBox().m_06884845(1.0E-5, 0.0, 1.0E-5));
      }
   }

   @Override
   public void onTick() {
      if (this.customMotion.getValue() && this.canClimbWall()) {
         this.motionTickCounter++;
         if (this.motionTickCounter > this.motionTickDelay.getValue()) {
            mc.f_28396371.f_35148123 = (float)this.motion.nextValue();
            this.motionTickCounter = 0;
         }
      } else {
         this.motionTickCounter = 0;
      }
   }

   private boolean canShrinkBoundingBox() {
      return mc.f_28396371 != null && !mc.f_28396371.m_05676876() && !mc.f_28396371.m_26067036() && !mc.f_28396371.m_16897760();
   }

   private boolean isMotionTickDelayVisible() {
      return this.customMotion.getValue() && this.isSelected();
   }

   private boolean isMotionVisible() {
      return this.customMotion.getValue() && this.isSelected();
   }
}
