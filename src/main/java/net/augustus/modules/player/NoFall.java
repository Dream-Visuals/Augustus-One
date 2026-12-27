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
import net.minecraft.block.AirBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Angles;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.HitResult.Type;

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
   private BlockPos lastAimedBlockPos;
   private int ticksSinceLastPlace;
   private double collisionFloorY;
   private int bucketHotbarSlot;
   private BlockPos predictedLandingBlockPos;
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
      if (mc.player != null) {
         this.bucketHotbarSlot = mc.player.inventory.selectedSlot;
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
      LocalClientPlayerEntity thePlayer = mc.player;
      if (mc.world != null
         && thePlayer != null
         && thePlayer.ticks >= 100
         && thePlayer.clientFallDistance > this.blinkStartFallDistance.getValue()
         && (this.blinkMode.getSelectedValue().equals("OnlyIncoming") || this.blinkMode.getSelectedValue().equals("Both"))) {
         event.setDelayed(true);
      }
   }

   @Override
   public void onOutgoingPacketDelay(EventPacketDelay event) {
      LocalClientPlayerEntity thePlayer = mc.player;
      if (mc.world != null
         && thePlayer != null
         && thePlayer.ticks >= 100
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
      Packet packet = event.getPacket();
      if (mc.player != null && mc.world != null) {
         switch (this.mode.getSelectedValue()) {
            case "NoGround":
               if (packet instanceof PlayerMoveC2SPacket) {
                  ((PlayerMoveC2SPacket)packet).setOnGround(false);
                  mc.player.fallDistance = -1.0F;
               }
               break;
            case "Verus":
               if (packet instanceof PlayerMoveC2SPacket && mc.player.fallDistance > 2.0F) {
                  if (!(packet instanceof PositionAndAngles) && !(packet instanceof Angles) && !(packet instanceof Position)) {
                     ((PlayerMoveC2SPacket)packet).setOnGround(true);
                     mc.player.fallDistance = 0.0F;
                  } else {
                     event.cancel();
                     mc.player.networkHandler.addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y + 1.0, mc.player.z, true));
                     mc.player.fallDistance = 0.0F;
                  }
               }
               break;
            case "OnGround2":
               if (mc.player.fallDistance > 3.0F && packet instanceof PlayerMoveC2SPacket) {
                  ((PlayerMoveC2SPacket)packet).setOnGround(true);
               }
               break;
            case "Vulcan":
               if (packet instanceof PlayerMoveC2SPacket) {
                  PlayerMoveC2SPacket packet5 = (PlayerMoveC2SPacket)packet;
                  if (mc.player.fallDistance > 3.0F) {
                     packet5.setOnGround(true);
                     mc.player.fallDistance = 0.0F;
                     this.vulcanResetStage = 1;
                  }

                  if (this.vulcanResetStage == 1) {
                     mc.player.velocityY = -0.011;
                     this.vulcanResetStage = 0;
                  }
               }
         }
      }
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.mode.getSelectedValue().equals("Collision")
         && mc.player != null
         && mc.player.fallDistance > this.collisionFallDistance.getValue()
         && event.getBlock() instanceof AirBlock
         && event.getBlockPos().getY() + 1 < this.collisionFloorY) {
         BlockPos blockPos = event.getBlockPos();
         Box box = new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1);
         event.setBoundingBox(box);
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (this.mode.getSelectedValue().equals("Collision") && mc.player.fallDistance <= this.collisionFallDistance.getValue()) {
         this.collisionFloorY = mc.player.y + event.getY();
      }
   }

   @Override
   public void onTick() {
      if (mc.player != null) {
         switch (this.mode.getSelectedValue()) {
            case "OnGround1":
               if (mc.player.fallDistance > this.minFallDist.getValue()) {
                  mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket(true));
               }
               break;
            case "Stop":
               if (mc.player.fallDistance > 2.0F) {
                  mc.player.velocityY = 0.0;
                  mc.player.onGround = true;
                  mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket(true));
                  mc.player.fallDistance = 0.0F;
               }
               break;
            case "AAC3":
               if (!mc.isSingleplayer() && mc.player.fallDistance > 2.0F) {
                  mc.player.networkHandler.sendPacket(new Position(mc.player.x, Double.NaN, mc.player.z, false));
                  mc.player.fallDistance = -99999.0F;
               }
         }
      }
   }

   @Override
   public void onEarlyTick() {
      this.setSuffix(this.mode.getSelectedValue());
      if (mc.player != null && this.mode.getSelectedValue().equals("Legit")) {
         boolean flag = false;
         BlockState blockState = mc.world.getBlockState(new BlockPos(mc.player.x, mc.player.y, mc.player.z));
         if (blockState.getBlock() instanceof LiquidBlock) {
            flag = ((Integer)blockState.get(LiquidBlock.LEVEL)) == 0;
         }

         this.predictedLandingBlockPos = this.predictLandingBlock();
         if (!(mc.player.fallDistance > this.minLegitFallDist.getValue())) {
            if (!mc.player.isInWater() || !flag) {
               return;
            }

            if (this.timeHelper.reached(7000L)) {
               return;
            }
         }

         if (this.predictedLandingBlockPos != null && this.findSaveItemHotbarSlot() != -1) {
            RotationEngine rotationEngine2 = this.rotationEngine;
            float rotationYaw = mc.player.yaw;
            Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
            Rotation rotation = rotationEngine2.rotateTowards(rotationYaw, 90.0F, previousRotation);
            ClientManagers.rotationController.requestRotation(rotation, 4, this);
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      this.bucketHotbarSlot = -1;
      if (mc.player != null && this.mode.getSelectedValue().equals("Legit")) {
         boolean flag = false;
         BlockState blockState = mc.world.getBlockState(new BlockPos(mc.player.x, mc.player.y, mc.player.z));
         if (blockState.getBlock() instanceof LiquidBlock) {
            flag = ((Integer)blockState.get(LiquidBlock.LEVEL)) == 0;
         }

         boolean shouldUseBucket = mc.player.fallDistance > this.minLegitFallDist.getValue()
            || mc.player.isInWater() && flag && !this.timeHelper.reached(7000L);
         if (shouldUseBucket && this.predictedLandingBlockPos != null && this.findSaveItemHotbarSlot() != -1 && mc.crosshairTarget != null) {
            if (mc.player.fallDistance == 0.0F
               && flag
               && this.lastAimedBlockPos != null
               && mc.crosshairTarget.getPos() != null
               && this.lastAimedBlockPos.equalsPos(mc.crosshairTarget.getPos())) {
               this.bucketHotbarSlot = this.findSaveItemHotbarSlot();
            }

            if (mc.player.fallDistance > this.minLegitFallDist.getValue() && !flag) {
               Rotation currentRotation = ClientManagers.rotationController.getCurrentRotation();
               if (RayTraceUtil.rayTrace(1.0F, currentRotation, 10.0, 10.0, 0.0).type == Type.BLOCK) {
                  this.bucketHotbarSlot = this.findSaveItemHotbarSlot();
               }
            }
         }

         if (this.bucketHotbarSlot != -1) {
            SilentSlotManager.requestSlot(this, 1, this.bucketHotbarSlot, this.silentSlotSwitching.getValue());
         }
      }

      this.lastAimedBlockPos = mc.crosshairTarget == null ? null : mc.crosshairTarget.getPos();
   }

   @Override
   public void onClick(EventClick event) {
      this.ticksSinceLastPlace++;
      if (this.mode.getSelectedValue().equals("Legit")
         && this.predictedLandingBlockPos != null
         && ClientManagers.rotationController.isOwnedBy(this)
         && mc.crosshairTarget != null
         && this.bucketHotbarSlot != -1
         && this.ticksSinceLastPlace > 2
         && mc.crosshairTarget.type == Type.BLOCK) {
         event.addRightClicks(1);
         if (mc.player.getItemInHand() != null && mc.player.getItemInHand().getItem() == Items.WATER_BUCKET) {
            this.timeHelper.reset();
         }

         this.ticksSinceLastPlace = 0;
      }
   }

   private BlockPos predictLandingBlock() {
      double posX = mc.player.x;
      double posY = mc.player.y;
      double posZ = mc.player.z;
      double motionX = mc.player.velocityX;
      double motionY = mc.player.velocityY;
      double motionZ = mc.player.velocityZ;
      boolean jumping = mc.player.jumping;

      for (int i = 0; i < 200; i++) {
         double[] doubles = PlayerUtil.simulateSingleTickMotion(
            mc.player.input.movementForward, mc.player.input.movementSideways, motionX, motionY, motionZ, posX, posY, posZ, jumping
         );
         jumping = false;
         posX = doubles[0];
         posY = doubles[1];
         posZ = doubles[2];
         motionX = doubles[3];
         motionY = doubles[4];
         motionZ = doubles[5];
         BlockPos pos = new BlockPos(posX, posY, posZ);
         if (mc.world.getBlockState(pos).getBlock() instanceof LiquidBlock) {
            return null;
         }

         if (hasSolidCollisionBox(pos)) {
            return pos;
         }
      }

      return null;
   }

   private static boolean hasSolidCollisionBox(BlockPos pos) {
      BlockState blockState = mc.world.getBlockState(pos);
      return blockState.getBlock().getCollisionBoundingBox(mc.world, blockState, pos.getX(), pos.getY(), pos.getZ()) != null;
   }

   private int findSaveItemHotbarSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      Predicate predicate = obj -> obj != null
         && (obj.equals(Item.byId(326)) && !mc.player.isInWater() || obj.equals(Item.byId(325)) && mc.player.fallDistance == 0.0F && mc.player.isInWater());
      OptionalInt optionalInt = containerSlotQuery.filterItem(predicate).findFirstSlotIndex();
      if (optionalInt.isPresent()) {
         return optionalInt.getAsInt() - 36;
      }

      if (this.useWebs.getValue()) {
         containerSlotQuery = ContainerSlotQuery.of(mc.player.playerMenu);
         containerSlotQuery = containerSlotQuery.fromSlot(36);
         Predicate predicate2 = obj2 -> obj2 != null && obj2.equals(Item.byId(30)) && !mc.player.isInWater();
         OptionalInt optionalInt2 = containerSlotQuery.filterItem(predicate2).findFirstSlotIndex();
         if (optionalInt2.isPresent()) {
            return optionalInt2.getAsInt() - 36;
         }
      }

      return -1;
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
