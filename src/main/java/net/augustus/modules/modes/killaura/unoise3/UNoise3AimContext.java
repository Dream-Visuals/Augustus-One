package net.augustus.modules.modes.killaura.unoise3;

import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class UNoise3AimContext {
   public double delayedFuturePitch;
   public double[] expandedAngleBounds;
   public Box targetBoundingBox;
   public Vec3d targetPos;
   public double lastGoalAngle;
   public boolean firstTickOnTarget;
   public double[] delayedFuturePitchBounds;
   public double[] hittableAngleBounds;
   public LocalClientPlayerEntity player;
   public double silencedGoalAngle;
   public double currentAngle;
   public boolean vertical;
   public Vec3d closestTargetPoint;
   public Vec3d playerEyePos;
   public double[] unoccludedAngleBounds;
   public LivingEntity target;
   public double[] exactAngleBounds;
   public double delayedNoobPitch;
}
