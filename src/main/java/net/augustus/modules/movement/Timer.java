package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMotion;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventSound;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.SoundListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.TimeHelper;

public class Timer extends Module implements MotionListener, LoadWorldListener, SoundListener, PacketDelayListener {
   public final DoubleValue time = new DoubleValue(this, "Time", 1.0, 0.1, 10.0, 2);
   public final BooleanValue timerAfterVelocity = new BooleanValue(this, "TimerAfterVelocity", false);
   public final DoubleValue timerAfterVelocityVal;
   public final BooleanValue timerAfterFallDamage;
   public final DoubleValue timerAfterFallDamageVal;
   public final BooleanValue timerAtBlink;
   public final DoubleValue timerAtBlinkVal;
   private final TimeHelper timeHelper;
   private boolean lastHurtWasFallDamage;
   private boolean packetDelayed;

   public Timer() {
      super("Timer", "Zeitschaltuhr", new Color(180, 176, 119), Categorys.MOVEMENT);
      DoubleValue timerAfterVelocityValSetting = new DoubleValue(this, "TimerAfterVelocityVal", 1.0, 0.1, 10.0, 2);
      BooleanValue timerAfterVelocity2 = this.timerAfterVelocity;
      BooleanValue booleanValue = timerAfterVelocity2;
      this.timerAfterVelocityVal = timerAfterVelocityValSetting.visibleWhen(() -> booleanValue.getValue());
      this.timerAfterFallDamage = new BooleanValue(this, "TimerAfterFallDamage", false);
      DoubleValue timerAfterFallDamageVal2 = new DoubleValue(this, "TimerAfterFallDamageVal", 1.0, 0.1, 10.0, 2);
      final BooleanValue timerAfterFallDamage2 = this.timerAfterFallDamage;
      this.timerAfterFallDamageVal = timerAfterFallDamageVal2.visibleWhen(() -> timerAfterFallDamage2.getValue());
      this.timerAtBlink = new BooleanValue(this, "TimerAtBlink", false);
      DoubleValue timerAtBlinkValSetting = new DoubleValue(this, "TimerAtBlinkVal", 1.0, 0.1, 10.0, 2);
      final BooleanValue timerAtBlink2 = this.timerAtBlink;
      this.timerAtBlinkVal = timerAtBlinkValSetting.visibleWhen(() -> timerAtBlink2.getValue());
      this.timeHelper = new TimeHelper();
      this.lastHurtWasFallDamage = false;
      this.packetDelayed = false;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      mc.getTimer().f_18308006 = 1.0F;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(18, -4);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(35);
      this.toggleEventSubscription(25);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      this.setSuffix(String.valueOf(mc.getTimer().f_18308006));
      if (mc.f_26407825 == null || mc.f_28396371 == null) {
         mc.getTimer().f_18308006 = 1.0F;
      } else if (mc.f_28396371.f_51635995 > 0 && this.timerAfterVelocity.getValue() && !this.lastHurtWasFallDamage) {
         mc.getTimer().f_18308006 = (float)Math.max(0.1, this.timerAfterVelocityVal.getValue());
      } else if (mc.f_28396371.f_51635995 > 0 && this.timerAfterFallDamage.getValue() && this.lastHurtWasFallDamage) {
         mc.getTimer().f_18308006 = (float)Math.max(0.1, this.timerAfterFallDamageVal.getValue());
      } else if (this.packetDelayed && this.timerAtBlink.getValue()) {
         mc.getTimer().f_18308006 = (float)Math.max(0.1, this.timerAtBlinkVal.getValue());
         this.packetDelayed = false;
      } else {
         mc.getTimer().f_18308006 = (float)Math.max(0.1, this.time.getValue());
      }
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      if (event.getWorld() == null) {
         mc.getTimer().f_18308006 = 1.0F;
      }
   }

   @Override
   public void onSound(EventSound event) {
      double x = event.getX();
      double d = 0.01;
      if (this.isWithinTolerance(x, mc.f_28396371.f_78826675, d)) {
         x = event.getY();
         double d3 = 0.01;
         if (this.isWithinTolerance(x, mc.f_28396371.f_31030949, d3)) {
            x = event.getZ();
            double d5 = 0.01;
            if (this.isWithinTolerance(x, mc.f_28396371.f_97691941, d5)) {
               if (event.getSoundName().equals("game.player.hurt.fall.small") || event.getSoundName().equals("game.player.hurt.fall.big")) {
                  this.timeHelper.reset();
               }

               if (event.getSoundName().equals("game.player.hurt")) {
                  this.lastHurtWasFallDamage = !this.timeHelper.reached(100L);
               }
            }
         }
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if (event.isDelayed()) {
         this.packetDelayed = true;
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      if (event.isDelayed()) {
         this.packetDelayed = true;
      }
   }

   private boolean isWithinTolerance(double d, double d2, double d3) {
      return !(Math.abs(d - d2) > d3);
   }
}
