package net.augustus.modules.misc.helper;

import net.augustus.utils.simulation.EntityMotionSnapshot;
import net.augustus.utils.simulation.PlayerTickSnapshot;
import net.minecraft.client.entity.living.player.Input;
import net.minecraft.util.math.Vec3d;

public class RecordedTickFrame {
   public int ticksExisted;
   public double playerY;
   public double motionX;
   public boolean isSprinting;
   public double playerZ;
   public double motionY;
   public double playerX;
   public float pitch;
   public double targetX;
   public PlayerTickSnapshot playerState;
   public float AI_MOVESPEED;
   public Vec3d targetState;
   public double targetZ;
   public double motionZ;
   public Input movementInput;
   public boolean applyVelocity;
   public double targetY;
   public EntityMotionSnapshot entityState;
   public float yaw;
   public float jumpMovementFactor;
}
