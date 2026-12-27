package net.augustus.modules.modes.speed;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.input.KeyboardInputUtil;

public class OldMinemoraSpeedMode extends SpeedMode {
   private int jumpCount = 0;

   public OldMinemoraSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.jumpCount = 0;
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
      if (mc.f_28396371.f_76585361) {
         this.jumpCount = 0;
      } else if (!mc.f_28396371.f_47825615) {
         mc.f_28396371.f_35148123 -= 0.02;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
      if (mc.f_28396371.f_92990329.f_54482307 == 0.0F && this.jumpCount > 1 && KeyboardInputUtil.isKeyDown(mc.f_58088711.f_94470987.m_31350030())) {
         mc.f_28396371.f_24826402 *= 1.02;
         mc.f_28396371.f_21201587 *= 1.02;
      }

      event.setY(event.getY() - 0.01);
      event.setX(event.getX() * 1.0123F);
      event.setZ(event.getZ() * 1.0123F);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (MoveUtil.isMoving()) {
         event.setJump(true);
      }
   }

   @Override
   public void onJumpMove(EventMove event) {
      this.jumpCount++;
   }
}
