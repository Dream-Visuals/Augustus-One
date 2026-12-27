package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_92766678;
import net.minecraft.unmapped.C_93318205;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_93318205.class)
public abstract class EmptyChunkAdded extends C_93318205 {
   protected EmptyChunkAdded() {
      super((net.minecraft.unmapped.C_64041439)null, (int)0, (int)0);
   }

   public int getLightFor(C_92766678 enumSkyBlock, int n, int n2, int n3) {
      return enumSkyBlock.f_69975077;
   }
}
