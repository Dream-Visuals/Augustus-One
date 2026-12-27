package net.augustus.utils.simulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.augustus.ClientManagers;
import net.augustus.utils.interfaces.MC;
import net.minecraft.block.Block;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.ThrownEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;
import net.minecraft.world.chunk.WorldChunk;

public class ProjectileSimulator implements MC {
   private double prevPosX;
   private Random random = new Random();
   private HitResult hitResult;
   private boolean inWater;
   private boolean firstUpdate;
   private double bbMinY;
   private double posZ;
   private double motionY;
   private ThrownEntity throwableEntity;
   private double prevPosY;
   private float height;
   private double bbMinX;
   private double bbMaxY;
   private Box boundingBox;
   private int ticksInGround;
   private double bbMaxZ;
   private LivingEntity shooter;
   private float width = 0.25F;
   private int shakeTicks;
   private int ticksInAir;
   public int hitTick;
   private double posY;
   private double prevPosZ;
   private boolean inGround;
   private float fallDistance;
   private double motionX;
   private ArrowEntity arrowEntity;
   private double bbMaxX;
   private ItemStack itemStack;
   private double bbMinZ;
   private double motionZ;
   private Vec3d tilePos;
   private Block inTile;
   private double posX;

   public void initFromShooter(LivingEntity entity, ItemStack stack) {
      this.tilePos = new Vec3d(-1.0, -1.0, -1.0);
      this.itemStack = stack;
      Item item = stack.getItem();
      if (item instanceof BowItem) {
         this.width = 0.5F;
         this.height = 0.5F;
      }

      this.shooter = entity;
      float f = entity.lastYaw + (entity.yaw - entity.lastYaw) * mc.getTimer().partialTick;
      float f2 = entity.lastPitch + (entity.pitch - entity.lastPitch) * mc.getTimer().partialTick;
      boolean useControllerRot = ClientManagers.moduleManager.bowAimbot.isToggled()
            && ClientManagers.moduleManager.bowAimbot.getTarget() != null
            && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.bowAimbot)
         || ClientManagers.moduleManager.autoRod.isToggled()
            && ClientManagers.moduleManager.autoRod.getTarget() != null
            && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.autoRod)
         || ClientManagers.moduleManager.autoRodNew.isToggled()
            && ClientManagers.moduleManager.autoRodNew.getTarget() != null
            && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.autoRodNew);
      if (useControllerRot) {
         f = ClientManagers.rotationController.getPreviousRotation().yaw
            + (ClientManagers.rotationController.getCurrentRotation().yaw - ClientManagers.rotationController.getPreviousRotation().yaw)
               * mc.getTimer().partialTick;
         f2 = ClientManagers.rotationController.getPreviousRotation().pitch
            + (ClientManagers.rotationController.getCurrentRotation().pitch - ClientManagers.rotationController.getPreviousRotation().pitch)
               * mc.getTimer().partialTick;
      }

      this.posX = entity.prevX + (entity.x - entity.prevX) * mc.getTimer().partialTick;
      this.posY = entity.prevY + entity.getEyeHeight() + (entity.y - entity.prevY) * mc.getTimer().partialTick;
      this.posZ = entity.prevZ + (entity.z - entity.prevZ) * mc.getTimer().partialTick;
      float f3 = this.width / 2.0F;
      float height2 = this.height;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.boundingBox = new Box(this.posX - f3, this.posY, this.posZ - f3, this.posX + f3, this.posY + height2, this.posZ + f3);
      this.posX = this.posX + MathHelper.cos(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.posY -= 0.1F;
      this.posZ = this.posZ + MathHelper.sin(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.boundingBox = new Box(this.posX - f3, this.posY, this.posZ - f3, this.posX + f3, this.posY + height2, this.posZ + f3);
      this.copyBoundingBoxBounds(this.boundingBox);
      float f4 = item instanceof BowItem ? 1.0F : 0.4F;
      this.motionX = -MathHelper.sin(f / 180.0F * (float) Math.PI) * MathHelper.cos(f2 / 180.0F * (float) Math.PI) * f4;
      this.motionY = -MathHelper.sin((f2 + this.getPitchOffset(stack)) / 180.0F * (float) Math.PI) * f4;
      this.motionZ = MathHelper.cos(f / 180.0F * (float) Math.PI) * MathHelper.cos(f2 / 180.0F * (float) Math.PI) * f4;
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.getInitialVelocity(stack), 1.0F);
   }

   public boolean willArrowHitTarget(int n, LivingEntity entity, Box box, double d, double d2) {
      for (int i = 0; i < n; i++) {
         if (this.motionY < 0.0 && this.posY < box.minY) {
            return false;
         }

         this.handleWaterMovement();
         BlockState blockState = mc.world.getBlockState(this.tilePos.x, this.tilePos.y, this.tilePos.z);
         Block block = blockState.getBlock();
         if (block.getMaterial() != Material.AIR) {
            int n2 = MathHelper.floor(this.tilePos.x);
            int n3 = MathHelper.floor(this.tilePos.y);
            int n4 = MathHelper.floor(this.tilePos.z);
            block.setBlockBoundsBasedOnState(mc.world, n2, n3, n4);
            Box collisionBoundingBox = block.getCollisionBoundingBox(mc.world, blockState, n2, n3, n4);
            if (collisionBoundingBox != null && collisionBoundingBox.isVecInside(this.posX, this.posY, this.posZ)) {
               this.inGround = true;
            }
         }

         if (this.shakeTicks > 0) {
            this.shakeTicks--;
         }

         if (this.inGround) {
            if (this.ticksInGround > 2) {
               return false;
            }
         } else {
            HitResult hit = mc.world
               .rayTraceBlocksFast(
                  this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
               );
            Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
            Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
            if (hit != null) {
               this.hitResult = hit;
            }

            Entity entity2 = null;
            List list = mc.world.getEntities(this.arrowEntity, this.boundingBox.expanded(this.motionX, this.motionY, this.motionZ).grown(1.0, 1.0, 1.0));
            double d3 = 0.0;

            for (int j = 0; j < list.size(); j++) {
               Entity entity3 = (Entity)list.get(j);
               if (this.shooter != null && entity3.hasCollision() && entity3 != this.shooter) {
                  float f = 0.3F;
                  HitResult hit2 = entity3.getShape().grown(f, f, f).clip(vec2, vec);
                  if (hit2 != null) {
                     double d4 = vec2.squaredDistanceTo(hit2.facePos);
                     if (d4 < d3 || d3 == 0.0) {
                        entity2 = entity3;
                        d3 = d4;
                     }
                  }
               }
            }

            if (entity2 != null) {
               hit = new HitResult(entity2);
               this.hitResult = hit;
               return entity2.getNetworkId() == entity.getNetworkId();
            }

            if (hit != null && hit.entity == null) {
               return false;
            }
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f2 = 0.99F;
         float f3 = 0.05F;
         if (this.inWater) {
            f2 = 0.6F;
         }

         this.motionX *= f2;
         this.motionY *= f2;
         this.motionZ *= f2;
         this.motionY -= f3;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         if (this.posY < 0.0) {
            i = n;
         }
      }

      return false;
   }

   public ArrayList simulateFishingHookTrajectory(int n) {
      ArrayList list = new ArrayList();

      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovement();
         if (this.inGround) {
            if (this.ticksInGround > 2) {
               i = n;
            }
         } else {
            HitResult hit = mc.world
               .rayTraceBlocksFast(
                  this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
               );
            Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
            Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
            if (hit != null) {
               vec2 = new Vec3d(hit.facePos.x, hit.facePos.y, hit.facePos.z);
               this.hitResult = hit;
               i = n;
            }

            Entity entity = null;
            List list2 = mc.world.getEntities(this.arrowEntity, this.boundingBox.expanded(this.motionX, this.motionY, this.motionZ).grown(1.0, 1.0, 1.0));
            double d = 0.0;

            for (int j = 0; j < list2.size(); j++) {
               Entity entity2 = (Entity)list2.get(j);
               if (this.shooter != null && entity2.hasCollision() && entity2 != this.shooter) {
                  float f = 0.3F;
                  HitResult hit2 = entity2.getShape().grown(f, f, f).clip(vec2, vec);
                  if (hit2 != null) {
                     double d2 = vec2.squaredDistanceTo(hit2.facePos);
                     if (d2 < d || d == 0.0) {
                        entity = entity2;
                        d = d2;
                     }
                  }
               }
            }

            if (entity != null) {
               hit = new HitResult(entity);
               this.hitResult = hit;
               i = n;
            }

            this.posX = this.posX + this.motionX;
            this.posY = this.posY + this.motionY;
            this.posZ = this.posZ + this.motionZ;
            float f2 = 0.92F;
            byte b = 5;
            double d3 = 0.0;

            for (int k = 0; k < b; k++) {
               Box boundingBox2 = this.boundingBox;
               double d4 = boundingBox2.maxY - boundingBox2.minY;
               double d5 = boundingBox2.minY + d4 * k / b;
               double d6 = boundingBox2.minY + d4 * (k + 1) / b;
               Box box2 = new Box(boundingBox2.minX, d5, boundingBox2.minZ, boundingBox2.maxX, d6, boundingBox2.maxZ);
               if (mc.world.containsLiquid(box2, Material.WATER)) {
                  d3 += 1.0 / b;
               }
            }

            double d7 = d3 * 2.0 - 1.0;
            this.motionY += 0.04F * d7;
            if (d3 > 0.0) {
               f2 = (float)(f2 * 0.9);
               this.motionY = this.motionY + this.motionY * 0.8;
            }

            this.motionX *= f2;
            this.motionY *= f2;
            this.motionZ *= f2;
            double posZ2 = this.posZ;
            double posY2 = this.posY;
            this.updateBoundingBox(this.posX, posY2, posZ2);
            list.add(new Vec3d(this.posX, this.posY, this.posZ));
            if (this.posY < 0.0) {
               i = n;
            }
         }
      }

      return list;
   }

   private void updateBoundingBox(double d, double d2, double d3) {
      float f = this.width / 2.0F;
      float height2 = this.height;
      this.boundingBox = new Box(d - f, d2, d3 - f, d + f, d2 + height2, d3 + f);
   }

   public void initFromPosAndAngles(LivingEntity entity, ItemStack stack, float f, float f2, double d, double d2, double d3) {
      this.tilePos = new Vec3d(-1.0, -1.0, -1.0);
      this.itemStack = stack;
      Item item = stack.getItem();
      if (item instanceof BowItem) {
         this.width = 0.5F;
         this.height = 0.5F;
      }

      this.shooter = entity;
      this.posX = d;
      this.posY = d2 + entity.getEyeHeight();
      this.posZ = d3;
      float f3 = this.width / 2.0F;
      float height2 = this.height;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.boundingBox = new Box(this.posX - f3, this.posY, this.posZ - f3, this.posZ + f3, this.posY + height2, this.posZ + f3);
      this.posX = this.posX + MathHelper.cos(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.posY -= 0.1F;
      this.posZ = this.posZ + MathHelper.sin(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.boundingBox = new Box(this.posX - f3, this.posY, this.posZ - f3, this.posZ + f3, this.posY + height2, this.posZ + f3);
      this.copyBoundingBoxBounds(this.boundingBox);
      float f4 = item instanceof BowItem ? 1.0F : 0.4F;
      this.motionX = -MathHelper.sin(f / 180.0F * (float) Math.PI) * MathHelper.cos(f2 / 180.0F * (float) Math.PI) * f4;
      this.motionY = -MathHelper.sin((f2 + this.getPitchOffset(stack)) / 180.0F * (float) Math.PI) * f4;
      this.motionZ = MathHelper.cos(f / 180.0F * (float) Math.PI) * MathHelper.cos(f2 / 180.0F * (float) Math.PI) * f4;
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.getInitialVelocity(stack), 1.0F);
   }

   public int simulateArrowHitTick(int n, LivingEntity entity, Box box) {
      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovementBounds();
         BlockState blockState = mc.world.getBlockState(this.tilePos.x, this.tilePos.y, this.tilePos.z);
         Block block = blockState.getBlock();
         if (block.getMaterial() != Material.AIR) {
            int n2 = MathHelper.floor(this.tilePos.x);
            int n3 = MathHelper.floor(this.tilePos.y);
            int n4 = MathHelper.floor(this.tilePos.z);
            block.setBlockBoundsBasedOnState(mc.world, n2, n3, n4);
            Box collisionBoundingBox = block.getCollisionBoundingBox(mc.world, blockState, n2, n3, n4);
            if (collisionBoundingBox != null && collisionBoundingBox.isVecInside(this.posX, this.posY, this.posZ)) {
               this.inGround = true;
            }
         }

         if (this.shakeTicks > 0) {
            this.shakeTicks--;
         }

         if (this.inGround) {
            return Integer.MAX_VALUE;
         }

         HitResult hit = mc.world
            .rayTraceBlocksFast(
               this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
            );
         Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
         Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (this.shooter != null && entity.hasCollision() && entity != this.shooter) {
            HitResult hit2 = box.clip(vec2, vec);
            if (hit2 != null) {
               if (hit != null && hit.type == Type.BLOCK && vec.distanceTo(hit2.facePos) > vec.distanceTo(hit.facePos)) {
                  return Integer.MAX_VALUE;
               }

               return i;
            }
         }

         if (hit != null && hit.type == Type.BLOCK && mc.world.getBlockState(hit.getPos()).getBlock().canRayTrace()) {
            return Integer.MAX_VALUE;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f = 0.99F;
         float f2 = 0.05F;
         if (this.inWater) {
            f = 0.6F;
         }

         this.motionX *= f;
         this.motionY *= f;
         this.motionZ *= f;
         this.motionY -= f2;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBoxBounds(this.posX, posY2, posZ2);
         if (this.posY < box.minY && this.motionY < 0.0) {
            return Integer.MAX_VALUE;
         }
      }

      return Integer.MAX_VALUE;
   }

   private boolean handleWaterMovement() {
      if (this.boundingBox != null
         && this.handleMaterialAcceleration(
            this.boundingBox.minX + 0.001,
            this.boundingBox.minY + 0.4F + 0.001,
            this.boundingBox.minZ + 0.001,
            this.boundingBox.maxX - 0.001,
            this.boundingBox.maxY - 0.4F - 0.001,
            this.boundingBox.maxZ - 0.001,
            Material.WATER
         )) {
         this.fallDistance = 0.0F;
         this.inWater = true;
         return this.inWater;
      } else {
         this.inWater = false;
         return this.inWater;
      }
   }

   private void setThrowableHeading(double d, double d2, double d3, float f, float f2) {
      float f3 = MathHelper.sqrt(d * d + d2 * d2 + d3 * d3);
      d /= f3;
      d2 /= f3;
      d3 /= f3;
      d *= f;
      d2 *= f;
      d3 *= f;
      this.motionX = d;
      this.motionY = d2;
      this.motionZ = d3;
      this.ticksInGround = 0;
   }

   private Vec3d modifyAcceleration(Block block, int n, Vec3d vec, byte b, int n2, BlockPos pos) {
      if (block instanceof LiquidBlock) {
         vec.add(((LiquidBlock)block).getFlow(mc.world, pos));
      }

      return vec;
   }

   public int simulateFishingHookHitTick(int n, LivingEntity entity, Box box) {
      for (int i = 0; i < n; i++) {
         this.handleWaterMovement();
         if (this.inGround) {
            return Integer.MAX_VALUE;
         }

         HitResult hit = mc.world
            .rayTraceBlocksFast(
               this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
            );
         Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
         Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (hit != null) {
            this.hitResult = hit;
            return Integer.MAX_VALUE;
         }

         LivingEntity entity2 = null;
         double d = 0.0;
         if (this.shooter != null && entity.hasCollision() && entity != this.shooter) {
            float f = 0.3F;
            HitResult hit2 = box.grown(f, f, f).clip(vec2, vec);
            if (hit2 != null && (vec2.squaredDistanceTo(hit2.facePos) < d || d == 0.0)) {
               entity2 = entity;
            }
         }

         if (entity2 != null) {
            return i;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f2 = 0.92F;
         byte b = 5;
         double d3 = 0.0;

         for (int j = 0; j < b; j++) {
            Box boundingBox2 = this.boundingBox;
            double d4 = boundingBox2.maxY - boundingBox2.minY;
            double d5 = boundingBox2.minY + d4 * j / b;
            double d6 = boundingBox2.minY + d4 * (j + 1) / b;
            Box box3 = new Box(boundingBox2.minX, d5, boundingBox2.minZ, boundingBox2.maxX, d6, boundingBox2.maxZ);
            if (mc.world.containsLiquid(box3, Material.WATER)) {
               d3 += 1.0 / b;
            }
         }

         double d7 = d3 * 2.0 - 1.0;
         this.motionY += 0.04F * d7;
         if (d3 > 0.0) {
            f2 = (float)(f2 * 0.9);
            this.motionY = this.motionY + this.motionY * 0.8;
         }

         this.motionX *= f2;
         this.motionY *= f2;
         this.motionZ *= f2;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         if (this.posY < box.minY && this.motionY < 0.0) {
            return Integer.MAX_VALUE;
         }
      }

      return Integer.MAX_VALUE;
   }

   private float getInitialVelocity(ItemStack stack) {
      Item item = stack.getItem();
      if (item.equals(Items.EXPERIENCE_BOTTLE)) {
         return 0.7F;
      }

      if (item.equals(Items.POTION) && PotionItem.isSplashPotion(stack.getMetadata())) {
         return 0.5F;
      }

      if (item instanceof BowItem) {
         float f = (((BowItem)item).getUseDuration(stack) - mc.player.getItemUseTimer()) / 20.0F;
         f = (f * f + f * 2.0F) / 3.0F;
         if (f < 0.1) {
            return 0.0F;
         }

         if (f > 1.0F) {
            f = 1.0F;
         }

         return f * 2.0F * 1.5F;
      } else {
         return 1.5F;
      }
   }

   private boolean handleMaterialAcceleration(double d, double d2, double d3, double d4, double d5, double d6, Material material) {
      int n = MathHelper.floor(d);
      int n2 = MathHelper.floor(d4 + 1.0);
      int n3 = MathHelper.floor(d2);
      int n4 = MathHelper.floor(d5 + 1.0);
      int n5 = MathHelper.floor(d3);
      int n6 = MathHelper.floor(d6 + 1.0);
      if (!mc.world.isAreaLoaded(n, n3, n5, n2, n4, n6, true)) {
         return false;
      }

      boolean flag = false;
      double d7 = 0.0;
      double d8 = 0.0;
      double d9 = 0.0;
      int n7 = 8000;
      int n8 = n >> 4;
      int n9 = n5 >> 4;
      WorldChunk chunkFromChunkCoords = mc.world.getChunkAt(n8, n9);

      label60:
      for (int i = n; i < n2; i++) {
         for (int j = n5; j < n6; j++) {
            int n10 = i >> 4;
            int n11 = j >> 4;
            if (n10 != n8 || n11 != n9) {
               chunkFromChunkCoords = mc.world.getChunkAt(n10, n11);
               n8 = n10;
               n9 = n11;
            }

            for (int k = n3; k < n4; k++) {
               BlockState blockState = chunkFromChunkCoords.getBlockState(i, k, j);
               Block block = blockState.getBlock();
               if (block.getMaterial() == material && n4 >= k + 1 - LiquidBlock.getHeightLoss((Integer)blockState.get(LiquidBlock.LEVEL))) {
                  flag = true;
                  if (block instanceof LiquidBlock) {
                     Vec3d flowVector = ((LiquidBlock)block).getFlowVector(mc.world, blockState, chunkFromChunkCoords, i, k, j);
                     d7 += flowVector.x;
                     d8 += flowVector.y;
                     d9 += flowVector.z;
                  }
               }

               if (--n7 == 0) {
                  break label60;
               }
            }
         }
      }

      if (this.vectorLength(d7, d8, d9) > 0.0) {
         double d11 = this.vectorLength(d7, d8, d9);
         if (d11 < 1.0E-4) {
            d7 = 0.0;
            d8 = 0.0;
            d9 = 0.0;
         } else {
            d7 /= d11;
            d8 /= d11;
            d9 /= d11;
         }

         double d12 = 0.014;
         this.motionX += d7 * d12;
         this.motionY += d8 * d12;
         this.motionZ += d9 * d12;
      }

      return flag;
   }

   public void initFromArrow(ArrowEntity entityArrow) {
      this.shooter = mc.player;
      this.posX = entityArrow.x;
      this.posY = entityArrow.y;
      this.posZ = entityArrow.z;
      this.prevPosX = entityArrow.prevX;
      this.prevPosY = entityArrow.prevY;
      this.prevPosZ = entityArrow.prevZ;
      this.motionX = entityArrow.velocityX;
      this.motionY = entityArrow.velocityY;
      this.motionZ = entityArrow.velocityZ;
      this.tilePos = new Vec3d(entityArrow.getXTile(), entityArrow.getYTile(), entityArrow.getZTile());
      this.boundingBox = new Box(
         entityArrow.getShape().minX,
         entityArrow.getShape().minY,
         entityArrow.getShape().minZ,
         entityArrow.getShape().maxX,
         entityArrow.getShape().maxY,
         entityArrow.getShape().maxZ
      );
      this.copyBoundingBoxBounds(this.boundingBox);
      this.ticksInGround = entityArrow.getTicksInGround();
      this.inWater = entityArrow.isInWater();
      this.firstUpdate = entityArrow.firstTick;
      this.fallDistance = entityArrow.fallDistance;
      this.inTile = entityArrow.getInTile();
      this.ticksInAir = entityArrow.getTicksInAir();
      this.inGround = entityArrow.isInGround();
      this.shakeTicks = entityArrow.shake;
      this.width = entityArrow.width;
      this.height = entityArrow.height;
      this.arrowEntity = entityArrow;
   }

   private boolean handleWaterMovementBounds() {
      if (this.handleMaterialAcceleration(
         this.bbMinX + 0.001,
         this.bbMinY + 0.4F + 0.001,
         this.bbMinZ + 0.001,
         this.bbMaxX - 0.001,
         this.bbMaxY - 0.4F - 0.001,
         this.bbMaxZ - 0.001,
         Material.WATER
      )) {
         this.fallDistance = 0.0F;
         this.inWater = true;
      } else {
         this.inWater = false;
      }

      return this.inWater;
   }

   public ArrayList simulateArrowTrajectoryWithExpand(int n, float f) {
      if (this.arrowEntity == null || !this.arrowEntity.onGround && !this.arrowEntity.isInGround()) {
         ArrayList list = new ArrayList();

         for (int i = 0; i < n; i++) {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            this.handleWaterMovement();
            BlockState blockState = mc.world.getBlockState(this.tilePos.x, this.tilePos.y, this.tilePos.z);
            Block block = blockState.getBlock();
            if (block.getMaterial() != Material.AIR) {
               int n2 = MathHelper.floor(this.tilePos.x);
               int n3 = MathHelper.floor(this.tilePos.y);
               int n4 = MathHelper.floor(this.tilePos.z);
               block.setBlockBoundsBasedOnState(mc.world, n2, n3, n4);
               Box collisionBoundingBox = block.getCollisionBoundingBox(mc.world, blockState, n2, n3, n4);
               if (collisionBoundingBox != null && collisionBoundingBox.isVecInside(this.posX, this.posY, this.posZ)) {
                  this.inGround = true;
               }
            }

            if (this.shakeTicks > 0) {
               this.shakeTicks--;
            }

            if (this.inGround) {
               if (this.ticksInGround > 2) {
                  break;
               }
            } else {
               HitResult hit = mc.world
                  .rayTraceBlocksFast(
                     this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
                  );
               Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
               Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
               if (this.hitResult == null && hit != null && hit.type == Type.BLOCK) {
                  this.hitResult = hit;
               }

               Entity entity = null;
               List list2 = mc.world.getEntities(this.arrowEntity, this.boundingBox.expanded(this.motionX, this.motionY, this.motionZ).grown(1.0, 1.0, 1.0));
               double d = 0.0;

               for (int j = 0; j < list2.size(); j++) {
                  Entity entity2 = (Entity)list2.get(j);
                  if (this.shooter != null && entity2.hasCollision()) {
                     float f2 = 0.3F + (entity2 == this.shooter ? f : 0.1F);
                     HitResult hit2 = entity2.getShape().grown(f2, f2, f2).clip(vec2, vec);
                     if (hit2 != null) {
                        double d2 = vec2.squaredDistanceTo(hit2.facePos);
                        if (d2 < d || d == 0.0) {
                           entity = entity2;
                           d = d2;
                        }
                     }
                  }
               }

               if (entity != null) {
                  this.hitResult = new HitResult(entity);
                  this.hitTick = i;
               }
            }

            this.posX = this.posX + this.motionX;
            this.posY = this.posY + this.motionY;
            this.posZ = this.posZ + this.motionZ;
            float f3 = 0.99F;
            float f4 = 0.05F;
            if (this.inWater) {
               f3 = 0.6F;
            }

            this.motionX *= f3;
            this.motionY *= f3;
            this.motionZ *= f3;
            this.motionY -= f4;
            double posZ2 = this.posZ;
            double posY2 = this.posY;
            this.updateBoundingBox(this.posX, posY2, posZ2);
            list.add(new Vec3d(this.posX, this.posY, this.posZ));
            if (this.posY < 0.0) {
               i = n;
            }
         }

         return list;
      } else {
         return null;
      }
   }

   private void copyBoundingBoxBounds(Box box) {
      this.bbMinX = box.minX;
      this.bbMinY = box.minY;
      this.bbMinZ = box.minZ;
      this.bbMaxX = box.maxX;
      this.bbMaxY = box.maxY;
      this.bbMaxZ = box.maxZ;
   }

   public void stepThrowableTicks(int n) {
      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovementBounds();
         if (this.inGround) {
            if (mc.world.getBlockState(this.tilePos.x, this.tilePos.y, this.tilePos.z).getBlock() == this.inTile) {
               this.ticksInGround++;
               if (this.ticksInGround > 2) {
                  i = n;
               }
            }

            this.inGround = false;
            this.motionX = this.motionX * (this.random.nextFloat() * 0.2F);
            this.motionY = this.motionY * (this.random.nextFloat() * 0.2F);
            this.motionZ = this.motionZ * (this.random.nextFloat() * 0.2F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         } else {
            this.ticksInAir++;
         }

         HitResult hit = mc.world
            .rayTraceBlocksFast(this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (hit != null
            && (
               hit.getPos() == null
                  || !(mc.world.getBlockState2(hit.getPos().getX(), hit.getPos().getY(), hit.getPos().getZ()).getBlock() instanceof LiquidBlock)
            )) {
            this.hitResult = hit;
            i = n;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f = 0.99F;
         float f2;
         if (this.throwableEntity == null) {
            f2 = this.getGravityVelocity(this.itemStack);
         } else {
            f2 = this.throwableEntity.getGravity();
         }

         float f3 = f2;
         if (this.inWater) {
            f = 0.8F;
         }

         this.motionX *= f;
         this.motionY *= f;
         this.motionZ *= f;
         this.motionY -= f3;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBoxBounds(this.posX, posY2, posZ2);
         if (this.posY < 0.0) {
            i = n;
         }
      }
   }

   public void initFromThrowable(ThrownEntity entityThrowable) {
      this.shooter = mc.player;
      this.posX = entityThrowable.x;
      this.posY = entityThrowable.y;
      this.posZ = entityThrowable.z;
      this.prevPosX = entityThrowable.prevX;
      this.prevPosY = entityThrowable.prevY;
      this.prevPosZ = entityThrowable.prevZ;
      this.motionX = entityThrowable.velocityX;
      this.motionY = entityThrowable.velocityY;
      this.motionZ = entityThrowable.velocityZ;
      this.tilePos = new Vec3d(entityThrowable.getXTile(), entityThrowable.getYTile(), entityThrowable.getZTile());
      this.boundingBox = new Box(
         entityThrowable.getShape().minX,
         entityThrowable.getShape().minY,
         entityThrowable.getShape().minZ,
         entityThrowable.getShape().maxX,
         entityThrowable.getShape().maxY,
         entityThrowable.getShape().maxZ
      );
      this.copyBoundingBoxBounds(this.boundingBox);
      this.ticksInGround = entityThrowable.getTicksInGround();
      this.inWater = entityThrowable.isInWater();
      this.firstUpdate = entityThrowable.firstTick;
      this.fallDistance = entityThrowable.fallDistance;
      this.inTile = entityThrowable.getInTile();
      this.ticksInAir = entityThrowable.getTicksInAir();
      this.inGround = entityThrowable.isInGround();
      this.shakeTicks = entityThrowable.shake;
      this.width = entityThrowable.width;
      this.height = entityThrowable.height;
      this.throwableEntity = entityThrowable;
   }

   private int estimateTicksToHeight(double d, double d2, double d3) {
      for (int i = 0; i < 300; i++) {
         d *= d3;
         if (d + 2.0 > d2 && d - 2.0 < d2) {
            return i;
         }

         d3 = d3 * 0.99F - 0.05F;
      }

      return -1;
   }

   private float getPitchOffset(ItemStack stack) {
      Item item = stack.getItem();
      return item.equals(Items.EXPERIENCE_BOTTLE) || item.equals(Items.POTION) && PotionItem.isSplashPotion(stack.getMetadata()) ? -20.0F : 0.0F;
   }

   public void initWithAngles(LivingEntity entity, ItemStack stack, double d, double d2, double d3, float f, float f2) {
      this.tilePos = new Vec3d(-1.0, -1.0, -1.0);
      this.itemStack = stack;
      Item item = stack.getItem();
      if (item instanceof BowItem) {
         this.width = 0.5F;
         this.height = 0.5F;
      }

      this.shooter = entity;
      this.posX = entity.x;
      this.posY = entity.y + entity.getEyeHeight();
      this.posZ = entity.z;
      float f3 = this.width / 2.0F;
      float height2 = this.height;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.posX = this.posX + MathHelper.cos(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.posY -= 0.1F;
      this.posZ = this.posZ + MathHelper.sin(f / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
      this.boundingBox = new Box(this.posX - f3, this.posY, this.posZ - f3, this.posX + f3, this.posY + height2, this.posZ + f3);
      this.copyBoundingBoxBounds(this.boundingBox);
      float f4 = item instanceof BowItem ? 1.0F : 0.4F;
      this.motionX = -MathHelper.sin(f / 180.0F * (float) Math.PI) * MathHelper.cos(f2 / 180.0F * (float) Math.PI) * f4;
      this.motionY = -MathHelper.sin((f2 + this.getPitchOffset(stack)) / 180.0F * (float) Math.PI) * f4;
      this.motionZ = MathHelper.cos(f / 180.0F * (float) Math.PI) * MathHelper.cos(f2 / 180.0F * (float) Math.PI) * f4;
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.getInitialVelocity(stack), 1.0F);
   }

   public ArrayList simulateArrowTrajectory(int n) {
      if (this.arrowEntity == null || !this.arrowEntity.onGround && !this.arrowEntity.isInGround()) {
         ArrayList list = new ArrayList();

         for (int i = 0; i < n; i++) {
            this.prevPosX = this.posX;
            this.prevPosY = this.posY;
            this.prevPosZ = this.posZ;
            this.handleWaterMovement();
            BlockState blockState = mc.world.getBlockState(this.tilePos.x, this.tilePos.y, this.tilePos.z);
            Block block = blockState.getBlock();
            if (block.getMaterial() != Material.AIR) {
               int n2 = MathHelper.floor(this.tilePos.x);
               int n3 = MathHelper.floor(this.tilePos.y);
               int n4 = MathHelper.floor(this.tilePos.z);
               block.setBlockBoundsBasedOnState(mc.world, n2, n3, n4);
               Box collisionBoundingBox = block.getCollisionBoundingBox(mc.world, blockState, n2, n3, n4);
               if (collisionBoundingBox != null && collisionBoundingBox.isVecInside(this.posX, this.posY, this.posZ)) {
                  this.inGround = true;
               }
            }

            if (this.shakeTicks > 0) {
               this.shakeTicks--;
            }

            if (this.inGround) {
               if (this.ticksInGround > 2) {
                  break;
               }
            } else {
               HitResult hit = mc.world
                  .rayTraceBlocksFast(
                     this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
                  );
               Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
               Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
               if (hit != null) {
                  this.hitResult = hit;
                  break;
               }

               Entity entity = null;
               List list2 = mc.world.getEntities(this.arrowEntity, this.boundingBox.expanded(this.motionX, this.motionY, this.motionZ).grown(1.0, 1.0, 1.0));
               double d = 0.0;

               for (int j = 0; j < list2.size(); j++) {
                  Entity entity2 = (Entity)list2.get(j);
                  if (this.shooter != null && entity2.hasCollision() && entity2 != this.shooter) {
                     float f = 0.3F;
                     HitResult hit2 = entity2.getShape().grown(f, f, f).clip(vec2, vec);
                     if (hit2 != null) {
                        double d2 = vec2.squaredDistanceTo(hit2.facePos);
                        if (d2 < d || d == 0.0) {
                           entity = entity2;
                           d = d2;
                        }
                     }
                  }
               }

               if (entity != null) {
                  hit = new HitResult(entity);
                  this.hitResult = hit;
                  i = n;
               }

               if (hit != null && hit.entity == null) {
                  BlockPos blockPos = hit.getPos();
                  this.tilePos = new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ());
                  this.inTile = mc.world.getBlockState2(blockPos.getX(), blockPos.getY(), blockPos.getZ()).getBlock();
                  this.motionX = (float)(hit.facePos.x - this.posX);
                  this.motionY = (float)(hit.facePos.y - this.posY);
                  this.motionZ = (float)(hit.facePos.z - this.posZ);
                  float f2 = MathHelper.sqrt(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
                  this.posX = this.posX + this.motionX / f2 * 0.05F * -1.0;
                  this.posY = this.posY + this.motionY / f2 * 0.05F * -1.0;
                  this.posZ = this.posZ + this.motionZ / f2 * 0.05F * -1.0;
                  this.inGround = true;
                  this.shakeTicks = 7;
               }
            }

            this.posX = this.posX + this.motionX;
            this.posY = this.posY + this.motionY;
            this.posZ = this.posZ + this.motionZ;
            float f3 = 0.99F;
            float f4 = 0.05F;
            if (this.inWater) {
               f3 = 0.6F;
            }

            this.motionX *= f3;
            this.motionY *= f3;
            this.motionZ *= f3;
            this.motionY -= f4;
            double posZ2 = this.posZ;
            double posY2 = this.posY;
            this.updateBoundingBox(this.posX, posY2, posZ2);
            list.add(new Vec3d(this.posX, this.posY, this.posZ));
            if (this.posY < 0.0) {
               i = n;
            }
         }

         return list;
      } else {
         return new ArrayList();
      }
   }

   public void initFromShooterAngles(LivingEntity entity, ItemStack stack, float f, float f2) {
      double posZ2 = entity.z;
      double posY2 = entity.y;
      this.initWithAngles(entity, stack, entity.x, posY2, posZ2, f, f2);
   }

   public int simulateThrowableHitTick(int n, LivingEntity entity, Box box) {
      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovement();
         if (this.shakeTicks > 0) {
            this.shakeTicks--;
         }

         if (this.inGround) {
            return Integer.MAX_VALUE;
         }

         this.ticksInAir++;
         if (this.ticksInGround > 2) {
            return Integer.MAX_VALUE;
         }

         HitResult hit = mc.world
            .rayTraceBlocksFast(
               this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
            );
         Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
         Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         LivingEntity entity2 = null;
         if (this.shooter != null && entity.hasCollision() && entity != this.shooter && box.clip(vec2, vec) != null) {
            entity2 = entity;
         }

         if (entity2 != null) {
            return i;
         }

         if (hit != null && hit.entity == null) {
            return Integer.MAX_VALUE;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f = 0.99F;
         float f2;
         if (this.throwableEntity == null) {
            f2 = this.getGravityVelocity(this.itemStack);
         } else {
            f2 = this.throwableEntity.getGravity();
         }

         float f3 = f2;
         if (this.inWater) {
            f = 0.8F;
         }

         this.motionX *= f;
         this.motionY *= f;
         this.motionZ *= f;
         this.motionY -= f3;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         if (this.posY < box.minY && this.motionY < 0.0) {
            i = n;
         }
      }

      return Integer.MAX_VALUE;
   }

   public boolean willFishingHookHitTarget(int n, LivingEntity entity, Box box) {
      for (int i = 0; i < n; i++) {
         this.handleWaterMovement();
         if (this.inGround) {
            return false;
         }

         HitResult hit = mc.world
            .rayTraceBlocksFast(
               this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ, false, true, false
            );
         Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
         Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (hit != null) {
            this.hitResult = hit;
            return false;
         }

         LivingEntity entity2 = null;
         double d = 0.0;
         if (this.shooter != null && entity.hasCollision() && entity != this.shooter) {
            float f = 0.3F;
            HitResult hit2 = box.clip(vec2, vec);
            if (hit2 != null && (vec2.squaredDistanceTo(hit2.facePos) < d || d == 0.0)) {
               entity2 = entity;
            }
         }

         if (entity2 != null) {
            return true;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f2 = 0.92F;
         byte b = 5;
         double d3 = 0.0;

         for (int j = 0; j < b; j++) {
            Box boundingBox2 = this.boundingBox;
            double d4 = boundingBox2.maxY - boundingBox2.minY;
            double d5 = boundingBox2.minY + d4 * j / b;
            double d6 = boundingBox2.minY + d4 * (j + 1) / b;
            Box box2 = new Box(boundingBox2.minX, d5, boundingBox2.minZ, boundingBox2.maxX, d6, boundingBox2.maxZ);
            if (mc.world.containsLiquid(box2, Material.WATER)) {
               d3 += 1.0 / b;
            }
         }

         double d7 = d3 * 2.0 - 1.0;
         this.motionY += 0.04F * d7;
         if (d3 > 0.0) {
            f2 = (float)(f2 * 0.9);
            this.motionY = this.motionY + this.motionY * 0.8;
         }

         this.motionX *= f2;
         this.motionY *= f2;
         this.motionZ *= f2;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         if (this.posY < box.minY && this.motionY < 0.0) {
            return false;
         }
      }

      return false;
   }

   public HitResult getHitResult() {
      return this.hitResult;
   }

   private double computeFallbackOffset(double d, double d2) {
      return 0.0;
   }

   public ArrayList simulateThrowableTrajectory(int n) {
      ArrayList list = new ArrayList();

      for (int i = 0; i < n; i++) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         this.handleWaterMovement();
         if (this.shakeTicks > 0) {
            this.shakeTicks--;
         }

         if (this.inGround) {
            if (mc.world.getBlockState(this.tilePos.x, this.tilePos.y, this.tilePos.z).getBlock() == this.inTile) {
               this.ticksInGround++;
               if (this.ticksInGround > 2) {
                  i = n;
               }
            }

            this.inGround = false;
            this.motionX = this.motionX * (this.random.nextFloat() * 0.2F);
            this.motionY = this.motionY * (this.random.nextFloat() * 0.2F);
            this.motionZ = this.motionZ * (this.random.nextFloat() * 0.2F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         } else {
            this.ticksInAir++;
         }

         HitResult hit = mc.world
            .rayTraceBlocksFast(this.posX, this.posY, this.posZ, this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         Vec3d vec = new Vec3d(this.posX, this.posY, this.posZ);
         Vec3d vec2 = new Vec3d(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (hit != null
            && (
               hit.getPos() == null
                  || !(mc.world.getBlockState2(hit.getPos().getX(), hit.getPos().getY(), hit.getPos().getZ()).getBlock() instanceof LiquidBlock)
            )) {
            vec2 = new Vec3d(hit.facePos.x, hit.facePos.y, hit.facePos.z);
            this.hitResult = hit;
            i = n;
         }

         Entity entity = null;
         List list2 = mc.world.getEntities(this.throwableEntity, this.boundingBox.expanded(this.motionX, this.motionY, this.motionZ).grown(1.0, 1.0, 1.0));
         double d = 0.0;
         Object obj = this.throwableEntity == null ? mc.player : this.throwableEntity.getThrower();
         if (obj != null) {
            for (Entity entity2 : (Iterable<Entity>)(Iterable)list2) {
               if (entity2.hasCollision() && (entity2 != obj || this.ticksInAir >= 5)) {
                  float f = 0.3F;
                  HitResult hit2 = entity2.getShape().grown(f, f, f).clip(vec, vec2);
                  if (hit2 != null) {
                     double d2 = vec.squaredDistanceTo(hit2.facePos);
                     if (d2 < d || d == 0.0) {
                        entity = entity2;
                        d = d2;
                     }
                  }
               }
            }
         }

         if (entity != null) {
            hit = new HitResult(entity);
            this.hitResult = hit;
            i = n;
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f2 = 0.99F;
         float f3;
         if (this.throwableEntity == null) {
            f3 = this.getGravityVelocity(this.itemStack);
         } else {
            f3 = this.throwableEntity.getGravity();
         }

         float f4 = f3;
         if (this.inWater) {
            f2 = 0.8F;
         }

         this.motionX *= f2;
         this.motionY *= f2;
         this.motionZ *= f2;
         this.motionY -= f4;
         double posZ2 = this.posZ;
         double posY2 = this.posY;
         this.updateBoundingBox(this.posX, posY2, posZ2);
         list.add(new Vec3d(this.posX, this.posY, this.posZ));
         if (this.posY < 0.0) {
            i = n;
         }
      }

      return list;
   }

   public ProjectileSimulator() {
      this.height = 0.25F;
      this.hitResult = null;
   }

   private float getGravityVelocity(ItemStack stack) {
      Item item = stack.getItem();
      if (item.equals(Items.EXPERIENCE_BOTTLE)) {
         return 0.07F;
      } else {
         return item.equals(Items.POTION) && PotionItem.isSplashPotion(stack.getMetadata()) ? 0.05F : 0.03F;
      }
   }

   private void updateBoundingBoxBounds(double d, double d2, double d3) {
      float f = this.width / 2.0F;
      float height2 = this.height;
      this.bbMinX = d - f;
      this.bbMinY = d2;
      this.bbMinZ = d3 - f;
      this.bbMaxX = d + f;
      this.bbMaxY = d2 + height2;
      this.bbMaxZ = d3 + f;
   }

   public double vectorLength(double d, double d2, double d3) {
      return MathHelper.sqrt(d * d + d2 * d2 + d3 * d3);
   }
}
