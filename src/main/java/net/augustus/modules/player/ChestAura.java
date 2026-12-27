package net.augustus.modules.player;

import com.google.common.base.Predicates;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.augustus.ClientManagers;
import net.augustus.events.EventClick;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.RayCastListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.utils.EntityCollidablePredicate;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.augustus.utils.rotation.MoveFixMode;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.rotation.RotationController;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.game.inventory.ChestScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public class ChestAura extends Module implements MoveListener, ClickListener, TickListener, MoveInputListener, RayCastListener {
   private final DoubleValue preRange = new DoubleValue(this, "PreRange", 6.0, 0.0, 10.0, 1);
   private final DoubleValue range = new DoubleValue(this, "Range", 4.5, 4.5, 6.0, 2);
   private final RangeSetting yawSpeed = new RangeSetting(this, "YawSpeed", 30.0, 50.0, 0.0, 180.0, 0);
   private final RangeSetting pitchSpeed = new RangeSetting(this, "PitchSpeed", 30.0, 50.0, 0.0, 180.0, 0);
   private final RangeSetting delay = new RangeSetting(this, "Delay", 200.0, 500.0, 0.0, 1000.0, 0);
   private final BooleanValue throughWalls = new BooleanValue(this, "ThroughWalls", false);
   private final BooleanValue throughEntities = new BooleanValue(this, "ThroughEntities", false);
   private final BooleanValue targetNearbyCheck = new BooleanValue(this, "TargetNearbyCheck", true);
   private final BooleanValue notWhileInventoryIsFull = new BooleanValue(this, "NotWhileInventoryIsFull", false);
   private final BooleanValue onlyOnGround = new BooleanValue(this, "OnlyOnGround", false);
   private final BooleanValue moveFix = new BooleanValue(this, "MoveFix", false);
   private final ArrayList openedChestPositions = new ArrayList();
   private final TimeHelper timeHelper = new TimeHelper();
   private BlockEntity targetChest = null;
   private Vec3d clickedChestPos = null;
   private ClientWorld lastWorld = null;

   public ChestAura() {
      super("ChestAura", "TruhenAura", new Color(134, 227, 145), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
      this.clickedChestPos = null;
      this.targetChest = null;
   }

   @Override
   public void onDisable() {
      this.lastWorld = null;
      this.targetChest = null;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(28);
      this.toggleEventSubscription(7);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(21);
      this.toggleEventSubscription(29);
   }

   @Override
   public void onEarlyTick() {
      if (this.lastWorld != mc.world) {
         this.openedChestPositions.clear();
      }

      this.lastWorld = mc.world;
      if (mc.screen instanceof ChestScreen) {
         this.openedChestPositions.add(this.clickedChestPos);
         this.clickedChestPos = null;
      }

      if (this.targetNearbyCheck.getValue()) {
         Object[] array = ((java.util.List<net.minecraft.entity.Entity>)(java.util.List)mc.world.entities).stream()
            .filter(
               obj -> obj instanceof PlayerEntity
                  && obj != mc.player
                  && mc.player.distanceTo((Entity)obj) < this.preRange.getValue() + 3.0
                  && !obj.isInvisible()
                  && !ClientManagers.moduleManager.teams.isTeammate((Entity)obj)
                  && !ClientManagers.moduleManager.antiBot.isBot((Entity)obj)
                  && (ClientManagers.moduleManager.midClick.autoUnfriendTriggered || !ClientManagers.moduleManager.midClick.isFriend(obj))
            )
            .toArray();
         if (array.length > 0) {
            this.targetChest = null;
            return;
         }
      }

      if (!this.onlyOnGround.getValue() || mc.player.onGround) {
         if (this.notWhileInventoryIsFull.getValue()) {
            boolean flag = true;

            for (int i = 9; i < mc.player.playerMenu.slots.size(); i++) {
               if (((net.minecraft.inventory.slot.InventorySlot)mc.player.playerMenu.slots.get(i)).getItem() == null) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               return;
            }
         }

         if (mc.isNotInGui()) {
            Object[] array2 = ((java.util.List<net.minecraft.block.entity.BlockEntity>)(java.util.List)mc.world.blockEntities).stream()
               .filter(obj2 -> this.isValidChest((BlockEntity)obj2))
               .sorted(
                  Comparator.comparingDouble(obj3 -> mc.player.distanceTo(obj3.getPos().getX() + 0.5, obj3.getPos().getY() + 0.5, obj3.getPos().getZ() + 0.5))
               )
               .toArray();
            this.targetChest = null;
            if (array2.length > 0 && mc.screen == null) {
               this.targetChest = (BlockEntity)array2[0];
               Vec3d vec = new Vec3d(this.targetChest.getPos().getX() + 0.5, this.targetChest.getPos().getY() + 0.5, this.targetChest.getPos().getZ() + 0.5);
               Vec3d vec2 = null;
               boolean flag2 = false;
               if (this.throughWalls.getValue()) {
                  this.targetChest = (BlockEntity)array2[0];
                  vec2 = vec;
               } else {
                  if (this.canSeeChestPoint(vec, this.targetChest)) {
                     this.targetChest = (BlockEntity)array2[0];
                     vec2 = vec;
                     flag2 = true;
                  } else {
                     for (int j = 0; j < array2.length; j++) {
                        BlockEntity tileEntity = (BlockEntity)array2[j];
                        Box selectedBoundingBox = tileEntity.getBlock().getOutlineShape(mc.world, tileEntity.getPos());
                        double d = 15.0;

                        for (double k = selectedBoundingBox.minX; k <= selectedBoundingBox.maxX; k += 0.07) {
                           for (double m = selectedBoundingBox.minZ; m <= selectedBoundingBox.maxZ; m += 0.07) {
                              for (double idx = selectedBoundingBox.minY; idx <= selectedBoundingBox.maxY; idx += 0.07) {
                                 Vec3d vec3 = new Vec3d(k, idx, m);
                                 if (this.canSeeChestPoint(vec3, this.targetChest)) {
                                    Vec3d positionEyes = mc.player.getEyePosition(1.0F);
                                    double d2 = Math.sqrt(
                                       Math.pow(k - positionEyes.x, 2.0) + Math.pow(idx - positionEyes.y, 2.0) + Math.pow(m - positionEyes.z, 2.0)
                                    );
                                    if (d2 <= d) {
                                       d = d2;
                                       vec2 = vec3;
                                    }
                                 }
                              }
                           }
                        }

                        if (vec2 != null) {
                           this.targetChest = (BlockEntity)array2[j];
                           flag2 = true;
                           break;
                        }
                     }
                  }

                  if (!flag2) {
                     this.targetChest = null;
                  }
               }

               if (vec2 != null) {
                  RotationController rotationController = ClientManagers.rotationController;
                  double xCoord = vec2.x;
                  double yCoord = vec2.y;
                  rotationController.requestRotation(
                     RotationUtil.applyGcdFix(
                        RotationUtil.getRotationsToPos(
                           xCoord,
                           yCoord,
                           vec2.z,
                           ClientManagers.rotationController.getPreviousRotation(),
                           DefaultRandomGenerator.instance.nextSecureFloat(this.yawSpeed.getMinValue(), this.yawSpeed.getMaxValue()),
                           DefaultRandomGenerator.instance.nextSecureFloat(this.pitchSpeed.getMinValue(), this.pitchSpeed.getMaxValue()),
                           true
                        ),
                        ClientManagers.rotationController.getPreviousRotation()
                     ),
                     4,
                     this
                  );
               }
            }
         }
      }
   }

   @Override
   public void onClick(EventClick event) {
      if (!ClientManagers.rotationController.isOwnedBy(this)
         || mc.screen != null
         || this.targetChest == null
         || mc.crosshairTarget == null
         || mc.crosshairTarget.type != Type.BLOCK
         || mc.crosshairTarget.getPos() == null
         || !mc.world.getBlockState(mc.crosshairTarget.getPos()).getBlock().equals(mc.world.getBlockState(this.targetChest.getPos()).getBlock())) {
         this.timeHelper.reset();
      } else if (this.timeHelper.reached(DefaultRandomGenerator.instance.nextSecureIntAsDouble(this.delay.getMinValue(), this.delay.getMaxValue()))) {
         event.addRightClicks(1);
         this.clickedChestPos = new Vec3d(
            this.targetChest.getPos().getX() + 0.5, this.targetChest.getPos().getY() + 0.5, this.targetChest.getPos().getZ() + 0.5
         );
         this.timeHelper.reset();
      }
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setMoveFixMode(MoveFixMode.DEFAULT);
      }
   }

   @Override
   public void onMoveFlying(EventMove event) {
      if (!this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setYaw(MoveUtil.getMovementYaw());
      }
   }

   @Override
   public void onJumpMove(EventMove event) {
      if (!this.moveFix.getValue() && ClientManagers.rotationController.isOwnedBy(this)) {
         event.setYaw(MoveUtil.getMovementYaw());
      }
   }

   @Override
   public void onRayCast() {
      if (this.targetChest != null && ClientManagers.rotationController.isOwnedBy(this)) {
         this.updateMouseOverChest(1.0F);
      }
   }

   private void updateMouseOverChest(float f) {
      Entity renderViewEntity = mc.getCamera();
      if (renderViewEntity != null && mc.world != null) {
         mc.targetEntity = (Entity)null;
         double blockReachDistance = mc.interactionManager.getReach();
         blockReachDistance = Math.max(blockReachDistance, this.range.getValue());
         if (this.throughWalls.getValue()) {
            Minecraft mc2 = mc;
            mc2.crosshairTarget = RayTraceUtil.rayTraceBlock(this.targetChest.getPos(), mc.player.yaw, mc.player.pitch, this.range.getValue());
            if (mc.crosshairTarget != null) {
               mc2 = mc;
               mc2.crosshairTarget = new HitResult(mc.crosshairTarget.facePos, mc.crosshairTarget.face, this.targetChest.getPos());
            } else {
               mc2 = mc;
               mc2.crosshairTarget = renderViewEntity.rayTrace(blockReachDistance, f);
            }
         } else {
            mc.crosshairTarget = renderViewEntity.rayTrace(blockReachDistance, f);
         }

         double d = blockReachDistance;
         Vec3d positionEyes = renderViewEntity.getEyePosition(f);
         boolean flag = false;
         if (blockReachDistance > 3.0) {
            flag = true;
         }

         if (mc.crosshairTarget != null) {
            d = mc.crosshairTarget.facePos.distanceTo(positionEyes);
         }

         if (this.throughEntities.getValue()) {
            return;
         }

         Vec3d look = renderViewEntity.getRotationVector(f);
         Vec3d vec = positionEyes.add(look.x * blockReachDistance, look.y * blockReachDistance, look.z * blockReachDistance);
         mc.gameRenderer.targetEntity = null;
         Vec3d vec2 = null;
         float f4 = 1.0F;
         List list = mc.world
            .getEntities(
               renderViewEntity,
               renderViewEntity.getShape().expanded(look.x * blockReachDistance, look.y * blockReachDistance, look.z * blockReachDistance).grown(f4, f4, f4),
               Predicates.and(EntityFilter.NOT_SPECTATOR, new EntityCollidablePredicate(mc.gameRenderer))
            );
         double d2 = d;

         for (int i = 0; i < list.size(); i++) {
            Entity entity = (Entity)list.get(i);
            float collisionBorderSize = entity.getPickRadius();
            Box box = entity.getShape().grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            HitResult hit5 = box.clip(positionEyes, vec);
            if (box.contains(positionEyes)) {
               if (d2 >= 0.0) {
                  mc.gameRenderer.targetEntity = entity;
                  vec2 = hit5 == null ? positionEyes : hit5.facePos;
                  d2 = 0.0;
               }
            } else if (hit5 != null) {
               double distance = positionEyes.distanceTo(hit5.facePos);
               if (distance < d2 || d2 == 0.0) {
                  if (entity == renderViewEntity.vehicle) {
                     if (d2 == 0.0) {
                        mc.gameRenderer.targetEntity = entity;
                        vec2 = hit5.facePos;
                     }
                  } else {
                     mc.gameRenderer.targetEntity = entity;
                     vec2 = hit5.facePos;
                     d2 = distance;
                  }
               }
            }
         }

         if (mc.gameRenderer.targetEntity != null && flag && positionEyes.distanceTo(vec2) > 3.0) {
            mc.gameRenderer.targetEntity = null;
            mc.crosshairTarget = new HitResult(Type.MISS, vec2, (Direction)null, new BlockPos(vec2));
         }

         if (mc.gameRenderer.targetEntity != null && (d2 < d || mc.crosshairTarget == null)) {
            mc.crosshairTarget = new HitResult(mc.gameRenderer.targetEntity, vec2);
            if (mc.gameRenderer.targetEntity instanceof LivingEntity || mc.gameRenderer.targetEntity instanceof ItemFrameEntity) {
               Entity pointedEntity = mc.gameRenderer.targetEntity;
               mc.targetEntity = pointedEntity;
            }
         }
      }
   }

   private boolean canSeeChestPoint(Vec3d vec, BlockEntity tileEntity) {
      HitResult hit = mc.world.rayTraceBlocks(mc.player.x, mc.player.y + mc.player.getEyeHeight(), mc.player.z, vec.x, vec.y, vec.z, false, false, true);
      return hit != null && hit.type == Type.BLOCK && hit.getPos().equalsPos(tileEntity.getPos());
   }

   private boolean isValidChest(BlockEntity tileEntity) {
      if (tileEntity instanceof ChestBlockEntity || tileEntity instanceof EnderChestBlockEntity) {
         Vec3d vec = new Vec3d(tileEntity.getPos().getX() + 0.5, tileEntity.getPos().getY() + 0.5, tileEntity.getPos().getZ() + 0.5);
         if (mc.player.distanceTo(vec.x, vec.y, vec.z) < this.preRange.getValue()) {
            for (Vec3d vec2 : (Iterable<Vec3d>)(Iterable)this.openedChestPositions) {
               if (vec2 != null && vec.x == vec2.x && vec.y == vec2.y && vec.z == vec2.z) {
                  return false;
               }
            }

            if (mc.world.getBlockState(tileEntity.getPos().up()).getBlock().isOpaque()) {
               return false;
            }

            return true;
         }
      }

      return false;
   }
}
