package fr.augustusfabric.mixin.added;

import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import com.mojang.authlib.exceptions.InvalidCredentialsException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import fr.augustusfabric.added.ConnectScreenStatics;
import fr.augustusfabric.added.cls.client.network.NetHandlerLoginClient$DefaultAuthenticator;
import fr.augustusfabric.added.cls.client.network.NetHandlerLoginClient$DefaultGenericFutureListener;
import io.netty.util.concurrent.GenericFutureListener;
import java.math.BigInteger;
import java.net.Authenticator;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.augustus.Augustus;
import net.augustus.ui.multiplayer.ConnectionStatus;
import net.augustus.utils.network.ProxyEntry;
import net.minecraft.unmapped.C_12054398;
import net.minecraft.unmapped.C_22489475;
import net.minecraft.unmapped.C_27385358;
import net.minecraft.unmapped.C_37022642;
import net.minecraft.unmapped.C_47548277;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_55766165;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_98834311;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_22489475.class)
public abstract class ClientLoginNetworkHandlerAdded extends C_22489475 {
   @Shadow @Final private static org.apache.logging.log4j.Logger f_58001851;
   protected ClientLoginNetworkHandlerAdded() {
      super((net.minecraft.unmapped.C_05587068)null, (net.minecraft.client.Minecraft)null, (net.minecraft.unmapped.C_85740840)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_85740840 f_90385147;
   @Shadow @Final private net.minecraft.client.Minecraft f_92459809;
   @Shadow private com.mojang.authlib.GameProfile f_93610855;
   @Shadow protected abstract com.mojang.authlib.minecraft.MinecraftSessionService m_16989579();

   public void augustus$patch$ClientLoginNetworkHandler$handleHello(C_47548277 packet) {
      SecretKey secretKey = C_55766165.m_45899671();
      String serverId = packet.m_72040297();
      PublicKey publicKey = packet.m_66181370();
      String str = new BigInteger(C_55766165.m_36033183(serverId, publicKey, secretKey)).toString(16);
      if (this.f_92459809.m_73689431() != null && this.f_92459809.m_73689431().isLanServer()) {
         try {
            ConnectScreenStatics.addConnectionStatus(ConnectionStatus.VERIFYING_SESSION);
            this.m_16989579().joinServer(this.f_92459809.m_69521290().m_57854410(), this.f_92459809.m_69521290().m_50076801(), str);
         } catch (AuthenticationException e) {
            f_58001851.warn("Couldn't connect to auth servers but will continue to join LAN");
         }
      } else {
         try {
            ConnectScreenStatics.addConnectionStatus(ConnectionStatus.VERIFYING_SESSION);
            this.m_16989579().joinServer(this.f_92459809.m_69521290().m_57854410(), this.f_92459809.m_69521290().m_50076801(), str);
         } catch (AuthenticationUnavailableException e) {
            this.f_40997890
               .m_13595665(new C_69136080("§c§lLogin failed!\n\n§cAuthentication servers are down.\n§7You will need to wait until they are back up to login."));
            return;
         } catch (InvalidCredentialsException e) {
            this.f_40997890.m_13595665(new C_69136080("§c§lLogin failed!\n\n§cYour session is no longer valid.\n§7Please relogin in the §6§laugustus menu"));
            return;
         } catch (AuthenticationException e) {
            this.f_40997890.m_13595665(new C_52592795("disconnect.loginFailedInfo", new Object[]{e.getMessage()}));
            return;
         } catch (NullPointerException e) {
            this.f_40997890.m_13595665(new C_69136080("§c§lLogin failed!\n\n§cPlease login to a §6§lpremium account §cin the §6§laugustus menu"));
            return;
         }
      }

      this.f_40997890
         .m_00234283(
            new C_37022642(secretKey, publicKey, packet.m_02348394()),
            new NetHandlerLoginClient$DefaultGenericFutureListener(this, secretKey),
            new GenericFutureListener[0]
         );
   }

   @Inject(method = "m_78348622(Lnet/minecraft/unmapped/C_47548277;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleHello$0(C_47548277 value, CallbackInfo ci) {
      this.augustus$patch$ClientLoginNetworkHandler$handleHello(value);
      ci.cancel();
   }

   public MinecraftSessionService augustus$patch$ClientLoginNetworkHandler$getSessionService() {
      ProxyEntry proxy = Augustus.getInstance().getProxy();
      if (proxy != null) {
         String username = proxy.getUsername();
         String password = proxy.getPassword();
         if (username != null && !username.isEmpty()) {
            Authenticator.setDefault(new NetHandlerLoginClient$DefaultAuthenticator(this, username, password));
         }

         MinecraftSessionService sessionService = proxy.getSessionService();
         if (sessionService != null) {
            return sessionService;
         }
      }

      return this.f_92459809.m_00670264();
   }

   @Inject(method = "m_16989579()Lcom/mojang/authlib/minecraft/MinecraftSessionService;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getSessionService$1(CallbackInfoReturnable cir) {
      MinecraftSessionService minecraftSessionService = this.augustus$patch$ClientLoginNetworkHandler$getSessionService();
      cir.setReturnValue(minecraftSessionService);
   }

   public void augustus$patch$ClientLoginNetworkHandler$handleCompressionThreshold(C_27385358 packet) {
      if (!this.f_40997890.m_66517083()) {
         ConnectScreenStatics.addConnectionStatus(ConnectionStatus.ENABLING_COMPRESSION);
         this.f_40997890.m_63287756(packet.m_96417534());
      }
   }

   @Inject(method = "m_84262100(Lnet/minecraft/unmapped/C_27385358;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleCompressionThreshold$2(C_27385358 value, CallbackInfo ci) {
      this.augustus$patch$ClientLoginNetworkHandler$handleCompressionThreshold(value);
      ci.cancel();
   }

   public void augustus$patch$ClientLoginNetworkHandler$handleLoginSuccess(C_12054398 packet) {
      ConnectScreenStatics.addConnectionStatus(ConnectionStatus.SUCCESS);
      this.f_93610855 = packet.m_68897360();
      this.f_40997890.m_26191327(C_98834311.f_21760349);
      this.f_40997890.m_28862542(new C_88014908(this.f_92459809, this.f_90385147, this.f_40997890, this.f_93610855));
   }

   @Inject(method = "m_07486018(Lnet/minecraft/unmapped/C_12054398;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleLoginSuccess$3(C_12054398 value, CallbackInfo ci) {
      this.augustus$patch$ClientLoginNetworkHandler$handleLoginSuccess(value);
      ci.cancel();
   }
}
