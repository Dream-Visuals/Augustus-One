package net.augustus.utils.simulation;

import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class PlayerTickSnapshot {
   public float pitch;
   public float moveStrafe;
   public float moveForward;
   public boolean sneaking;
   public Vec3d position;
   public boolean onGround;
   public float aiMoveSpeed;
   public boolean sprinting;
   public Vec3d motion;
   public int ticksExisted;
   public Box boundingBox;
   public boolean jumping;
   public float yaw;

   private PlayerTickSnapshot() {
   }

   public PlayerTickSnapshot(LocalClientPlayerEntity player) {
      this.position = player.getInterpolatedPos(1.0F);
      this.motion = new Vec3d(player.velocityX, player.velocityY, player.velocityZ);
      this.yaw = player.yaw;
      this.pitch = player.pitch;
      this.moveStrafe = player.input.movementForward;
      this.moveForward = player.input.movementSideways;
      this.onGround = player.onGround;
      this.sprinting = player.isSprinting();
      this.sneaking = player.input.sneaking;
      this.jumping = player.input.jumping;
      this.ticksExisted = player.ticks;
      this.aiMoveSpeed = player.getSpeed();
      this.boundingBox = player.getShape();
   }

   public PlayerTickSnapshot(Vec3d vec, int n) {
      this.position = vec;
      this.ticksExisted = n;
   }
}
