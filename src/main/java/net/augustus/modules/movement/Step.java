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
import net.minecraft.block.Block;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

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
      if (mc.player != null) {
         mc.player.stepHeight = 0.6F;
      }

      mc.getTimer().tpsScale = 1.0F;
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
      this.preMovePosX = mc.player.x;
      this.preMovePosZ = mc.player.z;
   }

   @Override
   public void onPostMoveEntity(EventMoveEntity event) {
      this.onGroundTicks = mc.player.onGround ? this.onGroundTicks + 1 : 0;
      if (this.modes.getSelectedValue().equals("Legit")) {
         AutoWalk autoWalk = Augustus.getInstance().getModuleManager().autoWalk;
         float rotationYaw = mc.player.yaw;
         if (autoWalk.isToggled()
            && autoWalk.pathFinding.getValue()
            && autoWalk.movementmode.getSelectedValue().equalsIgnoreCase("silent")
            && System.currentTimeMillis() - autoWalk.lastSilentMoveTime < 100L) {
            mc.player.yaw = autoWalk.silentMoveYaw;
         }

         mc.player.updateAutoJump((float)(mc.player.x - this.preMovePosX) * 1.6F, (float)(mc.player.z - this.preMovePosZ) * 1.6F);
         mc.player.yaw = rotationYaw;
      }
   }

   @Override
   public void onPreUpdate() {
      this.setSuffix(this.modes.getSelectedValue());
      if (this.modes.getSelectedValue().equals("Hypixel")) {
         if (mc.player.onGround && this.canStepUpHeight(1.0) && MoveUtil.isMoving()) {
            mc.player.jump();
            this.hypixelStepping = true;
            return;
         }

         if (mc.player.airTicks == 3 && this.hypixelStepping) {
            mc.player.velocityY = 0.0;
         } else if (mc.player.airTicks == 4 && this.hypixelStepping) {
            mc.player.velocityY = 0.0;
            MoveUtil.setSpeed(0.4F, false);
            if (!this.slowDown.getValue()) {
               this.hypixelStepping = false;
            }
         } else if (mc.player.onGround && this.hypixelStepping && this.slowDown.getValue()) {
            MoveUtil.setSpeed(0.2F, false);
            this.hypixelStepping = false;
         }
      }
   }

   @Override
   public void onPreMotion(EventMotion event) {
      this.ticksSinceVulcanStep++;
      switch (this.modes.getSelectedValue()) {
         case "Intave":
            if (this.canStepUpHeight(this.height.getValue()) && this.stepDelayTimer.reached(6000L) && !mc.options.jumpKey.isPressed()) {
               this.canStep = false;
               mc.player.jump();
               mc.player.velocityY = Math.min(mc.player.velocityY, 0.6);
            }

            if (!this.canStep && !this.canStepUpHeight(this.height.getValue())) {
               this.stepDelayTimer.reset();
               this.canStep = true;
            }
            break;
         case "IntaveTest":
            if (this.canStepUpHeight(this.height.getValue())) {
               if (mc.player.onGround) {
                  mc.player.velocityY = 0.429;
                  PlayerUtil.triggerJumpStat();
               }

               if (mc.player.y % 1.0 > 0.7) {
                  MoveUtil.addMotion(0.11, false);
               }
            }
            break;
         case "Verus":
            if (mc.player.ticksSinceJump > 11) {
               mc.player.stepHeight = 1.0F;
            } else {
               mc.player.stepHeight = 0.6F;
            }
            break;
         case "Vulcan":
            if (mc.player.ticksSinceJump > 40 && mc.player.velocityY <= 0.0 && this.onGroundTicks > 4) {
               mc.player.stepHeight = 1.0F;
            } else {
               mc.player.stepHeight = 0.6F;
            }
      }
   }

   @Override
   public void onPreStep(EventStep event) {
      if (this.timerModified) {
         mc.getTimer().tpsScale = 1.0F;
         this.postStepTimer.reset();
         this.timerModified = false;
      }

      switch (this.modes.getSelectedValue()) {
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
      Vec3d vec = new Vec3d(mc.player.x, mc.player.y, mc.player.z);
      switch (this.modes.getSelectedValue()) {
         case "Vanilla":
            if (mc.player.getShape().minY - vec.y > 0.6 && this.canStep && this.timer.getValue() != 1.0) {
               mc.getTimer().tpsScale = (float)this.timer.getValue();
               this.timerModified = true;
            }
            break;
         case "NCPPacket":
            if (mc.player.getShape().minY - vec.y > 0.6 && this.canStep) {
               double d = mc.player.getShape().minY - vec.y;
               byte b = 2;
               if (d == 1.0) {
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.42, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.75, vec.z, false));
                  b = 3;
               } else if (d < 0.65) {
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.35, vec.z, false));
               } else if (d < 0.76) {
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.42, vec.z, false));
               } else if (d < 0.878) {
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.42, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.73, vec.z, false));
                  b = 3;
               } else if (d < 1.26) {
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.425, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.779, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.06, vec.z, false));
                  b = 4;
               } else if (d < 1.6) {
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.425, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.779, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.0538, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.265, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.3, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.25, vec.z, false));
                  b = 7;
               } else if (d < 2.1) {
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.425, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.82, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.7, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 0.595, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.01, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.37, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.657, vec.z, false));
                  mc.player.networkHandler.sendPacket(new Position(vec.x, vec.y + 1.87, vec.z, false));
                  b = 10;
               }

               if (this.timer.getValue() != 1.0) {
                  mc.getTimer().tpsScale = (float)Math.max(d == 1.0 ? this.timer.getValue() : this.timer.getValue() * 3.43333 / b, 0.1);
                  this.timerModified = true;
               }
            }
            break;
         case "Verus":
            if (mc.player.stepHeight <= 0.6 || mc.player.getShape().minY - vec.y <= 0.6) {
               return;
            }

            mc.getTimer().tpsScale = 0.5F;
            mc.player.networkHandler.addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y + 0.5, mc.player.z, true));
            this.timerModified = true;
            break;
         case "Vulcan":
            if (mc.player.stepHeight <= 0.6 || mc.player.getShape().minY - vec.y <= 0.6) {
               return;
            }

            mc.getTimer().tpsScale = 0.5F;
            mc.player.networkHandler.addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y + 0.5, mc.player.z, true));
            this.timerModified = true;
            this.ticksSinceVulcanStep = 0;
      }
   }

   private boolean canStepUpHeight(double d) {
      if (!mc.player.collidingHorizontally) {
         return false;
      }

      BlockPos pos = null;

      for (int i = 0; i < 6; i++) {
         if (StepBlockCollisionUtil.isSolidBlock(new BlockPos(mc.player.x, mc.player.y - i, mc.player.z))) {
            pos = new BlockPos(mc.player.x, mc.player.y - i + 1.0, mc.player.z);
            break;
         }
      }

      if (pos == null) {
         return false;
      }

      float f = (float)Math.toDegrees(MoveUtil.getDirection());
      Direction horizontalFacing = mc.player.getHorizontalFacing(f);
      BlockPos pos2 = pos.offset(horizontalFacing);
      double d2 = 0.0;

      for (int j = 0; j <= d + 3.0; j++) {
         if (StepBlockCollisionUtil.isSolidBlock(pos2)) {
            Block block = mc.world.getBlockState(pos2).getBlock();
            d2 += block.getMaxY();
            if (d2 > d) {
               return false;
            }

            if (j > 0 && !StepBlockCollisionUtil.isSolidBlock(pos2.down())) {
               return false;
            }
         } else {
            if (!StepBlockCollisionUtil.isSolidBlock(pos2.down())
               && (pos2.down().getY() >= mc.player.y || !mc.player.onGround)
               && !StepBlockCollisionUtil.isSolidBlock(pos2)) {
               BlockPos pos3 = pos.offset(horizontalFacing);
               Block block2 = mc.world.getBlockState(pos3).getBlock();
               if (block2.isOpaque()) {
                  return mc.player.y + d > pos3.getY() + block2.getMaxY() - 1.0;
               }
            }

            d2++;
         }

         pos2 = pos2.up();
      }

      return true;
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
