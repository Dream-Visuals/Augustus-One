package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_12356698;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_12356698.class)
public abstract class InventorySlotAdded extends C_12356698 {
   protected InventorySlotAdded() {
      super((net.minecraft.unmapped.C_43616774)null, (int)0, (int)0, (int)0);
   }

   public double getDistanceTo(C_12356698 slot) {
      int n = slot.f_95205544 - this.f_95205544;
      int n2 = slot.f_40293340 - this.f_40293340;
      return Math.sqrt(n * n + n2 * n2);
   }
}
