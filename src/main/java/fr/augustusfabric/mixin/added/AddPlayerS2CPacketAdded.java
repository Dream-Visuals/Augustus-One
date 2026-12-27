package fr.augustusfabric.mixin.added;

import java.util.List;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_61027059.C_95179189;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_18608044.class)
public abstract class AddPlayerS2CPacketAdded extends C_18608044 {
   @Shadow private net.minecraft.unmapped.C_61027059 f_14454786;
   @Shadow private java.util.List f_97774674;

   public List<C_95179189> getDataManagerEntries() {
      if (this.f_97774674 == null) {
         this.f_97774674 = this.f_14454786.m_64545226();
      }

      return this.f_97774674;
   }
}
