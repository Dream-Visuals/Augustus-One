package net.augustus.modules.modes.fly;

import net.augustus.events.EventClick;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventPacket;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_37334942;

public class BoatTeleportFlyMode extends FlyMode {
   private boolean attachedToBoat;
   private int teleportTicks = 0;

   public BoatTeleportFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.attachedToBoat = false;
      this.teleportTicks = 0;
      if (this.fly.helpMessage.getValue()) {
         String str = "1. Toggle Fly";
         this.fly.sendChatMessage(str);
         String str2 = "2. Look at boat (in hit reach)";
         this.fly.sendChatMessage(str2);
         String str3 = "3. Enjoy flying";
         this.fly.sendChatMessage(str3);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onClick(EventClick event) {
      if (mc.f_81460813 != null && mc.f_81460813.f_38514196 instanceof C_13860305 && this.teleportTicks > 2) {
         event.addRightClicks(1);
         event.addLeftClicks(2);
      }
   }

   @Override
   public void onPreUpdate() {
      double d = Math.toRadians(MoveUtil.getDirectionDegrees(false));
      double d2 = -(Math.sin(d) * 4.0);
      double d3 = Math.cos(d) * 4.0;
      if (mc.f_26407825 != null && mc.f_28396371 != null) {
         mc.f_28396371.m_70517412(mc.f_28396371.f_78826675 + d2, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941 + d3);
      }

      this.teleportTicks++;
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onReadPacket(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_37334942 && ((C_37334942)packet).m_36732517() == mc.f_28396371.m_27036738()) {
         event.cancel();
         this.attachedToBoat = true;
      }

      if (packet instanceof C_24866764 && this.attachedToBoat && this.teleportTicks < 1) {
         this.teleportTicks = 2;
      }
   }
}
