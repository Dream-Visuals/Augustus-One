package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.EventGameLoop;
import net.augustus.events.EventKey;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventUpdate;
import net.augustus.events.listeners.GameLoopListener;
import net.augustus.events.listeners.KeyListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.settings.StringValue;
import net.augustus.utils.TickCounter;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Angles;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;

public class AirStuck
   extends Module
   implements MoveEntityListener,
   MoveInputListener,
   UpdateListener,
   PacketListener,
   GameLoopListener,
   TickListener,
   KeyListener {
   public final StringValue mode = new StringValue(this, "Mode", "NewNoRotate", new String[]{"NewNoRotate", "NoRotate", "CanRotate", "Intave", "Dead"});
   private final BooleanValue motionstopLegacy = new BooleanValue(this, "MotionStop (Legacy)", false);
   private final BooleanValue sneak;
   private final BooleanValue delayIncomingPackets;
   private final BooleanValue onlyInAir;
   private final BooleanValue intervals;
   private final RandomizedRangeSettings interval;
   private final RandomizedRangeSettings intervalBreakDuration;
   private final BooleanValue blockKeyAndMouseInputs;
   private final TickCounter tickCounter;
   private boolean shouldMarkDead;

   public AirStuck() {
      super("AirStuck", "LuftStecken", new Color(78, 186, 112), Categorys.PLAYER);
      BooleanValue booleanValue = new BooleanValue(this, "Sneak", true);
      BooleanValue motionstopLegacy2 = this.motionstopLegacy;
      this.sneak = (BooleanValue)booleanValue.withVisibility(() -> motionstopLegacy2.getValue());
      this.delayIncomingPackets = new BooleanValue(this, "DelayIncomingPackets", true);
      booleanValue = new BooleanValue(this, "OnlyInAir", true);
      this.onlyInAir = (BooleanValue)booleanValue.withVisibility(() -> this.isOnlyInAirVisible());
      booleanValue = new BooleanValue(this, "Intervals", true);
      this.intervals = (BooleanValue)booleanValue.withVisibility(() -> this.isIntervalsVisible());
      this.interval = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "Interval", 15.0, 20.0, 1.0, 100.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isIntervalVisible());
      this.intervalBreakDuration = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "IntervalBreakDuration", 1.0, 1.0, 1.0, 10.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isIntervalBreakDurationVisible());
      this.blockKeyAndMouseInputs = new BooleanValue(this, "BlockKeyAndMouseInputs", true);
      this.tickCounter = new TickCounter();
      this.shouldMarkDead = false;
   }

   @Override
   public void onEnable() {
      this.shouldMarkDead = true;
   }

   @Override
   public void onDisable() {
      if (this.mode.getSelectedValue().equals("Dead") && !this.shouldMarkDead) {
         mc.player.removed = false;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(16);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(14);
   }

   @Override
   public void onKeyboardKey(EventKey event) {
      if (this.blockKeyAndMouseInputs.getValue() && event.isPressed()) {
         event.cancel();
      }
   }

   @Override
   public void onMouseKey(EventKey event) {
      if (this.blockKeyAndMouseInputs.getValue() && event.isPressed()) {
         event.cancel();
      }
   }

   @Override
   public void onEarlyTick() {
      this.tickCounter.increment();
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (this.motionstopLegacy.getValue() && this.shouldFreeze()) {
         event.setX(0.0);
         event.setY(0.0);
         event.setZ(0.0);
      }
   }

   @Override
   public void onPreUpdate(EventUpdate event) {
      this.setSuffix(this.mode.getSelectedValue());
      if (this.shouldFreeze()) {
         if (this.mode.getSelectedValue().equals("Dead") && this.shouldMarkDead) {
            mc.player.removed = true;
            this.shouldMarkDead = false;
         }

         if (this.motionstopLegacy.getValue()) {
            mc.player.velocityY = 0.0;
            mc.player.velocityX = 0.0;
            mc.player.velocityZ = 0.0;
         } else {
            event.cancel();
         }
      }
   }

   @Override
   public void onGameLoop(EventGameLoop event) {
      if (this.shouldFreeze() && this.delayIncomingPackets.getValue()) {
         event.setSkipRender(true);
         event.setAllowSkipRender(true);
      }
   }

   @Override
   public void onPostUpdate(EventUpdate event) {
      if (this.shouldFreeze() && this.mode.getSelectedValue().equals("NewNoRotate")) {
         event.cancel();
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.sneak.getValue() && this.shouldFreeze() && this.motionstopLegacy.getValue()) {
         event.setSneak(true);
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (packet instanceof PlayerMoveC2SPacket && this.shouldFreeze()) {
         switch (this.mode.getSelectedValue()) {
            case "NoRotate":
               event.cancel();
               break;
            case "CanRotate":
               if (!(packet instanceof Angles)) {
                  event.cancel();
               }
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      Packet packet = event.getPacket();
      if (mc.player == null) {
         this.setToggled(false);
      }

      if (this.mode.getSelectedValue().equals("Intave") && packet instanceof PlayerMoveS2CPacket) {
         event.cancel();
      }
   }

   private boolean shouldFreeze() {
      boolean flag = mc.player != null && (!mc.player.onGround || !this.onlyInAir.getValue());
      if (flag && this.intervals.getValue()) {
         TickCounter tickCounter2 = this.tickCounter;
         if (tickCounter2.hasReached(this.interval.getLastIntValue())) {
            tickCounter2 = this.tickCounter;
            if (!tickCounter2.hasReached(this.interval.getLastIntValue() + this.intervalBreakDuration.getLastIntValue())) {
               flag = false;
            } else {
               this.interval.nextValue();
               this.intervalBreakDuration.nextValue();
               this.tickCounter.reset();
            }
         }
      }

      return flag;
   }

   private boolean isIntervalBreakDurationVisible() {
      return this.intervals.getValue() && this.intervals.isVisible();
   }

   private boolean isIntervalVisible() {
      return this.intervals.getValue() && this.intervals.isVisible();
   }

   private boolean isIntervalsVisible() {
      return !this.mode.getSelectedValue().equals("Intave");
   }

   private boolean isOnlyInAirVisible() {
      return !this.mode.getSelectedValue().equals("Intave");
   }
}
