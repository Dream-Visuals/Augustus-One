package net.augustus.modules.modes.noweb;

import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.movement.NoWeb;
import net.augustus.settings.SettingGroup;

public class IntaveNoWebMode extends AbstractNoWebMode implements UpdateListener, MoveInputListener {
   public IntaveNoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
      super(noWeb, doubleValue, "Intave");
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreUpdate() {
      if (mc.player.isInWeb() && ((NoWeb)this.parentModule).blockPlaceTimer.reached(600L)) {
         mc.player.onGround = false;
         if (mc.player.input.movementSideways == 0.0F && mc.options.forwardKey.isPressed()) {
            mc.player.speedInAir = mc.player.collidingVertically ? 0.74F : 0.68F;
            return;
         }

         mc.player.speedInAir = 0.02F;
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (((NoWeb)this.parentModule).blockPlaceTimer.reached(600L) && mc.player.isInWeb() && event.getMoveStrafe() == 0.0F && mc.options.forwardKey.isPressed()
         )
       {
         event.setMoveForward(mc.player.ticks % 5 == 0 ? 0.0F : 1.0F);
      }
   }
}
