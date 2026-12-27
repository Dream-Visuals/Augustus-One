package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventStep;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.StepListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.movement.helper.StepBlockCollisionUtil;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.PlayerUtil;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_20099658.C_80598010;

public class Step extends Module implements TickListener, MoveEntityListener, UpdateListener, MotionListener, StepListener, MoveInputListener {
   public StringValue modes = new StringValue(
      this, "Modes", "Vanilla", new String[]{"Vanilla", "NCPPacket", "Verus", "Vulcan", "Intave", "IntaveTest", "Legit", "Hypixel"}
   );
   public final DoubleValue height = new DoubleValue(this, "Height", 1.0, 1.0, 5.0, 2).visibleWhen(() -> this.isHeightVisible());
   public final DoubleValue delay = new DoubleValue(this, "Delay", 400.0, 0.0, 1000.0, 0).visibleWhen(() -> this.isDelayVisible());
   public final DoubleValue timer = new DoubleValue(this, "Timer", 0.3, 0.05, 1.0, 2).visibleWhen(() -> this.isTimerVisible());
   public final BooleanValue slowDown = (BooleanValue)new BooleanValue(this, "SlowDown", true).withVisibility(() -> this.isSlowDownVisible());
   private final TimeHelper stepDelayTimer = new TimeHelper();
   public final TimeHelper postStepTimer = new TimeHelper();
   private boolean canStep;
   private boolean timerModified;
   private double preMovePosX = 0.0;
   private double preMovePosZ = 0.0;
   private int ticksSinceVulcanStep = 0;
   private int onGroundTicks = 0;
   private boolean hypixelStepping = false;

   public Step() {
      super("Step", "Schritt", new Color(129, 147, 164), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
      this.hypixelStepping = false;
   }

   @Override
   public void onDisable() {
      if (mc.f_28396371 != null) {
         mc.f_28396371.f_02077150 = 0.6F;
      }

      mc.getTimer().f_18308006 = 1.0F;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(18);
      this.toggleEventSubscription(37);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onLateTick() {
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      this.preMovePosX = mc.f_28396371.f_78826675;
      this.preMovePosZ = mc.f_28396371.f_97691941;
   }

   @Override
   public void onPostMoveEntity(EventMoveEntity event) {
      this.onGroundTicks = mc.f_28396371.f_47825615 ? this.onGroundTicks + 1 : 0;
      if (this.modes.getSelectedValue().equals("Legit")) {
         AutoWalk autoWalk = Augustus.getInstance().getModuleManager().autoWalk;
         float rotationYaw = mc.f_28396371.f_80130373;
         if (autoWalk.isToggled()
            && autoWalk.pathFinding.getValue()
            && autoWalk.movementmode.getSelectedValue().equalsIgnoreCase("silent")
            && System.currentTimeMillis() - autoWalk.lastSilentMoveTime < 100L) {
            mc.f_28396371.f_80130373 = autoWalk.silentMoveYaw;
         }

         mc.f_28396371.updateAutoJump((float)(mc.f_28396371.f_78826675 - this.preMovePosX) * 1.6F, (float)(mc.f_28396371.f_97691941 - this.preMovePosZ) * 1.6F);
         mc.f_28396371.f_80130373 = rotationYaw;
      }
   }

   @Override
   public void onPreUpdate() {
      this.setSuffix(this.modes.getSelectedValue());
      if (this.modes.getSelectedValue().equals("Hypixel")) {
         if (mc.f_28396371.f_47825615 && this.canStepUpHeight(1.0) && MoveUtil.isMoving()) {
            mc.f_28396371.m_47773948();
            this.hypixelStepping = true;
            return;
         }

         if (mc.f_28396371.airTicks == 3 && this.hypixelStepping) {
            mc.f_28396371.f_35148123 = 0.0;
         } else if (mc.f_28396371.airTicks == 4 && this.hypixelStepping) {
            mc.f_28396371.f_35148123 = 0.0;
            MoveUtil.setSpeed(0.4F, false);
            if (!this.slowDown.getValue()) {
               this.hypixelStepping = false;
            }
         } else if (mc.f_28396371.f_47825615 && this.hypixelStepping && this.slowDown.getValue()) {
            MoveUtil.setSpeed(0.2F, false);
            this.hypixelStepping = false;
         }
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
      this.ticksSinceVulcanStep++;
      String str = this.modes.getSelectedValue();
      switch (str) {
         case "Intave":
            if (this.canStepUpHeight(this.height.getValue()) && this.stepDelayTimer.reached(6000L) && !mc.f_58088711.f_94470987.m_70603120()) {
               this.canStep = false;
               mc.f_28396371.m_47773948();
               mc.f_28396371.f_35148123 = Math.min(mc.f_28396371.f_35148123, 0.6);
            }

            if (!this.canStep && !this.canStepUpHeight(this.height.getValue())) {
               this.stepDelayTimer.reset();
               this.canStep = true;
            }
            break;
         case "IntaveTest":
            if (this.canStepUpHeight(this.height.getValue())) {
               if (mc.f_28396371.f_47825615) {
                  mc.f_28396371.f_35148123 = 0.429;
                  PlayerUtil.triggerJumpStat();
               }

               if (mc.f_28396371.f_31030949 % 1.0 > 0.7) {
                  MoveUtil.addMotion(0.11, false);
               }
            }
            break;
         case "Verus":
            if (mc.f_28396371.ticksSinceJump > 11) {
               mc.f_28396371.f_02077150 = 1.0F;
            } else {
               mc.f_28396371.f_02077150 = 0.6F;
            }
            break;
         case "Vulcan":
            if (mc.f_28396371.ticksSinceJump > 40 && mc.f_28396371.f_35148123 <= 0.0 && this.onGroundTicks > 4) {
               mc.f_28396371.f_02077150 = 1.0F;
            } else {
               mc.f_28396371.f_02077150 = 0.6F;
            }
      }
   }

   @Override
   public void onPreStep(EventStep event) {
      if (this.timerModified) {
         mc.getTimer().f_18308006 = 1.0F;
         this.postStepTimer.reset();
         this.timerModified = false;
      }

      String str = this.modes.getSelectedValue();
      switch (str) {
         case "Vanilla":
         case "NCPPacket":
            event.setStepHeight((float)this.height.getValue());
            if (!this.stepDelayTimer.reached((long)this.delay.getValue())) {
               event.setStepHeight(0.6F);
               this.canStep = false;
            } else {
               this.canStep = true;
               this.stepDelayTimer.reset();
            }
      }
   }

   @Override
   public void onPostStep() {
      C_94584382 vec = new C_94584382(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941);
      String str = this.modes.getSelectedValue();
      switch (str) {
         case "Vanilla":
            if (mc.f_28396371.m_41837471().f_80314167 - vec.f_95060918 > 0.6 && this.canStep && this.timer.getValue() != 1.0) {
               mc.getTimer().f_18308006 = (float)this.timer.getValue();
               this.timerModified = true;
            }
            break;
         case "NCPPacket":
            if (mc.f_28396371.m_41837471().f_80314167 - vec.f_95060918 > 0.6 && this.canStep) {
               double d = mc.f_28396371.m_41837471().f_80314167 - vec.f_95060918;
               byte b = 2;
               if (d == 1.0) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.42, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.75, vec.f_88390642, false));
                  b = 3;
               } else if (d < 0.65) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.35, vec.f_88390642, false));
               } else if (d < 0.76) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.42, vec.f_88390642, false));
               } else if (d < 0.878) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.42, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.73, vec.f_88390642, false));
                  b = 3;
               } else if (d < 1.26) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.425, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.779, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.06, vec.f_88390642, false));
                  b = 4;
               } else if (d < 1.6) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.425, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.779, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.0538, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.265, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.3, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.25, vec.f_88390642, false));
                  b = 7;
               } else if (d < 2.1) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.425, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.82, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.7, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 0.595, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.01, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.37, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.657, vec.f_88390642, false));
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(vec.f_96140729, vec.f_95060918 + 1.87, vec.f_88390642, false));
                  b = 10;
               }

               if (this.timer.getValue() != 1.0) {
                  mc.getTimer().f_18308006 = (float)Math.max(d == 1.0 ? this.timer.getValue() : this.timer.getValue() * 3.43333 / b, 0.1);
                  this.timerModified = true;
               }
            }
            break;
         case "Verus":
            if (mc.f_28396371.f_02077150 <= 0.6 || mc.f_28396371.m_41837471().f_80314167 - vec.f_95060918 <= 0.6) {
               return;
            }

            mc.getTimer().f_18308006 = 0.5F;
            mc.f_28396371
               .f_92520382
               .addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 0.5, mc.f_28396371.f_97691941, true));
            this.timerModified = true;
            break;
         case "Vulcan":
            if (mc.f_28396371.f_02077150 <= 0.6 || mc.f_28396371.m_41837471().f_80314167 - vec.f_95060918 <= 0.6) {
               return;
            }

            mc.getTimer().f_18308006 = 0.5F;
            mc.f_28396371
               .f_92520382
               .addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 0.5, mc.f_28396371.f_97691941, true));
            this.timerModified = true;
            this.ticksSinceVulcanStep = 0;
      }
   }

   private boolean canStepUpHeight(double d) {
      if (!mc.f_28396371.f_76585361) {
         return false;
      } else {
         C_32594356 pos = null;

         for (int i = 0; i < 6; i++) {
            if (StepBlockCollisionUtil.isSolidBlock(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - i, mc.f_28396371.f_97691941))) {
               pos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - i + 1.0, mc.f_28396371.f_97691941);
               break;
            }
         }

         if (pos == null) {
            return false;
         } else {
            float f = (float)Math.toDegrees(MoveUtil.getDirection());
            C_28786548 horizontalFacing = mc.f_28396371.getHorizontalFacing(f);
            C_32594356 pos2 = pos.m_39481470(horizontalFacing);
            double d2 = 0.0;

            for (int j = 0; j <= d + 3.0; j++) {
               if (StepBlockCollisionUtil.isSolidBlock(pos2)) {
                  C_81592558 block = mc.f_26407825.m_77852500(pos2).m_41958956();
                  d2 += block.m_34246495();
                  if (d2 > d) {
                     return false;
                  }

                  if (j > 0 && !StepBlockCollisionUtil.isSolidBlock(pos2.m_23145905())) {
                     return false;
                  }
               } else {
                  if (!StepBlockCollisionUtil.isSolidBlock(pos2.m_23145905())
                     && (pos2.m_23145905().m_62825721() >= mc.f_28396371.f_31030949 || !mc.f_28396371.f_47825615)
                     && !StepBlockCollisionUtil.isSolidBlock(pos2)) {
                     C_32594356 pos3 = pos.m_39481470(horizontalFacing);
                     C_81592558 block2 = mc.f_26407825.m_77852500(pos3).m_41958956();
                     if (block2.m_80741346()) {
                        return mc.f_28396371.f_31030949 + d > pos3.m_62825721() + block2.m_34246495() - 1.0;
                     }
                  }

                  d2++;
               }

               pos2 = pos2.m_61542932();
            }

            return true;
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.modes.getSelectedValue().equals("Vulcan") && this.ticksSinceVulcanStep < 5) {
         event.setJump(false);
      }
   }

   private boolean isSlowDownVisible() {
      return this.modes.getSelectedValue().equals("Hypixel");
   }

   private boolean isTimerVisible() {
      return this.modes.getSelectedValue().equals("NCPPacket") || this.modes.getSelectedValue().equals("Vanilla");
   }

   private boolean isDelayVisible() {
      return this.modes.getSelectedValue().equals("NCPPacket") || this.modes.getSelectedValue().equals("Vanilla");
   }

   private boolean isHeightVisible() {
      return !this.modes.getSelectedValue().equals("Verus") && !this.modes.getSelectedValue().equals("Vulcan");
   }
}
