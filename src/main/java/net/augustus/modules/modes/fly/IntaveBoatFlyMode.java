package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_37334942;

public class IntaveBoatFlyMode extends FlyMode {
   private boolean blinkActive = false;
   private boolean attachedToBoat = false;
   private boolean justAttached = false;
   private int verticalSetbackCount = 0;
   private int blinkTicks = 0;
   private double lastSetbackX;
   private double lastSetbackY;
   private double lastSetbackZ;

   public IntaveBoatFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.blinkActive = false;
      this.attachedToBoat = false;
      this.justAttached = false;
      this.lastSetbackX = 0.0;
      this.lastSetbackY = 0.0;
      this.lastSetbackZ = 0.0;
      this.verticalSetbackCount = 0;
      this.blinkTicks = 0;
      if (this.fly.helpMessage.getValue()) {
         String str = "1. Toggle Fly";
         this.fly.sendChatMessage(str);
         String str2 = "2. Right click boat";
         this.fly.sendChatMessage(str2);
         String str3 = "3. Enjoy flying (if you fail, press Sneak to tp back)";
         this.fly.sendChatMessage(str3);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (this.attachedToBoat && !this.blinkActive) {
         mc.f_28396371.f_35148123 = this.justAttached ? 0.2 : 0.0;
         mc.f_28396371.f_24826402 = 0.0;
         mc.f_28396371.f_21201587 = 0.0;
         this.blinkTicks = 0;
      }

      this.justAttached = false;
      if (MouseInputUtil.isButtonDown(0)) {
         this.blinkActive = true;
      }

      if (this.blinkActive) {
         this.blinkTicks++;
      }
   }

   @Override
   public void onMoveInput(EventMoveInput event) {
      if (this.blinkActive && this.blinkTicks > 20) {
         ClientManagers.moduleManager.fly.setToggled(false);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      if (this.blinkActive) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onReadPacket(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_37334942 && ((C_37334942)packet).m_36732517() == mc.f_28396371.m_27036738()) {
         this.attachedToBoat = true;
         event.cancel();
         this.justAttached = true;
      }

      if (packet instanceof C_24866764) {
         C_24866764 packet3 = (C_24866764)packet;
         if (this.verticalSetbackCount > 3) {
            this.blinkActive = true;
         }

         if (this.lastSetbackX == packet3.m_08637855()
            && this.lastSetbackY != packet3.m_74552989()
            && this.lastSetbackZ == packet3.m_29318203()
            && this.attachedToBoat) {
            this.verticalSetbackCount++;
         } else {
            this.verticalSetbackCount = 0;
         }

         this.lastSetbackX = packet3.m_08637855();
         this.lastSetbackY = packet3.m_74552989();
         this.lastSetbackZ = packet3.m_29318203();
      }
   }
}
