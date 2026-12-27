package net.augustus.modules.modes.fly;

import net.augustus.ClientManagers;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89915781;

public class GroundCollisionFlyMode extends FlyMode {
   public double collisionFloorY = 0.0;

   public GroundCollisionFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.collisionFloorY = mc.f_28396371.f_31030949 - 0.5;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      C_81592558 block = event.getBlock();
      if ((
            block instanceof C_63816781
               || block instanceof C_13709197 && this.fly.onWater.getValue()
               || block instanceof C_89915781 && this.fly.onWeb.getValue()
         )
         && event.getBlockPos().m_62825721() < this.collisionFloorY) {
         C_32594356 blockPos = event.getBlockPos();
         C_82690114 box = new C_82690114(
            blockPos.m_32364273(),
            blockPos.m_62825721(),
            blockPos.m_23514936(),
            blockPos.m_32364273() + 1,
            blockPos.m_62825721() + ClientManagers.moduleManager.fly.collisionY.getValue(),
            blockPos.m_23514936() + 1
         );
         event.setBoundingBox(box);
      }
   }
}
