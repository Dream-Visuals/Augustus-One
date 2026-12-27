package fr.augustusfabric.mixin.added;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.BlockChangeEvent;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.type.EventState;
import baritone.api.utils.Pair;
import baritone.utils.ChunkPos;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.MoreExecutors;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import fr.augustusfabric.added.ClientPlayNetworkHandlerStatics;
import fr.augustusfabric.added.cls.client.network.NetHandlerPlayClient$DefaultFutureCallback;
import fr.augustusfabric.added.cls.client.network.NetHandlerPlayClient$DefaultFutureCallback2;
import fr.augustusfabric.added.cls.client.network.NetHandlerPlayClient$DefaultFutureCallback3;
import fr.augustusfabric.compat.Ctors;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.PacketStage;
import net.augustus.events.listeners.ChunkLoadListener;
import net.augustus.events.listeners.PacketListener;
import net.augustus.modules.player.NoRotationSet;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.interfaces.MC;
import net.augustus.utils.player.SilentSlotManager;
import net.augustus.viaversion.ViaAugustus;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04635774;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_06007608;
import net.minecraft.unmapped.C_10010951;
import net.minecraft.unmapped.C_10931475;
import net.minecraft.unmapped.C_13860305;
import net.minecraft.unmapped.C_14614014;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_19596493;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_22481487;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_31847740;
import net.minecraft.unmapped.C_34267874;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_35876374;
import net.minecraft.unmapped.C_36877109;
import net.minecraft.unmapped.C_37334942;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_44609773;
import net.minecraft.unmapped.C_44929569;
import net.minecraft.unmapped.C_45196643;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_47185453;
import net.minecraft.unmapped.C_47909326;
import net.minecraft.unmapped.C_48105049;
import net.minecraft.unmapped.C_48216712;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_62858513;
import net.minecraft.unmapped.C_62933986;
import net.minecraft.unmapped.C_63254213;
import net.minecraft.unmapped.C_64074579;
import net.minecraft.unmapped.C_64282894;
import net.minecraft.unmapped.C_67960412;
import net.minecraft.unmapped.C_72592390;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_77068734;
import net.minecraft.unmapped.C_80703883;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_87542771;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_89996999;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_92666871;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_96114107;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_06007608.C_36868821;
import net.minecraft.unmapped.C_10931475.C_23384688;
import net.minecraft.unmapped.C_20099658.C_12465969;
import net.minecraft.unmapped.C_24866764.C_00540229;
import net.minecraft.unmapped.C_36877109.C_29575995;
import net.minecraft.unmapped.C_44609773.C_56364878;
import net.minecraft.unmapped.C_80703883.C_40300666;
import net.minecraft.unmapped.C_91543234.C_10009344;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wdl.WDLHooks;
import java.util.concurrent.Executor;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.ListenableFuture;
import fr.augustusfabric.added.ServerListStatics;

@Mixin(C_88014908.class)
public abstract class ClientPlayNetworkHandlerAdded extends C_88014908 implements MC {
   protected ClientPlayNetworkHandlerAdded() {
      super((net.minecraft.client.Minecraft)null, (net.minecraft.unmapped.C_85740840)null, (net.minecraft.unmapped.C_05587068)null, (com.mojang.authlib.GameProfile)null);
   }

   @Shadow private net.minecraft.unmapped.C_34399650 f_05199510;
   @Shadow private net.minecraft.client.Minecraft f_19313046;
   @Shadow private boolean f_43289950;
   @Shadow @Final private java.util.Map f_62094986;

   public void addToSendQueueUnchecked(C_03562565 packet) {
      this.f_62887500.m_48086380(packet);
   }

   public synchronized Map<java.util.UUID, C_97147141> getPlayerInfoMap2() {
      return this.f_62094986;
   }

   public boolean validateResourcePackUrl(String str, String str2) {
      try {
         String scheme = new URI(str).getScheme();
         boolean flag = "level".equals(scheme);
         if (!"http".equals(scheme) && !"https".equals(scheme) && !flag) {
            throw new URISyntaxException(str, "Wrong protocol");
         } else if (!flag || !str.contains("..") && str.endsWith("/resources.zip")) {
            return true;
         } else {
            throw new URISyntaxException(str, "Invalid levelstorage resourcepack path");
         }
      } catch (URISyntaxException e) {
         this.f_62887500.m_48086380(new C_80703883(str2, C_40300666.f_62351637));
         return false;
      }
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleInventoryMenuConfirm(C_31847740 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      if (ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_17)) {
         this.m_43500316(Ctors.new_InventoryMenuConfirmC2SPacket(packet.m_04582617()));
      } else {
         C_46053237 container = null;
         C_57778754 thePlayer = this.f_19313046.f_28396371;
         if (packet.m_04582617() == 0) {
            container = thePlayer.f_67740326;
         } else if (packet.m_04582617() == thePlayer.f_25936683.f_66294390) {
            container = thePlayer.f_25936683;
         }

         if (container != null && !packet.isAccepted()) {
            this.m_43500316(new C_77068734(packet.m_04582617(), packet.m_95274561(), true));
         }
      }
   }

   @Inject(method = "m_73057520(Lnet/minecraft/unmapped/C_31847740;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleInventoryMenuConfirm$0(C_31847740 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleInventoryMenuConfirm(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleResourcePack(C_89996999 packet) {
      String url = packet.m_90327797();
      String hash = packet.m_87194810();
      if (ViaAugustus.targetProtocolVersion.olderThanOrEqualTo(ProtocolVersion.v1_8) || this.validateResourcePackUrl(url, hash)) {
         if (url.startsWith("level://")) {
            try {
               String str = URLDecoder.decode(url.substring("level://".length()), StandardCharsets.UTF_8.toString());
               File file = new File(this.f_19313046.f_25803373, "saves");
               File file2 = new File(file, str);
               if (file2.isFile()) {
                  this.f_62887500.m_48086380(new C_80703883(hash, C_40300666.f_00829102));
                  Futures.addCallback(
                     this.f_19313046.m_21067396().m_38583404(file2),
                     new NetHandlerPlayClient$DefaultFutureCallback(this, hash),
                     MoreExecutors.sameThreadExecutor()
                  );
                  return;
               }
            } catch (UnsupportedEncodingException e) {
            }

            this.f_62887500.m_48086380(new C_80703883(hash, C_40300666.f_62351637));
         } else {
            C_91543234 currentServerData = this.f_19313046.m_73689431();
            if (currentServerData != null && currentServerData.m_70457797() == C_10009344.f_30721518) {
               this.f_62887500.m_48086380(new C_80703883(hash, C_40300666.f_00829102));
               Futures.addCallback(
                  this.f_19313046.m_21067396().m_91194342(url, hash),
                  new NetHandlerPlayClient$DefaultFutureCallback2(this, hash),
                  MoreExecutors.sameThreadExecutor()
               );
            } else if (currentServerData != null && currentServerData.m_70457797() != C_10009344.f_35823541) {
               this.f_62887500.m_48086380(new C_80703883(hash, C_40300666.f_64993397));
            } else {
               C_22481487 guiYesNo = new C_22481487(
                  (arg_0, arg_1) -> this.augustusLambda$handleResourcePack$0(hash, url, arg_0, arg_1),
                  C_38554624.m_54126296("multiplayer.texturePrompt.line1"),
                  C_38554624.m_54126296("multiplayer.texturePrompt.line2"),
                  0
               );
               guiYesNo.resourcePackNetManager = this.f_62887500;
               guiYesNo.resourcePackUrl = url;
               guiYesNo.resourcePackHash = hash;
               Minecraft gameController2 = this.f_19313046;
               Runnable runnable = () -> this.augustusLambda$handleResourcePack$1(guiYesNo);
               gameController2.m_78135006(runnable);
            }
         }
      }
   }

   @Inject(method = "m_87672889(Lnet/minecraft/unmapped/C_89996999;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleResourcePack$1(C_89996999 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleResourcePack(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$sendPacket(C_03562565 packet) {
      EventPacket event = PacketListener.postPacket(packet, PacketStage.SEND);
      if (!event.isCancelled()) {
         this.f_62887500.m_48086380(event.getPacket());
      }
   }

   @Inject(method = "m_43500316(Lnet/minecraft/unmapped/C_03562565;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$sendPacket$2(C_03562565 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$sendPacket(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleGameEvent(C_35876374 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_57778754 thePlayer = this.f_19313046.f_28396371;
      int gameState = packet.m_03269312();
      float value = packet.getValue();
      int n = C_45510667.m_44742066(value + 0.5F);
      if (gameState >= 0 && gameState < C_35876374.f_63445800.length && C_35876374.f_63445800[gameState] != null) {
         thePlayer.m_83523863(new C_52592795(C_35876374.f_63445800[gameState]));
      }

      if (gameState == 1) {
         this.f_05199510.m_67440400().m_63337208(true);
         this.f_05199510.m_04000603(0.0F);
      } else if (gameState == 2) {
         this.f_05199510.m_67440400().m_63337208(false);
         this.f_05199510.m_04000603(1.0F);
      } else if (gameState == 3) {
         this.f_19313046.f_17639899.m_37421800(C_36868821.m_02741293(n));
      } else if (gameState == 4) {
         this.f_19313046.m_52715402(new C_72592390());
      } else if (gameState == 5) {
         C_76792751 gameSettings = this.f_19313046.f_58088711;
         if (value == 0.0F) {
            this.f_19313046.m_52715402(new C_63254213());
         } else if (value == 101.0F) {
            this.f_19313046
               .ingameGUI
               .m_20387035()
               .m_01836522(
                  new C_52592795(
                     "demo.help.movement",
                     new Object[]{
                        C_76792751.m_24794391(gameSettings.f_15607202.m_31350030()),
                        C_76792751.m_24794391(gameSettings.f_20678369.m_31350030()),
                        C_76792751.m_24794391(gameSettings.f_46759128.m_31350030()),
                        C_76792751.m_24794391(gameSettings.f_25268871.m_31350030())
                     }
                  )
               );
         } else if (value == 102.0F) {
            this.f_19313046
               .ingameGUI
               .m_20387035()
               .m_01836522(new C_52592795("demo.help.jump", new Object[]{C_76792751.m_24794391(gameSettings.f_94470987.m_31350030())}));
         } else if (value == 103.0F) {
            this.f_19313046
               .ingameGUI
               .m_20387035()
               .m_01836522(new C_52592795("demo.help.inventory", new Object[]{C_76792751.m_24794391(gameSettings.f_09184409.m_31350030())}));
         }
      } else if (gameState == 6) {
         this.f_05199510
            .m_70598418(thePlayer.f_78826675, thePlayer.f_31030949 + thePlayer.m_75246573(), thePlayer.f_97691941, "random.successful_hit", 0.18F, 0.45F, false);
      } else if (gameState == 7) {
         this.f_05199510.m_04000603(value);
      } else if (gameState == 8) {
         this.f_05199510.m_29822868(value);
      } else if (gameState == 10) {
         this.f_05199510.m_35448615(C_53395757.f_61771790, thePlayer.f_78826675, thePlayer.f_31030949, thePlayer.f_97691941, 0.0, 0.0, 0.0, new int[0]);
         this.f_05199510.m_70598418(thePlayer.f_78826675, thePlayer.f_31030949, thePlayer.f_97691941, "mob.guardian.curse", 1.0F, 1.0F, false);
      }
   }

   @Inject(method = "m_20237661(Lnet/minecraft/unmapped/C_35876374;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleGameEvent$3(C_35876374 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleGameEvent(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleTabList(C_48105049 packet) {
      this.f_19313046.ingameGUI.m_27426891().m_10755339(packet.m_38746733().m_42269114().length() == 0 ? null : packet.m_38746733());
      this.f_19313046.ingameGUI.m_27426891().m_89181476(packet.m_68497877().m_42269114().length() == 0 ? null : packet.m_68497877());
   }

   @Inject(method = "m_42986881(Lnet/minecraft/unmapped/C_48105049;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleTabList$4(C_48105049 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleTabList(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleLogin(C_47909326 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      Minecraft gameController2 = this.f_19313046;
      gameController2.f_17639899 = new C_34267874(this.f_19313046, this);
      this.f_05199510 = new C_34399650(
         this,
         new C_06007608(0L, packet.m_38703232(), false, packet.m_29013601(), packet.m_41267888()),
         packet.m_85613204(),
         packet.m_86474175(),
         this.f_19313046.f_40149437
      );
      this.f_19313046.f_58088711.f_01615796 = packet.m_86474175();
      C_34399650 clientWorldController2 = this.f_05199510;
      this.f_19313046.m_85741928(clientWorldController2);
      this.f_19313046.f_28396371.f_11819711 = packet.m_85613204();
      gameController2 = this.f_19313046;
      gameController2.m_52715402(ClientManagers.moduleManager.fixes.isNoTerrainDownloadEnabled() ? null : new C_67960412(this));
      this.f_19313046.f_28396371.m_16450697(packet.m_84474855());
      this.f_62844422 = packet.m_39245472();
      this.f_19313046.f_28396371.m_85256993(packet.m_02445914());
      this.f_19313046.f_17639899.m_37421800(packet.m_38703232());
      this.f_19313046.f_58088711.m_92015435();
      if (!mc.m_10057689() && mc.m_73689431() != null && mc.m_69521290() != null) {
         mc.m_69521290().updatePlayTime(true);
      }

      this.f_62887500.m_48086380(new C_19596493("MC|Brand", new C_04635774(Unpooled.buffer()).m_67283893(ClientBrandRetriever.getClientModName())));
   }

   @Inject(method = "m_46932114(Lnet/minecraft/unmapped/C_47909326;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleLogin$5(C_47909326 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleLogin(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleTitles(C_10931475 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_23384688 type = packet.m_22270316();
      String str = null;
      String str2 = null;
      String str3 = packet.m_10572881() != null ? packet.m_10572881().m_42269114() : "";
      switch (type) {
         case f_82190849:
            str = str3;
            break;
         case f_43334828:
            str2 = str3;
            break;
         case f_60180444:
            this.f_19313046.ingameGUI.m_80802341("", "", -1, -1, -1);
            this.f_19313046.ingameGUI.m_78505560();
            return;
      }

      this.f_19313046.ingameGUI.m_80802341(str, str2, packet.m_17612824(), packet.m_34104954(), packet.m_39816585());
   }

   @Inject(method = "m_51365096(Lnet/minecraft/unmapped/C_10931475;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleTitles$6(C_10931475 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleTitles(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleAttachEntity(C_37334942 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_42232651 entityByID = this.f_05199510.m_99124674(packet.m_36732517());
      C_42232651 entityByID2 = this.f_05199510.m_99124674(packet.m_51395640());
      if (packet.m_41172850() == 0) {
         boolean flag = false;
         if (packet.m_36732517() == this.f_19313046.f_28396371.m_27036738()) {
            entityByID = this.f_19313046.f_28396371;
            if (entityByID2 instanceof C_13860305) {
               ((C_13860305)entityByID2).m_61858988(false);
            }

            flag = entityByID.f_03824457 == null && entityByID2 != null;
         } else if (entityByID2 instanceof C_13860305) {
            ((C_13860305)entityByID2).m_61858988(true);
         }

         if (entityByID == null) {
            return;
         }

         entityByID.m_41678293(entityByID2);
         if (flag) {
            C_76792751 gameSettings = this.f_19313046.f_58088711;
            this.f_19313046
               .ingameGUI
               .m_62518566(C_38554624.m_54126296("mount.onboard", new Object[]{C_76792751.m_24794391(gameSettings.f_89071996.m_31350030())}), false);
         }
      } else if (packet.m_41172850() == 1 && entityByID instanceof C_21461336) {
         if (entityByID2 != null) {
            ((C_21461336)entityByID).m_24715293(entityByID2, false);
         } else {
            ((C_21461336)entityByID).m_16558386(false, false);
         }
      }
   }

   @Inject(method = "m_72656641(Lnet/minecraft/unmapped/C_37334942;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleAttachEntity$7(C_37334942 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleAttachEntity(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handlePlayerMove(C_24866764 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_57778754 thePlayer = this.f_19313046.f_28396371;
      double x = packet.m_08637855();
      double y = packet.m_74552989();
      double z = packet.m_29318203();
      float yaw = packet.m_20242117();
      float pitch = packet.m_51934531();
      C_94584382 vec = new C_94584382(mc.f_28396371.f_24826402, mc.f_28396371.f_35148123, mc.f_28396371.f_21201587);
      double d = 0.0;
      double d2 = 0.0;
      double d3 = 0.0;
      double d4 = 0.0;
      double d5 = 0.0;
      double d6 = 0.0;
      boolean flag = ViaAugustus.targetProtocolVersion.newerThanOrEqualTo(ProtocolVersion.v1_17);
      if (packet.getFlags().contains(C_00540229.f_55400447)) {
         if (flag) {
            d = vec.f_96140729;
            d4 = thePlayer.f_78826675 + z;
            thePlayer.f_09368719 += z;
            thePlayer.f_59999765 += z;
         } else {
            x += thePlayer.f_78826675;
         }
      } else if (flag) {
         d = 0.0;
         d4 = z;
         thePlayer.f_09368719 = z;
         thePlayer.f_59999765 = z;
      } else {
         thePlayer.f_24826402 = 0.0;
      }

      if (packet.getFlags().contains(C_00540229.f_70805004)) {
         if (flag) {
            d2 = vec.f_95060918;
            d5 = thePlayer.f_31030949 + y;
            thePlayer.f_93723721 += y;
            thePlayer.f_90348373 += y;
         } else {
            y += thePlayer.f_31030949;
         }
      } else if (flag) {
         d2 = 0.0;
         d5 = y;
         thePlayer.f_93723721 = y;
         thePlayer.f_90348373 = y;
      } else {
         thePlayer.f_35148123 = 0.0;
      }

      if (packet.getFlags().contains(C_00540229.f_91699251)) {
         if (flag) {
            d3 = vec.f_88390642;
            d6 = thePlayer.f_97691941 + x;
            thePlayer.f_84066837 += x;
            thePlayer.f_88346412 += x;
         } else {
            z += thePlayer.f_97691941;
         }
      } else if (flag) {
         d3 = 0.0;
         d6 = x;
         thePlayer.f_84066837 = x;
         thePlayer.f_88346412 = x;
      } else {
         thePlayer.f_21201587 = 0.0;
      }

      if (flag) {
         thePlayer.m_70517412(d4, d5, d6);
         thePlayer.f_24826402 = d;
         thePlayer.f_35148123 = d2;
         thePlayer.f_21201587 = d3;
      }

      if (packet.getFlags().contains(C_00540229.f_78215650)) {
         if (flag) {
            thePlayer.f_03549461 += pitch;
            thePlayer.f_45219594 = thePlayer.f_03549461;
         } else {
            pitch += Augustus.getInstance().getRotationController().hasNoActiveOwner()
               ? thePlayer.f_03549461
               : Augustus.getInstance().getRotationController().getCurrentRotation().pitch;
         }
      } else if (flag) {
         thePlayer.f_03549461 = pitch;
         thePlayer.f_45219594 = thePlayer.f_03549461;
      }

      if (packet.getFlags().contains(C_00540229.f_04662754)) {
         if (flag) {
            thePlayer.f_80130373 += yaw;
            thePlayer.f_74900774 = thePlayer.f_80130373;
         } else {
            yaw += Augustus.getInstance().getRotationController().hasNoActiveOwner()
               ? thePlayer.f_80130373
               : Augustus.getInstance().getRotationController().getCurrentRotation().yaw;
         }
      } else if (flag) {
         thePlayer.f_80130373 = yaw;
         thePlayer.f_74900774 = thePlayer.f_80130373;
      }

      thePlayer.m_03000503(x, y, z, yaw, pitch);
      if (!Augustus.getInstance().getModuleManager().noRotationSet.isToggled()
         || !Augustus.getInstance().getModuleManager().noRotationSet.mode.getSelectedValue().equalsIgnoreCase("Default")) {
         Augustus.getInstance().getYawPitchHelper().syncPlayerAngles(thePlayer, NoRotationSet.isRelativeZeroTeleport(packet));
      }

      this.f_62887500
         .m_48086380(
            new C_12465969(
               thePlayer.f_78826675,
               thePlayer.m_41837471().f_80314167 + packet.getResponseYOffset(),
               thePlayer.f_97691941,
               thePlayer.f_80130373,
               thePlayer.f_03549461,
               false
            )
         );
      if (!this.f_43289950) {
         this.f_19313046.f_28396371.f_59999765 = this.f_19313046.f_28396371.f_78826675;
         this.f_19313046.f_28396371.f_90348373 = this.f_19313046.f_28396371.f_31030949;
         this.f_19313046.f_28396371.f_88346412 = this.f_19313046.f_28396371.f_97691941;
         this.f_43289950 = true;
         C_85740840 screen = (C_85740840)null;
         this.f_19313046.m_52715402(screen);
      }
   }

   @Inject(method = "m_64056101(Lnet/minecraft/unmapped/C_24866764;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handlePlayerMove$8(C_24866764 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handlePlayerMove(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleEntityMove(C_48216712 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_42232651 entity = packet.m_48502660(this.f_05199510);
      if (entity != null) {
         entity.f_16319839 = entity.f_16319839 + packet.getPosX();
         entity.f_59722398 = entity.f_59722398 + packet.getPosY();
         entity.f_79826809 = entity.f_79826809 + packet.getPosZ();
         double d = entity.f_16319839 / 32.0;
         double d2 = entity.f_59722398 / 32.0;
         double d3 = entity.f_79826809 / 32.0;
         float rotationYaw = entity.f_80130373;
         float rotationPitch = entity.f_03549461;
         if (entity instanceof C_57778754
            && ClientManagers.moduleManager.debug.isToggled()
            && ClientManagers.moduleManager.debug.devToggleG != null
            && ClientManagers.moduleManager.debug.devToggleG.getValue()) {
            ChatUtil.sendChat("WARNING!");
         }

         if (entity instanceof C_57778754 && !Augustus.getInstance().getRotationController().hasNoActiveOwner()) {
            rotationYaw = Augustus.getInstance().getRotationController().getCurrentRotation().yaw;
            rotationPitch = Augustus.getInstance().getRotationController().getCurrentRotation().pitch;
         }

         entity.m_83820343(
            d,
            d2,
            d3,
            packet.isRotating() ? packet.m_00355134() * 360 / 256.0F : rotationYaw,
            packet.isRotating() ? packet.m_41040894() * 360 / 256.0F : rotationPitch,
            3,
            false
         );
         entity.f_47825615 = packet.m_58256953();
      }
   }

   @Inject(method = "m_07802130(Lnet/minecraft/unmapped/C_48216712;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleEntityMove$9(C_48216712 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleEntityMove(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleSignBlockEntityUpdate(C_64282894 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      boolean flag = false;
      if (this.f_19313046.f_26407825.m_09893682(packet.m_57255835())) {
         C_40735137 tileEntity = this.f_19313046.f_26407825.m_40611090(packet.m_57255835());
         if (tileEntity instanceof C_22460678) {
            C_22460678 tileEntitySign = (C_22460678)tileEntity;
            boolean flag2 = false;
            if (Augustus.getInstance().getModuleManager().exploitFixer.signCrash.getValue()) {
               for (C_95231345 component : packet.m_32833983()) {
                  if (component != null && component.m_30058393() != null && component.m_30058393().length() > 100) {
                     flag2 = true;
                  }
               }
            }

            if (tileEntitySign.m_94530570() && !flag2) {
               System.arraycopy(packet.m_32833983(), 0, tileEntitySign.f_27758266, 0, 4);
               tileEntitySign.m_38999452();
            }

            flag = true;
         }
      }

      if (!flag && this.f_19313046.f_28396371 != null) {
      }
   }

   @Inject(method = "m_51589643(Lnet/minecraft/unmapped/C_64282894;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleSignBlockEntityUpdate$10(C_64282894 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleSignBlockEntityUpdate(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handlePlayerCombat(C_44609773 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_42232651 entityByID = this.f_05199510.m_99124674(packet.f_43991052);
      if (packet.f_65569261 == C_56364878.f_06242511
         && this.f_05199510.m_99124674(packet.f_60135746) instanceof C_40996800
         && Augustus.getInstance().getModuleManager().baritone.isToggled()) {
         IBaritone baritoneForConnection = BaritoneAPI.getProvider().getBaritoneForConnection(this);
         if (baritoneForConnection != null) {
            baritoneForConnection.getGameEventHandler().onPlayerDeath();
         }
      }
   }

   @Inject(method = "m_16937131(Lnet/minecraft/unmapped/C_44609773;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handlePlayerCombat$11(C_44609773 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handlePlayerCombat(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleEntityTeleport(C_14614014 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_42232651 entityByID = this.f_05199510.m_99124674(packet.m_55292927());
      if (entityByID != null) {
         entityByID.f_16319839 = packet.m_71604511();
         entityByID.f_59722398 = packet.m_93455211();
         entityByID.f_79826809 = packet.m_03604812();
         double d = entityByID.f_16319839 / 32.0;
         double d2 = entityByID.f_59722398 / 32.0;
         double d3 = entityByID.f_79826809 / 32.0;
         float f = packet.m_97453725() * 360 / 256.0F;
         float f2 = packet.m_07498799() * 360 / 256.0F;
         if (entityByID instanceof C_57778754
            && ClientManagers.moduleManager.debug.isToggled()
            && ClientManagers.moduleManager.debug.devToggleG != null
            && ClientManagers.moduleManager.debug.devToggleG.getValue()) {
            ChatUtil.sendChat("WARNING!");
         }

         if (Math.abs(entityByID.f_78826675 - d) < 0.03125 && Math.abs(entityByID.f_31030949 - d2) < 0.015625 && Math.abs(entityByID.f_97691941 - d3) < 0.03125
            )
          {
            entityByID.m_83820343(entityByID.f_78826675, entityByID.f_31030949, entityByID.f_97691941, f, f2, 3, true);
         } else {
            entityByID.m_83820343(d, d2, d3, f, f2, 3, true);
         }

         entityByID.f_47825615 = packet.m_20340515();
      }
   }

   @Inject(method = "m_21813122(Lnet/minecraft/unmapped/C_14614014;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleEntityTeleport$12(C_14614014 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleEntityTeleport(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handlePlayerRespawn(C_04694721 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      if (packet.m_61351038() != this.f_19313046.f_28396371.f_11819711) {
         this.f_43289950 = false;
         C_73166169 scoreboard = this.f_05199510.m_63054104();
         this.f_05199510 = new C_34399650(
            this,
            new C_06007608(0L, packet.m_91749685(), false, this.f_19313046.f_26407825.m_67440400().m_54777902(), packet.m_23333914()),
            packet.m_61351038(),
            packet.m_43415649(),
            this.f_19313046.f_40149437
         );
         this.f_05199510.m_19925187(scoreboard);
         C_34399650 clientWorldController2 = this.f_05199510;
         this.f_19313046.m_85741928(clientWorldController2);
         this.f_19313046.f_28396371.f_11819711 = packet.m_61351038();
         this.f_19313046.m_52715402(ClientManagers.moduleManager.fixes.isNoTerrainDownloadEnabled() ? null : new C_67960412(this));
      }

      this.f_19313046.m_31184535(packet.m_61351038());
      this.f_19313046.f_17639899.m_37421800(packet.m_91749685());
   }

   @Inject(method = "m_79091866(Lnet/minecraft/unmapped/C_04694721;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handlePlayerRespawn$13(C_04694721 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handlePlayerRespawn(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleWorldChunks(C_96114107 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);

      for (int i = 0; i < packet.m_32243293(); i++) {
         int chunkX = packet.m_08161416(i);
         int chunkZ = packet.m_12740538(i);
         this.f_05199510.m_66086785(chunkX, chunkZ, true);
         this.f_05199510.m_67579540(chunkX << 4, 0, chunkZ << 4, (chunkX << 4) + 15, 256, (chunkZ << 4) + 15);
         C_14917579 chunkFromChunkCoords = this.f_05199510.m_27928573(chunkX, chunkZ);
         chunkFromChunkCoords.m_75107034(packet.m_33751292(i), packet.m_41589711(i), true);
         this.f_05199510.m_76770021(chunkX << 4, 0, chunkZ << 4, (chunkX << 4) + 15, 256, (chunkZ << 4) + 15);
         if (!(this.f_05199510.f_00524883 instanceof C_45196643)) {
            chunkFromChunkCoords.m_10992916();
         }

         ChunkLoadListener.onChunkLoad(chunkX, chunkZ);
      }
   }

   @Inject(method = "m_79087337(Lnet/minecraft/unmapped/C_96114107;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleWorldChunks$14(C_96114107 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleWorldChunks(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleWorldChunk(C_62858513 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      if (packet.isFullChunk()) {
         if (packet.m_60153920() == 0) {
            this.f_05199510.m_66086785(packet.m_57439980(), packet.m_99922600(), false);
            return;
         }

         this.f_05199510.m_66086785(packet.m_57439980(), packet.m_99922600(), true);
      }

      this.f_05199510.m_67579540(packet.m_57439980() << 4, 0, packet.m_99922600() << 4, (packet.m_57439980() << 4) + 15, 256, (packet.m_99922600() << 4) + 15);
      C_14917579 chunkFromChunkCoords = this.f_05199510.m_27928573(packet.m_57439980(), packet.m_99922600());
      if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
         IBaritone baritoneForConnection = BaritoneAPI.getProvider().getBaritoneForConnection(this);
         if (baritoneForConnection != null) {
            baritoneForConnection.getGameEventHandler()
               .onChunkEvent(
                  new ChunkEvent(
                     EventState.PRE,
                     packet.isFullChunk() ? ChunkEvent.Type.POPULATE_FULL : ChunkEvent.Type.POPULATE_PARTIAL,
                     packet.m_57439980(),
                     packet.m_99922600()
                  )
               );
         }
      }

      chunkFromChunkCoords.m_75107034(packet.m_24958206(), packet.m_60153920(), packet.isFullChunk());
      this.f_05199510.m_76770021(packet.m_57439980() << 4, 0, packet.m_99922600() << 4, (packet.m_57439980() << 4) + 15, 256, (packet.m_99922600() << 4) + 15);
      if (!packet.isFullChunk() || !(this.f_05199510.f_00524883 instanceof C_45196643)) {
         chunkFromChunkCoords.m_10992916();
      }

      if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
         IBaritone baritoneForConnection2 = BaritoneAPI.getProvider().getBaritoneForConnection(this);
         if (baritoneForConnection2 != null) {
            baritoneForConnection2.getGameEventHandler()
               .onChunkEvent(
                  new ChunkEvent(
                     EventState.POST,
                     packet.isFullChunk() ? ChunkEvent.Type.POPULATE_FULL : ChunkEvent.Type.POPULATE_PARTIAL,
                     packet.m_57439980(),
                     packet.m_99922600()
                  )
               );
         }
      }

      ChunkLoadListener.onChunkLoad(packet.m_57439980(), packet.m_99922600());
   }

   @Inject(method = "m_63938749(Lnet/minecraft/unmapped/C_62858513;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleWorldChunk$15(C_62858513 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleWorldChunk(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleEntityAnimation(C_44929569 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_42232651 entityByID = this.f_05199510.m_99124674(packet.m_18157545());
      if (entityByID != null) {
         if (packet.m_87015290() == 0) {
            ((C_74425583)entityByID).m_68509015();
         } else if (packet.m_87015290() == 1) {
            entityByID.m_72822103();
         } else if (packet.m_87015290() == 2) {
            ((C_40996800)entityByID).m_04784886(false, false, false);
         } else if (packet.m_87015290() == 4) {
            if (!Augustus.getInstance().getModuleManager().attackEffects.isToggled()) {
               this.f_19313046.f_49464910.m_71848545(entityByID, C_53395757.f_80134774);
            }
         } else if (packet.m_87015290() == 5 && !Augustus.getInstance().getModuleManager().attackEffects.isToggled()) {
            this.f_19313046.f_49464910.m_71848545(entityByID, C_53395757.f_15037322);
         }
      }
   }

   @Inject(method = "m_24969148(Lnet/minecraft/unmapped/C_44929569;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleEntityAnimation$16(C_44929569 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleEntityAnimation(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleSelectSlot(C_62933986 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      if (packet.m_73263986() >= 0 && packet.m_73263986() < C_87542771.m_54256725()) {
         this.f_19313046.f_28396371.f_29439708.f_13682807 = packet.m_73263986();
         SilentSlotManager.realHotbarSlot = packet.m_73263986();
      }
   }

   @Inject(method = "m_75090195(Lnet/minecraft/unmapped/C_62933986;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleSelectSlot$17(C_62933986 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleSelectSlot(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleBlockUpdate(C_92666871 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      this.f_05199510.m_21075141(packet.m_55588133(), packet.m_57300253());
      if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
         IBaritone baritoneForConnection = BaritoneAPI.getProvider().getBaritoneForConnection(this);
         if (baritoneForConnection == null) {
            return;
         }

         ChunkPos chunkPos = new ChunkPos(packet.m_55588133().m_32364273() >> 4, packet.m_55588133().m_23514936() >> 4);
         Pair pair = new Pair(packet.m_55588133(), packet.m_57300253());
         baritoneForConnection.getGameEventHandler().onBlockChange(new BlockChangeEvent(chunkPos, Collections.singletonList(pair)));
      }
   }

   @Inject(method = "m_24912760(Lnet/minecraft/unmapped/C_92666871;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleBlockUpdate$18(C_92666871 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleBlockUpdate(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleBlocksUpdate(C_36877109 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);

      for (C_29575995 blockUpdateData : packet.m_20124707()) {
         this.f_05199510.m_21075141(blockUpdateData.m_83138081(), blockUpdateData.m_22058575());
      }

      if (Augustus.getInstance().getModuleManager().baritone.isToggled()) {
         IBaritone baritoneForConnection = BaritoneAPI.getProvider().getBaritoneForConnection(this);
         if (baritoneForConnection == null) {
            return;
         }

         ChunkPos chunkPos = new ChunkPos(packet.m_20124707()[0].m_83138081());
         baritoneForConnection.getGameEventHandler()
            .onBlockChange(
               new BlockChangeEvent(
                  chunkPos,
                  Arrays.stream(packet.m_20124707()).map(arg_0 -> new Pair(arg_0.m_83138081(), arg_0.m_22058575())).collect(Collectors.toList())
               )
            );
      }
   }

   @Inject(method = "m_20559398(Lnet/minecraft/unmapped/C_36877109;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleBlocksUpdate$19(C_36877109 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleBlocksUpdate(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleChatMessage(C_47185453 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      if (packet.m_75486485() == 2) {
         this.f_19313046.ingameGUI.m_38264039(packet.m_02570234(), false);
      } else {
         this.f_19313046.ingameGUI.m_20387035().m_01836522(packet.m_02570234());
      }

      WDLHooks.onNHPCHandleChat(this, packet);
   }

   @Inject(method = "m_21987675(Lnet/minecraft/unmapped/C_47185453;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleChatMessage$20(C_47185453 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleChatMessage(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleAddPlayer(C_18608044 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      double d = packet.m_60217142() / 32.0;
      double d2 = packet.m_33798966() / 32.0;
      double d3 = packet.m_36487727() / 32.0;
      float f = packet.m_57659304() * 360 / 256.0F;
      float f2 = packet.m_96438666() * 360 / 256.0F;
      C_54810664 entityOtherPlayerMP = new C_54810664(this.f_19313046.f_26407825, this.m_00890679(packet.m_88852035()).m_15269411());
      entityOtherPlayerMP.f_59999765 = entityOtherPlayerMP.f_09368719 = entityOtherPlayerMP.f_16319839 = packet.m_60217142();
      entityOtherPlayerMP.f_90348373 = entityOtherPlayerMP.f_93723721 = entityOtherPlayerMP.f_59722398 = packet.m_33798966();
      entityOtherPlayerMP.f_88346412 = entityOtherPlayerMP.f_84066837 = entityOtherPlayerMP.f_79826809 = packet.m_36487727();
      entityOtherPlayerMP.setInitialServerPosition(packet.m_60217142(), packet.m_33798966(), packet.m_36487727());
      int currentItemID = packet.m_28103418();
      if (currentItemID == 0) {
         entityOtherPlayerMP.f_29439708.f_35249023[entityOtherPlayerMP.f_29439708.f_13682807] = null;
      } else {
         entityOtherPlayerMP.f_29439708.f_35249023[entityOtherPlayerMP.f_29439708.f_13682807] = new C_88708284(C_98888256.m_06629599(currentItemID), 1, 0);
      }

      entityOtherPlayerMP.m_03000503(d, d2, d3, f, f2);
      if (packet.m_29878225() == Minecraft.m_20213497().f_28396371.m_27036738()) {
         Augustus.getInstance().getYawPitchHelper().syncPlayerAngles(entityOtherPlayerMP, false);
      }

      this.f_05199510.m_34714727(packet.m_29878225(), entityOtherPlayerMP);
      List dataManagerEntries = packet.getDataManagerEntries();
      if (dataManagerEntries != null) {
         entityOtherPlayerMP.m_82885919().m_47989627(dataManagerEntries);
      }
   }

   @Inject(method = "m_55345377(Lnet/minecraft/unmapped/C_18608044;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleAddPlayer$21(C_18608044 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleAddPlayer(value);
      ci.cancel();
   }

   public void augustus$patch$ClientPlayNetworkHandler$handleEntityHeadAngles(C_10010951 packet) {
      C_64074579.m_11206230(packet, this, this.f_19313046);
      C_42232651 entity = packet.m_63481628(this.f_05199510);
      if (entity != null) {
         entity.m_79688606(packet.m_84788279() * 360 / 256.0F);
         if (entity instanceof C_57778754
            && ClientManagers.moduleManager.debug.isToggled()
            && ClientManagers.moduleManager.debug.devToggleG != null
            && ClientManagers.moduleManager.debug.devToggleG.getValue()) {
            ChatUtil.sendChat("WARNING!");
         }
      }
   }

   @Inject(method = "m_36400499(Lnet/minecraft/unmapped/C_10010951;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleEntityHeadAngles$22(C_10010951 value, CallbackInfo ci) {
      this.augustus$patch$ClientPlayNetworkHandler$handleEntityHeadAngles(value);
      ci.cancel();
   }

   public void augustusLambda$handleResourcePack$0(String hash, String url, boolean flag, int n) {
      this.f_19313046 = Minecraft.m_20213497();
      C_91543234 currentServerData2 = this.f_19313046.m_73689431();
      if (flag) {
         if (currentServerData2 != null) {
            currentServerData2.m_92501440(C_91543234.C_10009344.f_30721518);
         }
         this.f_62887500.m_48086380((C_03562565)new C_80703883(hash, C_80703883.C_40300666.f_00829102));
         Futures.addCallback((ListenableFuture)this.f_19313046.m_21067396().m_91194342(url, hash), (FutureCallback)new NetHandlerPlayClient$DefaultFutureCallback3((C_88014908)this, hash), (Executor)MoreExecutors.sameThreadExecutor());
      } else {
         if (currentServerData2 != null) {
            currentServerData2.m_92501440(C_91543234.C_10009344.f_24996401);
         }
         this.f_62887500.m_48086380((C_03562565)new C_80703883(hash, C_80703883.C_40300666.f_64993397));
      }
      ServerListStatics.saveSingleServer((C_91543234)currentServerData2);
      this.f_19313046.m_52715402((C_85740840)null);
   }

   public void augustusLambda$handleResourcePack$1(C_22481487 guiYesNo) {
      this.f_19313046.m_52715402((C_85740840)guiYesNo);
   }

}
