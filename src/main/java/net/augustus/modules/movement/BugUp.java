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
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_35870192;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_89914243;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_97987537;
import net.minecraft.unmapped.C_20099658.C_80598010;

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
      if (mc.f_28396371.f_47825615) {
         this.lastGroundPos = new double[]{mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941};
      }

      if (this.shouldBugUp()) {
         this.buggingUp = true;
         String str = this.mode.getSelectedValue();
         switch (str) {
            case "Teleport":
               if (this.actionCooldownTimer.reached(200L)) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(this.lastGroundPos[0], this.lastGroundPos[1], this.lastGroundPos[2], true));
                  this.actionCooldownTimer.reset();
               }
               break;
            case "SetPosition":
               mc.f_28396371.m_70517412(this.lastGroundPos[0], this.lastGroundPos[1], this.lastGroundPos[2]);
               break;
            case "OnGround":
               mc.f_28396371.f_92520382.m_43500316(new C_20099658(true));
               break;
            case "AirStuck":
               mc.f_58088711.f_15607202.setPressed(false);
               mc.f_58088711.f_46759128.setPressed(false);
               mc.f_58088711.f_20678369.setPressed(false);
               mc.f_58088711.f_25268871.setPressed(false);
               break;
            case "Speed":
               MoveUtil.setSpeed(1.0F);
               break;
            case "Jump":
               mc.f_28396371.m_47773948();
         }
      } else {
         this.buggingUp = false;
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (!this.shouldBugUp()) {
         this.collisionFloorY = mc.f_28396371.f_31030949 + event.getY();
      } else {
         String str = this.mode.getSelectedValue();
         switch (str) {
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
         mc.f_28396371.f_35148123 = 0.0;
         mc.f_28396371.f_24826402 = 0.0;
         mc.f_28396371.f_21201587 = 0.0;
      }
   }

   @Override
   public void onPostUpdate() {
      if ((this.mode.getSelectedValue().equals("BlinkOutgoing") || this.mode.getSelectedValue().equals("BlinkBoth"))
         && mc.f_28396371.f_41909716 > 50
         && mc.f_17639899.m_65722964()) {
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

      this.wasOnGround = mc.f_28396371.f_47825615;
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (mc.f_28396371 != null && mc.f_26407825 != null) {
         if (this.shouldBugUp()) {
            String str = this.mode.getSelectedValue();
            switch (str) {
               case "AirStuck":
                  if (packet instanceof C_20099658) {
                     event.cancel();
                  }
                  break;
               case "OnGroundSpoof":
                  if (packet instanceof C_20099658) {
                     ((C_20099658)packet).setOnGround(true);
                  }
            }
         }

         if (this.mode.getSelectedValue().equals("NCP") && !ClientManagers.moduleManager.speed.isToggled() && packet instanceof C_20099658) {
            if (!this.isBlockBelow()) {
               if (mc.f_28396371.f_80036488 < this.fallDistance.getValue()) {
                  event.cancel();
                  this.queuedNcpPackets.add(event.getPacket());
               } else if (!this.queuedNcpPackets.isEmpty()) {
                  this.queuedNcpPackets.forEach(obj -> {
                     C_20099658 packet3 = (C_20099658)obj;
                     packet3.setPositionY(mc.f_28396371.lastGroundY);
                     mc.f_28396371.f_92520382.addToSendQueueUnchecked(packet3);
                  });
                  this.queuedNcpPackets.clear();
               }
            } else if (!this.queuedNcpPackets.isEmpty()) {
               this.queuedNcpPackets.forEach(obj2 -> mc.f_28396371.f_92520382.addToSendQueueUnchecked((C_03562565)obj2));
               this.queuedNcpPackets.clear();
            }
         }

         if (packet instanceof C_20099658
            && this.blinking
            && (this.mode.getSelectedValue().equals("BlinkOutgoing") || this.mode.getSelectedValue().equals("BlinkBoth"))) {
            this.blinkedPacketCount++;
         }

         if (packet instanceof C_24866764) {
            this.receivedPosLook = true;
         }
      }
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      if (event.getPacket() instanceof C_24866764) {
         this.buggingUp = false;
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.buggingUp
         && this.mode.getSelectedValue().equals("Collision")
         && event.getBlock() instanceof C_63816781
         && event.getBlockPos().m_62825721() + 1 < this.collisionFloorY) {
         C_32594356 blockPos = event.getBlockPos();
         event.setBoundingBox(
            new C_82690114(
               blockPos.m_32364273(),
               blockPos.m_62825721(),
               blockPos.m_23514936(),
               blockPos.m_32364273() + 1,
               blockPos.m_62825721() + 1,
               blockPos.m_23514936() + 1
            )
         );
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
            C_88708284 stack = mc.f_28396371.f_67740326.m_89372629(i + 36).m_96527510();
            if (stack != null && stack.m_23235460().equals(C_97448347.f_57116402)) {
               this.blazeRodSlot = i;
               this.platformReady = false;
               break;
            }
         }

         if (mc.f_28396371.f_29439708.f_13682807 != this.blazeRodSlot) {
            this.platformSwitchDelay = DefaultRandomGenerator.instance.nextInt(1, 3);
            this.tickCounter.reset();
         }

         if (this.blazeRodSlot >= 0) {
            SilentSlotManager.requestSlot(this, -3, this.blazeRodSlot);
         }
      }
   }

   private boolean isBlockBelow() {
      if (mc.f_28396371.f_31030949 < 0.0) {
         return false;
      } else {
         for (int i = 0; i < (int)mc.f_28396371.f_31030949 + 2; i += 2) {
            C_82690114 box = mc.f_28396371.m_41837471().m_64578311(0.0, -i, 0.0);
            if (!mc.f_26407825.getCollidingBoundingBoxesCapped(mc.f_28396371, box).isEmpty()) {
               return true;
            }
         }

         return false;
      }
   }

   private boolean shouldBugUp() {
      if (mc.f_28396371 == null) {
         return false;
      } else if (!ClientManagers.moduleManager.longJump.isToggled()
         && !ClientManagers.moduleManager.fly.isToggled()
         && (
            !(mc.f_28396371.f_80036488 < DefaultRandomGenerator.instance.nextFloat(this.backFlagDist.getMinValue(), this.backFlagDist.getMaxValue()))
               || this.buggingUp
         )) {
         return this.buggingUp && this.mode.getSelectedValue().equals("Collision") ? true : this.predictWillFallIntoVoid();
      } else {
         return false;
      }
   }

   private boolean predictWillFallIntoVoid() {
      C_57778754 thePlayer = mc.f_28396371;
      double posX = thePlayer.f_78826675;
      double posY = thePlayer.f_31030949;
      double posZ = thePlayer.f_97691941;
      double motionX = thePlayer.f_24826402;
      double motionY = thePlayer.f_35148123;
      double motionZ = thePlayer.f_21201587;
      boolean jumping = thePlayer.f_69621501;
      int jumpTicks = thePlayer.getJumpTicks();
      boolean onGround = thePlayer.f_47825615;
      float moveStrafe = thePlayer.f_92990329.f_54482307;
      float moveForward = thePlayer.f_92990329.f_81168741;
      C_82690114 entityBoundingBox = thePlayer.m_41837471();
      C_82690114 box = new C_82690114(
         entityBoundingBox.f_87518512,
         entityBoundingBox.f_80314167,
         entityBoundingBox.f_85940458,
         entityBoundingBox.f_89130367,
         entityBoundingBox.f_98553650,
         entityBoundingBox.f_24562106
      );
      boolean isCollidedVertically = thePlayer.f_09676126;
      boolean isSprinting = thePlayer.m_27780286();

      for (int i = 0; i <= 200; i++) {
         moveStrafe = thePlayer.f_92990329.f_54482307;
         moveForward = thePlayer.f_92990329.f_81168741;
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (thePlayer.m_14571956() && !thePlayer.m_38054694()) {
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
               motionY = thePlayer.m_59322099();
               if (thePlayer.m_27258118(C_26934808.f_92758341)) {
                  motionY += (thePlayer.m_71815087(C_26934808.f_92758341).m_93377630() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f = thePlayer.f_80130373 * (float) (Math.PI / 180.0);
                  motionX -= C_45510667.m_61414107(f) * 0.2F;
                  motionZ += C_45510667.m_64246150(f) * 0.2F;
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
            f2 = thePlayer.f_94306729
                  .m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = thePlayer.m_77759738() * f3;
         } else {
            f4 = thePlayer.f_12506421;
         }

         EventMove event2 = MoveListener.onMove(thePlayer.f_80130373, MoveEventType.MOVE_FLYING);
         float f5 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f5 >= 1.0E-4F) {
            f5 = C_45510667.m_51290972(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveStrafe *= f5;
            moveForward *= f5;
            float f6 = C_45510667.m_61414107(event2.getYaw() * (float) Math.PI / 180.0F);
            float f7 = C_45510667.m_64246150(event2.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f7 - moveForward * f6;
            motionZ += moveForward * f7 + moveStrafe * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.f_26407825
                  .m_77852500(new C_32594356(C_45510667.m_80489169(posX), C_45510667.m_80489169(posY) - 1, C_45510667.m_80489169(posZ)))
                  .m_41958956()
                  .f_87235200
               * 0.91F;
         }

         double d = motionX;
         double d2 = motionY;
         double d3 = motionZ;
         double d4 = motionX;
         double d5 = motionZ;
         boolean isSneaking = thePlayer.m_40164672();
         if (thePlayer.f_47825615 && isSneaking) {
            double d6;
            for (d6 = 0.05; d != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_64578311(d, -1.0, 0.0)).isEmpty(); d4 = d) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }
            }

            for (; d3 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_64578311(0.0, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }

            for (; d != 0.0 && d3 != 0.0 && mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_64578311(d, -1.0, d3)).isEmpty(); d5 = d3) {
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

         List<C_82690114> list = mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box.m_92810883(d, motionY, d3));
         C_82690114 box2 = box;

         for (C_82690114 box3 : list) {
            d2 = box3.m_08070438(box, d2);
         }

         box = box.m_64578311(0.0, d2, 0.0);
         boolean flag2 = onGround || motionY != d2 && motionY < 0.0;

         for (C_82690114 box4 : list) {
            d = box4.m_02398608(box, d);
         }

         box = box.m_64578311(d, 0.0, 0.0);

         for (C_82690114 box5 : list) {
            d3 = box5.m_03668526(box, d3);
         }

         box = box.m_64578311(0.0, 0.0, d3);
         EventStep event3 = StepListener.onStep(thePlayer.f_02077150, StateTypes.PRE);
         if (event3.getStepHeight() > 0.0F && flag2 && (d4 != d || d5 != d3)) {
            double d7 = d;
            double d8 = d2;
            double d9 = d3;
            C_82690114 box6 = box;
            d2 = event3.getStepHeight();
            List<C_82690114> list2 = mc.f_26407825.getCollidingBoundingBoxesCapped(thePlayer, box2.m_92810883(d4, d2, d5));
            C_82690114 box7 = box2.m_92810883(d4, 0.0, d5);
            double d10 = d2;

            for (C_82690114 box8 : list2) {
               d10 = box8.m_08070438(box7, d10);
            }

            C_82690114 box9 = box2.m_64578311(0.0, d10, 0.0);
            double d11 = d4;

            for (C_82690114 box10 : list2) {
               d11 = box10.m_02398608(box9, d11);
            }

            box9 = box9.m_64578311(d11, 0.0, 0.0);
            double d12 = d5;

            for (C_82690114 box11 : list2) {
               d12 = box11.m_03668526(box9, d12);
            }

            box9 = box9.m_64578311(0.0, 0.0, d12);
            C_82690114 box12 = box2;
            double d13 = d2;

            for (C_82690114 box13 : list2) {
               d13 = box13.m_08070438(box12, d13);
            }

            box12 = box12.m_64578311(0.0, d13, 0.0);
            double d14 = d4;

            for (C_82690114 box14 : list2) {
               d14 = box14.m_02398608(box12, d14);
            }

            box12 = box12.m_64578311(d14, 0.0, 0.0);
            double d15 = d5;

            for (C_82690114 box15 : list2) {
               d15 = box15.m_03668526(box12, d15);
            }

            box12 = box12.m_64578311(0.0, 0.0, d15);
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

            for (C_82690114 box16 : list2) {
               d2 = box16.m_08070438(box, d2);
            }

            box = box.m_64578311(0.0, d2, 0.0);
            if (d7 * d7 + d9 * d9 >= d * d + d3 * d3) {
               d = d7;
               d2 = d8;
               d3 = d9;
               box = box6;
            }
         }

         posX = (box.f_87518512 + box.f_89130367) / 2.0;
         posY = box.f_80314167;
         posZ = (box.f_85940458 + box.f_24562106) / 2.0;
         isCollidedVertically = motionY != d2;
         onGround = isCollidedVertically && motionY < 0.0;
         int n = C_45510667.m_80489169(posX);
         int n2 = C_45510667.m_80489169(posY - 0.2F);
         int n3 = C_45510667.m_80489169(posZ);
         C_32594356 pos = new C_32594356(n, n2, n3);
         C_81592558 block = mc.f_26407825.m_77852500(pos).m_41958956();
         if (block.m_80029306() == C_89604096.f_74758574) {
            C_81592558 block2 = mc.f_26407825.m_77852500(pos.m_23145905()).m_41958956();
            if (block2 instanceof C_89914243 || block2 instanceof C_97987537 || block2 instanceof C_19120995) {
               block = block2;
               pos = pos.m_23145905();
            }
         }

         if (d4 != d) {
            motionX = 0.0;
         }

         if (d5 != d3) {
            motionZ = 0.0;
         }

         if (motionY != d2) {
            if (block instanceof C_35870192) {
               if (thePlayer.m_40164672()) {
                  motionY = 0.0;
               } else if (motionY < 0.0) {
                  motionY = -motionY;
               }
            } else {
               motionY = 0.0;
            }
         }

         if (thePlayer.f_94306729.f_50876584
            && (
               !thePlayer.f_94306729.m_09893682(new C_32594356((int)posX, 0, (int)posZ))
                  || !thePlayer.f_94306729.m_41814513(new C_32594356((int)posX, 0, (int)posZ)).m_78175674()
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

         if (Math.abs(mc.f_28396371.f_31030949 - posY) > this.maxDistance.getValue() && !this.bugUpOnlyIfFallingIntoVoid.getValue() || posY < 0.0) {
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
