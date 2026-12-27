package net.augustus.modules.modes.fly;

import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_82690114;

public class UniversoCraftFlyMode extends FlyMode {
   private double collisionFloorY = 0.0;

   public UniversoCraftFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      this.collisionFloorY = mc.f_28396371.f_31030949 - 0.9;
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      C_32594356 pos = new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 0.9, mc.f_28396371.f_97691941);
      if (!mc.f_26407825.m_77852500(pos).m_41958956().m_80741346()) {
         event.setOnGround(false);
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (event.getBlock() instanceof C_63816781 && event.getBlockPos().m_62825721() < this.collisionFloorY) {
         C_32594356 blockPos = event.getBlockPos();
         event.setBoundingBox(
            new C_82690114(
               blockPos.m_32364273(),
               blockPos.m_62825721(),
               blockPos.m_23514936(),
               blockPos.m_32364273() + 1,
               blockPos.m_62825721() + 1,
               blockPos.m_23514936() + 1
            )
         );
      }
   }
}
