package net.augustus.modules.misc.helper;

import net.augustus.utils.simulation.EntityMotionSnapshot;
import net.augustus.utils.simulation.PlayerTickSnapshot;
import net.minecraft.unmapped.C_54206210;
import net.minecraft.unmapped.C_94584382;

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
   public C_94584382 targetState;
   public double targetZ;
   public double motionZ;
   public C_54206210 movementInput;
   public boolean applyVelocity;
   public double targetY;
   public EntityMotionSnapshot entityState;
   public float yaw;
   public float jumpMovementFactor;
}
