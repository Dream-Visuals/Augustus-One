package fr.augustusfabric.mixin.added;

import com.google.common.base.Charsets;
import fr.augustusfabric.added.MultiplayerScreenStatics;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.base64.Base64;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.augustus.Augustus;
import net.augustus.ui.multiplayer.ServerListHost;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_20444150;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_57884255;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88095733;
import net.minecraft.unmapped.C_91543234;
import org.apache.commons.lang3.Validate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.net.UnknownHostException;

@Mixin(C_20444150.class)
public abstract class ServerListEntryWidgetAdded extends C_20444150 {
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_02516678;
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_33260469;
   @Shadow @Final private static java.util.concurrent.ThreadPoolExecutor f_64102308;
   @Shadow @Final private static org.apache.logging.log4j.Logger f_92991365;
   protected ServerListEntryWidgetAdded() {
      super((net.minecraft.unmapped.C_84978437)null, (net.minecraft.unmapped.C_91543234)null);
   }

   @Shadow @Final private net.minecraft.client.Minecraft f_06828441;
   @Shadow @Final private net.minecraft.unmapped.C_22168528 f_85069584;
   @Shadow protected abstract void m_46520542();

   public C_66554568 icon;
   public long lastClickTime;
   public String lastIconB64;
   public java.util.function.BiConsumer<String, Object> onPingComplete;
   public ServerListHost owner;
   public C_91543234 serverData;

   public boolean canJoin() {
      return true;
   }

   public void drawTextureAt(int n, int n2, float f, float f2, C_22168528 location) {
      this.f_06828441.m_65924382().m_69671809(location);
      C_37925375.m_94088189();
      C_29058632.m_38144770(n, n2, 0.0F, 0.0F, (int)f, (int)f2, f, f2);
      C_37925375.m_72824863();
   }

   public C_22168528 getAccountStatusIcon(String str) {
      return Minecraft.m_20213497().m_69521290().getAccountEntry().isBannedOnServer(str)
         ? MultiplayerScreenStatics.AUGUSTUS_TEXTURE2
         : (
            Minecraft.m_20213497().m_69521290().getAccountEntry().isUnbannedOnServer(str)
               ? MultiplayerScreenStatics.AUGUSTUS_TEXTURE
               : MultiplayerScreenStatics.AUGUSTUS_TEXTURE3
         );
   }

   public void setOnPingComplete(java.util.function.BiConsumer<String, Object> consumer) {
      this.onPingComplete = consumer;
   }

   public void augustus$patch$ServerListEntryWidget$render(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag) {
      if (!this.serverData.f_94322754) {
         this.serverData.f_94322754 = true;
         this.serverData.f_42674065 = -2L;
         this.serverData.f_66672935 = "";
         this.serverData.f_90739178 = "";
         if (Augustus.getInstance().getModuleManager().clientSettings.fastServerPining1.getValue()) {
            CompletableFuture.runAsync(this::augustusLambda$drawEntry$0);
         } else {
            f_64102308.submit(this::augustusLambda$drawEntry$1);
         }
      }

      boolean flag2 = this.serverData.f_02771442 > 47;
      boolean flag3 = this.serverData.f_02771442 < 47;
      boolean flag4 = flag2 || flag3;
      this.f_06828441.f_21497584.m_72964882(this.serverData.f_20279990, n2 + 32 + 3, n3 + 1, 16777215);
      List list = this.f_06828441.f_21497584.m_99776868(this.serverData.f_66672935, n4 - 32 - 2);

      for (int i = 0; i < Math.min(list.size(), 2); i++) {
         this.f_06828441.f_21497584.m_72964882((String)list.get(i), n2 + 32 + 3, n3 + 12 + this.f_06828441.f_21497584.f_30706543 * i, 8421504);
      }

      String str = flag4 ? C_49122968.f_10222237 + (this.serverData.f_80588774 == null ? "1.8.8" : this.serverData.f_80588774) : this.serverData.f_90739178;
      int stringWidth = this.f_06828441.f_21497584.m_09235706(str);
      this.f_06828441.f_21497584.m_72964882(str, n2 + n4 - stringWidth - 15 - 2, n3 + 1, 8421504);
      byte b = 0;
      String str2 = null;
      int n8;
      String str3;
      if (flag4) {
         n8 = 5;
         str3 = flag2 ? "Client out of date!" : "Server out of date!";
         str2 = this.serverData.f_54272623;
      } else if (this.serverData.f_94322754 && this.serverData.f_42674065 != -2L) {
         if (this.serverData.f_42674065 < 0L) {
            n8 = 5;
         } else if (this.serverData.f_42674065 < 150L) {
            n8 = 0;
         } else if (this.serverData.f_42674065 < 300L) {
            n8 = 1;
         } else if (this.serverData.f_42674065 < 600L) {
            n8 = 2;
         } else if (this.serverData.f_42674065 < 1000L) {
            n8 = 3;
         } else {
            n8 = 4;
         }

         if (this.serverData.f_42674065 < 0L) {
            str3 = "(no connection)";
         } else {
            str3 = this.serverData.f_42674065 + "ms";
            str2 = this.serverData.f_54272623;
         }
      } else {
         b = 1;
         n8 = (int)(Minecraft.m_55160953() / 100L + n * 2 & 7L);
         if (n8 > 4) {
            n8 = 8 - n8;
         }

         str3 = "Pinging...";
      }

      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      this.f_06828441.m_65924382().m_69671809(C_29058632.f_01232700);
      C_29058632.m_38144770(n2 + n4 - 15, n3, b * 10, 176 + n8 * 8, 10, 8, 256.0F, 256.0F);
      if (this.serverData.m_93007113() != null && !this.serverData.m_93007113().equals(this.lastIconB64)) {
         this.lastIconB64 = this.serverData.m_93007113();
         this.m_46520542();
         C_57884255 serverList = this.owner.getServerList();
         if (serverList != null) {
            serverList.m_50190931();
         }
      }

      if (this.icon != null) {
         this.drawTextureAt(n2, n3, 30.0F, 30.0F, this.f_85069584);
      } else {
         this.drawTextureAt(n2, n3, 30.0F, 30.0F, f_02516678);
      }

      int n9 = n6 - n2;
      int n10 = n7 - n3;
      if (n9 >= n4 - 15 && n9 <= n4 - 5 && n10 >= 0 && n10 <= 8) {
         if (this.serverData.f_80588774 != null && !flag4) {
            str3 = str3 + "\n" + this.serverData.f_80588774;
         }

         this.owner.setHoveringText(str3);
      } else if (n9 >= n4 - stringWidth - 15 - 2 && n9 <= n4 - 15 - 2 && n10 >= 0 && n10 <= 8) {
         this.owner.setHoveringText(str2);
      }

      if (this.f_06828441.f_58088711.f_62081473 || flag) {
         this.f_06828441.m_65924382().m_69671809(f_33260469);
         C_29058632.m_57734177(n2, n3, n2 + 32, n3 + 32, -1601138544);
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         int n11 = n6 - n2;
         int n12 = n7 - n3;
         if (this.canJoin()) {
            if (n11 < 32 && n11 > 16) {
               C_29058632.m_38144770(n2, n3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               C_29058632.m_38144770(n2, n3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }

         if (this.owner.canMoveUp(this, n)) {
            if (n11 < 16 && n12 < 16) {
               C_29058632.m_38144770(n2, n3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               C_29058632.m_38144770(n2, n3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }

         if (this.owner.canMoveDown(this, n)) {
            if (n11 < 16 && n12 > 16) {
               C_29058632.m_38144770(n2, n3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            } else {
               C_29058632.m_38144770(n2, n3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
            }
         }
      }

      if (this.onPingComplete != null && !this.serverData.f_90739178.isEmpty()) {
         this.onPingComplete.accept(this.serverData.f_90739178, this.serverData);
         this.onPingComplete = null;
      }

      if (Minecraft.m_20213497() != null
         && Minecraft.m_20213497().m_69521290() != null
         && this.serverData != null
         && Minecraft.m_20213497().m_69521290().getAccountEntry() != null) {
         String str4 = Augustus.getInstance().getModuleManager().clientSettings.banStatistics.getSelectedValue();
         switch (str4) {
            case "Icon":
               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 0.6F);
               this.drawTextureAt(n2 + 4, n3 + 4, 22.0F, 22.0F, this.getAccountStatusIcon(this.serverData.f_01631523));
               break;
            case "Left":
               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
               this.drawTextureAt(n2 - 31, n3 + 4, 22.0F, 22.0F, this.getAccountStatusIcon(this.serverData.f_01631523));
               break;
            case "Right":
               C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
               this.drawTextureAt(n2 + 314, n3 + 4, 22.0F, 22.0F, this.getAccountStatusIcon(this.serverData.f_01631523));
         }
      }
   }

   @Inject(method = "m_79286027(IIIIIIIZ)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(int n, int n2, int n3, int n4, int n5, int n6, int n7, boolean flag, CallbackInfo ci) {
      this.augustus$patch$ServerListEntryWidget$render(n, n2, n3, n4, n5, n6, n7, flag);
      ci.cancel();
   }

   public boolean augustus$patch$ServerListEntryWidget$mouseClicked(int n, int n2, int n3, int n4, int n5, int n6) {
      if (n5 <= 32) {
         if (n5 < 32 && n5 > 16 && this.canJoin()) {
            this.owner.selectServer(n);
            this.owner.connectToSelected();
            return true;
         }

         if (n5 < 16 && n6 < 16 && this.owner.canMoveUp(this, n)) {
            this.owner.moveServerUp(this, n, C_85740840.m_31868779());
            return true;
         }

         if (n5 < 16 && n6 > 16 && this.owner.canMoveDown(this, n)) {
            this.owner.moveServerDown(this, n, C_85740840.m_31868779());
            return true;
         }
      }

      this.owner.selectServer(n);
      if (Minecraft.m_55160953() - this.lastClickTime < 250L) {
         this.owner.connectToSelected();
      }

      this.lastClickTime = Minecraft.m_55160953();
      return false;
   }

   @Inject(method = "m_33696468(IIIIII)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mouseClicked$1(int n, int n2, int n3, int n4, int n5, int n6, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$ServerListEntryWidget$mouseClicked(n, n2, n3, n4, n5, n6);
      cir.setReturnValue(result);
   }

   public C_91543234 augustus$patch$ServerListEntryWidget$fetchServer() {
      return this.serverData;
   }

   @Inject(method = "m_00596203()Lnet/minecraft/unmapped/C_91543234;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$fetchServer$2(CallbackInfoReturnable cir) {
      C_91543234 value = this.augustus$patch$ServerListEntryWidget$fetchServer();
      cir.setReturnValue(value);
   }

   public void augustus$patch$ServerListEntryWidget$mouseReleased(int n, int n2, int n3, int n4, int n5, int n6) {
   }

   @Inject(method = "m_70745151(IIIIII)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mouseReleased$3(int n, int n2, int n3, int n4, int n5, int n6, CallbackInfo ci) {
      this.augustus$patch$ServerListEntryWidget$mouseReleased(n, n2, n3, n4, n5, n6);
      ci.cancel();
   }

   public void augustus$patch$ServerListEntryWidget$renderOutOfBounds(int n, int n2, int n3) {
   }

   @Inject(method = "m_25078459(III)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderOutOfBounds$4(int n, int n2, int n3, CallbackInfo ci) {
      this.augustus$patch$ServerListEntryWidget$renderOutOfBounds(n, n2, n3);
      ci.cancel();
   }

   public void augustus$patch$ServerListEntryWidget$loadServerIcon() {
      if (this.serverData.m_93007113() == null) {
         this.f_06828441.m_65924382().m_85604610(this.f_85069584);
         this.icon = null;
      } else {
         ByteBuf buf = Unpooled.copiedBuffer(this.serverData.m_93007113(), Charsets.UTF_8);
         ByteBuf buf2 = Base64.decode(buf);

         BufferedImage image;
         load: {
            try {
               image = C_88095733.m_44042584(new ByteBufInputStream(buf2));
               Validate.validState(image.getWidth() == 64, "Must be 64 pixels wide");
               Validate.validState(image.getHeight() == 64, "Must be 64 pixels high");
               break load;
            } catch (Throwable e) {
               f_92991365.error("Invalid icon for server " + this.serverData.f_20279990 + " (" + this.serverData.f_01631523 + ")", e);
               this.serverData.m_19541485((String)null);
            } finally {
               buf.release();
               buf2.release();
            }

            return;
         }

         if (this.icon == null) {
            this.icon = new C_66554568(image.getWidth(), image.getHeight());
            this.f_06828441.m_65924382().m_33729172(this.f_85069584, this.icon);
         }

         try {
            image.getRGB(0, 0, image.getWidth(), image.getHeight(), this.icon.m_64648215(), 0, image.getWidth());
         } catch (Throwable e) {
         }

         this.icon.m_43836065();
      }
   }

   @Inject(method = "m_46520542()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$loadServerIcon$5(CallbackInfo ci) {
      this.augustus$patch$ServerListEntryWidget$loadServerIcon();
      ci.cancel();
   }

   @Inject(method = "<init>*", at = @At("RETURN"), require = 0)
   private void augustus$initFieldsAllLate(CallbackInfo ci) {
      this.icon = (C_66554568)this.f_06828441.m_65924382().m_17123242(this.f_85069584);
   }

   public void augustusLambda$drawEntry$0() {
      try {
         this.owner.getOldServerPinger().m_29914745(this.serverData);
      }
      catch (UnknownHostException e) {
         this.serverData.f_42674065 = -1L;
         this.serverData.f_66672935 = C_49122968.f_10222237 + "Can't resolve hostname";
      }
      catch (Exception e2) {
         this.serverData.f_42674065 = -1L;
         this.serverData.f_66672935 = C_49122968.f_10222237 + "Can't connect to server.";
      }
   }

   public void augustusLambda$drawEntry$1() {
      try {
         this.owner.getOldServerPinger().m_29914745(this.serverData);
      }
      catch (UnknownHostException e3) {
         this.serverData.f_42674065 = -1L;
         this.serverData.f_66672935 = C_49122968.f_10222237 + "Can't resolve hostname";
      }
      catch (Exception e4) {
         this.serverData.f_42674065 = -1L;
         this.serverData.f_66672935 = C_49122968.f_10222237 + "Can't connect to server.";
      }
   }

}
