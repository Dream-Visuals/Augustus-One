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
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_39385348.C_47412649;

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
         && mc.f_28396371 != null
         && mc.f_28396371.isServerSneakState()
         && (this.mode.getSelectedValue().equals("PrePostSpam") || this.mode.getSelectedValue().equals("PrePostSpamOld"))) {
         mc.f_28396371.f_92520382.m_43500316(new C_39385348(mc.f_28396371, C_47412649.f_34422704));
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
         && (mc.isNotInGui() || mc.f_70816363 instanceof C_63704535 || mc.f_70816363 instanceof ClickGuiScreen || this.sneakInInv.getValue());
   }

   private boolean matchesSneakTiming(boolean flag) {
      return this.sneakTiming.getSelectedValue().equals("Always")
         || this.sneakTiming.getSelectedValue().equals("OnlyWhileStandingStill") && !MoveUtil.hasHorizontalMotion() && !MoveUtil.isMoving()
         || this.sneakTiming.getSelectedValue().equals("OnlyWhileSneakKeyPressed") && flag;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      this.sneakKeyPressed = event.isSneak();
      if (!mc.f_28396371.m_05676876() && this.shouldSneak(this.sneakKeyPressed)) {
         String str = this.mode.getSelectedValue();
         switch (str) {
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
         && mc.f_28396371.isServerSneakState()
         && !this.sneakKeyPressed
         && (this.mode.getSelectedValue().equals("PrePostSpam") || this.mode.getSelectedValue().equals("PrePostSpamOld"))) {
         mc.f_28396371.f_92520382.m_43500316(new C_39385348(mc.f_28396371, C_47412649.f_34422704));
      }

      if (shouldSneak) {
         if (this.mode.getSelectedValue().equals("PrePostSpam") && mc.f_28396371.isServerSneakState()) {
            mc.f_28396371.f_92520382.m_43500316(new C_39385348(mc.f_28396371, C_47412649.f_34422704));
         }

         if (this.mode.getSelectedValue().equals("PrePostSpamOld") && mc.f_28396371.isServerSneakState()) {
            mc.f_28396371.f_92520382.m_43500316(new C_39385348(mc.f_28396371, C_47412649.f_38620522));
            mc.f_28396371.f_92520382.m_43500316(new C_39385348(mc.f_28396371, C_47412649.f_34422704));
         }
      }
   }

   @Override
   public void onPostMotion() {
      if (this.shouldSneak(this.sneakKeyPressed)) {
         if (this.mode.getSelectedValue().equals("PrePostSpam") && !mc.f_28396371.isServerSneakState()) {
            mc.f_28396371.f_92520382.m_43500316(new C_39385348(mc.f_28396371, C_47412649.f_38620522));
         }

         if (this.mode.getSelectedValue().equals("PrePostSpamOld") && !mc.f_28396371.isServerSneakState()) {
            mc.f_28396371.f_92520382.m_43500316(new C_39385348(mc.f_28396371, C_47412649.f_34422704));
            mc.f_28396371.f_92520382.m_43500316(new C_39385348(mc.f_28396371, C_47412649.f_38620522));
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
      if (mc.f_28396371.m_18110524()) {
         f = 0.2F;
      }

      return f;
   }
}
