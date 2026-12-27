package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Fly;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04411667;
import net.minecraft.unmapped.C_27971442;

public class GrimFlyMode extends FlyMode {
   private boolean receivedVelocity = false;

   public GrimFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.receivedVelocity = false;
   }

   @Override
   public void onDisable() {
      this.receivedVelocity = false;
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (this.receivedVelocity) {
         float f = (float)Math.toRadians(mc.f_28396371.f_80130373);
         float f2 = (float)Math.toRadians(mc.f_28396371.f_03549461);
         event.setYaw(f + 20.0F);
         event.setYaw(f2);
         event.setX(Math.sin(f) * 10000.0);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onReadPacket(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_27971442 && ((C_27971442)packet).m_74342766() == mc.f_28396371.m_27036738()) {
         this.receivedVelocity = true;
      }

      if (packet instanceof C_04411667) {
         C_04411667 packet3 = (C_04411667)packet;
         if (mc.f_28396371.m_65039111(packet3.m_50487949(), packet3.m_14237130(), packet3.m_40151697()) < 5.0) {
            this.receivedVelocity = true;
         }
      }
   }
}
