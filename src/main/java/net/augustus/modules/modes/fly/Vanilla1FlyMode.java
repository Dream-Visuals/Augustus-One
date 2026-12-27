package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;

public class Vanilla1FlyMode extends FlyMode {
   private float savedFlySpeed;
   private boolean damageReceived = false;

   public Vanilla1FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.savedFlySpeed = mc.f_28396371.f_77844715.m_70538752();
      this.damageReceived = false;
   }

   @Override
   public void onDisable() {
      mc.f_28396371.f_24826402 = 0.0;
      mc.f_28396371.f_21201587 = 0.0;
      mc.f_28396371.f_77844715.m_54011512(this.savedFlySpeed);
      mc.f_28396371.f_77844715.f_86452611 = false;
   }

   @Override
   public void onPreUpdate() {
      if (mc.f_28396371.f_51635995 != 0) {
         this.damageReceived = true;
      }

      if (this.damageReceived || !ClientManagers.moduleManager.fly.waitForDamage.getValue()) {
         mc.f_28396371.f_77844715.f_86452611 = true;
         mc.f_28396371.f_77844715.m_54011512((float)this.fly.vanillaSpeed.getValue() / 4.0F);
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
