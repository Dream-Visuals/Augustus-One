package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.world.BlockUtil;

public class Strafe extends Module implements MoveEntityListener, UpdateListener {
   public final StringValue mode = new StringValue(this, "Mode", "Normal", new String[]{"Normal", "Matrix", "Intave"});
   public final StringValue event = new StringValue(this, "Event", "Pre", new String[]{"Pre", "Mid", "OtherMid", "Post"});
   public final DoubleValue percentage = new DoubleValue(this, "Percentage", 100.0, 0.0, 100.0, 0).visibleWhen(() -> this.isPercentageVisible());
   public final BooleanValue strafeOnGround = new BooleanValue(this, "StrafeOnGround", false);
   public final StringValue timingOnGround;
   public final RangeSetting hurtTimeStrafeOnGround;
   public final BooleanValue strafeOnAir;
   public final StringValue timinInAir;
   public final RangeSetting hurtTimeStrafeInAir;
   public final BooleanValue backwardsStrafe;

   public Strafe() {
      super("Strafe", "Bestrafung", new Color(50, 168, 82), Categorys.MOVEMENT);
      StringValue setting = new StringValue(this, "TimingOnGround", "Always", new String[]{"Always", "NotWhileKB", "OnlyWhileKB"});
      final BooleanValue strafeOnGround2 = this.strafeOnGround;
      this.timingOnGround = (StringValue)setting.withVisibility(() -> strafeOnGround2.getValue());
      this.hurtTimeStrafeOnGround = new RangeSetting(this, "HurtTimeStrafeOnGround", 0.0, 10.0, 0.0, 10.0, 0)
         .visibleWhen(() -> this.isHurtTimeOnGroundVisible());
      this.strafeOnAir = new BooleanValue(this, "StrafeOnAir", true);
      StringValue setting2 = new StringValue(this, "TiminInAir", "Always", new String[]{"Always", "NotWhileKB", "OnlyWhileKB"});
      final BooleanValue strafeOnAir2 = this.strafeOnAir;
      this.timinInAir = (StringValue)setting2.withVisibility(() -> strafeOnAir2.getValue());
      this.hurtTimeStrafeInAir = new RangeSetting(this, "HurtTimeStrafeInAir", 0.0, 10.0, 0.0, 10.0, 0).visibleWhen(() -> this.isHurtTimeInAirVisible());
      this.backwardsStrafe = new BooleanValue(this, "BackwardsStrafe", true);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(43);
   }

   @Override
   public void onPostUpdate() {
      if (this.event.getSelectedValue().equals("Post")) {
         this.applyStrafe();
      }
   }

   @Override
   public void onPreUpdate() {
      if (this.event.getSelectedValue().equals("Pre")) {
         this.applyStrafe();
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event2) {
      if (this.canStrafe() && !BlockUtil.isScaffoldActiveAndValid()) {
         if (this.event.getSelectedValue().equals("Mid")) {
            this.applyMidStrafe(event2, true);
         } else if (this.event.getSelectedValue().equals("OtherMid")) {
            this.applyMidStrafe(event2, false);
         }
      }
   }

   private void applyMidStrafe(EventMoveEntity event2, boolean flag) {
      double x = event2.getX();
      double z = event2.getZ();
      double d = Math.sqrt(x * x + z * z);
      String str = this.mode.getSelectedValue();
      switch (str) {
         case "Normal":
            if (MoveUtil.isMoving()) {
               float f = (float)(this.percentage.getValue() / 100.0);
               double d2 = d * f;
               double d3 = 1.0F - f;
               double d4 = x * d3;
               double d5 = z * d3;
               double direction = MoveUtil.getDirection();
               x = d4 - Math.sin(direction) * d2;
               z = d5 + Math.cos(direction) * d2;
               event2.setX(x);
               event2.setZ(z);
               if (flag) {
                  mc.f_28396371.f_24826402 = x;
                  mc.f_28396371.f_21201587 = z;
               }
            }
            break;
         case "Intave":
            if (MoveUtil.isMoving()
               && !mc.f_28396371.f_47825615
               && (mc.f_58088711.f_20678369.m_70603120() || mc.f_58088711.f_25268871.m_70603120())
               && mc.f_28396371.f_51635995 == 0
               && !mc.f_28396371.f_09676126
               && !mc.f_28396371.m_52552341()
               && PlayerUtil.predictPlayerPosition(0, mc.f_28396371)[9] == 1.0) {
               float f2 = (float)(this.percentage.getValue() / 100.0);
               double d6 = d * f2;
               double d7 = 1.0F - f2;
               double d8 = x * d7;
               double d9 = z * d7;
               double direction2 = MoveUtil.getDirection();
               x = d8 - Math.sin(direction2) * d6;
               z = d9 + Math.cos(direction2) * d6;
               event2.setX(x);
               event2.setZ(z);
               if (flag) {
                  mc.f_28396371.f_24826402 = x;
                  mc.f_28396371.f_21201587 = z;
               }
            }
            break;
         case "Matrix":
            if (MoveUtil.isMoving()) {
               double matrixStrafeDirection = getMatrixStrafeDirection();
               x = -Math.sin(matrixStrafeDirection) * d;
               z = Math.cos(matrixStrafeDirection) * d;
               event2.setX(x);
               event2.setZ(z);
               if (flag) {
                  mc.f_28396371.f_24826402 = x;
                  mc.f_28396371.f_21201587 = z;
               }
            }
      }
   }

   private static double getMatrixStrafeDirection() {
      float movementYaw = MoveUtil.getMovementYaw();
      if (mc.f_28396371.f_21699669 < 0.0F) {
         movementYaw += 180.0F;
      } else {
         float f = 1.0F;
         if (mc.f_28396371.f_21699669 > 0.0F) {
            f = 0.5F;
         }

         if (mc.f_28396371.f_33223369 > 0.0F) {
            movementYaw -= 90.0F * f;
         }

         if (mc.f_28396371.f_33223369 < 0.0F) {
            movementYaw += 90.0F * f;
         }
      }

      return Math.toRadians(movementYaw);
   }

   private void applyStrafe() {
      if (this.canStrafe() && !BlockUtil.isScaffoldActiveAndValid()) {
         String str = this.mode.getSelectedValue();
         switch (str) {
            case "Normal":
               MoveUtil.strafe((float)(this.percentage.getValue() / 100.0));
               break;
            case "Matrix":
               MoveUtil.strafeCurrentSpeed();
               break;
            case "Intave":
               if (!mc.f_28396371.f_47825615 && PlayerUtil.predictPlayerPosition(0, mc.f_28396371)[9] == 1.0) {
                  MoveUtil.strafe((float)(this.percentage.getValue() / 100.0));
               }
         }
      }
   }

   private boolean canStrafe() {
      if (MoveUtil.getCorrectedMoveInputs()[0] < 0 && !this.backwardsStrafe.getValue()) {
         return false;
      } else if (mc.f_28396371.f_47825615) {
         if (!this.strafeOnGround.getValue()) {
            return false;
         } else if (mc.f_28396371.f_51635995 != 0 && this.timingOnGround.getSelectedValue().equals("NotWhileKB")) {
            return false;
         } else if (this.timingOnGround.getSelectedValue().equals("OnlyWhileKB")) {
            return mc.f_28396371.f_51635995 != 0
               && mc.f_28396371.f_51635995 >= this.hurtTimeStrafeOnGround.getMinValue()
               && mc.f_28396371.f_51635995 <= this.hurtTimeStrafeOnGround.getMaxValue();
         } else {
            return mc.f_28396371.f_51635995 != 0
               ? mc.f_28396371.f_51635995 >= this.hurtTimeStrafeOnGround.getMinValue() && mc.f_28396371.f_51635995 <= this.hurtTimeStrafeOnGround.getMaxValue()
               : true;
         }
      } else if (!this.strafeOnAir.getValue()) {
         return false;
      } else if (mc.f_28396371.f_51635995 != 0 && this.timinInAir.getSelectedValue().equals("NotWhileKB")) {
         return false;
      } else if (this.timinInAir.getSelectedValue().equals("OnlyWhileKB")) {
         return mc.f_28396371.f_51635995 != 0
            && mc.f_28396371.f_51635995 >= this.hurtTimeStrafeInAir.getMinValue()
            && mc.f_28396371.f_51635995 <= this.hurtTimeStrafeInAir.getMaxValue();
      } else {
         return mc.f_28396371.f_51635995 != 0
            ? mc.f_28396371.f_51635995 >= this.hurtTimeStrafeInAir.getMinValue() && mc.f_28396371.f_51635995 <= this.hurtTimeStrafeInAir.getMaxValue()
            : true;
      }
   }

   private boolean isHurtTimeInAirVisible() {
      return this.strafeOnAir.getValue() && !this.timinInAir.getSelectedValue().equals("NotWhileKB");
   }

   private boolean isHurtTimeOnGroundVisible() {
      return this.strafeOnGround.getValue() && !this.timingOnGround.getSelectedValue().equals("NotWhileKB");
   }

   private boolean isPercentageVisible() {
      return !this.mode.getSelectedValue().equals("Matrix");
   }
}
