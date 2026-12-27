package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.BlockPlaceStage;
import net.augustus.events.EventBlockBreak;
import net.augustus.events.EventBlockPlace;
import net.augustus.events.EventMoveEntity;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.BlockBreakListener;
import net.augustus.events.listeners.BlockPlaceListener;
import net.augustus.events.listeners.MoveEntityListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.NoClipListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;
import net.minecraft.world.WorldSettings.GameMode;

public class Phase extends Module implements NoClipListener, MoveInputListener, MoveEntityListener, TickListener, BlockBreakListener, BlockPlaceListener {
   private final SettingGroup horizontal = new SettingGroup(this, "Horizontal");
   private final BooleanValue customizeHorizontalMovespeedInBlocks = new BooleanValue(this, "Customize horizontal Movespeed in blocks", false, this.horizontal);
   private final BooleanValue useSneakMotionInBlocks;
   private final DoubleValue movespeedInBlocks;
   private final SettingGroup vertical;
   private final BooleanValue fallIfNoBlockIsUnderPlayer;
   private final BooleanValue upAndDown;
   private final DoubleValue upwardsSteps;
   private final DoubleValue upwardsTickDelay;
   private final DoubleValue downwardsSteps;
   private final DoubleValue downwardsTickDelay;
   private final BooleanValue clipDownByBreaking;
   private final DoubleValue packetCount;
   private int verticalStepTicks;
   private float cachedYaw;
   private boolean insideBlock;
   private boolean clippedByBreaking;

   public Phase() {
      super("Phase", "DurchWändeGehen", new Color(45, 196, 148), Categorys.PLAYER);
      BooleanValue booleanValue = new BooleanValue(this, "Use sneak motion in blocks", false, this.horizontal);
      BooleanValue booleanValue2 = this.customizeHorizontalMovespeedInBlocks;
      BooleanValue booleanValue3 = booleanValue2;
      this.useSneakMotionInBlocks = (BooleanValue)booleanValue.withVisibility(() -> booleanValue3.getValue());
      this.movespeedInBlocks = new DoubleValue(this, "Movespeed in blocks", 0.1, 1.0E-4, 1.0, 4, this.horizontal)
         .visibleWhen(() -> this.isMovespeedInBlocksVisible());
      this.vertical = new SettingGroup(this, "Vertical");
      this.fallIfNoBlockIsUnderPlayer = new BooleanValue(this, "Fall if no block is under player", false, this.vertical);
      this.upAndDown = new BooleanValue(this, "UpAndDown", true, this.vertical);
      DoubleValue upwardsStepsSetting = new DoubleValue(this, "UpwardsSteps", 1.0, 0.0, 2.0, 2, this.vertical);
      booleanValue2 = this.upAndDown;
      BooleanValue booleanValue4 = booleanValue2;
      this.upwardsSteps = upwardsStepsSetting.visibleWhen(() -> booleanValue4.getValue());
      DoubleValue upwardsTickDelaySetting = new DoubleValue(this, "UpwardsTickDelay", 5.0, 0.0, 20.0, 0, this.vertical);
      booleanValue2 = this.upAndDown;
      BooleanValue booleanValue5 = booleanValue2;
      this.upwardsTickDelay = upwardsTickDelaySetting.visibleWhen(() -> booleanValue5.getValue());
      DoubleValue downwardsStepsSetting = new DoubleValue(this, "DownwardsSteps", 1.0, 0.0, 2.0, 2, this.vertical);
      booleanValue2 = this.upAndDown;
      BooleanValue booleanValue6 = booleanValue2;
      this.downwardsSteps = downwardsStepsSetting.visibleWhen(() -> booleanValue6.getValue());
      DoubleValue downwardsTickDelaySetting = new DoubleValue(this, "DownwardsTickDelay", 5.0, 0.0, 20.0, 0, this.vertical);
      booleanValue2 = this.upAndDown;
      BooleanValue booleanValue7 = booleanValue2;
      this.downwardsTickDelay = downwardsTickDelaySetting.visibleWhen(() -> booleanValue7.getValue());
      this.clipDownByBreaking = new BooleanValue(this, "Clip down by breaking", false, this.vertical);
      DoubleValue packetCountSetting = new DoubleValue(this, "Packet count", 1.0, 1.0, 10.0, 0, this.vertical);
      booleanValue2 = this.clipDownByBreaking;
      BooleanValue booleanValue8 = booleanValue2;
      this.packetCount = packetCountSetting.visibleWhen(() -> booleanValue8.getValue());
      this.verticalStepTicks = 0;
      this.cachedYaw = 0.0F;
      this.clippedByBreaking = false;
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (mc.interactionManager.getGameMode() == GameMode.ADVENTURE) {
         mc.player.abilities.canModifyWorld = false;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(27);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(20);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(59);
      this.toggleEventSubscription(60);
   }

   @Override
   public void onNoClip() {
      this.insideBlock = this.isInsideBlock(mc.player.getShape());
      if (this.insideBlock) {
         if (this.fallIfNoBlockIsUnderPlayer.getValue() && !this.hasBlockUnderPlayer()) {
            return;
         }

         mc.player.noClip = true;
         mc.player.velocityY = 0.0;
         mc.player.onGround = true;
      }
   }

   private boolean hasBlockUnderPlayer() {
      Box entityBoundingBox = mc.player.getShape();
      entityBoundingBox = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY - 0.078, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );

      for (Box box : (Iterable<Box>)(Iterable)mc.world.getCollidingBoundingBoxesCapped(mc.player, entityBoundingBox)) {
         if (box.maxY <= mc.player.y && box.intersects(entityBoundingBox)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onEarlyTick() {
      this.clippedByBreaking = false;
      if (this.clipDownByBreaking.getValue()) {
         mc.player.abilities.canModifyWorld = true;
         if (mc.interactionManager.isMiningBlock) {
            HitResult objectMouseOver = mc.crosshairTarget;
            BlockPos blockPos = objectMouseOver.getPos();
            if (objectMouseOver.type == Type.BLOCK
               && Math.abs(blockPos.getY() - mc.player.y) < 2.0
               && !mc.world.getBlockState2(blockPos.getX(), blockPos.getY() + 1, blockPos.getZ()).getBlock().hasCollisionBox()) {
               LocalClientPlayerEntity thePlayer = mc.player;
               thePlayer.networkHandler.sendPacket(new PlayerHandActionC2SPacket(Action.STOP_DESTROY_BLOCK, objectMouseOver.getPos(), objectMouseOver.face));

               for (int i = 0; i < this.packetCount.getValue(); i++) {
                  thePlayer.networkHandler.sendPacket(new Position(thePlayer.x, thePlayer.y, thePlayer.z, true));
               }

               this.clippedByBreaking = true;
               mc.interactionManager.setCurBlockDamageMP(1.0E-4F);
            }
         }
      }
   }

   private boolean isInsideBlock(Box box) {
      for (Box box2 : (Iterable<Box>)(Iterable)mc.world.getCollidingBoundingBoxesCapped(mc.player, mc.player.getShape())) {
         if (box2.intersects(box)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      this.verticalStepTicks++;
      if (!this.insideBlock || !this.upAndDown.getValue()) {
         this.verticalStepTicks = 0;
      } else if (event.isJump()) {
         if (this.verticalStepTicks > this.upwardsTickDelay.getValue()) {
            mc.player.velocityY = this.upwardsSteps.getValue();
            this.verticalStepTicks = 0;
         }
      } else if (event.isSneak()) {
         if (this.verticalStepTicks > this.downwardsTickDelay.getValue()) {
            mc.player.velocityY = -this.downwardsSteps.getValue();
            this.verticalStepTicks = 0;
         }
      } else {
         this.verticalStepTicks = 0;
      }

      if (this.insideBlock) {
         if (event.isSneak() && this.upAndDown.getValue()) {
            event.setSneak(false);
         }

         if (this.useSneakMotionInBlocks.getValue()) {
            event.setSneak(true);
         }

         if (event.isJump()) {
            event.setJump(false);
         }
      }
   }

   @Override
   public void onPreMoveEntity(EventMoveEntity event) {
      if (mc.player.noClip && this.customizeHorizontalMovespeedInBlocks.getValue() && !this.useSneakMotionInBlocks.getValue()) {
         MoveUtil.setMotionWithOffsetAndSprint(this.movespeedInBlocks.getValue(), 0.0, mc.player.yaw, false);
         event.setX(mc.player.velocityX);
         event.setZ(mc.player.velocityZ);
      }
   }

   @Override
   public void onBlockBreak(EventBlockBreak event) {
      if (this.clippedByBreaking || mc.interactionManager.getGameMode() == GameMode.ADVENTURE) {
         event.setCancelled(true);
      }
   }

   @Override
   public void onPreBlockPlace(EventBlockPlace event) {
      if (event.getStage() == BlockPlaceStage.PRE && mc.player.abilities.canModifyWorld && mc.interactionManager.getGameMode() == GameMode.ADVENTURE) {
         BlockState blockState = mc.world.getBlockState(mc.crosshairTarget.getPos());
         if (blockState.getBlock() != Blocks.TRAPDOOR && (!(blockState.getBlock() instanceof DoorBlock) || blockState.getBlock() == Blocks.IRON_DOOR)) {
            event.setCancelled(true);
         }
      }
   }

   private boolean isMovespeedInBlocksVisible() {
      return this.customizeHorizontalMovespeedInBlocks.getValue() && !this.useSneakMotionInBlocks.getValue();
   }
}
