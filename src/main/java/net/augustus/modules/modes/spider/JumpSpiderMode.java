package net.augustus.modules.modes.spider;

import java.util.function.BiFunction;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.Spider;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_20099658;

public class JumpSpiderMode extends AbstractSpiderMode implements TickListener {
   public final DoubleValue motionToJump = new DoubleValue(this.parentModule, "MotionToJump", -0.2, -0.42, 0.42, 2, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final BooleanValue customMotionAtJump = (BooleanValue)new BooleanValue(this.parentModule, "CustomMotionAtJump", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   public final DoubleValue jumpMotion = new DoubleValue(this.parentModule, "JumpMotion", 0.42, 0.0, 2.0, 3, this.modeSetting)
      .visibleWhen(() -> this.isJumpMotionVisible());
   public final BooleanValue groundPacket = (BooleanValue)new BooleanValue(this.parentModule, "GroundPacket", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());

   public JumpSpiderMode(Spider spider, SettingGroup doubleValue) {
      super(spider, doubleValue, "Jump");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new JumpSpiderMode((Spider)obj, (SettingGroup)obj2);
   }

   @Override
   public void onTick() {
      if (this.canClimbWall()) {
         if (mc.f_28396371.f_47825615) {
            mc.f_28396371.m_47773948();
         } else if (!(mc.f_28396371.f_35148123 >= this.motionToJump.getValue())) {
            if (this.customMotionAtJump.getValue()) {
               mc.f_28396371.f_35148123 = this.jumpMotion.getValue();
            } else {
               mc.f_28396371.m_47773948();
            }

            if (this.groundPacket.getValue()) {
               mc.f_28396371.f_92520382.addToSendQueueUnchecked(new C_20099658(true));
            }
         }
      }
   }

   private boolean isJumpMotionVisible() {
      return this.isSelected() && this.customMotionAtJump.getValue();
   }
}
