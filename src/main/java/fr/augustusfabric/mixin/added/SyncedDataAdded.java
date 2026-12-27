package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.SyncedData_EntryStatics;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.modules.misc.ExploitFixer;
import net.minecraft.unmapped.C_61027059;
import net.minecraft.unmapped.C_61027059.C_95179189;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_61027059.class)
public abstract class SyncedDataAdded extends C_61027059 {
   protected SyncedDataAdded() {
      super((net.minecraft.unmapped.C_42232651)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_42232651 f_08112890;
   @Shadow @Final private java.util.Map f_22320309;
   @Shadow private boolean f_55053861;
   @Shadow private java.util.concurrent.locks.ReadWriteLock f_77618316;

   public void augustus$patch$SyncedData$update(List list) {
      this.f_77618316.writeLock().lock();

      for (C_95179189 watchableObject : (Iterable<C_95179189>)list) {
         C_95179189 watchableObject2 = (C_95179189)this.f_22320309.get(watchableObject.m_34487317());
         if (watchableObject2 != null) {
            ExploitFixer exploitFixer = Augustus.getInstance().getModuleManager().exploitFixer;
            boolean flag;
            if (exploitFixer.isToggled() && exploitFixer.dataWatcherFix.getValue()) {
               flag = SyncedData_EntryStatics.getObjectType(watchableObject2) == watchableObject.m_89539409();
            } else {
               flag = true;
            }

            if (flag) {
               watchableObject2.m_55305107(watchableObject.m_25249027());
               this.f_08112890.m_36524865(watchableObject.m_34487317());
            }
         }
      }

      this.f_77618316.writeLock().unlock();
      this.f_55053861 = true;
   }

   @Inject(method = "m_47989627(Ljava/util/List;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$update$0(List list, CallbackInfo ci) {
      this.augustus$patch$SyncedData$update(list);
      ci.cancel();
   }
}
