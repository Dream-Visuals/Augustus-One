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
            || mc.player.onGround
               && KeyboardInputUtil.isValidKeyCode(mc.options.jumpKey.getKeyCode())
               && KeyboardInputUtil.isKeyDown(mc.options.jumpKey.getKeyCode())) {
            ClientManagers.rotationController
               .requestYaw(
                  this.mouseSensi.getValue()
                     ? RotationUtil.applyYawGcd(mc.player.yaw, ClientManagers.rotationController.getPreviousRotation().yaw)
                     : mc.player.yaw,
                  11,
                  this
               );
         } else {
            int strafeDirectionSign = this.getStrafeDirectionSign();
            RotationController rotationController2 = ClientManagers.rotationController;
            float f3 = this.mouseSensi.getValue()
               ? RotationUtil.applyYawGcd(mc.player.yaw - 45 * strafeDirectionSign, ClientManagers.rotationController.getPreviousRotation().yaw)
               : mc.player.yaw - 45 * strafeDirectionSign;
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
      return mc.isNotInGui() && MoveUtil.isMoving() && !mc.options.sneakKey.isPressed();
   }

   private boolean shouldJumpAtEdge() {
      return this.canPerformParkour()
         && mc.player.onGround
         && mc.world.getCollisions(mc.player, mc.player.getShape().moved(0.0, -0.5, 0.0).grown(-0.001, 0.0, -0.001)).isEmpty();
   }

   private int getStrafeDirectionSign() {
      int strafeAxis = KeyboardInputUtil.getStrafeAxis();
      return strafeAxis != 0 ? strafeAxis : 1;
   }
}
