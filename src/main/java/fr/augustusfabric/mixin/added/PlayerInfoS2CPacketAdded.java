package fr.augustusfabric.mixin.added;

import java.util.List;
import net.minecraft.unmapped.C_70759607;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_70759607.class)
public abstract class PlayerInfoS2CPacketAdded extends C_70759607 {
   @Shadow @Final private java.util.List f_41565043;

   public List<C_70759607.C_05019996> getPlayers() {
      return this.f_41565043;
   }
}
