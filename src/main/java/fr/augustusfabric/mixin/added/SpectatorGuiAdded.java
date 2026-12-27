package fr.augustusfabric.mixin.added;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_05206503;
import net.minecraft.unmapped.C_37362335;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_05206503.class)
public abstract class SpectatorGuiAdded extends C_05206503 {
   protected SpectatorGuiAdded() {
      super((net.minecraft.client.Minecraft)null);
   }

   @Shadow private long f_03977651;
   @Shadow private net.minecraft.unmapped.C_37362335 f_73274588;

   public void onHotbarSelected(int n) {
      this.f_03977651 = Minecraft.m_55160953();
      if (this.f_73274588 != null) {
         this.f_73274588.m_60818086(n);
      } else {
         this.f_73274588 = new C_37362335(this);
      }
   }
}
