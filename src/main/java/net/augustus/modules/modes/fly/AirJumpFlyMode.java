package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.minecraft.unmapped.C_20099658;

public class AirJumpFlyMode extends FlyMode {
   public AirJumpFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
      if (mc.f_58088711.f_94470987.m_70603120()) {
         if (!mc.f_28396371.f_47825615) {
            mc.f_28396371.f_47825615 = true;
            if (this.fly.onGroundPacket.getValue()) {
               mc.f_28396371.f_92520382.addToSendQueueUnchecked(new C_20099658(true));
            }
         }
      } else if (this.fly.autoJump.getValue() && mc.f_28396371.f_35148123 < -0.44 && !mc.f_28396371.f_47825615) {
         mc.f_28396371.m_47773948();
         if (this.fly.onGroundPacket.getValue()) {
            mc.f_28396371.f_92520382.addToSendQueueUnchecked(new C_20099658(true));
         }
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
