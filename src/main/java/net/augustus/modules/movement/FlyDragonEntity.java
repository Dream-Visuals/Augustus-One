package net.augustus.modules.movement;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonEntity;
import net.minecraft.world.World;

public class FlyDragonEntity extends EnderDragonEntity {
   public final Fly fly;

   public FlyDragonEntity(Fly fly2, World world) {
      super(world);
      this.fly = fly2;
   }

   @Override
   public boolean isSilent() {
      return !Fly.getEnderDragonSoundSetting(this.fly).getValue();
   }

   @Override
   public void pushAway(Entity entity) {
   }

   @Override
   public void pushAwayCollidingEntities() {
   }
}
