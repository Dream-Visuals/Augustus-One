package net.augustus.modules.modes.jesus;

import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_45510667;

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
      if (this.shouldApplyJesus() && mc.f_28396371.m_26067036()) {
         if (!this.onlyMove.getValue() || MoveUtil.isMoving()) {
            mc.f_28396371.f_35148123 = this.motion.getValue();
            if (this.timeHelper.reached(200L) && mc.f_28396371.m_27780286()) {
               float f = mc.f_28396371.f_80130373 * (float) (Math.PI / 180.0);
               mc.f_28396371.f_24826402 = mc.f_28396371.f_24826402 - C_45510667.m_61414107(f) * 0.2F;
               mc.f_28396371.f_21201587 = mc.f_28396371.f_21201587 + C_45510667.m_64246150(f) * 0.2F;
               MoveUtil.strafe();
            }
         }

         this.timeHelper.reset();
      }
   }
}
