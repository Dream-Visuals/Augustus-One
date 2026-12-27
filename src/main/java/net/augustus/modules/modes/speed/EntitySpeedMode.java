package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_74425583;

public class EntitySpeedMode extends SpeedMode {
   public EntitySpeedMode(String str, Speed speed2) {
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
      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         if (entity instanceof C_74425583 && !(entity instanceof C_57778754) && entity.m_41837471().m_39770760(mc.f_28396371.m_41837471())) {
            MoveUtil.addMotion(this.speed.additionalSpeed.getValue(), true);
            return;
         }
      }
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
