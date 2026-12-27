package net.augustus.modules.modes.jesus;

import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.minecraft.util.math.MathHelper;

public class JumpJesusMode extends AbstractJesusMode implements TickListener {
   public final DoubleValue motion = new DoubleValue(this.parentModule, "Motion", 0.6, 0.01, 2.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   public final BooleanValue onlyMove = (BooleanValue)new BooleanValue(this.parentModule, "OnlyMove", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   private final TimeHelper timeHelper = new TimeHelper();

   public JumpJesusMode(Jesus jesus, SettingGroup doubleValue) {
      super(jesus, doubleValue, "Jump");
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

   @Override
   public void onTick() {
      if (this.shouldApplyJesus() && mc.player.isInWater()) {
         if (!this.onlyMove.getValue() || MoveUtil.isMoving()) {
            mc.player.velocityY = this.motion.getValue();
            if (this.timeHelper.reached(200L) && mc.player.isSprinting()) {
               float f = mc.player.yaw * (float) (Math.PI / 180.0);
               mc.player.velocityX = mc.player.velocityX - MathHelper.sin(f) * 0.2F;
               mc.player.velocityZ = mc.player.velocityZ + MathHelper.cos(f) * 0.2F;
               MoveUtil.strafe();
            }
         }

         this.timeHelper.reset();
      }
   }
}
