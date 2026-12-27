package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_88708284.class)
public abstract class ItemStackAdded {
   public int cachedItemHash;
   public int slotIndex;

   public int getCachedItemHash() {
      return this.cachedItemHash;
   }

   public int getSlotIndex() {
      return this.slotIndex;
   }

   public void setSlotIndex(int n) {
      this.slotIndex = n;
   }
}
