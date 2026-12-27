package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;
import net.minecraft.unmapped.C_18902094;
import net.minecraft.unmapped.C_20099658.C_80598010;

public class InteractSpeedMode extends SpeedMode {
   public InteractSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onEarlyTick() {
      if (MoveUtil.isMoving()) {
         for (int i = 0; i < this.speed.interactSpeed.getValue(); i++) {
            mc.f_28396371.f_92520382.addToSendQueueUnchecked(new C_18902094(mc.f_28396371.f_29439708.m_87969967(mc.f_28396371.f_29439708.f_13682807)));
            mc.f_28396371
               .f_92520382
               .addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941, mc.f_28396371.f_47825615));
            double posX = mc.f_28396371.f_78826675;
            double posY = mc.f_28396371.f_31030949;
            double posZ = mc.f_28396371.f_97691941;
            mc.f_28396371.m_11642923();
            mc.f_28396371.f_78826675 = posX;
            mc.f_28396371.f_31030949 = posY;
            mc.f_28396371.f_97691941 = posZ;
         }
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
