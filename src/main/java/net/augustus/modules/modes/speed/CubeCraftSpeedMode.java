package net.augustus.modules.modes.speed;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;

public class CubeCraftSpeedMode extends SpeedMode {
   public CubeCraftSpeedMode(String str, Speed speed2) {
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
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (MoveUtil.isMoving() && ClientManagers.moduleManager.killAura.target == null && !ClientManagers.moduleManager.longJump.isToggled()) {
         if (mc.f_28396371.m_14571956()) {
            if (mc.f_28396371.m_12809585()) {
               mc.getTimer().f_18308006 = 1.23F;
            } else if (mc.getTimer().f_18308006 > 1.0F) {
               mc.getTimer().f_18308006 = 1.0F;
            }
         } else {
            mc.getTimer().f_18308006 = 1.23F;
         }
      } else if (mc.getTimer().f_18308006 > 1.0F) {
         mc.getTimer().f_18308006 = 1.0F;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}
