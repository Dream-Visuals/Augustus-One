package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.ConnectScreenStatics;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import net.augustus.ui.menu.AbstractMainMenuScreen;
import net.augustus.ui.menu.ClientTabContainerScreen;
import net.augustus.utils.network.DnsCacheFlusher;
import net.minecraft.unmapped.C_19869088;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_91543234;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_19869088.class)
public abstract class DisconnectedScreenAdded extends C_19869088 {
   protected DisconnectedScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null, (java.lang.String)null, (net.minecraft.unmapped.C_95231345)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_85740840 f_75110938;
   @Shadow private net.minecraft.unmapped.C_95231345 f_78971208;

   public void augustus$patch$DisconnectedScreen$buttonClicked(C_85125467 button) throws IOException {
      if (button.f_92999450 == 0) {
         C_85740840 parentScreen2 = this.f_75110938;
         super.f_78495264.m_52715402(parentScreen2);
      } else if (button.f_92999450 == 1) {
         String str = ConnectScreenStatics.lastServerIp + ":" + ConnectScreenStatics.lastServerPort;
         super.f_78495264
            .m_52715402(new C_43496149(new C_84978437(AbstractMainMenuScreen.createMainMenuScreen()), super.f_78495264, new C_91543234(str, str, false)));
      } else if (button.f_92999450 == 2) {
         Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(this.f_78971208.m_42269114()), null);
      } else if (button.f_92999450 == 3) {
         DnsCacheFlusher.flushDns();
      } else if (button.f_92999450 == 4) {
         super.f_78495264.m_52715402(new ClientTabContainerScreen(this, 0));
      }
   }

   @Inject(method = "m_30778170(Lnet/minecraft/unmapped/C_85125467;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$buttonClicked$0(C_85125467 value, CallbackInfo ci) {
      try {
         this.augustus$patch$DisconnectedScreen$buttonClicked(value);
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }
}
