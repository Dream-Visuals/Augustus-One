package net.augustus.utils.player;

import de.florianmichael.dietrichevents2.StateTypes;
import java.util.ArrayList;
import java.util.List;
import net.augustus.events.AttackSlowdownStage;
import net.augustus.events.EventAttackSlowdown;
import net.augustus.events.EventMove;
import net.augustus.events.EventMoveInput;
import net.augustus.events.EventSlowDown;
import net.augustus.events.EventStep;
import net.augustus.events.MoveEventType;
import net.augustus.events.MoveInputStage;
import net.augustus.events.listeners.AttackSlowdownListener;
import net.augustus.events.listeners.MoveListener;
import net.augustus.events.listeners.SlowDownListener;
import net.augustus.events.listeners.StepListener;
import net.augustus.settings.StringValue;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.simulation.EntityMovementPredictor;
import net.augustus.utils.simulation.PlayerInputPredictor;
import net.augustus.utils.simulation.PlayerTickSnapshot;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.SlimeBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.entity.living.player.RemoteClientPlayerEntity;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Position;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult.Type;
import net.minecraft.world.WorldSettings.GameMode;

public class PlayerUtil implements MC {
   public static final double[] JUMP_Y_OFFSETS = new double[]{
      0.42F,
      0.7531999805212015,
      1.001335979112147,
      1.1661092609382138,
      1.249187078744681,
      1.249187078744681,
      1.1707870772188018,
      1.0155550727021998,
      0.7850277037892361,
      0.48071087633169185,
      0.10408037809303661
   };

   public static boolean hasPotionEffect(StatusEffect potion) {
      return mc.player.getEffectInstance(potion) != null;
   }

   public static boolean canPlaceHeldItemAtMouseOver(ItemStack stack) {
      if (mc.crosshairTarget != null && mc.crosshairTarget.type == Type.BLOCK) {
         BlockPos blockPos = mc.crosshairTarget.getPos();
         Vec3d hitVec = mc.crosshairTarget.facePos;
         if (canPlaceBlockAt(stack, blockPos, mc.crosshairTarget.face, hitVec)) {
            return true;
         }
      }

      return false;
   }

   public static double[] predictTargetPosition(LivingEntity entity, int n) {
      if (EntityMovementPredictor.hasInvalidPositionHistory(entity)) {
         return new double[]{
            entity.x,
            entity.y,
            entity.z,
            entity.prevX,
            entity.prevY,
            entity.prevZ,
            entity.velocityX,
            entity.velocityY,
            entity.velocityZ,
            entity.onGround ? 1.0 : 0.0
         };
      }

      double d = MathHelper.clamp(entity.realPosX - entity.predictedPosX, -20.0, 20.0);
      double d2 = MathHelper.clamp(entity.realPosY - entity.predictedPosY, -20.0, 20.0);
      double d3 = MathHelper.clamp(entity.realPosZ - entity.predictedPosZ, -20.0, 20.0);
      double realPosX = entity.realPosX;
      double realPosY = entity.realPosY;
      double realPosZ = entity.realPosZ;
      double predictedPosX = entity.predictedPosX;
      double predictedPosY = entity.predictedPosY;
      double predictedPosZ = entity.predictedPosZ;
      float f = entity.width / 2.0F;
      Box box = new Box(realPosX - f, realPosY, realPosZ - f, realPosX + f, realPosY + entity.height, realPosZ + f);
      boolean onGround = entity.onGround;
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      if (entity.ticks < 20) {
         return new double[]{realPosX, realPosY, realPosZ, predictedPosX, predictedPosY, predictedPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
      }

      for (int i = 0; i <= n; i++) {
         predictedPosX = realPosX;
         predictedPosY = realPosY;
         predictedPosZ = realPosZ;
         d = entity.realPosX - entity.predictedPosX;
         d2 = entity.realPosY - entity.predictedPosY;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof PlayerEntity
               && ((PlayerEntity)entity).getItemInHand() != null
               && ((PlayerEntity)entity).getItemInHand().getItem() instanceof BlockItem
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box.expanded(d, d5, d2));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list) {
            d5 = box3.intersectY(box, d5);
         }

         box = box.moved(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d4 = box4.intersectX(box, d4);
         }

         box = box.moved(d4, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d6 = box5.intersectZ(box, d6);
         }

         box = box.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            Box box6 = box;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d, d5, d2));
            Box box7 = box2.expanded(d, 0.0, d2);
            double d11 = d5;

            for (Box box8 : (Iterable<Box>)(Iterable)list2) {
               d11 = box8.intersectY(box7, d11);
            }

            Box box9 = box2.moved(0.0, d11, 0.0);
            double d12 = d;

            for (Box box10 : (Iterable<Box>)(Iterable)list2) {
               d12 = box10.intersectX(box9, d12);
            }

            box9 = box9.moved(d12, 0.0, 0.0);
            double d13 = d2;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d13 = box11.intersectZ(box9, d13);
            }

            box9 = box9.moved(0.0, 0.0, d13);
            Box box12 = box2;
            double d14 = d5;

            for (Box box13 : (Iterable<Box>)(Iterable)list2) {
               d14 = box13.intersectY(box12, d14);
            }

            box12 = box12.moved(0.0, d14, 0.0);
            double d15 = d;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d15 = box14.intersectX(box12, d15);
            }

            box12 = box12.moved(d15, 0.0, 0.0);
            double d16 = d2;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d16 = box15.intersectZ(box12, d16);
            }

            box12 = box12.moved(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d5 = box16.intersectY(box, d5);
            }

            box = box.moved(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         realPosX = (box.minX + box.maxX) / 2.0;
         realPosY = box.minY;
         realPosZ = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var74 = false;
         } else {
            boolean var73 = true;
         }

         int n2 = MathHelper.floor(realPosX);
         int n3 = MathHelper.floor(realPosY - 0.2F);
         int n4 = MathHelper.floor(realPosZ);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.world.isClient
            && (
               !mc.world.isChunkLoaded(new BlockPos((int)realPosX, 0, (int)realPosZ))
                  || !mc.world.getChunk(new BlockPos((int)realPosX, 0, (int)realPosZ)).isLoaded()
            )) {
            if (realPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
      }

      return new double[]{realPosX, realPosY, realPosZ, predictedPosX, predictedPosY, predictedPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
   }

   public static double[] predictPlayerWithInputArrays(int n, LocalClientPlayerEntity player, float[] floats, float[] floats2) {
      double posZ = player.z;
      double posY = player.y;
      return predictPlayerWithInputArrays(n, player, player.x, posY, posZ, floats, floats2);
   }

   public static boolean willEntityLandOnGround(LivingEntity entity, int n) {
      double d = entity.x - entity.prevX;
      double d2 = entity.z - entity.prevZ;
      double d3 = entity.y - entity.prevY;
      Box entityBoundingBox = entity.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean onGround = entity.onGround;
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      double newPosX = entity.lerpX;
      double newPosY = entity.lerpY;
      double newPosZ = entity.lerpZ;
      if (entity instanceof RemoteClientPlayerEntity) {
         RemoteClientPlayerEntity entityOtherPlayerMP = (RemoteClientPlayerEntity)entity;
         newPosX = entityOtherPlayerMP.lerpX;
         newPosY = entityOtherPlayerMP.lerpY;
         newPosZ = entityOtherPlayerMP.lerpZ;
      }

      for (int i = 0; i <= n; i++) {
         d = entity.x - entity.prevX;
         d2 = entity.z - entity.prevZ;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof PlayerEntity
               && ((PlayerEntity)entity).getItemInHand() != null
               && ((PlayerEntity)entity).getItemInHand().getItem() instanceof BlockItem
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         if (Math.abs(d) > 10.0 || Math.abs(d5) > 10.0 || Math.abs(d2) > 10.0) {
            return true;
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box.expanded(d, d5, d2));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list) {
            d5 = box3.intersectY(box, d5);
         }

         box = box.moved(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d4 = box4.intersectX(box, d4);
         }

         box = box.moved(d4, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d6 = box5.intersectZ(box, d6);
         }

         box = box.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            Box box6 = box;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d, d5, d2));
            Box box7 = box2.expanded(d, 0.0, d2);
            double d11 = d5;

            for (Box box8 : (Iterable<Box>)(Iterable)list2) {
               d11 = box8.intersectY(box7, d11);
            }

            Box box9 = box2.moved(0.0, d11, 0.0);
            double d12 = d;

            for (Box box10 : (Iterable<Box>)(Iterable)list2) {
               d12 = box10.intersectX(box9, d12);
            }

            box9 = box9.moved(d12, 0.0, 0.0);
            double d13 = d2;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d13 = box11.intersectZ(box9, d13);
            }

            box9 = box9.moved(0.0, 0.0, d13);
            Box box12 = box2;
            double d14 = d5;

            for (Box box13 : (Iterable<Box>)(Iterable)list2) {
               d14 = box13.intersectY(box12, d14);
            }

            box12 = box12.moved(0.0, d14, 0.0);
            double d15 = d;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d15 = box14.intersectX(box12, d15);
            }

            box12 = box12.moved(d15, 0.0, 0.0);
            double d16 = d2;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d16 = box15.intersectZ(box12, d16);
            }

            box12 = box12.moved(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d5 = box16.intersectY(box, d5);
            }

            box = box.moved(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         newPosX = (box.minX + box.maxX) / 2.0;
         newPosY = box.minY;
         newPosZ = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (onGround) {
            return true;
         }

         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var78 = false;
         }

         int n2 = MathHelper.floor(newPosX);
         int n3 = MathHelper.floor(newPosY - 0.2F);
         int n4 = MathHelper.floor(newPosZ);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.world.isClient
            && (
               !mc.world.isChunkLoaded(new BlockPos((int)newPosX, 0, (int)newPosZ))
                  || !mc.world.getChunk(new BlockPos((int)newPosX, 0, (int)newPosZ)).isLoaded()
            )) {
            if (newPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
      }

      return false;
   }

   public static double[] extrapolateEntityXZ(LivingEntity entity, int n) {
      double d = entity.lastX - entity.x;
      double d2 = entity.lastZ - entity.z;
      double posX = entity.x;
      double posZ = entity.z;

      for (int i = 0; i <= n; i++) {
         posX -= d * i;
         posZ -= d2 * i;
      }

      return new double[]{posX, posZ};
   }

   public static boolean canPlaceBlockAt(ItemStack stack, BlockPos pos, Direction facing, Vec3d vec) {
      if (vec != null && pos != null && facing != null) {
         float f = (float)(vec.x - pos.getX());
         float f2 = (float)(vec.y - pos.getY());
         float f3 = (float)(vec.z - pos.getZ());
         boolean flag = false;
         if (mc.world.getWorldBorder().contains(pos) && (pos.getY() != 255 || facing != Direction.UP) && (pos.getY() != 0 || facing != Direction.DOWN)) {
            if (mc.interactionManager.getGameMode() != GameMode.ADVENTURE) {
               BlockState blockState = mc.world.getBlockState(pos);
               if ((!mc.player.isSneaking() || mc.player.getDisplayItemInHand() == null)
                  && blockState.getBlock().canBlockBeActivated(mc.world, pos, blockState, mc.player, facing, f, f2, f3)) {
                  flag = true;
               }

               if (!flag
                  && stack != null
                  && stack.getItem() instanceof BlockItem
                  && !((BlockItem)stack.getItem()).onPlace(mc.world, pos, facing, mc.player, stack)) {
                  return false;
               }
            }

            return stack != null && !flag && mc.player.canUseItemOn(pos, facing, stack);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static double[] predictPlayerPosition(int n, LocalClientPlayerEntity player, float f, boolean flag) {
      double posX = player.x;
      double posY = player.y;
      double posZ = player.z;
      EventMoveInput event = new EventMoveInput(
         mc.player.input.movementSideways, mc.player.input.movementForward, mc.player.input.jumping, mc.player.input.sneaking, MoveInputStage.PRE
      );
      return predictPlayerPosition(n, player, posX, posY, posZ, f, event, flag);
   }

   public static Vec3d predictNextTickWithAttack(boolean flag, Entity entity, float f) {
      return predictNextTickWithAttack(flag, entity, -1337.0, f);
   }

   public static double[] predictPlayerPosition(
      int n, LocalClientPlayerEntity player, double d, double d2, double d3, float f, EventMoveInput event, boolean flag
   ) {
      double motionX = player.velocityX;
      double motionY = player.velocityY;
      double motionZ = player.velocityZ;
      boolean isJump = event.isJump();
      double prevPosX = player.lastX;
      double prevPosY = player.lastY;
      double prevPosZ = player.lastZ;
      int jumpTicks = player.getJumpTicks();
      boolean onGround = player.onGround;
      float moveStrafe = event.getMoveStrafe();
      float moveForward = event.getMoveForward();
      Box entityBoundingBox = player.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean isCollidedHorizontally = player.collidingHorizontally;
      boolean isCollidedVertically = player.collidingVertically;
      boolean isSprinting = player.isSprinting();
      float fallDistance = player.fallDistance;

      for (int i = 0; i <= n; i++) {
         prevPosX = d;
         prevPosY = d2;
         prevPosZ = d3;
         moveStrafe = event.getMoveStrafe();
         moveForward = event.getMoveForward();
         EventSlowDown event2 = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.hasItemInUse() && !player.isRiding()) {
            moveStrafe *= event2.getStrafeMultiplier();
            moveForward *= event2.getForwardMultiplier();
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

         if (isJump) {
            if (onGround && jumpTicks == 0) {
               motionY = player.getJumpStrength();
               if (player.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
                  motionY += (player.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f2 = f * (float) (Math.PI / 180.0);
                  motionX -= MathHelper.sin(f2) * 0.2F;
                  motionZ += MathHelper.cos(f2) * 0.2F;
               }

               jumpTicks = 10;
            }
         } else {
            jumpTicks = 0;
         }

         moveStrafe *= 0.98F;
         moveForward *= 0.98F;
         float f3 = 0.91F;
         if (onGround) {
            f3 = player.entityWorld.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness
               * 0.91F;
         }

         float f4 = 0.16277136F / (f3 * f3 * f3);
         float f5;
         if (onGround) {
            f5 = player.getSpeed() * f4;
         } else {
            f5 = player.speedInAir;
         }

         EventMove event3 = MoveListener.onMove(f, moveForward, moveStrafe, f5, MoveEventType.MOVE_FLYING);
         float f6 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f6 >= 1.0E-4F) {
            f6 = MathHelper.sqrt(f6);
            if (f6 < 1.0F) {
               f6 = 1.0F;
            }

            f6 = f5 / f6;
            moveStrafe *= f6;
            moveForward *= f6;
            float f7 = MathHelper.sin(event3.getYaw() * (float) Math.PI / 180.0F);
            float f8 = MathHelper.cos(event3.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f8 - moveForward * f7;
            motionZ += moveForward * f8 + moveStrafe * f7;
         }

         f3 = 0.91F;
         if (onGround) {
            f3 = mc.world.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness * 0.91F;
         }

         double d4 = motionX;
         double d5 = motionY;
         double d6 = motionZ;
         double d7 = motionX;
         double d8 = motionZ;
         boolean flag2 = player.isSneaking() && !flag;
         if (onGround && flag2) {
            double d9 = 0.05;

            while (d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d4, -1.0, 0.0)).isEmpty()) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
            }

            for (; d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(player, box.expanded(d4, motionY, d6));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list) {
            d5 = box3.intersectY(box, d5);
         }

         box = box.moved(0.0, d5, 0.0);
         boolean flag4 = onGround || motionY != d5 && motionY < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d4 = box4.intersectX(box, d4);
         }

         box = box.moved(d4, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d6 = box5.intersectZ(box, d6);
         }

         box = box.moved(0.0, 0.0, d6);
         EventStep event4 = StepListener.onStep(player.stepHeight, StateTypes.PRE);
         if (event4.getStepHeight() > 0.0F && flag4 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            Box box6 = box;
            d5 = event4.getStepHeight();
            List list2 = mc.world.getCollidingBoundingBoxesCapped(player, box2.expanded(d7, d5, d8));
            Box box7 = box2.expanded(d7, 0.0, d8);
            double d13 = d5;

            for (Box box8 : (Iterable<Box>)(Iterable)list2) {
               d13 = box8.intersectY(box7, d13);
            }

            Box box9 = box2.moved(0.0, d13, 0.0);
            double d14 = d7;

            for (Box box10 : (Iterable<Box>)(Iterable)list2) {
               d14 = box10.intersectX(box9, d14);
            }

            box9 = box9.moved(d14, 0.0, 0.0);
            double d15 = d8;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d15 = box11.intersectZ(box9, d15);
            }

            box9 = box9.moved(0.0, 0.0, d15);
            Box box12 = box2;
            double d16 = d5;

            for (Box box13 : (Iterable<Box>)(Iterable)list2) {
               d16 = box13.intersectY(box12, d16);
            }

            box12 = box12.moved(0.0, d16, 0.0);
            double d17 = d7;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d17 = box14.intersectX(box12, d17);
            }

            box12 = box12.moved(d17, 0.0, 0.0);
            double d18 = d8;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d18 = box15.intersectZ(box12, d18);
            }

            box12 = box12.moved(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box = box9;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d5 = box16.intersectY(box, d5);
            }

            box = box.moved(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box = box6;
            }
         }

         d = (box.minX + box.maxX) / 2.0;
         d2 = box.minY;
         d3 = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = motionY != d5;
         onGround = isCollidedVertically && motionY < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var107 = false;
         }

         int n2 = MathHelper.floor(d);
         int n3 = MathHelper.floor(d2 - 0.2F);
         int n4 = MathHelper.floor(d3);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (onGround) {
            if (fallDistance > 0.0F) {
               fallDistance = 0.0F;
            }
         } else if (d5 < 0.0) {
            fallDistance = (float)(fallDistance - d5);
         }

         if (d7 != d4) {
            motionX = 0.0;
         }

         if (d8 != d6) {
            motionZ = 0.0;
         }

         if (motionY != d5) {
            if (block instanceof SlimeBlock) {
               if (player.isSneaking()) {
                  motionY = 0.0;
               } else if (motionY < 0.0) {
                  motionY = -motionY;
               }
            } else {
               motionY = 0.0;
            }
         }

         if (player.entityWorld.isClient
            && (
               !player.entityWorld.isChunkLoaded(new BlockPos((int)d, 0, (int)d3)) || !player.entityWorld.getChunk(new BlockPos((int)d, 0, (int)d3)).isLoaded()
            )) {
            if (d2 > 0.0) {
               motionY = -0.1;
            } else {
               motionY = 0.0;
            }
         } else {
            motionY -= 0.08;
         }

         motionY *= 0.98F;
         motionX *= f3;
         motionZ *= f3;
      }

      return new double[]{
         d, d2, d3, prevPosX, prevPosY, prevPosZ, motionX, motionY, motionZ, onGround ? 1.0 : 0.0, isCollidedHorizontally ? 1.0 : 0.0, fallDistance
      };
   }

   public static double[] predictPlayerPosition(int n, LocalClientPlayerEntity player) {
      return predictPlayerPosition(n, player, player.yaw, false);
   }

   public static void triggerJumpStat() {
      mc.player.incrementStat(Stats.JUMPS);
      mc.player.velocityDirty = true;
   }

   public static double[] predictPlayerWithInputArrays(int n, LocalClientPlayerEntity player, double d, double d2, double d3, float[] floats, float[] floats2) {
      double motionX = player.velocityX;
      double motionY = player.velocityY;
      double motionZ = player.velocityZ;
      boolean jumping = player.jumping;
      double prevPosX = player.lastX;
      double prevPosY = player.lastY;
      double prevPosZ = player.lastZ;
      int jumpTicks = player.getJumpTicks();
      boolean onGround = player.onGround;
      float moveStrafe = player.input.movementSideways;
      float moveForward = player.input.movementForward;
      Box entityBoundingBox = player.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean isCollidedHorizontally = player.collidingHorizontally;
      boolean isCollidedVertically = player.collidingVertically;
      boolean isSprinting = player.isSprinting();

      for (int i = 0; i <= n; i++) {
         prevPosX = d;
         prevPosY = d2;
         prevPosZ = d3;
         moveStrafe = floats2[i];
         moveForward = floats[i];
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.hasItemInUse() && !player.isRiding()) {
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
               motionY = player.getJumpStrength();
               if (player.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
                  motionY += (player.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f = player.yaw * (float) (Math.PI / 180.0);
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
            f2 = player.entityWorld.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = player.getSpeed() * f3;
         } else {
            f4 = player.speedInAir;
         }

         EventMove event2 = MoveListener.onMove(player.yaw, moveForward, moveStrafe, f4, MoveEventType.MOVE_FLYING);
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
            f2 = mc.world.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness * 0.91F;
         }

         double d4 = motionX;
         double d5 = motionY;
         double d6 = motionZ;
         double d7 = motionX;
         double d8 = motionZ;
         boolean isSneaking = player.isSneaking();
         if (player.onGround && isSneaking) {
            double d9 = 0.05;

            while (d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d4, -1.0, 0.0)).isEmpty()) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
            }

            for (; d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(0.0, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }

            for (; d4 != 0.0 && d6 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d4, -1.0, d6)).isEmpty(); d8 = d6) {
               if (d4 < d9 && d4 >= -d9) {
                  d4 = 0.0;
               } else if (d4 > 0.0) {
                  d4 -= d9;
               } else {
                  d4 += d9;
               }

               d7 = d4;
               if (d6 < d9 && d6 >= -d9) {
                  d6 = 0.0;
               } else if (d6 > 0.0) {
                  d6 -= d9;
               } else {
                  d6 += d9;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(player, box.expanded(d4, motionY, d6));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list) {
            d5 = box3.intersectY(box, d5);
         }

         box = box.moved(0.0, d5, 0.0);
         boolean flag2 = onGround || motionY != d5 && motionY < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d4 = box4.intersectX(box, d4);
         }

         box = box.moved(d4, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d6 = box5.intersectZ(box, d6);
         }

         box = box.moved(0.0, 0.0, d6);
         EventStep event3 = StepListener.onStep(player.stepHeight, StateTypes.PRE);
         if (event3.getStepHeight() > 0.0F && flag2 && (d7 != d4 || d8 != d6)) {
            double d10 = d4;
            double d11 = d5;
            double d12 = d6;
            Box box6 = box;
            d5 = event3.getStepHeight();
            List list2 = mc.world.getCollidingBoundingBoxesCapped(player, box2.expanded(d7, d5, d8));
            Box box7 = box2.expanded(d7, 0.0, d8);
            double d13 = d5;

            for (Box box8 : (Iterable<Box>)(Iterable)list2) {
               d13 = box8.intersectY(box7, d13);
            }

            Box box9 = box2.moved(0.0, d13, 0.0);
            double d14 = d7;

            for (Box box10 : (Iterable<Box>)(Iterable)list2) {
               d14 = box10.intersectX(box9, d14);
            }

            box9 = box9.moved(d14, 0.0, 0.0);
            double d15 = d8;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d15 = box11.intersectZ(box9, d15);
            }

            box9 = box9.moved(0.0, 0.0, d15);
            Box box12 = box2;
            double d16 = d5;

            for (Box box13 : (Iterable<Box>)(Iterable)list2) {
               d16 = box13.intersectY(box12, d16);
            }

            box12 = box12.moved(0.0, d16, 0.0);
            double d17 = d7;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d17 = box14.intersectX(box12, d17);
            }

            box12 = box12.moved(d17, 0.0, 0.0);
            double d18 = d8;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d18 = box15.intersectZ(box12, d18);
            }

            box12 = box12.moved(0.0, 0.0, d18);
            if (d14 * d14 + d15 * d15 > d17 * d17 + d18 * d18) {
               d4 = d14;
               d6 = d15;
               d5 = -d13;
               box = box9;
            } else {
               d4 = d17;
               d6 = d18;
               d5 = -d16;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d5 = box16.intersectY(box, d5);
            }

            box = box.moved(0.0, d5, 0.0);
            if (d10 * d10 + d12 * d12 >= d4 * d4 + d6 * d6) {
               d4 = d10;
               d5 = d11;
               d6 = d12;
               box = box6;
            }
         }

         d = (box.minX + box.maxX) / 2.0;
         d2 = box.minY;
         d3 = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d7 != d4 || d8 != d6;
         isCollidedVertically = motionY != d5;
         onGround = isCollidedVertically && motionY < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var105 = false;
         }

         int n2 = MathHelper.floor(d);
         int n3 = MathHelper.floor(d2 - 0.2F);
         int n4 = MathHelper.floor(d3);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d7 != d4) {
            motionX = 0.0;
         }

         if (d8 != d6) {
            motionZ = 0.0;
         }

         if (motionY != d5) {
            if (block instanceof SlimeBlock) {
               if (player.isSneaking()) {
                  motionY = 0.0;
               } else if (motionY < 0.0) {
                  motionY = -motionY;
               }
            } else {
               motionY = 0.0;
            }
         }

         if (player.entityWorld.isClient
            && (
               !player.entityWorld.isChunkLoaded(new BlockPos((int)d, 0, (int)d3)) || !player.entityWorld.getChunk(new BlockPos((int)d, 0, (int)d3)).isLoaded()
            )) {
            if (d2 > 0.0) {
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
      }

      return new double[]{d, d2, d3, prevPosX, prevPosY, prevPosZ, motionX, motionY, motionZ, onGround ? 1.0 : 0.0, isCollidedHorizontally ? 1.0 : 0.0};
   }

   public static double[] predictEntitySimplePosition(LivingEntity entity, int n) {
      double d = entity.x - entity.prevX;
      double d2 = entity.z - entity.prevZ;
      double d3 = entity.y - entity.prevY;
      Box entityBoundingBox = entity.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean onGround = entity.onGround;
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      double newPosX = entity.lerpX;
      double newPosY = entity.lerpY;
      double newPosZ = entity.lerpZ;
      if (entity instanceof RemoteClientPlayerEntity) {
         RemoteClientPlayerEntity entityOtherPlayerMP = (RemoteClientPlayerEntity)entity;
         newPosX = entityOtherPlayerMP.lerpX;
         newPosY = entityOtherPlayerMP.lerpY;
         newPosZ = entityOtherPlayerMP.lerpZ;
      }

      for (int i = 0; i <= n; i++) {
         d = entity.x - entity.prevX;
         d2 = entity.z - entity.prevZ;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof PlayerEntity
               && ((PlayerEntity)entity).getItemInHand() != null
               && ((PlayerEntity)entity).getItemInHand().getItem() instanceof BlockItem
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         if (d > 10.0 || d5 > 10.0 || d2 > 10.0) {
            return new double[]{newPosX, newPosY, newPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box.expanded(d, d5, d2));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list) {
            d5 = box3.intersectY(box, d5);
         }

         box = box.moved(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d4 = box4.intersectX(box, d4);
         }

         box = box.moved(d4, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d6 = box5.intersectZ(box, d6);
         }

         box = box.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            Box box6 = box;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d, d5, d2));
            Box box7 = box2.expanded(d, 0.0, d2);
            double d11 = d5;

            for (Box box8 : (Iterable<Box>)(Iterable)list2) {
               d11 = box8.intersectY(box7, d11);
            }

            Box box9 = box2.moved(0.0, d11, 0.0);
            double d12 = d;

            for (Box box10 : (Iterable<Box>)(Iterable)list2) {
               d12 = box10.intersectX(box9, d12);
            }

            box9 = box9.moved(d12, 0.0, 0.0);
            double d13 = d2;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d13 = box11.intersectZ(box9, d13);
            }

            box9 = box9.moved(0.0, 0.0, d13);
            Box box12 = box2;
            double d14 = d5;

            for (Box box13 : (Iterable<Box>)(Iterable)list2) {
               d14 = box13.intersectY(box12, d14);
            }

            box12 = box12.moved(0.0, d14, 0.0);
            double d15 = d;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d15 = box14.intersectX(box12, d15);
            }

            box12 = box12.moved(d15, 0.0, 0.0);
            double d16 = d2;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d16 = box15.intersectZ(box12, d16);
            }

            box12 = box12.moved(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d5 = box16.intersectY(box, d5);
            }

            box = box.moved(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         newPosX = (box.minX + box.maxX) / 2.0;
         newPosY = box.minY;
         newPosZ = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var68 = false;
         }

         int n2 = MathHelper.floor(newPosX);
         int n3 = MathHelper.floor(newPosY - 0.2F);
         int n4 = MathHelper.floor(newPosZ);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.world.isClient
            && (
               !mc.world.isChunkLoaded(new BlockPos((int)newPosX, 0, (int)newPosZ))
                  || !mc.world.getChunk(new BlockPos((int)newPosX, 0, (int)newPosZ)).isLoaded()
            )) {
            if (newPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
      }

      return new double[]{newPosX, newPosY, newPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
   }

   public static Vec3d predictNextTickWithAttack(boolean flag, Entity entity, double d, float f, boolean flag2) {
      double motionX = mc.player.velocityX;
      double motionY = mc.player.velocityY;
      double motionZ = mc.player.velocityZ;
      double posX = mc.player.x;
      double posY = mc.player.y;
      double posZ = mc.player.z;
      LocalClientPlayerEntity thePlayer = mc.player;
      boolean flag3 = flag2;
      int jumpTicks = mc.player.getJumpTicks();
      boolean onGround = mc.player.onGround;
      boolean jump = mc.player.input.jumping;
      Box box = new Box(mc.player.getShape());
      if (flag) {
         float attributeValue = (float)mc.player.getAttribute(EntityAttributes.ATTACK_DAMAGE).get();
         float f2 = 0.0F;
         if (entity instanceof LivingEntity) {
            f2 = EnchantmentHelper.modifyDamage(mc.player.getDisplayItemInHand(), ((LivingEntity)entity).getMobType());
         } else {
            f2 = EnchantmentHelper.modifyDamage(mc.player.getDisplayItemInHand(), MobType.UNDEFINED);
         }

         if (attributeValue > 0.0F || f2 > 0.0F) {
            int knockbackModifier = EnchantmentHelper.getKnockbackLevel(mc.player);
            if (flag2) {
               knockbackModifier++;
            }

            if (entity.takeDamage(DamageSource.player(mc.player), attributeValue)) {
               if (knockbackModifier > 0) {
                  EventAttackSlowdown event = AttackSlowdownListener.onAttackSlowdown(AttackSlowdownStage.FIRST, true);
                  motionX *= event.getSlowDownFactor();
                  motionZ *= event.getSlowDownFactor();
                  flag3 = event.isSprint();
               } else if (d == -1337.0) {
                  EventAttackSlowdown event2 = AttackSlowdownListener.onAttackSlowdown(AttackSlowdownStage.SECOND, true);
                  if (event2.isApplySecondStage()) {
                     motionX *= event2.getSlowDownFactor();
                     motionZ *= event2.getSlowDownFactor();
                     flag3 = event2.isSprint();
                  }
               } else {
                  motionX *= d;
                  motionZ *= d;
                  flag3 = false;
               }
            }
         }
      }

      float moveStrafe = thePlayer.input.movementSideways;
      float moveForward = thePlayer.input.movementForward;
      EventSlowDown event3 = SlowDownListener.onSlowDown(0.2F, 0.2F);
      if (thePlayer.hasItemInUse() && !thePlayer.isRiding()) {
         moveStrafe *= event3.getStrafeMultiplier();
         moveForward *= event3.getForwardMultiplier();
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

      if (jump && onGround && jumpTicks == 0) {
         motionY = thePlayer.getJumpStrength();
         if (thePlayer.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
            motionY += (thePlayer.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
         }

         if (flag3) {
            float f3 = f * (float) (Math.PI / 180.0);
            motionX -= MathHelper.sin(f3) * 0.2F;
            motionZ += MathHelper.cos(f3) * 0.2F;
         }
      }

      moveStrafe *= 0.98F;
      moveForward *= 0.98F;
      float f4 = 0.91F;
      if (onGround) {
         f4 = thePlayer.entityWorld.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness
            * 0.91F;
      }

      float f5 = 0.16277136F / (f4 * f4 * f4);
      float f6;
      if (onGround) {
         f6 = thePlayer.getSpeed() * f5;
      } else {
         f6 = thePlayer.speedInAir;
      }

      EventMove event4 = MoveListener.onMove(f, moveForward, moveStrafe, f6, MoveEventType.MOVE_FLYING);
      float f7 = moveStrafe * moveStrafe + moveForward * moveForward;
      if (f7 >= 1.0E-4F) {
         f7 = MathHelper.sqrt(f7);
         if (f7 < 1.0F) {
            f7 = 1.0F;
         }

         f7 = f6 / f7;
         moveStrafe *= f7;
         moveForward *= f7;
         float f8 = MathHelper.sin(event4.getYaw() * (float) Math.PI / 180.0F);
         float f9 = MathHelper.cos(event4.getYaw() * (float) Math.PI / 180.0F);
         motionX += moveStrafe * f9 - moveForward * f8;
         motionZ += moveForward * f9 + moveStrafe * f8;
      }

      f4 = 0.91F;
      if (onGround) {
         f4 = mc.world.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness * 0.91F;
      }

      double d2 = motionX;
      double d3 = motionY;
      double d4 = motionZ;
      double d5 = motionX;
      double d6 = motionZ;
      boolean isSneaking = thePlayer.isSneaking();
      if (onGround && isSneaking) {
         double d7 = 0.05;

         while (d2 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.moved(d2, -1.0, 0.0)).isEmpty()) {
            if (d2 < d7 && d2 >= -d7) {
               d2 = 0.0;
            } else if (d2 > 0.0) {
               d2 -= d7;
            } else {
               d2 += d7;
            }

            d5 = d2;
         }

         for (; d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.moved(0.0, -1.0, d4)).isEmpty(); d6 = d4) {
            if (d4 < d7 && d4 >= -d7) {
               d4 = 0.0;
            } else if (d4 > 0.0) {
               d4 -= d7;
            } else {
               d4 += d7;
            }
         }

         for (; d2 != 0.0 && d4 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.moved(d2, -1.0, d4)).isEmpty(); d6 = d4) {
            if (d2 < d7 && d2 >= -d7) {
               d2 = 0.0;
            } else if (d2 > 0.0) {
               d2 -= d7;
            } else {
               d2 += d7;
            }

            d5 = d2;
            if (d4 < d7 && d4 >= -d7) {
               d4 = 0.0;
            } else if (d4 > 0.0) {
               d4 -= d7;
            } else {
               d4 += d7;
            }
         }
      }

      List list = mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.expanded(d2, motionY, d4));

      for (Box box2 : (Iterable<Box>)(Iterable)list) {
         d3 = box2.intersectY(box, d3);
      }

      box = box.moved(0.0, d3, 0.0);
      boolean flag8 = onGround || motionY != d3 && motionY < 0.0;

      for (Box box3 : (Iterable<Box>)(Iterable)list) {
         d2 = box3.intersectX(box, d2);
      }

      box = box.moved(d2, 0.0, 0.0);

      for (Box box4 : (Iterable<Box>)(Iterable)list) {
         d4 = box4.intersectZ(box, d4);
      }

      box = box.moved(0.0, 0.0, d4);
      EventStep event5 = StepListener.onStep(thePlayer.stepHeight, StateTypes.PRE);
      if (event5.getStepHeight() > 0.0F && flag8 && (d5 != d2 || d6 != d4)) {
         double d8 = d2;
         double d9 = d3;
         double d10 = d4;
         Box box5 = box;
         d3 = event5.getStepHeight();
         List list2 = mc.world.getCollidingBoundingBoxesCapped(thePlayer, box.expanded(d5, d3, d6));
         Box box6 = box.expanded(d5, 0.0, d6);
         double d11 = d3;

         for (Box box7 : (Iterable<Box>)(Iterable)list2) {
            d11 = box7.intersectY(box6, d11);
         }

         Box box8 = box.moved(0.0, d11, 0.0);
         double d12 = d5;

         for (Box box9 : (Iterable<Box>)(Iterable)list2) {
            d12 = box9.intersectX(box8, d12);
         }

         box8 = box8.moved(d12, 0.0, 0.0);
         double d13 = d6;

         for (Box box10 : (Iterable<Box>)(Iterable)list2) {
            d13 = box10.intersectZ(box8, d13);
         }

         box8 = box8.moved(0.0, 0.0, d13);
         Box box11 = box;
         double d14 = d3;

         for (Box box12 : (Iterable<Box>)(Iterable)list2) {
            d14 = box12.intersectY(box11, d14);
         }

         box11 = box11.moved(0.0, d14, 0.0);
         double d15 = d5;

         for (Box box13 : (Iterable<Box>)(Iterable)list2) {
            d15 = box13.intersectX(box11, d15);
         }

         box11 = box11.moved(d15, 0.0, 0.0);
         double d16 = d6;

         for (Box box14 : (Iterable<Box>)(Iterable)list2) {
            d16 = box14.intersectZ(box11, d16);
         }

         box11 = box11.moved(0.0, 0.0, d16);
         if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
            d2 = d12;
            d4 = d13;
            d3 = -d11;
            box = box8;
         } else {
            d2 = d15;
            d4 = d16;
            d3 = -d14;
            box = box11;
         }

         for (Box box15 : (Iterable<Box>)(Iterable)list2) {
            d3 = box15.intersectY(box, d3);
         }

         box = box.moved(0.0, d3, 0.0);
         if (d8 * d8 + d10 * d10 >= d2 * d2 + d4 * d4) {
            d2 = d8;
            d3 = d9;
            d4 = d10;
            box = box5;
         }
      }

      posX = (box.minX + box.maxX) / 2.0;
      posY = box.minY;
      posZ = (box.minZ + box.maxZ) / 2.0;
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

      if (d5 != d2) {
         motionX = 0.0;
      }

      if (d6 != d4) {
         motionZ = 0.0;
      }

      if (motionY != d3) {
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
      motionX *= f4;
      motionZ *= f4;
      return new Vec3d(posX, posY, posZ);
   }

   public static double[] simulateSingleTickMotion(float f, float f2, double d, double d2, double d3, double d4, double d5, double d6, boolean flag) {
      f2 *= 0.98F;
      f *= 0.98F;
      float f3 = 0.91F;
      boolean isSprinting = mc.player.isSprinting();
      if (flag && mc.player.onGround && mc.player.getJumpTicks() == 0) {
         d2 = mc.player.getJumpStrength();
         if (mc.player.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
            d2 += (mc.player.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
         }

         if (isSprinting) {
            float f4 = mc.player.yaw * (float) (Math.PI / 180.0);
            d -= MathHelper.sin(f4) * 0.2F;
            d3 += MathHelper.cos(f4) * 0.2F;
         }
      }

      if (mc.player.onGround) {
         f3 = mc.player.entityWorld.getBlockState(new BlockPos(MathHelper.floor(d4), MathHelper.floor(d5) - 1, MathHelper.floor(d6))).getBlock().slipperiness
            * 0.91F;
      }

      float f5 = 0.16277136F / (f3 * f3 * f3);
      float f6;
      if (mc.player.onGround) {
         f6 = mc.player.getSpeed() * f5;
      } else {
         f6 = mc.player.speedInAir;
      }

      float f7 = f2 * f2 + f * f;
      if (f7 >= 1.0E-4F) {
         f7 = MathHelper.sqrt(f7);
         if (f7 < 1.0F) {
            f7 = 1.0F;
         }

         f7 = f6 / f7;
         f2 *= f7;
         f *= f7;
         float f8 = MathHelper.sin(mc.player.yaw * (float) Math.PI / 180.0F);
         float f9 = MathHelper.cos(mc.player.yaw * (float) Math.PI / 180.0F);
         d += f2 * f9 - f * f8;
         d3 += f * f9 + f2 * f8;
      }

      d4 += d;
      d5 += d2;
      d6 += d3;
      f3 = 0.91F;
      if (mc.player.onGround) {
         f3 = mc.player
               .entityWorld
               .getBlockState(new BlockPos(MathHelper.floor(d4), MathHelper.floor(mc.player.getShape().minY) - 1, MathHelper.floor(d6)))
               .getBlock()
               .slipperiness
            * 0.91F;
      }

      if (mc.player.entityWorld.isClient
         && (
            !mc.player.entityWorld.isChunkLoaded(new BlockPos((int)d4, 0, (int)d6))
               || !mc.player.entityWorld.getChunk(new BlockPos((int)d4, 0, (int)d6)).isLoaded()
         )) {
         if (d5 > 0.0) {
            d2 = -0.1;
         } else {
            d2 = 0.0;
         }
      } else {
         d2 -= 0.08;
      }

      d2 *= 0.98F;
      d *= f3;
      d3 *= f3;
      return new double[]{d4, d5, d6, d, d2, d3};
   }

   public static void damageSelfShort() {
      mc.getNetworkHandler().addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y + 3.001, mc.player.z, false));
      mc.getNetworkHandler().addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y, mc.player.z, false));
      mc.getNetworkHandler().addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y, mc.player.z, true));
   }

   public static double[] predictPlayerTowardsTarget(int n, LocalClientPlayerEntity player, LivingEntity entity) {
      double motionX = player.velocityX;
      double motionY = player.velocityY;
      double motionZ = player.velocityZ;
      boolean jumping = player.jumping;
      double prevPosX = player.lastX;
      double prevPosY = player.lastY;
      double prevPosZ = player.lastZ;
      int jumpTicks = player.getJumpTicks();
      boolean onGround = player.onGround;
      float moveStrafe = player.input.movementSideways;
      float moveForward = player.input.movementForward;
      Box entityBoundingBox = player.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean isCollidedHorizontally = player.collidingHorizontally;
      boolean isCollidedVertically = player.collidingVertically;
      boolean isSprinting = player.isSprinting();
      double posX = player.x;
      double posY = player.y;
      double posZ = player.z;
      float rotationYaw = player.yaw;

      for (int i = 0; i <= n; i++) {
         if (entity != null) {
            Vec3d vec = new Vec3d(entity.x, entity.y, entity.z);
            Vec3d vec2 = new Vec3d(entity.realPosX, entity.realPosY, entity.realPosZ);
            double xCoord = vec.x;
            double yCoord = vec.y;
            double zCoord = vec.z;
            int realPosRotationIncrements = entity.realPosRotationIncrements;

            for (int j = 0; j < n - 1; j++) {
               xCoord += (vec2.x - xCoord) / Math.max(1, realPosRotationIncrements);
               yCoord += (vec2.y - yCoord) / Math.max(1, realPosRotationIncrements);
               zCoord += (vec2.z - zCoord) / Math.max(1, realPosRotationIncrements);
               realPosRotationIncrements--;
            }

            Vec3d vec3 = new Vec3d(posX, posY + player.getEyeHeight(), posZ);
            float f = entity.width / 2.0F;
            float collisionBorderSize = entity.getPickRadius();
            Box box2 = new Box(xCoord - f, yCoord, zCoord - f, xCoord + f, yCoord + entity.height, zCoord + f)
               .grown(collisionBorderSize, collisionBorderSize, collisionBorderSize);
            double d = MathHelper.clamp(vec3.x, box2.minX, box2.maxX);
            double d2 = MathHelper.clamp(vec3.z, box2.minZ, box2.maxZ);
            double d3 = d - posX;
            rotationYaw = (float)(MathHelper.fastAtan2(d2 - posZ, d3) * 180.0 / Math.PI - 90.0);
         }

         prevPosX = posX;
         prevPosY = posY;
         prevPosZ = posZ;
         moveStrafe = player.input.movementSideways;
         moveForward = player.input.movementForward;
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.hasItemInUse() && !player.isRiding()) {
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
               motionY = player.getJumpStrength();
               if (player.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
                  motionY += (player.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f2 = rotationYaw * (float) (Math.PI / 180.0);
                  motionX -= MathHelper.sin(f2) * 0.2F;
                  motionZ += MathHelper.cos(f2) * 0.2F;
               }

               jumpTicks = 10;
            }
         } else {
            jumpTicks = 0;
         }

         moveStrafe *= 0.98F;
         moveForward *= 0.98F;
         float f3 = 0.91F;
         if (onGround) {
            f3 = player.entityWorld.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness
               * 0.91F;
         }

         float f4 = 0.16277136F / (f3 * f3 * f3);
         float f5;
         if (onGround) {
            f5 = player.getSpeed() * f4;
         } else {
            f5 = player.speedInAir;
         }

         EventMove event2 = MoveListener.onMove(rotationYaw, moveForward, moveStrafe, f5, MoveEventType.MOVE_FLYING);
         float f6 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f6 >= 1.0E-4F) {
            f6 = MathHelper.sqrt(f6);
            if (f6 < 1.0F) {
               f6 = 1.0F;
            }

            f6 = f5 / f6;
            moveStrafe *= f6;
            moveForward *= f6;
            float f7 = MathHelper.sin(event2.getYaw() * (float) Math.PI / 180.0F);
            float f8 = MathHelper.cos(event2.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f8 - moveForward * f7;
            motionZ += moveForward * f8 + moveStrafe * f7;
         }

         f3 = 0.91F;
         if (onGround) {
            f3 = mc.world.getBlockState(new BlockPos(MathHelper.floor(posX), MathHelper.floor(posY) - 1, MathHelper.floor(posZ))).getBlock().slipperiness
               * 0.91F;
         }

         double d5 = motionX;
         double d6 = motionY;
         double d7 = motionZ;
         double d8 = motionX;
         double d9 = motionZ;
         boolean isSneaking = player.isSneaking();
         if (player.onGround && isSneaking) {
            double d10 = 0.05;

            while (d5 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d5, -1.0, 0.0)).isEmpty()) {
               if (d5 < d10 && d5 >= -d10) {
                  d5 = 0.0;
               } else if (d5 > 0.0) {
                  d5 -= d10;
               } else {
                  d5 += d10;
               }

               d8 = d5;
            }

            for (; d7 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(0.0, -1.0, d7)).isEmpty(); d9 = d7) {
               if (d7 < d10 && d7 >= -d10) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d10;
               } else {
                  d7 += d10;
               }
            }

            for (; d5 != 0.0 && d7 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d5, -1.0, d7)).isEmpty(); d9 = d7) {
               if (d5 < d10 && d5 >= -d10) {
                  d5 = 0.0;
               } else if (d5 > 0.0) {
                  d5 -= d10;
               } else {
                  d5 += d10;
               }

               d8 = d5;
               if (d7 < d10 && d7 >= -d10) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d10;
               } else {
                  d7 += d10;
               }
            }
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(player, box.expanded(d5, motionY, d7));
         Box box3 = box;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d6 = box4.intersectY(box, d6);
         }

         box = box.moved(0.0, d6, 0.0);
         boolean flag2 = onGround || motionY != d6 && motionY < 0.0;

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d5 = box5.intersectX(box, d5);
         }

         box = box.moved(d5, 0.0, 0.0);

         for (Box box6 : (Iterable<Box>)(Iterable)list) {
            d7 = box6.intersectZ(box, d7);
         }

         box = box.moved(0.0, 0.0, d7);
         EventStep event3 = StepListener.onStep(player.stepHeight, StateTypes.PRE);
         if (event3.getStepHeight() > 0.0F && flag2 && (d8 != d5 || d9 != d7)) {
            double d11 = d5;
            double d12 = d6;
            double d13 = d7;
            Box box7 = box;
            d6 = event3.getStepHeight();
            List list2 = mc.world.getCollidingBoundingBoxesCapped(player, box3.expanded(d8, d6, d9));
            Box box8 = box3.expanded(d8, 0.0, d9);
            double d14 = d6;

            for (Box box9 : (Iterable<Box>)(Iterable)list2) {
               d14 = box9.intersectY(box8, d14);
            }

            Box box10 = box3.moved(0.0, d14, 0.0);
            double d15 = d8;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d15 = box11.intersectX(box10, d15);
            }

            box10 = box10.moved(d15, 0.0, 0.0);
            double d16 = d9;

            for (Box box12 : (Iterable<Box>)(Iterable)list2) {
               d16 = box12.intersectZ(box10, d16);
            }

            box10 = box10.moved(0.0, 0.0, d16);
            Box box13 = box3;
            double d17 = d6;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d17 = box14.intersectY(box13, d17);
            }

            box13 = box13.moved(0.0, d17, 0.0);
            double d18 = d8;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d18 = box15.intersectX(box13, d18);
            }

            box13 = box13.moved(d18, 0.0, 0.0);
            double d19 = d9;

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d19 = box16.intersectZ(box13, d19);
            }

            box13 = box13.moved(0.0, 0.0, d19);
            if (d15 * d15 + d16 * d16 > d18 * d18 + d19 * d19) {
               d5 = d15;
               d7 = d16;
               d6 = -d14;
               box = box10;
            } else {
               d5 = d18;
               d7 = d19;
               d6 = -d17;
               box = box13;
            }

            for (Box box17 : (Iterable<Box>)(Iterable)list2) {
               d6 = box17.intersectY(box, d6);
            }

            box = box.moved(0.0, d6, 0.0);
            if (d11 * d11 + d13 * d13 >= d5 * d5 + d7 * d7) {
               d5 = d11;
               d6 = d12;
               d7 = d13;
               box = box7;
            }
         }

         posX = (box.minX + box.maxX) / 2.0;
         posY = box.minY;
         posZ = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d8 != d5 || d9 != d7;
         isCollidedVertically = motionY != d6;
         onGround = isCollidedVertically && motionY < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var114 = false;
         }

         int n3 = MathHelper.floor(posX);
         int n4 = MathHelper.floor(posY - 0.2F);
         int n5 = MathHelper.floor(posZ);
         BlockPos pos = new BlockPos(n3, n4, n5);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d8 != d5) {
            motionX = 0.0;
         }

         if (d9 != d7) {
            motionZ = 0.0;
         }

         if (motionY != d6) {
            if (block instanceof SlimeBlock) {
               if (player.isSneaking()) {
                  motionY = 0.0;
               } else if (motionY < 0.0) {
                  motionY = -motionY;
               }
            } else {
               motionY = 0.0;
            }
         }

         if (player.entityWorld.isClient
            && (
               !player.entityWorld.isChunkLoaded(new BlockPos((int)posX, 0, (int)posZ))
                  || !player.entityWorld.getChunk(new BlockPos((int)posX, 0, (int)posZ)).isLoaded()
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
         motionX *= f3;
         motionZ *= f3;
      }

      return new double[]{posX, posY, posZ, prevPosX, prevPosY, prevPosZ, motionX, motionY, motionZ, onGround ? 1.0 : 0.0, isCollidedHorizontally ? 1.0 : 0.0};
   }

   public static void damageSelfPacket() {
      for (int i = 0; i < 51; i++) {
         mc.getNetworkHandler().addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y + 0.06, mc.player.z, false));
         mc.getNetworkHandler().addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y, mc.player.z, false));
      }

      mc.getNetworkHandler().addToSendQueueUnchecked(new Position(mc.player.x, mc.player.y, mc.player.z, false));
      mc.getNetworkHandler().addToSendQueueUnchecked(new PlayerMoveC2SPacket(true));
   }

   public static ArrayList predictEntityTrajectory(LivingEntity entity, int n) {
      ArrayList list = new ArrayList();
      double d = entity.x - entity.prevX;
      double d2 = entity.z - entity.prevZ;
      double d3 = entity.y - entity.prevY;
      Box entityBoundingBox = entity.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean onGround = entity.onGround;
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      double newPosX = entity.lerpX;
      double newPosY = entity.lerpY;
      double newPosZ = entity.lerpZ;
      if (entity instanceof RemoteClientPlayerEntity) {
         RemoteClientPlayerEntity entityOtherPlayerMP = (RemoteClientPlayerEntity)entity;
         newPosX = entityOtherPlayerMP.lerpX;
         newPosY = entityOtherPlayerMP.lerpY;
         newPosZ = entityOtherPlayerMP.lerpZ;
      }

      for (int i = 0; i <= n; i++) {
         d = entity.x - entity.prevX;
         d2 = entity.z - entity.prevZ;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof PlayerEntity
               && ((PlayerEntity)entity).getItemInHand() != null
               && ((PlayerEntity)entity).getItemInHand().getItem() instanceof BlockItem
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         if (d > 10.0 || d5 > 10.0 || d2 > 10.0) {
            return list;
         }

         List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box.expanded(d, d5, d2));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list2) {
            d5 = box3.intersectY(box, d5);
         }

         box = box.moved(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list2) {
            d4 = box4.intersectX(box, d4);
         }

         box = box.moved(d4, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list2) {
            d6 = box5.intersectZ(box, d6);
         }

         box = box.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            Box box6 = box;
            d5 = entity.stepHeight;
            List list3 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d, d5, d2));
            Box box7 = box2.expanded(d, 0.0, d2);
            double d11 = d5;

            for (Box box8 : (Iterable<Box>)(Iterable)list3) {
               d11 = box8.intersectY(box7, d11);
            }

            Box box9 = box2.moved(0.0, d11, 0.0);
            double d12 = d;

            for (Box box10 : (Iterable<Box>)(Iterable)list3) {
               d12 = box10.intersectX(box9, d12);
            }

            box9 = box9.moved(d12, 0.0, 0.0);
            double d13 = d2;

            for (Box box11 : (Iterable<Box>)(Iterable)list3) {
               d13 = box11.intersectZ(box9, d13);
            }

            box9 = box9.moved(0.0, 0.0, d13);
            Box box12 = box2;
            double d14 = d5;

            for (Box box13 : (Iterable<Box>)(Iterable)list3) {
               d14 = box13.intersectY(box12, d14);
            }

            box12 = box12.moved(0.0, d14, 0.0);
            double d15 = d;

            for (Box box14 : (Iterable<Box>)(Iterable)list3) {
               d15 = box14.intersectX(box12, d15);
            }

            box12 = box12.moved(d15, 0.0, 0.0);
            double d16 = d2;

            for (Box box15 : (Iterable<Box>)(Iterable)list3) {
               d16 = box15.intersectZ(box12, d16);
            }

            box12 = box12.moved(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list3) {
               d5 = box16.intersectY(box, d5);
            }

            box = box.moved(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         newPosX = (box.minX + box.maxX) / 2.0;
         newPosY = box.minY;
         newPosZ = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var79 = false;
         }

         int n2 = MathHelper.floor(newPosX);
         int n3 = MathHelper.floor(newPosY - 0.2F);
         int n4 = MathHelper.floor(newPosZ);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.world.isClient
            && (
               !mc.world.isChunkLoaded(new BlockPos((int)newPosX, 0, (int)newPosZ))
                  || !mc.world.getChunk(new BlockPos((int)newPosX, 0, (int)newPosZ)).isLoaded()
            )) {
            if (newPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
         list.add(new Vec3d(newPosX, newPosY, newPosZ));
      }

      return list;
   }

   public static double[] predictPlayerPosition(int n, LocalClientPlayerEntity player, float f) {
      double posX = player.x;
      double posY = player.y;
      double posZ = player.z;
      EventMoveInput event = new EventMoveInput(
         mc.player.input.movementSideways, mc.player.input.movementForward, mc.player.input.jumping, mc.player.input.sneaking, MoveInputStage.PRE
      );
      return predictPlayerPosition(n, player, posX, posY, posZ, f, event, false);
   }

   public static ArrayList predictPlayerTrajectory(int n, LocalClientPlayerEntity player, double d, double d2, double d3, EventMoveInput event) {
      return predictPlayerTrajectory(n, player, d, d2, d3, player.velocityY, event);
   }

   public static double[] capturePlayerState() {
      return new double[]{
         mc.player.x,
         mc.player.y,
         mc.player.z,
         mc.player.lastX,
         mc.player.lastY,
         mc.player.lastZ,
         mc.player.velocityX,
         mc.player.velocityY,
         mc.player.velocityZ,
         mc.player.onGround ? 1.0 : 0.0,
         mc.player.collidingHorizontally ? 1.0 : 0.0,
         mc.player.fallDistance
      };
   }

   public static Vec3d predictNextTickWithAttack(boolean flag, Entity entity, double d, float f) {
      return predictNextTickWithAttack(flag, entity, d, f, mc.player.isSprinting());
   }

   public static double[] predictEntityFromServerMotion(LivingEntity entity, int n) {
      double d = entity.x - entity.prevX;
      double d2 = entity.z - entity.prevZ;
      double d3 = entity.y - entity.prevY;
      Box entityBoundingBox = entity.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean onGround = entity.onGround;
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      double newPosX = entity.lerpX;
      double newPosY = entity.lerpY;
      double newPosZ = entity.lerpZ;
      if (entity instanceof RemoteClientPlayerEntity) {
         RemoteClientPlayerEntity entityOtherPlayerMP = (RemoteClientPlayerEntity)entity;
         newPosX = entityOtherPlayerMP.lerpX;
         newPosY = entityOtherPlayerMP.lerpY;
         newPosZ = entityOtherPlayerMP.lerpZ;
         float f = entityOtherPlayerMP.width / 2.0F;
         box = new Box(newPosX - f, newPosY, newPosZ - f, newPosX + f, newPosY + entityOtherPlayerMP.height, newPosZ + f);
      }

      for (int i = 0; i <= n; i++) {
         d = entity.interpolatedServerPos.x - entity.prevInterpolatedServerPos.x;
         d2 = entity.interpolatedServerPos.z - entity.prevInterpolatedServerPos.z;
         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof PlayerEntity
               && ((PlayerEntity)entity).getItemInHand() != null
               && ((PlayerEntity)entity).getItemInHand().getItem() instanceof BlockItem
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         if (d > 10.0 || d5 > 10.0 || d2 > 10.0) {
            return new double[]{newPosX, newPosY, newPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
         }

         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box.expanded(d, d5, d2));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list) {
            d5 = box3.intersectY(box, d5);
         }

         box = box.moved(0.0, d5, 0.0);
         boolean flag = onGround || d7 != d5 && d7 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d4 = box4.intersectX(box, d4);
         }

         box = box.moved(d4, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d6 = box5.intersectZ(box, d6);
         }

         box = box.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            Box box6 = box;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d, d5, d2));
            Box box7 = box2.expanded(d, 0.0, d2);
            double d11 = d5;

            for (Box box8 : (Iterable<Box>)(Iterable)list2) {
               d11 = box8.intersectY(box7, d11);
            }

            Box box9 = box2.moved(0.0, d11, 0.0);
            double d12 = d;

            for (Box box10 : (Iterable<Box>)(Iterable)list2) {
               d12 = box10.intersectX(box9, d12);
            }

            box9 = box9.moved(d12, 0.0, 0.0);
            double d13 = d2;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d13 = box11.intersectZ(box9, d13);
            }

            box9 = box9.moved(0.0, 0.0, d13);
            Box box12 = box2;
            double d14 = d5;

            for (Box box13 : (Iterable<Box>)(Iterable)list2) {
               d14 = box13.intersectY(box12, d14);
            }

            box12 = box12.moved(0.0, d14, 0.0);
            double d15 = d;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d15 = box14.intersectX(box12, d15);
            }

            box12 = box12.moved(d15, 0.0, 0.0);
            double d16 = d2;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d16 = box15.intersectZ(box12, d16);
            }

            box12 = box12.moved(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d5 = box16.intersectY(box, d5);
            }

            box = box.moved(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         newPosX = (box.minX + box.maxX) / 2.0;
         newPosY = box.minY;
         newPosZ = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         onGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var69 = false;
         }

         int n2 = MathHelper.floor(newPosX);
         int n3 = MathHelper.floor(newPosY - 0.2F);
         int n4 = MathHelper.floor(newPosZ);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.world.isClient
            && (
               !mc.world.isChunkLoaded(new BlockPos((int)newPosX, 0, (int)newPosZ))
                  || !mc.world.getChunk(new BlockPos((int)newPosX, 0, (int)newPosZ)).isLoaded()
            )) {
            if (newPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
      }

      return new double[]{newPosX, newPosY, newPosZ, d, d3, d2, onGround ? 1.0 : 0.0};
   }

   public static ArrayList predictPlayerTrajectory(int n, LocalClientPlayerEntity player, double d, double d2, double d3, double d4, EventMoveInput event) {
      ArrayList list = new ArrayList();
      double motionX = player.velocityX;
      double motionZ = player.velocityZ;
      boolean isJump = event.isJump();
      double prevPosX = player.lastX;
      double prevPosY = player.lastY;
      double prevPosZ = player.lastZ;
      int jumpTicks = player.getJumpTicks();
      boolean onGround = player.onGround;
      float moveStrafe = event.getMoveStrafe();
      float moveForward = event.getMoveForward();
      Box entityBoundingBox = player.getShape();
      Box box = new Box(
         entityBoundingBox.minX, entityBoundingBox.minY, entityBoundingBox.minZ, entityBoundingBox.maxX, entityBoundingBox.maxY, entityBoundingBox.maxZ
      );
      boolean isCollidedHorizontally = player.collidingHorizontally;
      boolean isCollidedVertically = player.collidingVertically;
      boolean isSprinting = player.isSprinting();
      float fallDistance = player.fallDistance;

      for (int i = 0; i <= n; i++) {
         moveStrafe = event.getMoveStrafe();
         moveForward = event.getMoveForward();
         EventSlowDown event2 = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.hasItemInUse() && !player.isRiding()) {
            moveStrafe *= event2.getStrafeMultiplier();
            moveForward *= event2.getForwardMultiplier();
         }

         if (jumpTicks > 0) {
            jumpTicks--;
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(motionX) < motionZeroThreshold) {
            motionX = 0.0;
         }

         if (Math.abs(d4) < motionZeroThreshold) {
            d4 = 0.0;
         }

         if (Math.abs(motionZ) < motionZeroThreshold) {
            motionZ = 0.0;
         }

         if (isJump) {
            if (onGround && jumpTicks == 0) {
               d4 = player.getJumpStrength();
               if (player.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
                  d4 += (player.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
               }

               if (isSprinting) {
                  float f = player.yaw * (float) (Math.PI / 180.0);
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
            f2 = player.entityWorld.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = player.getSpeed() * f3;
         } else {
            f4 = player.speedInAir;
         }

         EventMove event3 = MoveListener.onMove(player.yaw, moveForward, moveStrafe, f4, MoveEventType.MOVE_FLYING);
         float f5 = moveStrafe * moveStrafe + moveForward * moveForward;
         if (f5 >= 1.0E-4F) {
            f5 = MathHelper.sqrt(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveStrafe *= f5;
            moveForward *= f5;
            float f6 = MathHelper.sin(event3.getYaw() * (float) Math.PI / 180.0F);
            float f7 = MathHelper.cos(event3.getYaw() * (float) Math.PI / 180.0F);
            motionX += moveStrafe * f7 - moveForward * f6;
            motionZ += moveForward * f7 + moveStrafe * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.world.getBlockState(new BlockPos(MathHelper.floor(d), MathHelper.floor(d2) - 1, MathHelper.floor(d3))).getBlock().slipperiness * 0.91F;
         }

         double d5 = motionX;
         double d6 = d4;
         double d7 = motionZ;
         double d8 = motionX;
         double d9 = motionZ;
         boolean isSneaking = player.isSneaking();
         if (onGround && isSneaking) {
            double d10 = 0.05;

            while (d5 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d5, -1.0, 0.0)).isEmpty()) {
               if (d5 < d10 && d5 >= -d10) {
                  d5 = 0.0;
               } else if (d5 > 0.0) {
                  d5 -= d10;
               } else {
                  d5 += d10;
               }

               d8 = d5;
            }

            for (; d7 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(0.0, -1.0, d7)).isEmpty(); d9 = d7) {
               if (d7 < d10 && d7 >= -d10) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d10;
               } else {
                  d7 += d10;
               }
            }

            for (; d5 != 0.0 && d7 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d5, -1.0, d7)).isEmpty(); d9 = d7) {
               if (d5 < d10 && d5 >= -d10) {
                  d5 = 0.0;
               } else if (d5 > 0.0) {
                  d5 -= d10;
               } else {
                  d5 += d10;
               }

               d8 = d5;
               if (d7 < d10 && d7 >= -d10) {
                  d7 = 0.0;
               } else if (d7 > 0.0) {
                  d7 -= d10;
               } else {
                  d7 += d10;
               }
            }
         }

         List list2 = mc.world.getCollidingBoundingBoxesCapped(player, box.expanded(d5, d4, d7));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list2) {
            d6 = box3.intersectY(box, d6);
         }

         box = box.moved(0.0, d6, 0.0);
         boolean flag2 = onGround || d4 != d6 && d4 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list2) {
            d5 = box4.intersectX(box, d5);
         }

         box = box.moved(d5, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list2) {
            d7 = box5.intersectZ(box, d7);
         }

         box = box.moved(0.0, 0.0, d7);
         EventStep event4 = StepListener.onStep(player.stepHeight, StateTypes.PRE);
         if (event4.getStepHeight() > 0.0F && flag2 && (d8 != d5 || d9 != d7)) {
            double d11 = d5;
            double d12 = d6;
            double d13 = d7;
            Box box6 = box;
            d6 = event4.getStepHeight();
            List list3 = mc.world.getCollidingBoundingBoxesCapped(player, box2.expanded(d8, d6, d9));
            Box box7 = box2.expanded(d8, 0.0, d9);
            double d14 = d6;

            for (Box box8 : (Iterable<Box>)(Iterable)list3) {
               d14 = box8.intersectY(box7, d14);
            }

            Box box9 = box2.moved(0.0, d14, 0.0);
            double d15 = d8;

            for (Box box10 : (Iterable<Box>)(Iterable)list3) {
               d15 = box10.intersectX(box9, d15);
            }

            box9 = box9.moved(d15, 0.0, 0.0);
            double d16 = d9;

            for (Box box11 : (Iterable<Box>)(Iterable)list3) {
               d16 = box11.intersectZ(box9, d16);
            }

            box9 = box9.moved(0.0, 0.0, d16);
            Box box12 = box2;
            double d17 = d6;

            for (Box box13 : (Iterable<Box>)(Iterable)list3) {
               d17 = box13.intersectY(box12, d17);
            }

            box12 = box12.moved(0.0, d17, 0.0);
            double d18 = d8;

            for (Box box14 : (Iterable<Box>)(Iterable)list3) {
               d18 = box14.intersectX(box12, d18);
            }

            box12 = box12.moved(d18, 0.0, 0.0);
            double d19 = d9;

            for (Box box15 : (Iterable<Box>)(Iterable)list3) {
               d19 = box15.intersectZ(box12, d19);
            }

            box12 = box12.moved(0.0, 0.0, d19);
            if (d15 * d15 + d16 * d16 > d18 * d18 + d19 * d19) {
               d5 = d15;
               d7 = d16;
               d6 = -d14;
               box = box9;
            } else {
               d5 = d18;
               d7 = d19;
               d6 = -d17;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list3) {
               d6 = box16.intersectY(box, d6);
            }

            box = box.moved(0.0, d6, 0.0);
            if (d11 * d11 + d13 * d13 >= d5 * d5 + d7 * d7) {
               d5 = d11;
               d6 = d12;
               d7 = d13;
               box = box6;
            }
         }

         d = (box.minX + box.maxX) / 2.0;
         d2 = box.minY;
         d3 = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d8 != d5 || d9 != d7;
         isCollidedVertically = d4 != d6;
         onGround = isCollidedVertically && d4 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var107 = false;
         }

         int n2 = MathHelper.floor(d);
         int n3 = MathHelper.floor(d2 - 0.2F);
         int n4 = MathHelper.floor(d3);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (onGround) {
            if (fallDistance > 0.0F) {
               fallDistance = 0.0F;
            }
         } else if (d6 < 0.0) {
            fallDistance = (float)(fallDistance - d6);
         }

         if (d8 != d5) {
            motionX = 0.0;
         }

         if (d9 != d7) {
            motionZ = 0.0;
         }

         if (d4 != d6) {
            if (block instanceof SlimeBlock) {
               if (player.isSneaking()) {
                  d4 = 0.0;
               } else if (d4 < 0.0) {
                  d4 = -d4;
               }
            } else {
               d4 = 0.0;
            }
         }

         if (player.entityWorld.isClient
            && (
               !player.entityWorld.isChunkLoaded(new BlockPos((int)d, 0, (int)d3)) || !player.entityWorld.getChunk(new BlockPos((int)d, 0, (int)d3)).isLoaded()
            )) {
            if (d2 > 0.0) {
               d4 = -0.1;
            } else {
               d4 = 0.0;
            }
         } else {
            d4 -= 0.08;
         }

         d4 *= 0.98F;
         motionX *= f2;
         motionZ *= f2;
         list.add(new Vec3d(d, d2, d3));
      }

      return list;
   }

   public static float getPlayerHealthByMode(StringValue booleansSetting, PlayerEntity player) {
      if (mc.world == null) {
         return 0.0F;
      } else if (booleansSetting.getSelectedValue().equals("Entity")) {
         return player.getCurrentHealth();
      } else {
         Scoreboard scoreboard = mc.world.getScoreboard();
         if (scoreboard == null) {
            return 0.0F;
         } else if (booleansSetting.getSelectedValue().equals("TabList")) {
            ScoreboardObjective objectiveInDisplaySlot = scoreboard.getDisplayObjective(0);
            return objectiveInDisplaySlot == null ? 0.0F : scoreboard.getScore(player.getGameProfile().getName(), objectiveInDisplaySlot).get();
         } else {
            ScoreboardObjective objectiveInDisplaySlot2 = scoreboard.getDisplayObjective(2);
            return objectiveInDisplaySlot2 == null ? 0.0F : scoreboard.getScore(player.getGameProfile().getName(), objectiveInDisplaySlot2).get();
         }
      }
   }

   public static void restorePlayerState(double[] doubles) {
      mc.player.setPosition(doubles[0], doubles[1], doubles[2]);
      mc.player.lastX = doubles[3];
      mc.player.lastY = doubles[4];
      mc.player.lastZ = doubles[5];
      mc.player.velocityX = doubles[6];
      mc.player.velocityY = doubles[7];
      mc.player.velocityZ = doubles[8];
      mc.player.onGround = doubles[9] == 1.0;
      mc.player.collidingHorizontally = doubles[10] == 1.0;
      mc.player.fallDistance = (float)doubles[11];
   }

   public static double[] predictPlayerPosition(int n, LocalClientPlayerEntity player, double d, double d2, double d3, float f, EventMoveInput event) {
      return predictPlayerPosition(n, player, d, d2, d3, f, event, false);
   }

   public static double[] getInterpolatedEntityPosition(LivingEntity entity) {
      double posX = entity.x;
      double posY = entity.y;
      double posZ = entity.z;
      if (entity instanceof RemoteClientPlayerEntity) {
         RemoteClientPlayerEntity entityOtherPlayerMP = (RemoteClientPlayerEntity)entity;
         if (entityOtherPlayerMP.lerpSteps > 0) {
            posX = entityOtherPlayerMP.x + (entityOtherPlayerMP.lerpX - entityOtherPlayerMP.x) / entityOtherPlayerMP.lerpSteps;
            posY = entityOtherPlayerMP.y + (entityOtherPlayerMP.lerpY - entityOtherPlayerMP.y) / entityOtherPlayerMP.lerpSteps;
            posZ = entityOtherPlayerMP.z + (entityOtherPlayerMP.lerpZ - entityOtherPlayerMP.z) / entityOtherPlayerMP.lerpSteps;
         }
      } else if (entity.lerpSteps > 0) {
         posX = entity.x + (entity.lerpX - entity.x) / entity.lerpSteps;
         posY = entity.y + (entity.lerpY - entity.y) / entity.lerpSteps;
         posZ = entity.z + (entity.lerpZ - entity.z) / entity.lerpSteps;
      }

      return new double[]{posX, posY, posZ};
   }

   public static double[] predictTargetPhysicsPosition(LivingEntity entity, int n) {
      double d = MathHelper.clamp(entity.realPosX - entity.predictedPosX, -20.0, 20.0);
      double d2 = MathHelper.clamp(entity.realPosY - entity.predictedPosY, -20.0, 20.0);
      double d3 = MathHelper.clamp(entity.realPosZ - entity.predictedPosZ, -20.0, 20.0);
      double realPosX = entity.realPosX;
      double realPosY = entity.realPosY;
      double realPosZ = entity.realPosZ;
      double predictedPosX = entity.predictedPosX;
      double predictedPosY = entity.predictedPosY;
      double predictedPosZ = entity.predictedPosZ;
      float f = entity.width / 2.0F;
      Box box = new Box(realPosX - f, realPosY, realPosZ - f, realPosX + f, realPosY + entity.height, realPosZ + f);
      boolean isLikelyOnGround = PlayerInputPredictor.isLikelyOnGround(entity);
      boolean isCollidedHorizontally = entity.collidingHorizontally;
      boolean isCollidedVertically = entity.collidingVertically;
      Vec3d vec = null;
      boolean flag = !isLikelyOnGround;
      if (entity instanceof ClientPlayerEntity) {
         vec = new Vec3d(0.0, 0.0, 1.0);
         d *= 0.91F;
         d2 *= 0.91F;
      }

      for (int i = 0; i <= n; i++) {
         predictedPosX = realPosX;
         predictedPosY = realPosY;
         predictedPosZ = realPosZ;
         float f2 = 0.91F;
         if (entity instanceof ClientPlayerEntity && vec != null) {
            ClientPlayerEntity clientPlayer = (ClientPlayerEntity)entity;
            float zCoord = (float)vec.z;
            float xCoord = (float)vec.x;
            if (clientPlayer.hasItemInUse() && !clientPlayer.isRiding()) {
               xCoord *= 0.2F;
               zCoord *= 0.2F;
            }

            double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
            if (Math.abs(d) < motionZeroThreshold) {
               d = 0.0;
            }

            if (Math.abs(d3) < motionZeroThreshold) {
               d3 = 0.0;
            }

            if (Math.abs(d2) < motionZeroThreshold) {
               d2 = 0.0;
            }

            if (flag && isLikelyOnGround) {
               d3 = clientPlayer.getJumpStrength();
               if (clientPlayer.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
                  d3 += (clientPlayer.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
               }

               float f3 = clientPlayer.headYaw * (float) (Math.PI / 180.0);
               d -= MathHelper.sin(f3) * 0.2F;
               d2 += MathHelper.cos(f3) * 0.2F;
            }

            xCoord *= 0.98F;
            zCoord *= 0.98F;
            if (isLikelyOnGround) {
               f2 = clientPlayer.entityWorld
                     .getBlockState(new BlockPos(MathHelper.floor(realPosX), MathHelper.floor(realPosY) - 1, MathHelper.floor(realPosZ)))
                     .getBlock()
                     .slipperiness
                  * 0.91F;
            }

            float f4 = 0.16277136F / (f2 * f2 * f2);
            float f5;
            if (isLikelyOnGround) {
               f5 = 0.13000001F * f4;
            } else {
               f5 = clientPlayer.speedInAir;
            }

            float f6 = xCoord * xCoord + zCoord * zCoord;
            if (f6 >= 1.0E-4F) {
               f6 = MathHelper.sqrt(f6);
               if (f6 < 1.0F) {
                  f6 = 1.0F;
               }

               f6 = f5 / f6;
               xCoord *= f6;
               zCoord *= f6;
               float f7 = MathHelper.sin(clientPlayer.yaw * (float) Math.PI / 180.0F);
               float f8 = MathHelper.cos(clientPlayer.yaw * (float) Math.PI / 180.0F);
               d += xCoord * f8 - zCoord * f7;
               d2 += zCoord * f8 + xCoord * f7;
            }

            f2 = 0.91F;
            if (isLikelyOnGround) {
               f2 = mc.world.getBlockState(new BlockPos(MathHelper.floor(realPosX), MathHelper.floor(realPosY) - 1, MathHelper.floor(realPosZ))).getBlock().slipperiness
                  * 0.91F;
            }
         } else {
            d = entity.realPosX - entity.predictedPosX;
            d2 = entity.realPosY - entity.predictedPosY;
         }

         double d4 = d;
         double d5 = entity.rotationPitchHead < 75.0F
               && entity instanceof PlayerEntity
               && ((PlayerEntity)entity).getItemInHand() != null
               && ((PlayerEntity)entity).getItemInHand().getItem() instanceof BlockItem
            ? 0.0
            : d3;
         double d6 = d2;
         double d7 = d5;
         List list = mc.world.getCollidingBoundingBoxesCapped(entity, box.expanded(d, d5, d2));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list) {
            d5 = box3.intersectY(box, d5);
         }

         box = box.moved(0.0, d5, 0.0);
         boolean flag2 = isLikelyOnGround || d7 != d5 && d7 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list) {
            d4 = box4.intersectX(box, d4);
         }

         box = box.moved(d4, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list) {
            d6 = box5.intersectZ(box, d6);
         }

         box = box.moved(0.0, 0.0, d6);
         if (entity.stepHeight > 0.0F && flag2 && (d != d4 || d2 != d6)) {
            double d8 = d4;
            double d9 = d5;
            double d10 = d6;
            Box box6 = box;
            d5 = entity.stepHeight;
            List list2 = mc.world.getCollidingBoundingBoxesCapped(entity, box2.expanded(d, d5, d2));
            Box box7 = box2.expanded(d, 0.0, d2);
            double d11 = d5;

            for (Box box8 : (Iterable<Box>)(Iterable)list2) {
               d11 = box8.intersectY(box7, d11);
            }

            Box box9 = box2.moved(0.0, d11, 0.0);
            double d12 = d;

            for (Box box10 : (Iterable<Box>)(Iterable)list2) {
               d12 = box10.intersectX(box9, d12);
            }

            box9 = box9.moved(d12, 0.0, 0.0);
            double d13 = d2;

            for (Box box11 : (Iterable<Box>)(Iterable)list2) {
               d13 = box11.intersectZ(box9, d13);
            }

            box9 = box9.moved(0.0, 0.0, d13);
            Box box12 = box2;
            double d14 = d5;

            for (Box box13 : (Iterable<Box>)(Iterable)list2) {
               d14 = box13.intersectY(box12, d14);
            }

            box12 = box12.moved(0.0, d14, 0.0);
            double d15 = d;

            for (Box box14 : (Iterable<Box>)(Iterable)list2) {
               d15 = box14.intersectX(box12, d15);
            }

            box12 = box12.moved(d15, 0.0, 0.0);
            double d16 = d2;

            for (Box box15 : (Iterable<Box>)(Iterable)list2) {
               d16 = box15.intersectZ(box12, d16);
            }

            box12 = box12.moved(0.0, 0.0, d16);
            if (d12 * d12 + d13 * d13 > d15 * d15 + d16 * d16) {
               d4 = d12;
               d6 = d13;
               d5 = -d11;
               box = box9;
            } else {
               d4 = d15;
               d6 = d16;
               d5 = -d14;
               box = box12;
            }

            for (Box box16 : (Iterable<Box>)(Iterable)list2) {
               d5 = box16.intersectY(box, d5);
            }

            box = box.moved(0.0, d5, 0.0);
            if (d8 * d8 + d10 * d10 >= d4 * d4 + d6 * d6) {
               d4 = d8;
               d5 = d9;
               d6 = d10;
               box = box6;
            }
         }

         realPosX = (box.minX + box.maxX) / 2.0;
         realPosY = box.minY;
         realPosZ = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d != d4 || d2 != d6;
         isCollidedVertically = d7 != d5;
         isLikelyOnGround = isCollidedVertically && d7 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var88 = false;
         }

         int n2 = MathHelper.floor(realPosX);
         int n3 = MathHelper.floor(realPosY - 0.2F);
         int n4 = MathHelper.floor(realPosZ);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (d != d4) {
            d = 0.0;
         }

         if (d2 != d6) {
            d2 = 0.0;
         }

         if (d7 != d5) {
            if (block instanceof SlimeBlock) {
               if (entity.isSneaking()) {
                  d3 = 0.0;
               } else if (d3 < 0.0) {
                  d3 = -d3;
               }
            } else {
               d3 = 0.0;
            }
         }

         if (mc.world.isClient
            && (
               !mc.world.isChunkLoaded(new BlockPos((int)realPosX, 0, (int)realPosZ))
                  || !mc.world.getChunk(new BlockPos((int)realPosX, 0, (int)realPosZ)).isLoaded()
            )) {
            if (realPosY > 0.0) {
               d3 = -0.1;
            } else {
               d3 = 0.0;
            }
         } else {
            d3 -= 0.08;
         }

         d3 *= 0.98F;
         if (entity instanceof ClientPlayerEntity && vec != null) {
            d *= f2;
            d2 *= f2;
         }
      }

      return new double[]{realPosX, realPosY, realPosZ, predictedPosX, predictedPosY, predictedPosZ, d, d3, d2, isLikelyOnGround ? 1.0 : 0.0};
   }

   public static ArrayList simulatePlayerSnapshotsHistory(
      LocalClientPlayerEntity player, ArrayList list, PlayerTickSnapshot playerTickSnapshot, int n, boolean flag
   ) {
      PlayerTickSnapshot playerTickSnapshot2 = playerTickSnapshot;
      double xCoord = playerTickSnapshot.position.x;
      double yCoord = playerTickSnapshot.position.y;
      double zCoord = playerTickSnapshot.position.z;
      double xCoord2 = playerTickSnapshot.motion.x;
      double yCoord2 = playerTickSnapshot.motion.y;
      double zCoord2 = playerTickSnapshot.motion.z;
      boolean jumping = playerTickSnapshot.jumping;
      double prevPosX = player.lastX;
      double prevPosY = player.lastY;
      double prevPosZ = player.lastZ;
      boolean onGround = playerTickSnapshot.onGround;
      float moveForward = playerTickSnapshot.moveForward;
      float moveStrafe = playerTickSnapshot.moveStrafe;
      Box boundingBox = playerTickSnapshot.boundingBox;
      Box box = new Box(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ);
      boolean isCollidedHorizontally = player.collidingHorizontally;
      boolean isCollidedVertically = player.collidingVertically;
      boolean sprinting = playerTickSnapshot.sprinting;
      float fallDistance = player.fallDistance;
      ArrayList list2 = new ArrayList();

      for (int i = 0; i <= n; i++) {
         if (!list.isEmpty()) {
            playerTickSnapshot2 = (PlayerTickSnapshot)list.get(Math.min(list.size() - 1, i));
         }

         prevPosX = xCoord;
         prevPosY = yCoord;
         prevPosZ = zCoord;
         moveForward = playerTickSnapshot2.moveForward;
         moveStrafe = playerTickSnapshot2.moveStrafe;
         sprinting = playerTickSnapshot2.sprinting;
         jumping = playerTickSnapshot2.jumping;
         boolean sneaking = playerTickSnapshot2.sneaking;
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.hasItemInUse() && !player.isRiding()) {
            moveForward *= event.getStrafeMultiplier();
            moveStrafe *= event.getForwardMultiplier();
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(xCoord2) < motionZeroThreshold) {
            xCoord2 = 0.0;
         }

         if (Math.abs(yCoord2) < motionZeroThreshold) {
            yCoord2 = 0.0;
         }

         if (Math.abs(zCoord2) < motionZeroThreshold) {
            zCoord2 = 0.0;
         }

         if (jumping && onGround) {
            yCoord2 = player.getJumpStrength();
            if (player.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
               yCoord2 += (player.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
            }

            if (sprinting) {
               float f = playerTickSnapshot2.yaw * (float) (Math.PI / 180.0);
               xCoord2 -= MathHelper.sin(f) * 0.2F;
               zCoord2 += MathHelper.cos(f) * 0.2F;
            }
         }

         moveForward *= 0.98F;
         moveStrafe *= 0.98F;
         float f2 = 0.91F;
         if (onGround) {
            f2 = player.entityWorld.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = playerTickSnapshot2.aiMoveSpeed * f3;
         } else {
            f4 = player.getSpeedInAir();
            if (sprinting) {
               f4 = (float)(f4 + player.getSpeedInAir() * 0.3);
            }
         }

         float f5 = moveForward * moveForward + moveStrafe * moveStrafe;
         if (f5 >= 1.0E-4F) {
            f5 = MathHelper.sqrt(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveForward *= f5;
            moveStrafe *= f5;
            float f6 = MathHelper.sin(playerTickSnapshot2.yaw * (float) Math.PI / 180.0F);
            float f7 = MathHelper.cos(playerTickSnapshot2.yaw * (float) Math.PI / 180.0F);
            xCoord2 += moveForward * f7 - moveStrafe * f6;
            zCoord2 += moveStrafe * f7 + moveForward * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.world.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         double d = xCoord2;
         double d2 = yCoord2;
         double d3 = zCoord2;
         double d4 = xCoord2;
         double d5 = zCoord2;
         boolean flag2 = sneaking && !flag;
         if (onGround && flag2) {
            double d6 = 0.05;

            while (d != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d, -1.0, 0.0)).isEmpty()) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }

               d4 = d;
            }

            for (; d3 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(0.0, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }

            for (; d != 0.0 && d3 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d, -1.0, d3)).isEmpty(); d5 = d3) {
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

         List list3 = mc.world.getCollidingBoundingBoxesCapped(player, box.expanded(d, yCoord2, d3));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list3) {
            d2 = box3.intersectY(box, d2);
         }

         box = box.moved(0.0, d2, 0.0);
         boolean flag4 = onGround || yCoord2 != d2 && yCoord2 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list3) {
            d = box4.intersectX(box, d);
         }

         box = box.moved(d, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list3) {
            d3 = box5.intersectZ(box, d3);
         }

         box = box.moved(0.0, 0.0, d3);
         EventStep event2 = StepListener.onStep(player.stepHeight, StateTypes.PRE);
         if (event2.getStepHeight() > 0.0F && flag4 && (d4 != d || d5 != d3)) {
            double d7 = d;
            double d8 = d2;
            double d9 = d3;
            Box box6 = box;
            d2 = event2.getStepHeight();
            List list4 = mc.world.getCollidingBoundingBoxesCapped(player, box2.expanded(d4, d2, d5));
            Box box7 = box2.expanded(d4, 0.0, d5);
            double d10 = d2;

            for (Box box8 : (Iterable<Box>)(Iterable)list4) {
               d10 = box8.intersectY(box7, d10);
            }

            Box box9 = box2.moved(0.0, d10, 0.0);
            double d11 = d4;

            for (Box box10 : (Iterable<Box>)(Iterable)list4) {
               d11 = box10.intersectX(box9, d11);
            }

            box9 = box9.moved(d11, 0.0, 0.0);
            double d12 = d5;

            for (Box box11 : (Iterable<Box>)(Iterable)list4) {
               d12 = box11.intersectZ(box9, d12);
            }

            box9 = box9.moved(0.0, 0.0, d12);
            Box box12 = box2;
            double d13 = d2;

            for (Box box13 : (Iterable<Box>)(Iterable)list4) {
               d13 = box13.intersectY(box12, d13);
            }

            box12 = box12.moved(0.0, d13, 0.0);
            double d14 = d4;

            for (Box box14 : (Iterable<Box>)(Iterable)list4) {
               d14 = box14.intersectX(box12, d14);
            }

            box12 = box12.moved(d14, 0.0, 0.0);
            double d15 = d5;

            for (Box box15 : (Iterable<Box>)(Iterable)list4) {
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

            for (Box box16 : (Iterable<Box>)(Iterable)list4) {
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

         xCoord = (box.minX + box.maxX) / 2.0;
         yCoord = box.minY;
         zCoord = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d4 != d || d5 != d3;
         isCollidedVertically = yCoord2 != d2;
         onGround = isCollidedVertically && yCoord2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var114 = false;
         }

         int n2 = MathHelper.floor(xCoord);
         int n3 = MathHelper.floor(yCoord - 0.2F);
         int n4 = MathHelper.floor(zCoord);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (onGround) {
            if (fallDistance > 0.0F) {
               fallDistance = 0.0F;
            }
         } else if (d2 < 0.0) {
            fallDistance = (float)(fallDistance - d2);
         }

         if (d4 != d) {
            xCoord2 = 0.0;
         }

         if (d5 != d3) {
            zCoord2 = 0.0;
         }

         if (yCoord2 != d2) {
            if (block instanceof SlimeBlock) {
               if (playerTickSnapshot2.sneaking) {
                  yCoord2 = 0.0;
               } else if (yCoord2 < 0.0) {
                  yCoord2 = -yCoord2;
               }
            } else {
               yCoord2 = 0.0;
            }
         }

         if (player.entityWorld.isClient
            && (
               !player.entityWorld.isChunkLoaded(new BlockPos((int)xCoord, 0, (int)zCoord))
                  || !player.entityWorld.getChunk(new BlockPos((int)xCoord, 0, (int)zCoord)).isLoaded()
            )) {
            if (yCoord > 0.0) {
               yCoord2 = -0.1;
            } else {
               yCoord2 = 0.0;
            }
         } else {
            yCoord2 -= 0.08;
         }

         yCoord2 *= 0.98F;
         xCoord2 *= f2;
         zCoord2 *= f2;
         list2.add(
            new double[]{
               xCoord,
               yCoord,
               zCoord,
               prevPosX,
               prevPosY,
               prevPosZ,
               xCoord2,
               yCoord2,
               zCoord2,
               onGround ? 1.0 : 0.0,
               isCollidedHorizontally ? 1.0 : 0.0,
               fallDistance
            }
         );
      }

      return list2;
   }

   public static double[] predictPlayerPosition(int n, LocalClientPlayerEntity player, boolean flag) {
      return predictPlayerPosition(n, player, player.yaw, flag);
   }

   public static double[] simulatePlayerSnapshotsFinal(LocalClientPlayerEntity player, ArrayList list, int n, boolean flag) {
      PlayerTickSnapshot playerTickSnapshot = (PlayerTickSnapshot)list.get(0);
      double xCoord = playerTickSnapshot.position.x;
      double yCoord = playerTickSnapshot.position.y;
      double zCoord = playerTickSnapshot.position.z;
      double xCoord2 = playerTickSnapshot.motion.x;
      double yCoord2 = playerTickSnapshot.motion.y;
      double zCoord2 = playerTickSnapshot.motion.z;
      boolean jumping = playerTickSnapshot.jumping;
      double prevPosX = player.lastX;
      double prevPosY = player.lastY;
      double prevPosZ = player.lastZ;
      boolean onGround = playerTickSnapshot.onGround;
      float moveForward = playerTickSnapshot.moveForward;
      float moveStrafe = playerTickSnapshot.moveStrafe;
      Box boundingBox = playerTickSnapshot.boundingBox;
      Box box = new Box(boundingBox.minX, boundingBox.minY, boundingBox.minZ, boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ);
      boolean isCollidedHorizontally = player.collidingHorizontally;
      boolean isCollidedVertically = player.collidingVertically;
      boolean sprinting = playerTickSnapshot.sprinting;
      float fallDistance = player.fallDistance;

      for (int i = 0; i <= n; i++) {
         playerTickSnapshot = (PlayerTickSnapshot)list.get(Math.min(list.size() - 1, i));
         prevPosX = xCoord;
         prevPosY = yCoord;
         prevPosZ = zCoord;
         moveForward = playerTickSnapshot.moveForward;
         moveStrafe = playerTickSnapshot.moveStrafe;
         sprinting = playerTickSnapshot.sprinting;
         jumping = playerTickSnapshot.jumping;
         boolean sneaking = playerTickSnapshot.sneaking;
         EventSlowDown event = SlowDownListener.onSlowDown(0.2F, 0.2F);
         if (player.hasItemInUse() && !player.isRiding()) {
            moveForward *= event.getStrafeMultiplier();
            moveStrafe *= event.getForwardMultiplier();
         }

         double motionZeroThreshold = ViaAugustus.getMotionZeroThreshold();
         if (Math.abs(xCoord2) < motionZeroThreshold) {
            xCoord2 = 0.0;
         }

         if (Math.abs(yCoord2) < motionZeroThreshold) {
            yCoord2 = 0.0;
         }

         if (Math.abs(zCoord2) < motionZeroThreshold) {
            zCoord2 = 0.0;
         }

         if (jumping && onGround) {
            yCoord2 = player.getJumpStrength();
            if (player.hasStatusEffect(StatusEffect.JUMP_BOOST)) {
               yCoord2 += (player.getEffectInstance(StatusEffect.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
            }

            if (sprinting) {
               float f = playerTickSnapshot.yaw * (float) (Math.PI / 180.0);
               xCoord2 -= MathHelper.sin(f) * 0.2F;
               zCoord2 += MathHelper.cos(f) * 0.2F;
            }
         }

         moveForward *= 0.98F;
         moveStrafe *= 0.98F;
         float f2 = 0.91F;
         if (onGround) {
            f2 = player.entityWorld.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         float f3 = 0.16277136F / (f2 * f2 * f2);
         float f4;
         if (onGround) {
            f4 = playerTickSnapshot.aiMoveSpeed * f3;
         } else {
            f4 = player.getSpeedInAir();
            if (sprinting) {
               f4 = (float)(f4 + player.getSpeedInAir() * 0.3);
            }
         }

         float f5 = moveForward * moveForward + moveStrafe * moveStrafe;
         if (f5 >= 1.0E-4F) {
            f5 = MathHelper.sqrt(f5);
            if (f5 < 1.0F) {
               f5 = 1.0F;
            }

            f5 = f4 / f5;
            moveForward *= f5;
            moveStrafe *= f5;
            float f6 = MathHelper.sin(playerTickSnapshot.yaw * (float) Math.PI / 180.0F);
            float f7 = MathHelper.cos(playerTickSnapshot.yaw * (float) Math.PI / 180.0F);
            xCoord2 += moveForward * f7 - moveStrafe * f6;
            zCoord2 += moveStrafe * f7 + moveForward * f6;
         }

         f2 = 0.91F;
         if (onGround) {
            f2 = mc.world.getBlockState(new BlockPos(MathHelper.floor(xCoord), MathHelper.floor(yCoord) - 1, MathHelper.floor(zCoord))).getBlock().slipperiness
               * 0.91F;
         }

         double d = xCoord2;
         double d2 = yCoord2;
         double d3 = zCoord2;
         double d4 = xCoord2;
         double d5 = zCoord2;
         boolean flag2 = sneaking && !flag;
         if (onGround && flag2) {
            double d6 = 0.05;

            while (d != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d, -1.0, 0.0)).isEmpty()) {
               if (d < d6 && d >= -d6) {
                  d = 0.0;
               } else if (d > 0.0) {
                  d -= d6;
               } else {
                  d += d6;
               }

               d4 = d;
            }

            for (; d3 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(0.0, -1.0, d3)).isEmpty(); d5 = d3) {
               if (d3 < d6 && d3 >= -d6) {
                  d3 = 0.0;
               } else if (d3 > 0.0) {
                  d3 -= d6;
               } else {
                  d3 += d6;
               }
            }

            for (; d != 0.0 && d3 != 0.0 && mc.world.getCollidingBoundingBoxesCapped(player, box.moved(d, -1.0, d3)).isEmpty(); d5 = d3) {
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

         List list2 = mc.world.getCollidingBoundingBoxesCapped(player, box.expanded(d, yCoord2, d3));
         Box box2 = box;

         for (Box box3 : (Iterable<Box>)(Iterable)list2) {
            d2 = box3.intersectY(box, d2);
         }

         box = box.moved(0.0, d2, 0.0);
         boolean flag4 = onGround || yCoord2 != d2 && yCoord2 < 0.0;

         for (Box box4 : (Iterable<Box>)(Iterable)list2) {
            d = box4.intersectX(box, d);
         }

         box = box.moved(d, 0.0, 0.0);

         for (Box box5 : (Iterable<Box>)(Iterable)list2) {
            d3 = box5.intersectZ(box, d3);
         }

         box = box.moved(0.0, 0.0, d3);
         EventStep event2 = StepListener.onStep(player.stepHeight, StateTypes.PRE);
         if (event2.getStepHeight() > 0.0F && flag4 && (d4 != d || d5 != d3)) {
            double d7 = d;
            double d8 = d2;
            double d9 = d3;
            Box box6 = box;
            d2 = event2.getStepHeight();
            List list3 = mc.world.getCollidingBoundingBoxesCapped(player, box2.expanded(d4, d2, d5));
            Box box7 = box2.expanded(d4, 0.0, d5);
            double d10 = d2;

            for (Box box8 : (Iterable<Box>)(Iterable)list3) {
               d10 = box8.intersectY(box7, d10);
            }

            Box box9 = box2.moved(0.0, d10, 0.0);
            double d11 = d4;

            for (Box box10 : (Iterable<Box>)(Iterable)list3) {
               d11 = box10.intersectX(box9, d11);
            }

            box9 = box9.moved(d11, 0.0, 0.0);
            double d12 = d5;

            for (Box box11 : (Iterable<Box>)(Iterable)list3) {
               d12 = box11.intersectZ(box9, d12);
            }

            box9 = box9.moved(0.0, 0.0, d12);
            Box box12 = box2;
            double d13 = d2;

            for (Box box13 : (Iterable<Box>)(Iterable)list3) {
               d13 = box13.intersectY(box12, d13);
            }

            box12 = box12.moved(0.0, d13, 0.0);
            double d14 = d4;

            for (Box box14 : (Iterable<Box>)(Iterable)list3) {
               d14 = box14.intersectX(box12, d14);
            }

            box12 = box12.moved(d14, 0.0, 0.0);
            double d15 = d5;

            for (Box box15 : (Iterable<Box>)(Iterable)list3) {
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

            for (Box box16 : (Iterable<Box>)(Iterable)list3) {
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

         xCoord = (box.minX + box.maxX) / 2.0;
         yCoord = box.minY;
         zCoord = (box.minZ + box.maxZ) / 2.0;
         isCollidedHorizontally = d4 != d || d5 != d3;
         isCollidedVertically = yCoord2 != d2;
         onGround = isCollidedVertically && yCoord2 < 0.0;
         if (!isCollidedHorizontally && !isCollidedVertically) {
            boolean var109 = false;
         }

         int n2 = MathHelper.floor(xCoord);
         int n3 = MathHelper.floor(yCoord - 0.2F);
         int n4 = MathHelper.floor(zCoord);
         BlockPos pos = new BlockPos(n2, n3, n4);
         Block block = mc.world.getBlockState(pos).getBlock();
         if (block.getMaterial() == Material.AIR) {
            Block block2 = mc.world.getBlockState(pos.down()).getBlock();
            if (block2 instanceof FenceBlock || block2 instanceof WallBlock || block2 instanceof FenceGateBlock) {
               block = block2;
               pos = pos.down();
            }
         }

         if (onGround) {
            if (fallDistance > 0.0F) {
               fallDistance = 0.0F;
            }
         } else if (d2 < 0.0) {
            fallDistance = (float)(fallDistance - d2);
         }

         if (d4 != d) {
            xCoord2 = 0.0;
         }

         if (d5 != d3) {
            zCoord2 = 0.0;
         }

         if (yCoord2 != d2) {
            if (block instanceof SlimeBlock) {
               if (playerTickSnapshot.sneaking) {
                  yCoord2 = 0.0;
               } else if (yCoord2 < 0.0) {
                  yCoord2 = -yCoord2;
               }
            } else {
               yCoord2 = 0.0;
            }
         }

         if (player.entityWorld.isClient
            && (
               !player.entityWorld.isChunkLoaded(new BlockPos((int)xCoord, 0, (int)zCoord))
                  || !player.entityWorld.getChunk(new BlockPos((int)xCoord, 0, (int)zCoord)).isLoaded()
            )) {
            if (yCoord > 0.0) {
               yCoord2 = -0.1;
            } else {
               yCoord2 = 0.0;
            }
         } else {
            yCoord2 -= 0.08;
         }

         yCoord2 *= 0.98F;
         xCoord2 *= f2;
         zCoord2 *= f2;
      }

      return new double[]{
         xCoord,
         yCoord,
         zCoord,
         prevPosX,
         prevPosY,
         prevPosZ,
         xCoord2,
         yCoord2,
         zCoord2,
         onGround ? 1.0 : 0.0,
         isCollidedHorizontally ? 1.0 : 0.0,
         fallDistance
      };
   }
}
