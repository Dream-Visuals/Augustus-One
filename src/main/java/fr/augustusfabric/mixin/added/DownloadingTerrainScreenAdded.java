package fr.augustusfabric.mixin.added;

import net.augustus.events.listeners.DownloadTerrainListener;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_67960412;
import net.minecraft.unmapped.C_85125467;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_67960412.class)
public abstract class DownloadingTerrainScreenAdded extends C_67960412 {
   protected DownloadingTerrainScreenAdded() {
      super((net.minecraft.unmapped.C_88014908)null);
   }

   public void augustus$patch$DownloadingTerrainScreen$init() {
      super.f_78519977.clear();
      super.f_78519977.add(new C_85125467(0, super.f_05230747 / 2 - 100, 2, C_49122968.f_26196282 + C_49122968.f_37684650.toString() + "Disconnect"));
      super.f_78519977
         .add(new C_85125467(1, super.f_05230747 / 2 - 100, super.f_07021018 - 20 - 2, C_49122968.f_26196282 + C_49122968.f_40250287.toString() + "Force Load"));
      DownloadTerrainListener.postDownloadTerrain();
   }

   @Inject(method = "m_41805697()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$init$0(CallbackInfo ci) {
      this.augustus$patch$DownloadingTerrainScreen$init();
      ci.cancel();
   }
}
