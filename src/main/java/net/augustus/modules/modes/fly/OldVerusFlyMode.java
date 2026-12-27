package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.player.PlayerUtil;

public class OldVerusFlyMode extends FlyMode {
   public boolean damageReceived = false;
   public boolean selfDamaged = false;

   public OldVerusFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.damageReceived = false;
      this.selfDamaged = false;
   }

   @Override
   public void onDisable() {
      MoveUtil.setSpeed(0.0F);
   }

   @Override
   public void onPreUpdate() {
      if (!this.selfDamaged && (mc.f_28396371.f_47825615 || !ClientManagers.moduleManager.fly.onlyOnGround.getValue())) {
         PlayerUtil.damageSelfShort();
         this.selfDamaged = true;
      }

      if (mc.f_28396371.f_51635995 != 0) {
         this.damageReceived = true;
      }

      if (!this.damageReceived && this.selfDamaged) {
         mc.f_28396371.f_21201587 = 0.0;
         mc.f_28396371.f_24826402 = 0.0;
         mc.f_58088711.f_94470987.setPressed(false);
      }

      if (this.damageReceived) {
         mc.getTimer().f_18308006 = 0.3F;
         if (mc.f_58088711.f_94470987.m_70603120()) {
            mc.f_28396371.f_35148123 = 1.5;
         } else if (mc.f_58088711.f_89071996.m_70603120()) {
            mc.f_28396371.f_35148123 = -1.5;
         } else {
            mc.f_28396371.f_35148123 = 0.0;
         }

         mc.f_28396371.f_47825615 = true;
         MoveUtil.setSpeed((float)this.fly.verusSpeed.getValue());
      }
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
