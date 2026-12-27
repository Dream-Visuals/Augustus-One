package fr.augustusfabric.mixin.added;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.augustusfabric.added.cls.client.network.OldServerPinger$DefaultNetHandlerStatusClient;
import java.net.InetAddress;
import java.net.UnknownHostException;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.unmapped.C_04787565;
import net.minecraft.unmapped.C_05587068;
import net.minecraft.unmapped.C_44659182;
import net.minecraft.unmapped.C_82335883;
import net.minecraft.unmapped.C_84401788;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_98834311;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_84401788.class)
public abstract class MultiplayerServerListPingerAdded extends C_84401788 {
   @Shadow @Final private java.util.List f_41614371;

   public void augustus$patch$MultiplayerServerListPinger$add(C_91543234 serverData) throws UnknownHostException {
      C_44659182 serverAddress = C_44659182.m_16211887(serverData.f_01631523);
      InetAddress byName = InetAddress.getByName(serverAddress.m_89278125());
      C_05587068 networkManager = C_05587068.m_20835321(byName, serverAddress.m_64090479(), false);
      this.f_41614371.add(networkManager);
      serverData.f_66672935 = "Pinging...";
      serverData.f_42674065 = -1L;
      serverData.f_54272623 = null;
      networkManager.m_28862542(new OldServerPinger$DefaultNetHandlerStatusClient(this, networkManager, serverData));

      try {
         if (ViaAugustus.targetProtocolVersion.newerThan(ProtocolVersion.v1_17)) {
            networkManager.m_48086380(new C_04787565(47, byName.getHostName(), serverAddress.m_64090479(), C_98834311.f_45533495));
         } else {
            networkManager.m_48086380(new C_04787565(47, serverAddress.m_89278125(), serverAddress.m_64090479(), C_98834311.f_45533495));
         }

         networkManager.m_48086380(new C_82335883());
      } catch (Throwable e) {
         C_84401788.f_46376317.error(e);
      }
   }

   @Inject(method = "m_29914745(Lnet/minecraft/unmapped/C_91543234;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$add$0(C_91543234 value, CallbackInfo ci) {
      try {
         this.augustus$patch$MultiplayerServerListPinger$add(value);
      } catch (UnknownHostException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }
}
