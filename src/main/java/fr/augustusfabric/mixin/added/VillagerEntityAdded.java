package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_56964626;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_56964626.class)
public abstract class VillagerEntityAdded extends C_56964626 {
   protected VillagerEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null);
   }

   public String getDisplayNameString() {
      return this.m_33641726().m_42269114();
   }
}
