package net.augustus.modules.modes.jesus;

import net.augustus.events.EventMoveInput;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.rotation.RotationUtil;

public class IntaveNewJesusMode extends AbstractJesusMode implements TickListener, MoveInputListener, OrientCameraListener {
   public final BooleanValue hideSneakAnimation = (BooleanValue)new BooleanValue(this.parentModule, "HideSneakAnimation", true, this.modeSetting)
      .withVisibility(() -> this.isSelected());

   public IntaveNewJesusMode(Jesus jesus, SettingGroup doubleValue) {
      super(jesus, doubleValue, "IntaveNew");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(24);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onTick() {
      if (this.shouldApplyJesus()
         && mc.player.onGround
         && !mc.player.collidingHorizontally
         && mc.player.isInWater()
         && RotationUtil.isNearCardinalYaw((float)Math.toDegrees(MoveUtil.getDirection(mc.player.yaw)))
         && MoveUtil.isMoving()
         && mc.player.damagedTimer < 7) {
         mc.player.updateVelocity(mc.player.sidewaysSpeed, mc.player.forwardSpeed, 0.0995F);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.shouldApplyJesus()
         && mc.player.isInWater()
         && mc.player.damagedTimer < 7
         && RotationUtil.isNearCardinalYaw((float)Math.toDegrees(MoveUtil.getDirection(mc.player.yaw)))
         && (event.getMoveForward() != 0.0F || event.getMoveStrafe() != 0.0F)) {
         event.setSneak(true);
         event.setSneakForwardMultiplier(0.6);
      }
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (this.shouldApplyJesus() && mc.player.isInWater() && this.hideSneakAnimation.getValue()) {
         event.setEyeHeight(1.62F);
      }
   }
}
