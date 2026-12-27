package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RandomizedRangeSettings;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.Rotation;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.block.Block;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class AutoExtinguish extends Module implements TickListener, ClickListener, SilentSlotListener, LoadWorldListener, MoveInputListener {
   private final RandomizedRangeSettings verticalSpeed = new RandomizedRangeSettings(this, "Vertical Speed", 15.0, 30.0, 0.0, 180.0, 0);
   private final BooleanValue randomizeYaw = new BooleanValue(this, "RandomizeYaw", true);
   private final BooleanValue notWhileKillAura = new BooleanValue(this, "NotWhileKillAura", false);
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private int bucketHotbarSlot = -1;
   private int previousBucketHotbarSlot = -1;
   private Vec3d waterTargetPos = null;
   private BlockPos placedWaterBlockPos = null;
   private int ticksSinceWaterPlaced = 0;

   public AutoExtinguish() {
      super("AutoExtinguish", "AutomatischesLöschen", new Color(252, 152, 3), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.bucketHotbarSlot = -1;
      this.previousBucketHotbarSlot = -1;
      this.waterTargetPos = null;
      this.placedWaterBlockPos = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(34);
      this.toggleEventSubscription(17);
      this.toggleEventSubscription(21);
   }

   @Override
   public void onClick(EventClick event) {
      if (this.canOperate()) {
         this.ticksSinceWaterPlaced++;
         if (this.bucketHotbarSlot >= 0 && this.previousBucketHotbarSlot >= 0 && this.bucketHotbarSlot == mc.player.inventory.selectedSlot) {
            if (ClientManagers.rotationController.getPreviousRotation().pitch > 88.0F && this.waterTargetPos == null && this.isBurningWithoutProtection()) {
               event.addRightClicks(1);
               event.setRightClickAction(() -> this.placeWaterAndRecordTarget());
               return;
            }

            if (this.waterTargetPos != null) {
               Vec3d vec = this.findNearbyWaterSourcePos((int)mc.player.lastGroundY);
               if (vec == null && this.ticksSinceWaterPlaced > 2) {
                  this.waterTargetPos = null;
                  return;
               }

               if (vec != null) {
                  this.waterTargetPos = vec;
               }

               if (this.waterTargetPos != null
                  && this.ticksSinceWaterPlaced > 0
                  && !this.isBurningWithoutProtection()
                  && mc.crosshairTarget != null
                  && mc.previousObjectMouseOver != null
                  && mc.crosshairTarget.type == Type.BLOCK
                  && mc.previousObjectMouseOver.type == Type.BLOCK
                  && this.placedWaterBlockPos != null) {
                  BlockPos pos = new BlockPos(this.waterTargetPos.x, this.waterTargetPos.y, this.waterTargetPos.z);
                  if (pos.equalsPos(mc.crosshairTarget.getPos()) && pos.equalsPos(mc.previousObjectMouseOver.getPos())) {
                     event.addRightClicks(1);
                     this.waterTargetPos = null;
                     this.ticksSinceWaterPlaced = 0;
                  }
               }
            }
         }
      }
   }

   @Override
   public void onPostSilentSlot() {
      if (this.canOperate()) {
         this.previousBucketHotbarSlot = this.bucketHotbarSlot;
         if (this.isBurningWithoutProtection() || this.waterTargetPos != null) {
            this.bucketHotbarSlot = this.findBucketHotbarSlot();
            if (this.bucketHotbarSlot >= 0) {
               SilentSlotManager.requestSlot(this, -2, this.bucketHotbarSlot, this.silentSlotSwitching.getValue());
            }
         }
      }
   }

   @Override
   public void onEarlyTick() {
      if (this.canOperate() && (this.isBurningWithoutProtection() || this.waterTargetPos != null) && this.bucketHotbarSlot >= 0) {
         if (this.waterTargetPos == null) {
            float f = RotationUtil.updatePitchWithGcd(
               ClientManagers.rotationController.getPreviousRotation().pitch, 90.0F, (float)this.verticalSpeed.nextValue()
            );
            if (f != ClientManagers.rotationController.getPreviousRotation().pitch) {
               Rotation previousRotation = ClientManagers.rotationController.getPreviousRotation();
               previousRotation.pitch = f;
               if (this.randomizeYaw.getValue() && f < 88.0F) {
                  float f2 = 2.0F;
                  float f3 = -2.0F;
                  previousRotation.yaw = previousRotation.yaw + DefaultRandomGenerator.instance.nextFloat(f3, f2);
               }

               previousRotation = RotationUtil.applyGcdFix(previousRotation, ClientManagers.rotationController.getPreviousRotation());
               ClientManagers.rotationController.requestRotation(previousRotation, -2, this);
            }
         } else {
            Rotation rotationsToPos = RotationUtil.getRotationsToPos(
               this.waterTargetPos.x,
               this.waterTargetPos.y,
               this.waterTargetPos.z,
               ClientManagers.rotationController.getPreviousRotation(),
               (float)this.verticalSpeed.nextValue(),
               (float)this.verticalSpeed.nextValue(),
               true
            );
            rotationsToPos = RotationUtil.applyGcdFix(rotationsToPos, ClientManagers.rotationController.getPreviousRotation());
            ClientManagers.rotationController.requestRotation(rotationsToPos, -2, this);
         }
      }
   }

   private boolean canOperate() {
      return mc.isNotInGui()
         && (!this.notWhileKillAura.getValue() || !ClientManagers.moduleManager.killAura.isToggled() || ClientManagers.moduleManager.killAura.target == null);
   }

   private boolean isBurningWithoutProtection() {
      return mc.player != null
         && mc.player.isOnFire()
         && !ClientManagers.moduleManager.scaffold.isToggled()
         && !mc.player.hasStatusEffect(StatusEffect.FIRE_RESISTANCE);
   }

   private int findBucketHotbarSlot() {
      for (int i = 36; i < mc.player.playerMenu.slots.size(); i++) {
         ItemStack stack = mc.player.playerMenu.getSlot(i).getItem();
         if (stack != null && (this.waterTargetPos == null ? stack.getItem().equals(Items.WATER_BUCKET) : stack.getItem().equals(Items.BUCKET))) {
            return i - 36;
         }
      }

      return -1;
   }

   private Vec3d getBlockFaceCenter(int n, int n2, int n3, Direction facing) {
      return new Vec3d(
         n + (facing.getOffsetX() == 0 ? 0.5 : facing.getOffsetX()),
         n2 + (facing.getOffsetY() == 0 ? 0.5 : facing.getOffsetY()),
         n3 + (facing.getOffsetZ() == 0 ? 0.5 : facing.getOffsetZ())
      );
   }

   private Vec3d getBlockFaceCenterFromPos(BlockPos pos, Direction facing) {
      int x = pos.getX();
      int z = pos.getZ();
      return this.getBlockFaceCenter(x, pos.getY(), z, facing);
   }

   private Vec3d getHitFaceCenter(HitResult hit) {
      Direction sideHit = hit.face;
      return this.getBlockFaceCenterFromPos(hit.getPos(), sideHit);
   }

   private Vec3d findNearbyWaterSourcePos(int n) {
      for (int i = -10; i <= 10; i++) {
         for (int j = -10; j <= 10; j++) {
            BlockState blockState2 = mc.world.getBlockState2(MathHelper.floor(mc.player.x + i), n, MathHelper.floor(mc.player.z + j));
            Block block = blockState2.getBlock();
            if (block instanceof LiquidBlock && ((Integer)blockState2.get(LiquidBlock.LEVEL)) == 0 && block.getMaterial() == Material.WATER) {
               return this.findAdjacentSolidFace(MathHelper.floor(mc.player.x + i), n, MathHelper.floor(mc.player.z + j));
            }
         }
      }

      return null;
   }

   private Vec3d findAdjacentSolidFace(int n, int n2, int n3) {
      for (Direction facing : Direction.getValues()) {
         if (mc.world.getBlockState2(n + facing.getOffsetX(), n2 + facing.getOffsetY(), n3 + facing.getOffsetZ()).getBlock().getMaterial() != Material.AIR) {
            return this.getBlockFaceCenter(n, n2, n3, facing);
         }
      }

      return null;
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.bucketHotbarSlot = -1;
      this.previousBucketHotbarSlot = -1;
      this.waterTargetPos = null;
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (ClientManagers.rotationController.isOwnedBy(this)) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
      }
   }

   private void placeWaterAndRecordTarget() {
      if (mc.crosshairTarget != null
         && mc.crosshairTarget.type == Type.BLOCK
         && mc.previousObjectMouseOver != null
         && mc.previousObjectMouseOver.type == Type.BLOCK
         && mc.crosshairTarget.getPos().equalsPos(mc.previousObjectMouseOver.getPos())) {
         mc.doUse();
         this.waterTargetPos = this.getHitFaceCenter(mc.crosshairTarget);
         this.placedWaterBlockPos = mc.crosshairTarget.getPos();
         this.ticksSinceWaterPlaced = 0;
      }
   }
}
