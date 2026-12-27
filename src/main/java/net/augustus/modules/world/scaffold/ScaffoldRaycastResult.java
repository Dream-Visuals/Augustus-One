package net.augustus.modules.world.scaffold;

import net.minecraft.unmapped.C_24654288;

public class ScaffoldRaycastResult {
   public C_24654288 hitResult;
   public float pitch;

   public ScaffoldRaycastResult(C_24654288 hit, float f) {
      this.hitResult = hit;
      this.pitch = f;
   }
}
