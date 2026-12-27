package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.minecraft.unmapped.C_24866764;

public class OldGommeFlyMode extends FlyMode {
   private boolean boostActive = false;

   public OldGommeFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.resetState();
   }

   @Override
   public void onDisable() {
      this.resetState();
   }

   @Override
   public void onPreUpdate() {
      if (this.boostActive) {
         mc.f_28396371.f_24826402 = -Math.sin(MoveUtil.getDirection()) * ClientManagers.moduleManager.fly.boost.getValue();
         mc.f_28396371.f_35148123 = ClientManagers.moduleManager.fly.height.getValue();
         mc.f_28396371.f_21201587 = Math.cos(MoveUtil.getDirection()) * ClientManagers.moduleManager.fly.boost.getValue();
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   private void resetState() {
      this.boostActive = false;
      mc.getTimer().f_18308006 = 1.0F;
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof C_24866764 && mc.f_28396371 != null && mc.f_28396371.m_38054694()) {
         this.boostActive = true;
         mc.getTimer().f_18308006 = 0.2F;
      }
   }
}
