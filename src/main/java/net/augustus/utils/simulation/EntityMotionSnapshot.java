package net.augustus.utils.simulation;

import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_94584382;

public class EntityMotionSnapshot {
   public C_94584382 prevPrevPos;
   public C_94584382 currentPos;
   public float prevRotationYawHead;
   public C_94584382 prevPos;
   public boolean sneaking;
   public boolean onGround;

   public EntityMotionSnapshot(C_74425583 entity) {
      this.currentPos = (C_94584382)entity.positionHistory.getFromEnd(0);
      this.prevPos = (C_94584382)entity.positionHistory.getFromEnd(1);
      this.prevPrevPos = (C_94584382)entity.positionHistory.getFromEnd(2);
      this.onGround = entity.f_47825615;
      this.sneaking = entity.m_40164672();
      this.prevRotationYawHead = entity.f_28781883;
   }
}
