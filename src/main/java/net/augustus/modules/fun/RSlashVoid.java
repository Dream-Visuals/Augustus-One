package net.augustus.modules.fun;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.fun.helper.GridCoord2I;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RSlashVoid extends Module implements TickListener, ClickListener, MoveInputListener {
   private final DoubleValue numberOfBlocksToReplace = new DoubleValue(this, "Number of blocks to replace", 1000.0, 0.0, 5000.0, 0);
   private final RandomizedRangeSettings clickDelay = new RandomizedRangeSettings(this, "ClickDelay", 1000.0, 2000.0, 0.0, 4000.0, 0).withoutNotInARow();
   private final BooleanValue teleport = new BooleanValue(this, "Teleport", true);
   private final RandomizedRangeSettings tpDelay;
   private final RandomizedRangeSettings walkingPointUpdateDelay;
   private final BooleanValue leftClick;
   private final BooleanValue rightClick;
   private final BooleanValue lookDown;
   private Vec3d originPos;
   private Vec3d walkTargetPos;
   private int replaceStep;
   private List spiralCoords;
   private final TimeHelper teleportTimer;
   private final TimeHelper walkTargetTimer;
   private final TimeHelper clickTimer;

   public RSlashVoid() {
      super("RSlashVoid", "RSlashVoid", Color.black, Categorys.FUN);
      RandomizedRangeSettings randomizedRangeSettings = new RandomizedRangeSettings(this, "TPDelay", 3000.0, 4000.0, 0.0, 10000.0, 0).withoutNotInARow();
      BooleanValue teleport2 = this.teleport;
      this.tpDelay = (RandomizedRangeSettings)randomizedRangeSettings.withVisibility(() -> teleport2.getValue());
      this.walkingPointUpdateDelay = (RandomizedRangeSettings)new RandomizedRangeSettings(this, "WalkingPointUpdateDelay", 3000.0, 4000.0, 0.0, 10000.0, 0)
         .withoutNotInARow()
         .withVisibility(() -> this.isWalkingModeEnabled());
      this.leftClick = new BooleanValue(this, "LeftClick", true);
      this.rightClick = new BooleanValue(this, "RightClick", true);
      this.lookDown = new BooleanValue(this, "LookDown", true);
      this.originPos = null;
      this.walkTargetPos = null;
      this.replaceStep = 0;
      this.spiralCoords = new ArrayList();
      this.teleportTimer = new TimeHelper();
      this.walkTargetTimer = new TimeHelper();
      this.clickTimer = new TimeHelper();
   }

   @Override
   public void onEnable() {
      if (mc.world != null && mc.player != null) {
         this.sendChatMessage("How to grief r/place on gomme:");
         this.sendChatMessage("1. Get a coal block into your hotbar");
         this.sendChatMessage("2. Select the coal block");
         this.sendChatMessage("3. Enable autoplay to tab out and chill");
         this.originPos = mc.player.getInterpolatedPos(1.0F);
         this.spiralCoords = generateSpiralCoords((int)this.originPos.x, (int)this.originPos.z, (int)this.numberOfBlocksToReplace.getValue());
         this.replaceStep = 0;
      }

      this.walkTargetPos = null;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onEarlyTick() {
      if (!this.isInactiveOrMissingCoalBlock()) {
         if (this.lookDown.getValue()) {
            float f = 90.0F;
            ClientManagers.rotationController.requestPitch(f, -19, this);
         }

         if (this.replaceStep == 0 || !this.teleport.getValue()) {
            TimeHelper teleportTimer2 = this.teleportTimer;
            if (teleportTimer2.reached(this.tpDelay.getLastIntValue()) || !this.teleport.getValue()) {
               this.tpDelay.nextValue();
               this.teleportTimer.reset();

               for (GridCoord2I gridCoord2I : (Iterable<GridCoord2I>)(Iterable)this.spiralCoords) {
                  if (!mc.world.getBlockState(gridCoord2I.x, mc.player.lastGroundY - 1.0, gridCoord2I.z).getBlock().equals(Blocks.COAL_BLOCK)) {
                     double d = gridCoord2I.x + 0.5;
                     double d2 = gridCoord2I.z + 0.5;
                     if (this.teleport.getValue()) {
                        double d3 = MathHelper.clamp(mc.player.x - d, -5.0, 5.0);
                        double d4 = MathHelper.clamp(mc.player.z - d2, -5.0, 5.0);
                        mc.player.setPosition(mc.player.x - d3, this.originPos.y + 0.2, mc.player.z - d4);
                     } else {
                        teleportTimer2 = this.walkTargetTimer;
                        if (teleportTimer2.reached(this.walkingPointUpdateDelay.getLastIntValue())) {
                           this.walkTargetPos = new Vec3d(d, mc.player.y, d2);
                           this.walkTargetTimer.reset();
                           this.walkingPointUpdateDelay.nextValue();
                        }

                        double xCoord = this.walkTargetPos.x;
                        double d5 = this.walkTargetPos.y + mc.player.getEyeHeight();
                        double zCoord = this.walkTargetPos.z;
                        Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
                        float f2 = 30.0F;
                        float f3 = 20.0F;
                        float f4 = DefaultRandomGenerator.instance.nextFloat(f3, f2);
                        float f5 = 15.0F;
                        float f6 = 10.0F;
                        Rotation rotationsToPos = RotationUtil.getRotationsToPos(
                           xCoord, d5, zCoord, previousRotation, f4, DefaultRandomGenerator.instance.nextFloat(f6, f5), false
                        );
                        rotationsToPos = new Rotation(
                           rotationsToPos.yaw, this.lookDown.getValue() && mc.player.getDistanceToVec(this.walkTargetPos) < 3.0 ? 90.0F : rotationsToPos.pitch
                        );
                        if (Math.abs(rotationsToPos.yaw - ClientManagers.rotationController.getPreviousRotation().yaw) > 2.0F
                           || Math.abs(rotationsToPos.pitch - ClientManagers.rotationController.getPreviousRotation().pitch) > 2.0F) {
                           float f10 = 1.0F;
                           float f11 = -1.0F;
                           rotationsToPos.yaw = rotationsToPos.yaw + DefaultRandomGenerator.instance.nextFloat(f11, f10);
                           float f12 = 1.0F;
                           float f13 = -1.0F;
                           rotationsToPos.pitch = rotationsToPos.pitch + DefaultRandomGenerator.instance.nextFloat(f13, f12);
                        }

                        float f14 = 20.0F;
                        float f15 = 10.0F;
                        Rotation rotation = new Rotation(
                           rotationsToPos.yaw,
                           RotationUtil.updatePitchWithGcd(
                              ClientManagers.rotationController.getPreviousRotation().pitch,
                              rotationsToPos.pitch,
                              DefaultRandomGenerator.instance.nextFloat(f15, f14)
                           )
                        );
                        rotationsToPos = RotationUtil.applyGcdFix(rotation, ClientManagers.rotationController.getPreviousRotation());
                        ClientManagers.rotationController.requestRotation(rotationsToPos, -20, this);
                     }

                     this.replaceStep = 1;
                     break;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      event.cancel();
      if (!this.isInactiveOrMissingCoalBlock()) {
         if (this.replaceStep == 1 && this.teleport.getValue()) {
            this.replaceStep = 2;
         } else if (this.clickTimer.reached(this.clickDelay.getLastIntValue())) {
            BlockPos pos = new BlockPos(mc.player.x, this.originPos.y - 0.7, mc.player.z);
            if (this.replaceStep < 2 && this.teleport.getValue()
               || mc.world.getBlockState(pos).getBlock().equals(Blocks.COAL_BLOCK)
               || this.lookDown.getValue() && !(ClientManagers.rotationController.getPreviousRotation().pitch > 80.0F)) {
               this.replaceStep++;
               if (this.replaceStep > 4) {
                  this.replaceStep = 0;
               }
            } else {
               this.clickDelay.nextValue();
               this.clickTimer.reset();
               if (this.leftClick.getValue()) {
                  mc.player.swingArm();
                  if (mc.world.getBlockState(pos).getBlock().getMaterial() != Material.AIR) {
                     mc.interactionManager.startMiningBlock(pos, Direction.UP);
                  }
               }

               if (this.rightClick.getValue()) {
                  if (mc.world.getBlockState(pos).getBlock().getMaterial() == Material.AIR) {
                     pos = pos.down();
                  }

                  if (mc.interactionManager
                     .useBlock(
                        mc.player, mc.world, mc.player.getItemInHand(), pos, Direction.UP, new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                     )) {
                     mc.player.swingArm();
                  }
               }

               this.replaceStep = 0;
            }
         }
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (!this.isInactiveOrMissingCoalBlock() && !this.teleport.getValue() && this.walkTargetPos != null) {
         double distance = mc.player.distanceTo(this.walkTargetPos.x, this.walkTargetPos.y, this.walkTargetPos.z);
         if (distance > 0.2) {
            event.setMoveForward(1.0F);
            if (distance > 6.0) {
               event.setJump(true);
            }

            if (distance < 1.5) {
               event.setSneak(true);
            }
         } else {
            event.setSneak(true);
         }
      }
   }

   private boolean isInactiveOrMissingCoalBlock() {
      return this.originPos == null
         || this.spiralCoords == null
         || mc.screen != null
         || mc.player.getItemInHand() == null
         || !mc.player.getItemInHand().getItem().equals(Item.byId(173));
   }

   public static List generateSpiralCoords(int n, int n2, int n3) {
      ArrayList list = new ArrayList();
      int n4 = n;
      int n5 = n2;
      int n6 = 1;
      list.add(new GridCoord2I(n, n2));

      for (int i = 0; i < n3; i++) {
         for (int j = 0; j < n6 && i < n3 - 1; j++) {
            list.add(new GridCoord2I(n4, ++n5));
            i++;
         }

         for (int k = 0; k < n6 && i < n3 - 1; k++) {
            list.add(new GridCoord2I(++n4, n5));
            i++;
         }

         n6++;

         for (int m = 0; m < n6 && i < n3 - 1; m++) {
            list.add(new GridCoord2I(n4, --n5));
            i++;
         }

         for (int idx = 0; idx < n6 && i < n3 - 1; idx++) {
            list.add(new GridCoord2I(--n4, n5));
            i++;
         }

         n6++;
      }

      return list;
   }

   private boolean isWalkingModeEnabled() {
      return !this.teleport.getValue();
   }
}
