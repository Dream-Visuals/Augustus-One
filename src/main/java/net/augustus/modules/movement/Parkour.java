package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.input.KeyboardInputUtil;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.rotation.RotationUtil;

public class Parkour extends Module implements MoveInputListener, TickListener {
   private final BooleanValue diagonal = new BooleanValue(this, "Diagonal", false);
   private final BooleanValue mouseSensi;

   public Parkour() {
      super("Parkour", "Parkur", new Color(245, 103, 167), Categorys.MOVEMENT);
      BooleanValue booleanValue = new BooleanValue(this, "MouseSensi", true);
      BooleanValue diagonal2 = this.diagonal;
      this.mouseSensi = (BooleanValue)booleanValue.withVisibility(() -> diagonal2.getValue());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEarlyTick() {
      if (this.diagonal.getValue() && this.canPerformParkour()) {
         if (this.shouldJumpAtEdge()
            || mc.f_28396371.f_47825615
               && KeyboardInputUtil.isValidKeyCode(mc.f_58088711.f_94470987.m_31350030())
               && KeyboardInputUtil.isKeyDown(mc.f_58088711.f_94470987.m_31350030())) {
            ClientManagers.rotationController
               .requestYaw(
                  this.mouseSensi.getValue()
                     ? RotationUtil.applyYawGcd(mc.f_28396371.f_80130373, ClientManagers.rotationController.getPreviousRotation().yaw)
                     : mc.f_28396371.f_80130373,
                  11,
                  this
               );
         } else {
            int strafeDirectionSign = this.getStrafeDirectionSign();
            RotationController rotationController2 = ClientManagers.rotationController;
            float f3 = this.mouseSensi.getValue()
               ? RotationUtil.applyYawGcd(mc.f_28396371.f_80130373 - 45 * strafeDirectionSign, ClientManagers.rotationController.getPreviousRotation().yaw)
               : mc.f_28396371.f_80130373 - 45 * strafeDirectionSign;
            rotationController2.requestYaw(f3, 11, this);
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.shouldJumpAtEdge()) {
         event.setJump(true);
      }

      if (this.diagonal.getValue() && this.canPerformParkour()) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
      }
   }

   private boolean canPerformParkour() {
      return mc.isNotInGui() && MoveUtil.isMoving() && !mc.f_58088711.f_89071996.m_70603120();
   }

   private boolean shouldJumpAtEdge() {
      return this.canPerformParkour()
         && mc.f_28396371.f_47825615
         && mc.f_26407825.m_96987242(mc.f_28396371, mc.f_28396371.m_41837471().m_64578311(0.0, -0.5, 0.0).m_76425512(-0.001, 0.0, -0.001)).isEmpty();
   }

   private int getStrafeDirectionSign() {
      int strafeAxis = KeyboardInputUtil.getStrafeAxis();
      return strafeAxis != 0 ? strafeAxis : 1;
   }
}
