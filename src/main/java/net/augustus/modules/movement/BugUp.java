package net.augustus.modules.movement;

import de.florianmichael.dietrichevents2.StateTypes;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventClick;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.EventSlowDown;
import net.augustus.events.EventStep;
import net.augustus.events.MoveEventType;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.SlowDownListener;
import net.augustus.events.listeners.StepListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TickCounter;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.world.BlockUtil;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.SlimeBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

public class BugUp
   extends Module
   implements MoveEntityListener,
   UpdateListener,
   PacketListener,
   TickListener,
   BlockBoundingBoxListener,
   MoveInputListener,
   PacketDelayListener,
   ClickListener,
   SilentSlotListener {
   public StringValue mode = new StringValue(
      this,
      "Mode",
      "OnGround",
      new String[]{
         "Teleport", "SetPosition", "OnGround", "OnGroundSpoof", "Speed", "Jump", "Collision", "AirStuck", "BlinkOutgoing", "BlinkBoth", "AutoPlatform", "NCP"
      }
   );
   public final DoubleValue maxDistance = new DoubleValue(this, "MaxDistance", 15.0, 3.0, 30.0, 0)
      .named("MaxFallDistanceWithoutBugUp")
      .visibleWhen(() -> this.isMaxDistanceSettingVisible());
   public final BooleanValue bugUpOnlyIfFallingIntoVoid = (BooleanValue)new BooleanValue(this, "BugUpOnlyIfFallingIntoVoid", false)
      .withVisibility(() -> this.isOnlyVoidSettingVisible());
   private final DoubleValue fallDistance;
   public final RangeSetting backFlagDist;
   public final RangeSetting blinkPackets;
   private final TimeHelper actionCooldownTimer;
   private double[] lastGroundPos;
   public boolean buggingUp;
   private double collisionFloorY;
   private int blinkedPacketCount;
   private boolean blinking;
   private boolean wasOnGround;
   private int maxBlinkPackets;
   private boolean receivedPosLook;
   private boolean platformReady;
   private boolean fallingIntoVoid;
   private int blazeRodSlot;
   private final TimeHelper platformClickTimer;
   private final TickCounter tickCounter;
   private int platformSwitchDelay;
   private final ArrayList queuedNcpPackets;

   public BugUp() {
      super("BugUp", "Zurücksetzten", Color.DARK_GRAY, Categorys.MOVEMENT);
      DoubleValue fallDistanceSetting = new DoubleValue(this, "FallDistance", 4.0, 3.0, 15.0, 0);
      SettingVisibilityCondition condition3 = () -> this.mode.getSelectedValue().equals("NCP");
      this.fallDistance = fallDistanceSetting.visibleWhen(condition3);
      this.backFlagDist = new RangeSetting(this, "BackFlagDist", 2.0, 3.0, 0.0, 10.0, 0).visibleWhen(() -> this.isBackFlagDistVisible());
      this.blinkPackets = new RangeSetting(this, "BlinkPackets", 16.0, 16.0, 1.0, 20.0, 0).visibleWhen(() -> this.isBlinkPacketsVisible());
      this.actionCooldownTimer = new TimeHelper();
      this.lastGroundPos = new double[3];
      this.buggingUp = false;
      this.collisionFloorY = 0.0;
      this.blinkedPacketCount = 0;
      this.blinking = false;
      this.wasOnGround = false;
      this.receivedPosLook = false;
      this.platformReady = false;
      this.fallingIntoVoid = false;
      this.blazeRodSlot = -1;
      this.platformClickTimer = new TimeHelper();
      this.tickCounter = new TickCounter();
      this.platformSwitchDelay = 1;
      this.queuedNcpPackets = new ArrayList();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.buggingUp = false;
      this.blinking = false;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(3);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onTick() {
      this.setSuffix(this.mode.getSelectedValue());
      if (mc.player.onGround) {
         this.lastGroundPos = new double[]{mc.player.x, mc.player.y, mc.player.z};
      }

      if (this.shouldBugUp()) {
         this.buggingUp = true;
         switch (this.mode.getSelectedValue()) {
            case "Teleport":
               if (this.actionCooldownTimer.reached(200L)) {
                  mc.player.networkHandler.sendPacket(new Position(this.lastGroundPos[0], this.lastGroundPos[1], this.lastGroundPos[2], true));
                  this.actionCooldownTimer.reset();
               }
               break;
            case "SetPosition":
               mc.player.setPosition(this.lastGroundPos[0], this.lastGroundPos[1], this.lastGroundPos[2]);
               break;
            case "OnGround":
               mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket(true));
               break;
            case "AirStuck":
               mc.options.forwardKey.setPressed(false);
               mc.options.backKey.setPressed(false);
               mc.options.leftKey.setPressed(false);
               mc.options.rightKey.setPressed(false);
               break;
            case "Speed":
               MoveUtil.setSpeed(1.0F);
               break;
            case "Jump":
               mc.player.jump();
         }
      } else {
         this.buggingUp = false;
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (!this.shouldBugUp()) {
         this.collisionFloorY = mc.player.y + event.getY();
      } else {
         switch (this.mode.getSelectedValue()) {
            case "AirStuck":
               event.setX(0.0);
               event.setY(0.0);
               event.setZ(0.0);
            case "Collision":
         }
      }
   }

   @Override
   public void onPreUpdate() {
      if (this.shouldBugUp() && this.mode.getSelectedValue().equals("AirStuck")) {
         mc.player.velocityY = 0.0;
         mc.player.velocityX = 0.0;
         mc.player.velocityZ = 0.0;
      }
   }

   @Override
   public void onPostUpdate() {
      if ((this.mode.getSelectedValue().equals("BlinkOutgoing") || this.mode.getSelectedValue().equals("BlinkBoth"))
         && mc.player.ticks > 50
         && mc.interactionManager.hasXpBar()) {
         if (this.wasOnGround && (this.actionCooldownTimer.reached(2000L) || this.receivedPosLook) && !BlockUtil.isScaffoldActiveAndValid()) {
            this.blinking = this.predictWillFallIntoVoid();
            this.blinkedPacketCount = 0;
            if (this.blinking) {
               this.receivedPosLook = false;
               this.maxBlinkPackets = Math.max(DefaultRandomGenerator.instance.nextInt(this.blinkPackets.getMinValue(), this.blinkPackets.getMaxValue()), 1);
            }
         }

         if (this.blinking && this.blinkedPacketCount > this.maxBlinkPackets) {
            this.blinking = false;
            this.actionCooldownTimer.reset();
            this.blinkedPacketCount = 0;
         }

         if (BlockUtil.isScaffoldActiveAndValid()) {
            this.blinkedPacketCount = 0;
            this.blinking = false;
         }
      }

      this.wasOnGround = mc.player.onGround;
   }

   @Override
   public void onPacketSend(EventPacket event) {
      Packet packet = event.getPacket();
      if (mc.player != null && mc.world != null) {
         if (this.shouldBugUp()) {
            switch (this.mode.getSelectedValue()) {
               case "AirStuck":
                  if (packet instanceof PlayerMoveC2SPacket) {
                     event.cancel();
                  }
                  break;
               case "OnGroundSpoof":
                  if (packet instanceof PlayerMoveC2SPacket) {
                     ((PlayerMoveC2SPacket)packet).setOnGround(true);
                  }
            }
         }

         if (this.mode.getSelectedValue().equals("NCP") && !ClientManagers.moduleManager.speed.isToggled() && packet instanceof PlayerMoveC2SPacket) {
            if (!this.isBlockBelow()) {
               if (mc.player.fallDistance < this.fallDistance.getValue()) {
                  event.cancel();
                  this.queuedNcpPackets.add(event.getPacket());
               } else if (!this.queuedNcpPackets.isEmpty()) {
                  this.queuedNcpPackets.forEach(obj -> {
                     PlayerMoveC2SPacket packet3 = (PlayerMoveC2SPacket)obj;
                     packet3.setPositionY(mc.player.lastGroundY);
                     mc.player.networkHandler.addToSendQueueUnchecked(packet3);
                  });
                  this.queuedNcpPackets.clear();
               }
            } else if (!this.queuedNcpPackets.isEmpty()) {
               this.queuedNcpPackets.forEach(obj2 -> mc.player.networkHandler.addToSendQueueUnchecked((Packet)obj2));
               this.queuedNcpPackets.clear();
            }
         }

         if (packet instanceof PlayerMoveC2SPacket
            && this.blinking
            && (this.mode.getSelectedValue().equals("BlinkOutgoing") || this.mode.getSelectedValue().equals("BlinkBoth"))) {
            this.blinkedPacketCount++;
         }

         if (packet instanceof PlayerMoveS2CPacket) {
            this.receivedPosLook = true;
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof PlayerMoveS2CPacket) {
         this.buggingUp = false;
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.buggingUp
         && this.mode.getSelectedValue().equals("Collision")
         && event.getBlock() instanceof AirBlock
         && event.getBlockPos().getY() + 1 < this.collisionFloorY) {
         BlockPos blockPos = event.getBlockPos();
         event.setBoundingBox(new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1));
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if ((this.mode.getSelectedValue().equals("BlinkOutgoing") || this.mode.getSelectedValue().equals("BlinkBoth")) && this.blinking) {
         event.setMoveForward(1.0F);
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      if ((this.mode.getSelectedValue().equals("BlinkOutgoing") || this.mode.getSelectedValue().equals("BlinkBoth")) && this.blinking) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      if (this.mode.getSelectedValue().equals("BlinkBoth") && this.blinking) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (this.mode.getSelectedValue().equalsIgnoreCase("AutoPlatform") && this.blazeRodSlot >= 0) {
         int platformSwitchDelay2 = this.platformSwitchDelay;
         if (this.tickCounter.hasReached(platformSwitchDelay2) && this.platformClickTimer.reached(1000L)) {
            event.addRightClicks(1);
            this.platformClickTimer.reset();
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      this.tickCounter.increment();
      this.blazeRodSlot = -1;
      if (this.mode.getSelectedValue().equalsIgnoreCase("AutoPlatform") && this.shouldBugUp()) {
         for (int i = 0; i < 9; i++) {
            ItemStack stack = mc.player.playerMenu.getSlot(i + 36).getItem();
            if (stack != null && stack.getItem().equals(Items.BLAZE_ROD)) {
               this.blazeRodSlot = i;
               this.platformReady = false;
               break;
            }
         }

         if (mc.player.inventory.selectedSlot != this.blazeRodSlot) {
            this.platformSwitchDelay = DefaultRandomGenerator.instance.nextInt(1, 3);
            this.tickCounter.reset();
         }

         if (this.blazeRodSlot >= 0) {
            SilentSlotManager.requestSlot(this, -3, this.blazeRodSlot);
         }
      }
   }

   private boolean isBlockBelow() {
      if (mc.player.y < 0.0) {
         return false;
      }

      for (int i = 0; i < (int)mc.player.y + 2; i += 2) {
         Box box = mc.player.getShape().moved(0.0, -i, 0.0);
         if (!mc.world.getCollidingBoundingBoxesCapped(mc.player, box).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   private boolean shouldBugUp() {
      if (mc.player == null) {
         return false;
      } else if (!ClientManagers.moduleManager.longJump.isToggled()
         && !ClientManagers.moduleManager.fly.isToggled()
         && (
            !(mc.player.fallDistance < DefaultRandomGenerator.instance.nextFloat(this.backFlagDist.getMinValue(), this.backFlagDist.getMaxValue()))
               || this.buggingUp
         )) {
         return this.buggingUp && this.mode.getSelectedValue().equals("Collision") ? true : this.predictWillFallIntoVoid();
      } else {
         return false;
      }
   }

   private boolean predictWillFallIntoVoid() {
      LocalClientPlayerEntity thePlayer = mc.player;
      double posX = thePlayer.x;
      double posY = thePlayer.y;
      double posZ = thePlayer.z;
      double motionX = thePlayer.velocityX;
      double motionY = thePlayer.velocityY;
      double motionZ = thePlayer.velocityZ;
      boolean jumping = thePlayer.jumping;
      int jumpTicks = thePlayer.getJumpTicks();
      boolean onGround = thePlayer.onGround;
      float moveStrafe = thePlayer.input.movementSideways;
      float moveForward = thePlayer.input.movementForward;
      Box entityBoundingBox = thePlayer.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean isCollidedVertically = thePlayer.collidingVertically;
      boolean isSprinting = thePlayer.isSprinting();

      for (int i = 0; i <= 200; i++) {
         moveStrafe = thePlayer.input.movementSideways;
         moveForward = thePlayer.input.movementForward;
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (thePlayer.hasItemInUse() && !thePlayer.isRiding()) {
            moveStrafe *= event.getStrafeMultiplier();
            moveForward *= event.getForwardMultiplier();
         }

         if (jumpTicks > 0) {
            jumpTicks--;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(motionX) < motionZeroThreshold) {
            motionX = 0.0;
         }

         if (Math.abs(motionY) < motionZeroThreshold) {
            motionY = 0.0;
         }

         if (Math.abs(motionZ) < motionZeroThreshold) {
            motionZ = 0.0;
         }

         if (jumping) {
            if (onGround && jumpTicks == 0) {
               motionY = thePlayer.getJumpStrength();
               if (thePlayer.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
                  motionY += (thePlayer.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f = thePlayer.yaw * (float) (Math.PI / 180.0);
                  motionX -= MathHelper.sin(f) * 0.2F;
                  motionZ += MathHelper.cos(f) * 0.2F;
               }

               jumpTicks = 10;
            }
         } else {
            jumpTicks = 0;
         }

         moveStrafe *= 0.98F;
         moveForward *= 0.98F;
         float f2 = 0.91F;
         if (onGround) {
            f2 = thePlayer.entityWorld.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = thePlayer.getSpeed() * f3;
         } else {
            f4 = thePlayer.speedInAir;
         }

         EventMove event2 = MoveListener.onMove(thePlayer.yaw, MoveEventType.MOVE_FLYING);
         float f5 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f5 >= 1.0E-4F) {
            f5 = MathHelper.sqrt(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveStrafe *= f5;
            moveForward *= f5;
            float f6 = MathHelper.sin(event2.getYaw() * (float) Math.PI / 180.0F);
            float f7 = MathHelper.cos(event2.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f7 - moveForward * f6;
            motionZ += moveForward * f7 + moveStrafe * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.world.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness
               * 0.91F;
         }

         double d = motionX;
         double d2 = motionY;
         double d3 = motionZ;
         double d4 = motionX;
         double d5 = motionZ;
         boolean isSneaking = thePlayer.isSneaking();
         if (thePlayer.onGround && isSneaking) {
            double d6 = 0.05;

            while (d != 0.0 && mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.moved(d, -1.0, 0.0)).isEmpty()) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }

               d4 = d;
            }

            for (; d3 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.moved(0.0, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }

            for (; d != 0.0 && d3 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.moved(d, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }

               d4 = d;
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.expanded(d, motionY, d3));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list) {
            d2 = box3.intersectY(box, d2);
         }

         box = box.moved(0.0, d2, 0.0);
         boolean flag2 = onGround || motionY != d2 && motionY < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d = box4.intersectX(box, d);
         }

         box = box.moved(d, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d3 = box5.intersectZ(box, d3);
         }

         box = box.moved(0.0, 0.0, d3);
         EventStep event3 = StepListener.onStep(thePlayer.stepHeight, StateTypes.PRE);
         if (event3.getStepHeight() > 0.0F && flag2 && (d4 != d || d5 != d3)) {
            double d7 = d;
            double d8 = d2;
            double d9 = d3;
            Box box6 = box;
            d2 = event3.getStepHeight();
            List list2 = mc.world.getCollidingBoundingBoxesCapped(thePlayer, box2.expanded(d4, d2, d5));
            Box box7 = box2.expanded(d4, 0.0, d5);
            double d10 = d2;

            for (Box box8 : (Iterable<Box>)(Iterable)list2) {
               d10 = box8.intersectY(box7, d10);
            }

            Box box9 = box2.moved(0.0, d10, 0.0);
            double d11 = d4;

            for (Box box10 : (Iterable<Box>)(Iterable)list2) {
               d11 = box10.intersectX(box9, d11);
            }

            box9 = box9.moved(d11, 0.0, 0.0);
            double d12 = d5;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d12 = box11.intersectZ(box9, d12);
            }

            box9 = box9.moved(0.0, 0.0, d12);
            Box box12 = box2;
            double d13 = d2;

            for (Box box13 : (Iterable<Box>)(Iterable)list2) {
               d13 = box13.intersectY(box12, d13);
            }

            box12 = box12.moved(0.0, d13, 0.0);
            double d14 = d4;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d14 = box14.intersectX(box12, d14);
            }

            box12 = box12.moved(d14, 0.0, 0.0);
            double d15 = d5;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d15 = box15.intersectZ(box12, d15);
            }

            box12 = box12.moved(0.0, 0.0, d15);
            if (d11 * d11 + d12 * d12 > d14 * d14 + d15 * d15) {
               d = d11;
               d3 = d12;
               d2 = -d10;
               box = box9;
            } else {
               d = d14;
               d3 = d15;
               d2 = -d13;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d2 = box16.intersectY(box, d2);
            }

            box = box.moved(0.0, d2, 0.0);
            if (d7 * d7 + d9 * d9 >= d * d + d3 * d3) {
               d = d7;
               d2 = d8;
               d3 = d9;
               box = box6;
            }
         }

         posX = (box.minX + box.maxX) / 2.0;
         posY = box.minY;
         posZ = (box.minZ + box.maxZ) / 2.0;
         isCollidedVertically = motionY != d2;
         onGround = isCollidedVertically && motionY < 0.0;
         int n = MathHelper.floor(posX);
         int n2 = MathHelper.floor(posY - 0.2F);
         int n3 = MathHelper.floor(posZ);
         BlockPos pos = new BlockPos(n, n2, n3);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d4 != d) {
            motionX = 0.0;
         }

         if (d5 != d3) {
            motionZ = 0.0;
         }

         if (motionY != d2) {
            if (block instanceof SlimeBlock) {
               if (thePlayer.isSneaking()) {
                  motionY = 0.0;
               } else if (motionY < 0.0) {
                  motionY = -motionY;
               }
            } else {
               motionY = 0.0;
            }
         }

         if (thePlayer.entityWorld.isClient
            && (
               !thePlayer.entityWorld.isChunkLoaded(new BlockPos((int)posX, 0, (int)posZ))
                  || !thePlayer.entityWorld.getChunk(new BlockPos((int)posX, 0, (int)posZ)).isLoaded()
            )) {
            if (posY > 0.0) {
               motionY = -0.1;
            } else {
               motionY = 0.0;
            }
         } else {
            motionY -= 0.08;
         }

         motionY *= 0.98F;
         motionX *= f2;
         motionZ *= f2;
         if (onGround) {
            return false;
         }

         if (Math.abs(mc.player.y - posY) > this.maxDistance.getValue() && !this.bugUpOnlyIfFallingIntoVoid.getValue() || posY < 0.0) {
            break;
         }
      }

      return true;
   }

   private boolean isBlinkPacketsVisible() {
      return this.mode.getSelectedValue().equals("BlinkOutgoing") || this.mode.getSelectedValue().equals("BlinkBoth");
   }

   private boolean isBackFlagDistVisible() {
      return !this.mode.getSelectedValue().equals("BlinkOutgoing") && !this.mode.getSelectedValue().equals("BlinkBoth");
   }

   private boolean isOnlyVoidSettingVisible() {
      return !this.mode.getSelectedValue().equals("NCP");
   }

   private boolean isMaxDistanceSettingVisible() {
      return !this.mode.getSelectedValue().equals("NCP");
   }
}
