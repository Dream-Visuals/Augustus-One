package fr.augustusfabric.mixin.added;

import java.util.List;
import net.minecraft.unmapped.C_42699272;
import net.minecraft.unmapped.C_61027059;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_42699272.class)
public abstract class EntityDataS2CPacketAdded extends C_42699272 {
   @Shadow private java.util.List f_19934066;

   public List<C_61027059.C_95179189> getDataManagerEntries() {
      return this.f_19934066;
   }
}
