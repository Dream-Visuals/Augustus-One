package fr.augustusfabric.added.cls.client.network;

import com.google.common.util.concurrent.FutureCallback;
import fr.augustusfabric.added.ClientPlayNetworkHandlerStatics;
import net.minecraft.unmapped.C_80703883;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_80703883.C_40300666;

public class NetHandlerPlayClient$DefaultFutureCallback2 implements FutureCallback {
   public final String hash;
   public final C_88014908 netHandlerPlayClient;

   public void onSuccess(Object obj) {
      ClientPlayNetworkHandlerStatics.accessNetManager(this.netHandlerPlayClient).m_48086380(new C_80703883(this.hash, C_40300666.f_26483559));
   }

   public NetHandlerPlayClient$DefaultFutureCallback2(C_88014908 netHandlerPlayClient2, String str) {
      this.netHandlerPlayClient = netHandlerPlayClient2;
      this.hash = str;
   }

   public void onFailure(Throwable t) {
      ClientPlayNetworkHandlerStatics.accessNetManager(this.netHandlerPlayClient).m_48086380(new C_80703883(this.hash, C_40300666.f_62351637));
   }
}
