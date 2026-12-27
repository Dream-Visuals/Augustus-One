package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_61390454;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_61390454.class)
public abstract class RenderChunkStorageAdded extends C_61390454 {
   protected RenderChunkStorageAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (int)0, (net.minecraft.unmapped.C_24384787)null, (net.minecraft.unmapped.C_72988866)null);
   }

   public int getBaseCoordinate(int n, int n2, int n3) {
      int n4 = n3 * 16;
      int n5 = n4 - n + n2 / 2;
      if (n5 < 0) {
         n5 -= n2 - 1;
      }

      return n4 - n5 / n2 * n2;
   }
}
