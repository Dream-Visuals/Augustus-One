package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.clickgui.ClickGuiScreen;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.EventSafeWalk;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.events.listeners.SafeWalkListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.minecraft.client.gui.screen.game.ChatScreen;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket.Action;

public class Sneak extends Module implements OrientCameraListener, MoveInputListener, MotionListener, SafeWalkListener, TickListener {
   public final StringValue sneakTiming = new StringValue(
      this, "SneakTiming", "OnlyWhileSneakKeyPressed", new String[]{"OnlyWhileSneakKeyPressed", "OnlyWhileStandingStill", "Always"}
   );
   public final StringValue mode = new StringValue(this, "Mode", "Legit", new String[]{"Legit", "Basic", "PrePostSpam", "PrePostSpamOld"});
   public final DoubleValue sneakForward;
   public final DoubleValue sneakStrafe;
   public final BooleanValue removeSneakStop;
   public final BooleanValue sneakInInv;
   public final BooleanValue spoofEyeHeight;
   private boolean sneakKeyPressed;

   public Sneak() {
      super("Sneak", "Schleichen", new Color(245, 114, 66), Categorys.MOVEMENT);
      DoubleValue sneakForwardSetting = new DoubleValue(this, "SneakForward", 1.0, 0.3, 1.0, 2);
      SettingVisibilityCondition condition = () -> this.mode.getSelectedValue().equals("Basic");
      this.sneakForward = sneakForwardSetting.visibleWhen(condition);
      DoubleValue sneakStrafeSetting = new DoubleValue(this, "SneakStrafe", 1.0, 0.3, 1.0, 2);
      SettingVisibilityCondition condition2 = () -> this.mode.getSelectedValue().equals("Basic");
      this.sneakStrafe = sneakStrafeSetting.visibleWhen(condition2);
      this.removeSneakStop = new BooleanValue(this, "RemoveSneakStop", true);
      this.sneakInInv = new BooleanValue(this, "SneakInInv", true);
      this.spoofEyeHeight = new BooleanValue(this, "SpoofEyeHeight", true);
      this.sneakKeyPressed = false;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (!this.sneakKeyPressed
         && mc.player != null
         && mc.player.isServerSneakState()
         && (this.mode.getSelectedValue().equals("PrePostSpam") || this.mode.getSelectedValue().equals("PrePostSpamOld"))) {
         mc.player.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(mc.player, Action.STOP_SNEAKING));
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(24);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(33);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      this.setSuffix(this.mode.getSelectedValue());
   }

   private boolean shouldSneak(boolean flag) {
      return this.matchesSneakTiming(flag)
         && (mc.isNotInGui() || mc.screen instanceof ChatScreen || mc.screen instanceof ClickGuiScreen || this.sneakInInv.getValue());
   }

   private boolean matchesSneakTiming(boolean flag) {
      return this.sneakTiming.getSelectedValue().equals("Always")
         || this.sneakTiming.getSelectedValue().equals("OnlyWhileStandingStill") && !MoveUtil.hasHorizontalMotion() && !MoveUtil.isMoving()
         || this.sneakTiming.getSelectedValue().equals("OnlyWhileSneakKeyPressed") && flag;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      this.sneakKeyPressed = event.isSneak();
      if (!mc.player.isClimbing() && this.shouldSneak(this.sneakKeyPressed)) {
         switch (this.mode.getSelectedValue()) {
            case "Basic":
               event.setSneakForwardMultiplier(this.sneakForward.getValue());
               event.setSneakStrafeMultiplier(this.sneakStrafe.getValue());
               event.setSneak(true);
               break;
            case "Legit":
               if (!ClientManagers.moduleManager.freeCam.isToggled()) {
                  event.setSneak(true);
               }
         }
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
      boolean shouldSneak = this.shouldSneak(this.sneakKeyPressed);
      if (!shouldSneak
         && mc.player.isServerSneakState()
         && !this.sneakKeyPressed
         && (this.mode.getSelectedValue().equals("PrePostSpam") || this.mode.getSelectedValue().equals("PrePostSpamOld"))) {
         mc.player.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(mc.player, Action.STOP_SNEAKING));
      }

      if (shouldSneak) {
         if (this.mode.getSelectedValue().equals("PrePostSpam") && mc.player.isServerSneakState()) {
            mc.player.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(mc.player, Action.STOP_SNEAKING));
         }

         if (this.mode.getSelectedValue().equals("PrePostSpamOld") && mc.player.isServerSneakState()) {
            mc.player.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(mc.player, Action.START_SNEAKING));
            mc.player.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(mc.player, Action.STOP_SNEAKING));
         }
      }
   }

   @Override
   public void onPostMotion() {
      if (this.shouldSneak(this.sneakKeyPressed)) {
         if (this.mode.getSelectedValue().equals("PrePostSpam") && !mc.player.isServerSneakState()) {
            mc.player.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(mc.player, Action.START_SNEAKING));
         }

         if (this.mode.getSelectedValue().equals("PrePostSpamOld") && !mc.player.isServerSneakState()) {
            mc.player.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(mc.player, Action.STOP_SNEAKING));
            mc.player.networkHandler.sendPacket(new PlayerMovementActionC2SPacket(mc.player, Action.START_SNEAKING));
         }
      }
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (this.spoofEyeHeight.getValue()) {
         event.setEyeHeight(this.getSpoofedEyeHeight());
      }
   }

   @Override
   public void onPreSafeWalk(EventSafeWalk event) {
      if (this.removeSneakStop.getValue() && this.shouldSneak(this.sneakKeyPressed)) {
         event.setDisableSneakSafeWalk(true);
      }
   }

   private float getSpoofedEyeHeight() {
      float f = 1.62F;
      if (mc.player.isSleeping()) {
         f = 0.2F;
      }

      return f;
   }
}
