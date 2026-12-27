package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_82690114;

public class VulcanFlyMode extends FlyMode {
   public double collisionFloorY = 0.0;
   private float activeTimerSpeed = 1.0F;
   private final TimeHelper timeHelper = new TimeHelper();
   private int setbackCount = 0;

   public VulcanFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.collisionFloorY = mc.f_28396371.f_31030949 - 0.5;
      this.timeHelper.reset();
      this.setbackCount = 0;
      this.activeTimerSpeed = (float)this.fly.timerSpeed.getValue();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (this.setbackCount > 3) {
         if (this.fly.timer.getValue()) {
            mc.getTimer().f_18308006 = this.activeTimerSpeed;
         }

         if (mc.f_26407825
            .m_77852500(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941).m_23145905())
            .m_41958956()
            .m_80741346()) {
            if (!this.timeHelper.reached(500L)) {
               this.activeTimerSpeed = (float)this.fly.timerSpeedEnd.getValue();
            }

            event.setSneak(true);
         } else {
            this.timeHelper.reset();
            this.setbackCount = 4;
         }
      } else {
         this.timeHelper.reset();
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (event.getBlock() instanceof C_63816781 && event.getBlockPos().m_62825721() < this.collisionFloorY) {
         C_32594356 blockPos = event.getBlockPos();
         C_82690114 box = new C_82690114(
            blockPos.m_32364273(),
            blockPos.m_62825721(),
            blockPos.m_23514936(),
            blockPos.m_32364273() + 1,
            blockPos.m_62825721() + ClientManagers.moduleManager.fly.vulcanCollisionY.getValue(),
            blockPos.m_23514936() + 1
         );
         event.setBoundingBox(box);
      }
   }

   @Override
   public void onReadPacket(EventPacket event) {
      if (event.getPacket() instanceof C_24866764) {
         event.cancel();
         this.setbackCount++;
      }
   }
}
