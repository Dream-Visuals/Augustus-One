package net.augustus.modules.movement;

import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_83946278;

public class FlyDragonEntity extends C_83946278 {
   public final Fly fly;

   public FlyDragonEntity(Fly fly2, C_64041439 world) {
      super(world);
      this.fly = fly2;
   }

   public boolean m_85504197() {
      return !Fly.getEnderDragonSoundSetting(this.fly).getValue();
   }

   public void m_05889452(C_42232651 entity) {
   }

   public void m_57387292() {
   }
}
