package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_68899226;
import net.minecraft.unmapped.C_68899226.C_57602253;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_68899226.class)
public abstract class Long2ObjectHashMapAdded extends C_68899226 {
   @Shadow private int f_90847271;

   public long[] getKeys() {
      long[] longs = new long[this.f_90847271];
      int n = 0;

      for (C_57602253 entry : this.f_16031248) {
         for (C_57602253 i = entry; i != null; i = i.f_87767751) {
            longs[n++] = i.f_40548315;
         }
      }

      return longs;
   }
}
