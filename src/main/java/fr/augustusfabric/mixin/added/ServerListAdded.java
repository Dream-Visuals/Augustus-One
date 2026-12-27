package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_57884255;
import net.minecraft.unmapped.C_91543234;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_57884255.class)
public abstract class ServerListAdded extends C_57884255 {
   protected ServerListAdded() {
      super((net.minecraft.client.Minecraft)null);
   }

   @Shadow @Final private java.util.List f_43716359;

   public void setServerData(int n, C_91543234 serverData) {
      this.f_43716359.set(n, serverData);
   }
}
