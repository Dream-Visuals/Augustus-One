package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventMotion;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_27971442;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_98608386.C_61305662;

public class Grim117VelocityMode extends VelocityMode implements PacketListener, MotionListener {
   private int lastSetbackTick = 0;
   private int cancelStage = 1;

   public Grim117VelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Grim-1.17");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(18);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new Grim117VelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (this.canApplyVelocity()) {
         C_03562565 packet = event.getPacket();
         if (packet instanceof C_27971442) {
            if (((C_27971442)packet).m_74342766() == mc.f_28396371.m_27036738() && this.lastSetbackTick != mc.f_28396371.f_41909716) {
               event.cancel();
               this.cancelStage = 1;
            }
         } else if (packet instanceof C_24866764) {
            this.lastSetbackTick = mc.f_28396371.f_41909716;
         }
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (this.cancelStage > 0 && this.canApplyVelocity()) {
         this.cancelStage++;
         if (this.cancelStage == 2) {
            mc.f_28396371
               .f_92520382
               .addToSendQueueUnchecked(
                  new C_12465969(
                     mc.f_28396371.f_59999765,
                     mc.f_28396371.f_90348373,
                     mc.f_28396371.f_88346412,
                     mc.f_28396371.f_74900774,
                     mc.f_28396371.f_45219594,
                     mc.f_28396371.f_90348373 % 0.015625 == 0.0
                  )
               );
            mc.f_28396371.f_92520382.addToSendQueueUnchecked(new C_98608386(C_61305662.f_00180718, new C_32594356(mc.f_28396371), C_28786548.f_59813843));
         } else {
            this.cancelStage = 0;
         }
      }
   }
}
