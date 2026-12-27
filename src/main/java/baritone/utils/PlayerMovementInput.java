package baritone.utils;

import baritone.api.utils.input.Input;
import net.minecraft.unmapped.C_54206210;

public class PlayerMovementInput extends C_54206210 {
   private final InputOverrideHandler handler;

   public void updatePlayerMoveState(float f, float f2) {
      this.f_54482307 = 0.0F;
      this.f_81168741 = 0.0F;
      this.f_92317429 = this.handler.isInputForcedDown(Input.JUMP);
      if (this.handler.isInputForcedDown(Input.MOVE_FORWARD)) {
         this.f_81168741++;
      }

      if (this.handler.isInputForcedDown(Input.MOVE_BACK)) {
         this.f_81168741--;
      }

      if (this.handler.isInputForcedDown(Input.MOVE_LEFT)) {
         this.f_54482307++;
      }

      if (this.handler.isInputForcedDown(Input.MOVE_RIGHT)) {
         this.f_54482307--;
      }

      if (this.f_28813338 = this.handler.isInputForcedDown(Input.SNEAK)) {
         this.f_54482307 = (float)(this.f_54482307 * 0.3);
         this.f_81168741 = (float)(this.f_81168741 * 0.3);
      }
   }

   public PlayerMovementInput(InputOverrideHandler inputOverrideHandler) {
      this.handler = inputOverrideHandler;
   }
}
