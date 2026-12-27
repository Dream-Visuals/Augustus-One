package net.augustus.modules.world.scaffold;

import net.minecraft.world.HitResult;

public class ScaffoldRaycastResult {
   public HitResult hitResult;
   public float pitch;

   public ScaffoldRaycastResult(HitResult hit, float f) {
      this.hitResult = hit;
      this.pitch = f;
   }
}
