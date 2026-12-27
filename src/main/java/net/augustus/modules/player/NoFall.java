package net.augustus.modules.player;

import java.awt.Color;
import java.util.OptionalInt;
import java.util.function.Predicate;
import net.augustus.ClientManagers;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventPacket;
import net.augustus.events.EventPacketDelay;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.PacketDelayListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.player.ContainerSlotQuery;
import net.augustus.utils.player.PlayerUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationEngine;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_20099658.C_04602016;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_20099658.C_80598010;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class NoFall
   extends Module
   implements ClickListener,
   TickListener,
   PacketListener,
   SilentSlotListener,
   BlockBoundingBoxListener,
   MoveEntityListener,
   UpdateListener,
   PacketDelayListener,
   MoveInputListener {
   public StringValue mode = new StringValue(
      this, "Mode", "OnGround2", new String[]{"OnGround1", "OnGround2", "NoGround", "Stop", "Legit", "Verus", "AAC3", "Collision", "Vulcan"}
   );
   private final DoubleValue collisionFallDistance;
   public final DoubleValue minFallDist;
   public final DoubleValue minLegitFallDist;
   private final SettingGroup rotations;
   public final DoubleValue delay;
   private final BooleanValue useWebs;
   private final BooleanValue sneakWhileItemPlace;
   private final BooleanValue silentSlotSwitching;
   private final StringValue blinkMode;
   private final DoubleValue blinkStartFallDistance;
   private RotationEngine rotationEngine;
   private C_32594356 lastAimedBlockPos;
   private int ticksSinceLastPlace;
   private double collisionFloorY;
   private int bucketHotbarSlot;
   private C_32594356 predictedLandingBlockPos;
   private int vulcanResetStage;
   private final TimeHelper timeHelper;

   public NoFall() {
      super("NoFall", "KeinFallen", new Color(222, 80, 95, 255), Categorys.PLAYER);
      DoubleValue collisionFallDistanceSetting = new DoubleValue(this, "CollisionFallDistance", 2.0, 0.0, 6.0, 2).named("FallDistance");
      SettingVisibilityCondition condition = () -> this.mode.getSelectedValue().equals("Collision");
      this.collisionFallDistance = collisionFallDistanceSetting.visibleWhen(condition);
      this.minFallDist = new DoubleValue(this, "MinFallDist", 2.0, 1.0, 24.0, 0).visibleWhen(() -> this.isMinFallDistVisible());
      this.minLegitFallDist = new DoubleValue(this, "MinLegitFallDist", 6.0, 2.0, 24.0, 1)
         .named("MinFallDist")
         .visibleWhen(() -> this.isMinLegitFallDistVisible());
      this.rotations = new SettingGroup(this, "Rotations", true).visibleWhen(() -> this.isRotationsVisible());
      DoubleValue delaySetting = new DoubleValue(this, "Delay", 110.0, 0.0, 2000.0, 0);
      SettingVisibilityCondition condition5 = () -> this.mode.getSelectedValue().equals("Legit");
      this.delay = delaySetting.visibleWhen(condition5);
      this.useWebs = (BooleanValue)new BooleanValue(this, "UseWebs", true).withVisibility(() -> this.isUseWebsVisible());
      this.sneakWhileItemPlace = (BooleanValue)new BooleanValue(this, "SneakWhileItemPlace", true).withVisibility(() -> this.isSneakWhileItemPlaceVisible());
      BooleanValue booleanValue3 = new BooleanValue(this, "SilentSlotSwitching", true);
      SettingVisibilityCondition condition8 = () -> this.mode.getSelectedValue().equals("Legit");
      this.silentSlotSwitching = (BooleanValue)booleanValue3.withVisibility(condition8);
      this.blinkMode = new StringValue(this, "BlinkMode", "None", new String[]{"None", "OnlyIncoming", "OnlyOutgoing", "Both"});
      DoubleValue blinkStartFallDistance2 = new DoubleValue(this, "BlinkStartFallDistance", 3.0, 1.0, 6.0, 2);
      SettingVisibilityCondition condition9 = () -> !this.blinkMode.getSelectedValue().equals("None");
      this.blinkStartFallDistance = blinkStartFallDistance2.visibleWhen(condition9);
      this.rotationEngine = new RotationEngine(this, this.rotations);
      this.lastAimedBlockPos = null;
      this.collisionFloorY = 0.0;
      this.bucketHotbarSlot = 0;
      this.vulcanResetStage = 0;
      this.timeHelper = new TimeHelper();
   }

   public static void init() {
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371 != null) {
         this.bucketHotbarSlot = mc.f_28396371.f_29439708.f_13682807;
         this.setSuffix(this.mode.getSelectedValue());
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(3);
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(43);
      this.toggleEventSubscription(25);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onIncomingPacketDelay(EventPacketDelay event) {
      C_57778754 thePlayer = mc.f_28396371;
      if (mc.f_26407825 != null
         && thePlayer != null
         && thePlayer.f_41909716 >= 100
         && thePlayer.clientFallDistance > this.blinkStartFallDistance.getValue()
         && (this.blinkMode.getSelectedValue().equals("OnlyIncoming") || this.blinkMode.getSelectedValue().equals("Both"))) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      C_57778754 thePlayer = mc.f_28396371;
      if (mc.f_26407825 != null
         && thePlayer != null
         && thePlayer.f_41909716 >= 100
         && thePlayer.clientFallDistance > this.blinkStartFallDistance.getValue()
         && (this.blinkMode.getSelectedValue().equals("OnlyOutgoing") || this.blinkMode.getSelectedValue().equals("Both"))) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.mode.getSelectedValue().equals("Legit") && this.sneakWhileItemPlace.getValue() && mc.isNotInGui() && this.bucketHotbarSlot != -1) {
         event.setSneak(true);
      }
   }

   @Override
   public void onPacketSend(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (mc.f_28396371 != null && mc.f_26407825 != null) {
         String str = this.mode.getSelectedValue();
         switch (str) {
            case "NoGround":
               if (packet instanceof C_20099658) {
                  ((C_20099658)packet).setOnGround(false);
                  mc.f_28396371.f_80036488 = -1.0F;
               }
               break;
            case "Verus":
               if (packet instanceof C_20099658 && mc.f_28396371.f_80036488 > 2.0F) {
                  if (!(packet instanceof C_12465969) && !(packet instanceof C_04602016) && !(packet instanceof C_80598010)) {
                     ((C_20099658)packet).setOnGround(true);
                     mc.f_28396371.f_80036488 = 0.0F;
                  } else {
                     event.cancel();
                     mc.f_28396371
                        .f_92520382
                        .addToSendQueueUnchecked(new C_80598010(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 1.0, mc.f_28396371.f_97691941, true));
                     mc.f_28396371.f_80036488 = 0.0F;
                  }
               }
               break;
            case "OnGround2":
               if (mc.f_28396371.f_80036488 > 3.0F && packet instanceof C_20099658) {
                  ((C_20099658)packet).setOnGround(true);
               }
               break;
            case "Vulcan":
               if (packet instanceof C_20099658) {
                  C_20099658 packet5 = (C_20099658)packet;
                  if (mc.f_28396371.f_80036488 > 3.0F) {
                     packet5.setOnGround(true);
                     mc.f_28396371.f_80036488 = 0.0F;
                     this.vulcanResetStage = 1;
                  }

                  if (this.vulcanResetStage == 1) {
                     mc.f_28396371.f_35148123 = -0.011;
                     this.vulcanResetStage = 0;
                  }
               }
         }
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.mode.getSelectedValue().equals("Collision")
         && mc.f_28396371 != null
         && mc.f_28396371.f_80036488 > this.collisionFallDistance.getValue()
         && event.getBlock() instanceof C_63816781
         && event.getBlockPos().m_62825721() + 1 < this.collisionFloorY) {
         C_32594356 blockPos = event.getBlockPos();
         C_82690114 box = new C_82690114(
            blockPos.m_32364273(),
            blockPos.m_62825721(),
            blockPos.m_23514936(),
            blockPos.m_32364273() + 1,
            blockPos.m_62825721() + 1,
            blockPos.m_23514936() + 1
         );
         event.setBoundingBox(box);
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (this.mode.getSelectedValue().equals("Collision") && mc.f_28396371.f_80036488 <= this.collisionFallDistance.getValue()) {
         this.collisionFloorY = mc.f_28396371.f_31030949 + event.getY();
      }
   }

   @Override
   public void onTick() {
      if (mc.f_28396371 != null) {
         String str = this.mode.getSelectedValue();
         switch (str) {
            case "OnGround1":
               if (mc.f_28396371.f_80036488 > this.minFallDist.getValue()) {
                  mc.f_28396371.f_92520382.m_43500316(new C_20099658(true));
               }
               break;
            case "Stop":
               if (mc.f_28396371.f_80036488 > 2.0F) {
                  mc.f_28396371.f_35148123 = 0.0;
                  mc.f_28396371.f_47825615 = true;
                  mc.f_28396371.f_92520382.m_43500316(new C_20099658(true));
                  mc.f_28396371.f_80036488 = 0.0F;
               }
               break;
            case "AAC3":
               if (!mc.m_10057689() && mc.f_28396371.f_80036488 > 2.0F) {
                  mc.f_28396371.f_92520382.m_43500316(new C_80598010(mc.f_28396371.f_78826675, Double.NaN, mc.f_28396371.f_97691941, false));
                  mc.f_28396371.f_80036488 = -99999.0F;
               }
         }
      }
   }

   @Override
   public void onEarlyTick() {
      this.setSuffix(this.mode.getSelectedValue());
      if (mc.f_28396371 != null && this.mode.getSelectedValue().equals("Legit")) {
         boolean flag = false;
         C_15815210 blockState = mc.f_26407825.m_77852500(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941));
         if (blockState.m_41958956() instanceof C_13709197) {
            flag = (Integer)blockState.m_55588988(C_13709197.f_64120905) == 0;
         }

         this.predictedLandingBlockPos = this.predictLandingBlock();
         if (!(mc.f_28396371.f_80036488 > this.minLegitFallDist.getValue())) {
            if (!mc.f_28396371.m_26067036() || !flag) {
               return;
            }

            if (this.timeHelper.reached(7000L)) {
               return;
            }
         }

         if (this.predictedLandingBlockPos != null && this.findSaveItemHotbarSlot() != -1) {
            RotationEngine rotationEngine2 = this.rotationEngine;
            float rotationYaw = mc.f_28396371.f_80130373;
            Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
            Rotation rotation = rotationEngine2.rotateTowards(rotationYaw, 90.0F, previousRotation);
            ClientManagers.rotationController.requestRotation(rotation, 4, this);
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      this.bucketHotbarSlot = -1;
      if (mc.f_28396371 != null && this.mode.getSelectedValue().equals("Legit")) {
         boolean flag = false;
         C_15815210 blockState = mc.f_26407825.m_77852500(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949, mc.f_28396371.f_97691941));
         if (blockState.m_41958956() instanceof C_13709197) {
            flag = (Integer)blockState.m_55588988(C_13709197.f_64120905) == 0;
         }

         boolean shouldUseBucket = mc.f_28396371.f_80036488 > this.minLegitFallDist.getValue()
            || mc.f_28396371.m_26067036() && flag && !this.timeHelper.reached(7000L);
         if (shouldUseBucket && this.predictedLandingBlockPos != null && this.findSaveItemHotbarSlot() != -1 && mc.f_81460813 != null) {
            if (mc.f_28396371.f_80036488 == 0.0F
               && flag
               && this.lastAimedBlockPos != null
               && mc.f_81460813.m_76126067() != null
               && this.lastAimedBlockPos.equalsPos(mc.f_81460813.m_76126067())) {
               this.bucketHotbarSlot = this.findSaveItemHotbarSlot();
            }

            if (mc.f_28396371.f_80036488 > this.minLegitFallDist.getValue() && !flag) {
               Rotation currentRotation = ClientManagers.rotationController.getCurrentRotation();
               if (RayTraceUtil.rayTrace(1.0F, currentRotation, 10.0, 10.0, 0.0).f_92820457 == C_25850426.f_13890456) {
                  this.bucketHotbarSlot = this.findSaveItemHotbarSlot();
               }
            }
         }

         if (this.bucketHotbarSlot != -1) {
            SilentSlotManager.requestSlot(this, 1, this.bucketHotbarSlot, this.silentSlotSwitching.getValue());
         }
      }

      this.lastAimedBlockPos = mc.f_81460813 == null ? null : mc.f_81460813.m_76126067();
   }

   @Override
   public void onClick(EventClick event) {
      this.ticksSinceLastPlace++;
      if (this.mode.getSelectedValue().equals("Legit")
         && this.predictedLandingBlockPos != null
         && ClientManagers.rotationController.isOwnedBy(this)
         && mc.f_81460813 != null
         && this.bucketHotbarSlot != -1
         && this.ticksSinceLastPlace > 2
         && mc.f_81460813.f_92820457 == C_25850426.f_13890456) {
         event.addRightClicks(1);
         if (mc.f_28396371.m_01577449() != null && mc.f_28396371.m_01577449().m_23235460() == C_97448347.f_13410684) {
            this.timeHelper.reset();
         }

         this.ticksSinceLastPlace = 0;
      }
   }

   private C_32594356 predictLandingBlock() {
      double posX = mc.f_28396371.f_78826675;
      double posY = mc.f_28396371.f_31030949;
      double posZ = mc.f_28396371.f_97691941;
      double motionX = mc.f_28396371.f_24826402;
      double motionY = mc.f_28396371.f_35148123;
      double motionZ = mc.f_28396371.f_21201587;
      boolean jumping = mc.f_28396371.f_69621501;

      for (int i = 0; i < 200; i++) {
         double[] doubles = PlayerUtil.simulateSingleTickMotion(
            mc.f_28396371.f_92990329.f_81168741, mc.f_28396371.f_92990329.f_54482307, motionX, motionY, motionZ, posX, posY, posZ, jumping
         );
         jumping = false;
         posX = doubles[0];
         posY = doubles[1];
         posZ = doubles[2];
         motionX = doubles[3];
         motionY = doubles[4];
         motionZ = doubles[5];
         C_32594356 pos = new C_32594356(posX, posY, posZ);
         if (mc.f_26407825.m_77852500(pos).m_41958956() instanceof C_13709197) {
            return null;
         }

         if (hasSolidCollisionBox(pos)) {
            return pos;
         }
      }

      return null;
   }

   private static boolean hasSolidCollisionBox(C_32594356 pos) {
      C_15815210 blockState = mc.f_26407825.m_77852500(pos);
      return blockState.m_41958956().getCollisionBoundingBox(mc.f_26407825, blockState, pos.m_32364273(), pos.m_62825721(), pos.m_23514936()) != null;
   }

   private int findSaveItemHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      Predicate predicate = obj -> obj != null
         && (
            obj.equals(C_98888256.m_06629599(326)) && !mc.f_28396371.m_26067036()
               || obj.equals(C_98888256.m_06629599(325)) && mc.f_28396371.f_80036488 == 0.0F && mc.f_28396371.m_26067036()
         );
      OptionalInt optionalInt = containerSlotQuery.filterItem(predicate).findFirstSlotIndex();
      if (optionalInt.isPresent()) {
         return optionalInt.getAsInt() - 36;
      } else {
         if (this.useWebs.getValue()) {
            containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
            containerSlotQuery = containerSlotQuery.fromSlot(36);
            Predicate predicate2 = obj2 -> obj2 != null && obj2.equals(C_98888256.m_06629599(30)) && !mc.f_28396371.m_26067036();
            OptionalInt optionalInt2 = containerSlotQuery.filterItem(predicate2).findFirstSlotIndex();
            if (optionalInt2.isPresent()) {
               return optionalInt2.getAsInt() - 36;
            }
         }

         return -1;
      }
   }

   private boolean isSneakWhileItemPlaceVisible() {
      return this.mode.getSelectedValue().equals("Legit");
   }

   private boolean isUseWebsVisible() {
      return this.mode.getSelectedValue().equals("Legit");
   }

   private boolean isRotationsVisible() {
      return this.mode.getSelectedValue().equals("Legit");
   }

   private boolean isMinLegitFallDistVisible() {
      return this.mode.getSelectedValue().equals("Legit");
   }

   private boolean isMinFallDistVisible() {
      return this.mode.getSelectedValue().equals("OnGround1");
   }
}
