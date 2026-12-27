package baritone.utils;

import net.minecraft.client.entity.living.player.Input;

public class PlayerMovementInput extends Input {
   private final InputOverrideHandler handler;

   public void updatePlayerMoveState(float f, float f2) {
      this.movementSideways = 0.0F;
      this.movementForward = 0.0F;
      this.jumping = this.handler.isInputForcedDown(baritone.api.utils.input.Input.JUMP);
      if (this.handler.isInputForcedDown(baritone.api.utils.input.Input.MOVE_FORWARD)) {
         this.movementForward++;
      }

      if (this.handler.isInputForcedDown(baritone.api.utils.input.Input.MOVE_BACK)) {
         this.movementForward--;
      }

      if (this.handler.isInputForcedDown(baritone.api.utils.input.Input.MOVE_LEFT)) {
         this.movementSideways++;
      }

      if (this.handler.isInputForcedDown(baritone.api.utils.input.Input.MOVE_RIGHT)) {
         this.movementSideways--;
      }

      if (this.sneaking = this.handler.isInputForcedDown(baritone.api.utils.input.Input.SNEAK)) {
         this.movementSideways = (float)(this.movementSideways * 0.3);
         this.movementForward = (float)(this.movementForward * 0.3);
      }
   }

   public PlayerMovementInput(InputOverrideHandler inputOverrideHandler) {
      this.handler = inputOverrideHandler;
   }
}
