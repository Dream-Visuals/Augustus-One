package net.augustus.utils.simulation;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class EntityMotionSnapshot {
   public Vec3d prevPrevPos;
   public Vec3d currentPos;
   public float prevRotationYawHead;
   public Vec3d prevPos;
   public boolean sneaking;
   public boolean onGround;

   public EntityMotionSnapshot(LivingEntity entity) {
      this.currentPos = (Vec3d)entity.positionHistory.getFromEnd(0);
      this.prevPos = (Vec3d)entity.positionHistory.getFromEnd(1);
      this.prevPrevPos = (Vec3d)entity.positionHistory.getFromEnd(2);
      this.onGround = entity.onGround;
      this.sneaking = entity.isSneaking();
      this.prevRotationYawHead = entity.lastHeadYaw;
   }
}
