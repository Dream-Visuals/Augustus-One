package net.augustus.modules.modes.speed;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.modules.movement.Speed;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.RotationUtil;

public class FortyFiveDegreeSpeedMode extends SpeedMode {
   private boolean yawOffsetApplied = false;

   public FortyFiveDegreeSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      this.yawOffsetApplied = false;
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
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.yawOffsetApplied && this.shouldActivate()) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
         event.setPreventInstantReverse(false);
         if (ClientManagers.moduleManager.speed.autoJump.getValue()) {
            event.setJump(true);
         }
      }
   }

   @Override
   public void onEarlyTick() {
      this.yawOffsetApplied = false;
      if (this.shouldActivate()) {
         int forwardAxis = KeyboardInputUtil.getForwardAxis();
         int strafeAxis = KeyboardInputUtil.getStrafeAxis();
         boolean isOmnidirectional = this.isOmnidirectional();
         float f;
         if (isOmnidirectional) {
            f = (float)Math.toDegrees(MoveUtil.getDirection(forwardAxis, strafeAxis, mc.f_28396371.f_80130373));
         } else {
            f = mc.f_28396371.f_80130373;
         }

         if (mc.f_28396371.f_47825615
            && (
               ClientManagers.moduleManager.speed.autoJump.getValue()
                  || KeyboardInputUtil.isValidKeyCode(mc.f_58088711.f_94470987.m_31350030())
                     && KeyboardInputUtil.isKeyDown(mc.f_58088711.f_94470987.m_31350030())
            )) {
            ClientManagers.rotationController
               .requestYaw(
                  ClientManagers.moduleManager.speed.mouseSensi.getValue()
                     ? RotationUtil.applyYawGcd(f, ClientManagers.rotationController.getPreviousRotation().yaw)
                     : f,
                  10,
                  ClientManagers.moduleManager.speed
               );
         } else {
            int n;
            if (isOmnidirectional) {
               n = 1;
            } else {
               n = this.getStrafeSign();
            }

            float f4 = f - 45 * n;
            ClientManagers.rotationController
               .requestYaw(
                  ClientManagers.moduleManager.speed.mouseSensi.getValue()
                     ? RotationUtil.applyYawGcd(f4, ClientManagers.rotationController.getPreviousRotation().yaw)
                     : f4,
                  10,
                  ClientManagers.moduleManager.speed
               );
         }

         this.yawOffsetApplied = true;
      }
   }

   private boolean shouldActivate() {
      return mc.isNotInGui() && (MoveUtil.isMoving() || !ClientManagers.moduleManager.speed.onlyWhileMove.getValue());
   }

   private int getStrafeSign() {
      int strafeAxis = KeyboardInputUtil.getStrafeAxis();
      return strafeAxis != 0 ? strafeAxis : 1;
   }

   private boolean isOmnidirectional() {
      return ClientManagers.moduleManager.speed.allDirectionSprint.getValue();
   }
}
