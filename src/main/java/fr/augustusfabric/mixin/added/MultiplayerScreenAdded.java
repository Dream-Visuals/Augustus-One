package fr.augustusfabric.mixin.added;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import fr.augustusfabric.added.GuiElementStatics;
import fr.augustusfabric.added.MultiplayerScreenStatics;
import fr.augustusfabric.compat.Ctors;
import java.io.IOException;
import java.util.List;
import net.augustus.Augustus;
import net.augustus.discord.DiscordRpcManager;
import net.augustus.modules.misc.ClientSettings;
import net.augustus.ui.account.AccountEntry;
import net.augustus.ui.multiplayer.ServerListHost;
import net.augustus.viaversion.MultiplayerProtocolMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_11317765;
import net.minecraft.unmapped.C_16782368;
import net.minecraft.unmapped.C_20444150;
import net.minecraft.unmapped.C_22481487;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_57884255;
import net.minecraft.unmapped.C_81192936;
import net.minecraft.unmapped.C_82860087;
import net.minecraft.unmapped.C_84401788;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_70802293.C_67849684;
import net.minecraft.unmapped.C_70802293.C_70214551;
import net.minecraft.unmapped.C_70802293.C_72180471;
import net.minecraft.unmapped.C_90932323.C_14718929;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(C_84978437.class)
public abstract class MultiplayerScreenAdded extends C_84978437 implements ServerListHost {
   protected MultiplayerScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null);
   }

   @Shadow private boolean f_05683061;
   @Shadow private net.minecraft.unmapped.C_11317765 f_13037795;
   @Shadow private java.lang.String f_36346571;
   @Shadow private boolean f_36570272;
   @Shadow private boolean f_37354492;
   @Shadow @Final private net.minecraft.unmapped.C_84401788 f_38623274;
   @Shadow private net.minecraft.unmapped.C_91543234 f_46188459;
   @Shadow private net.minecraft.unmapped.C_85125467 f_51001148;
   @Shadow private boolean f_53316931;
   @Shadow private boolean f_59487328;
   @Shadow private net.minecraft.unmapped.C_57884255 f_75001155;
   @Shadow private net.minecraft.unmapped.C_70802293.C_70214551 f_77192328;
   @Shadow private net.minecraft.unmapped.C_85125467 f_93646157;
   @Shadow private net.minecraft.unmapped.C_85125467 f_94108137;
   @Shadow private net.minecraft.unmapped.C_70802293.C_72180471 f_97611437;
   @Shadow private net.minecraft.unmapped.C_85740840 parentScreen;
   @Shadow protected abstract void m_15625112();
   @Shadow protected abstract void m_65424217(net.minecraft.unmapped.C_91543234 value);

   @Override
   public void setHoveringText(String str) {
      this.m_64437595(str);
   }

   @Override
   public C_84401788 getOldServerPinger() {
      return this.m_34750337();
   }

   @Override
   public void selectServer(int n) {
      this.m_30754230(n);
   }

   @Override
   public void connectToSelected() {
      this.m_57045190();
   }

   @Override
   public void confirmClicked(boolean flag, int n) {
      this.m_05721067(flag, n);
   }

   @Override
   public void renderHoveringText(C_85740840 screen, int n, int n2) {
      if (this.f_36346571 != null) {
         screen.m_27390762(Lists.newArrayList(Splitter.on("\n").split(this.f_36346571)), n, n2);
      }
   }

   public void mouseDragged(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
      this.m_52921597(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
      MultiplayerProtocolMenu.getSidebar().mouseClickMove(mouseX, mouseY);
   }

   @Override
   public void moveServerUp(C_20444150 serverListEntryNormal, int n, boolean flag) {
      int n2 = flag ? 0 : n - 1;
      this.f_75001155.m_88851313(n, n2);
      if (this.f_13037795.getSelectedSlotIndex() == n) {
         this.m_30754230(n2);
      }

      this.f_13037795.loadInternetServers(this.f_75001155);
   }

   @Override
   public void moveServerDown(C_20444150 serverListEntryNormal, int n, boolean flag) {
      int n2 = flag ? this.f_75001155.m_39715249() - 1 : n + 1;
      this.f_75001155.m_88851313(n, n2);
      if (this.f_13037795.getSelectedSlotIndex() == n) {
         this.m_30754230(n2);
      }

      this.f_13037795.loadInternetServers(this.f_75001155);
   }

   public void augustus$patch$MultiplayerScreen$init() {
      MultiplayerProtocolMenu.getSidebar().initSidebar();
      DiscordRpcManager discordRpcManager = Augustus.getInstance().getDiscordRpcManager();
      String str = "Multiplayer Menu";
      discordRpcManager.updatePresence("Idle", str);
      Keyboard.enableRepeatEvents(true);
      super.f_78519977.clear();
      if (!this.f_37354492) {
         this.f_37354492 = true;
         this.f_75001155 = new C_57884255(super.f_78495264);
         this.f_75001155.m_61077496();
         this.f_97611437 = new C_72180471();

         try {
            this.f_77192328 = new C_70214551(this.f_97611437);
            this.f_77192328.start();
         } catch (Exception e) {
            MultiplayerScreenStatics.LOGGER2.warn("Unable to start LAN server detection: " + e.getMessage());
         }

         this.f_13037795 = new C_11317765(this, super.f_78495264, super.f_05230747, super.f_07021018, 32, super.f_07021018 - 64, 36);
         this.f_13037795.loadInternetServers(this.f_75001155);
      } else {
         this.f_13037795.m_70844354(super.f_05230747, super.f_07021018, 32, super.f_07021018 - 64);
      }

      this.m_50586450();
   }

   @Inject(method = "m_41805697()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$init$0(CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$init();
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$handleMouse() throws IOException {
      super.m_29921564();
      if (!MultiplayerProtocolMenu.getSidebar().handleMouseWheel()) {
         this.f_13037795.m_97643239();
      }
   }

   @Inject(method = "m_29921564()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$handleMouse$1(CallbackInfo ci) {
      try {
         this.augustus$patch$MultiplayerScreen$handleMouse();
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.m_23755539(mouseX, mouseY, mouseButton);
      if (!MultiplayerProtocolMenu.getSidebar().mouseClicked(mouseX, mouseY, mouseButton)) {
         this.f_13037795.m_29843171(mouseX, mouseY, mouseButton);
      }
   }

   @Inject(method = "m_23755539(III)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mouseClicked$2(int n, int n2, int n3, CallbackInfo ci) {
      try {
         this.augustus$patch$MultiplayerScreen$mouseClicked(n, n2, n3);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$render(int mouseX, int mouseY, float partialTicks) {
      this.f_36346571 = null;
      this.m_34695786();
      this.f_13037795.m_60498464(mouseX, mouseY, partialTicks);
      GuiElementStatics.drawCenteredString(super.f_11884601, C_38554624.m_54126296("multiplayer.title"), super.f_05230747 / 2, 20, 16777215);
      super.m_93956703(mouseX, mouseY, partialTicks);
      ClientSettings.renderMainMenuAccountInfo();
      this.renderHoveringText(this, mouseX, mouseY);
      MultiplayerProtocolMenu.getSidebar().drawSidebar(mouseX, mouseY, partialTicks);
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$3(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$render(n, n2, f);
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$buttonClicked(C_85125467 button) throws IOException {
      if (button.f_89460239) {
         C_14718929 guiListEntry = this.f_13037795.getSelectedSlotIndex() < 0 ? null : this.f_13037795.m_35436980(this.f_13037795.getSelectedSlotIndex());
         if (button.f_92999450 == 2 && guiListEntry instanceof C_20444150) {
            String serverName = ((C_20444150)guiListEntry).m_00596203().f_20279990;
            if (serverName != null) {
               this.f_36570272 = true;
               String str = C_38554624.m_54126296("selectServer.deleteQuestion");
               String str2 = "'" + serverName + "' " + C_38554624.m_54126296("selectServer.deleteWarning");
               String str3 = C_38554624.m_54126296("selectServer.deleteButton");
               String str4 = C_38554624.m_54126296("gui.cancel");
               C_22481487 guiYesNo = new C_22481487(this, str, str2, str3, str4, this.f_13037795.getSelectedSlotIndex());
               super.f_78495264.m_52715402(guiYesNo);
            }
         } else if (button.f_92999450 == 1) {
            this.m_57045190();
         } else if (button.f_92999450 == 4) {
            this.f_59487328 = true;
            super.f_78495264
               .m_52715402(
                  Ctors.new_DirectConnectScreen(
                     this, this.f_46188459 = new C_91543234(C_38554624.m_54126296("selectServer.defaultName"), "", false)
                  )
               );
         } else if (button.f_92999450 == 3) {
            this.f_05683061 = true;
            super.f_78495264
               .m_52715402(new C_82860087(this, this.f_46188459 = new C_91543234(C_38554624.m_54126296("selectServer.defaultName"), "", false)));
         } else if (button.f_92999450 == 7 && guiListEntry instanceof C_20444150) {
            this.f_53316931 = true;
            C_91543234 serverData = ((C_20444150)guiListEntry).m_00596203();
            this.f_46188459 = new C_91543234(serverData.f_20279990, serverData.f_01631523, false);
            this.f_46188459.m_27590981(serverData);
            super.f_78495264.m_52715402(new C_82860087(this, this.f_46188459));
         } else if (button.f_92999450 == 0) {
            C_85740840 parentScreen2 = this.parentScreen;
            super.f_78495264.m_52715402(parentScreen2);
         } else if (button.f_92999450 == 8) {
            this.m_15625112();
         } else if (button.f_92999450 == -1338
            && guiListEntry instanceof C_20444150
            && Minecraft.m_20213497().m_69521290() != null
            && Minecraft.m_20213497().m_69521290().getAccountEntry() != null) {
            C_91543234 serverData2 = ((C_20444150)guiListEntry).m_00596203();
            if (serverData2 != null) {
               AccountEntry accountEntry = Minecraft.m_20213497().m_69521290().getAccountEntry();
               String serverIP = serverData2.f_01631523;
               Long val = 0L;
               accountEntry.markBannedOnServer(serverIP, val);
            }
         }
      }
   }

   @Inject(method = "m_30778170(Lnet/minecraft/unmapped/C_85125467;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$buttonClicked$4(C_85125467 value, CallbackInfo ci) {
      try {
         this.augustus$patch$MultiplayerScreen$buttonClicked(value);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$connect() {
      C_14718929 guiListEntry = this.f_13037795.getSelectedSlotIndex() < 0 ? null : this.f_13037795.m_35436980(this.f_13037795.getSelectedSlotIndex());
      if (guiListEntry instanceof C_20444150) {
         this.m_65424217(((C_20444150)guiListEntry).m_00596203());
      } else if (guiListEntry instanceof C_16782368) {
         C_67849684 lanServer = ((C_16782368)guiListEntry).m_83926255();
         this.m_65424217(new C_91543234(lanServer.m_50915178(), lanServer.m_67501074(), true));
      }
   }

   @Inject(method = "m_57045190()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$connect$5(CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$connect();
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$moveToServer(int n) {
      this.f_13037795.m_57685626(n);
      C_14718929 guiListEntry = n < 0 ? null : this.f_13037795.m_35436980(n);
      this.f_93646157.f_89460239 = false;
      this.f_94108137.f_89460239 = false;
      this.f_51001148.f_89460239 = false;
      if (guiListEntry != null && !(guiListEntry instanceof C_81192936)) {
         this.f_93646157.f_89460239 = true;
         if (guiListEntry instanceof C_20444150) {
            this.f_94108137.f_89460239 = true;
            this.f_51001148.f_89460239 = true;
         }
      }
   }

   @Inject(method = "m_30754230(I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$moveToServer$6(int n, CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$moveToServer(n);
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$tick() {
      super.m_53520780();
      if (this.f_97611437.m_58239590()) {
         List lanServers = this.f_97611437.m_29206620();
         this.f_97611437.m_49426099();
         this.f_13037795.setLanServerList(lanServers);
      }

      this.f_38623274.m_58334340();
   }

   @Inject(method = "m_53520780()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tick$7(CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$tick();
      ci.cancel();
   }

   public boolean augustus$patch$MultiplayerScreen$canMoveUp(C_20444150 serverListEntryNormal, int n) {
      return n > 0;
   }

   @Inject(method = "m_57453060(Lnet/minecraft/unmapped/C_20444150;I)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$canMoveUp$8(C_20444150 value, int n, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$MultiplayerScreen$canMoveUp(value, n);
      cir.setReturnValue(result);
   }

   public void augustus$patch$MultiplayerScreen$confirmResult(boolean flag, int n) {
      C_14718929 guiListEntry = this.f_13037795.getSelectedSlotIndex() < 0 ? null : this.f_13037795.m_35436980(this.f_13037795.getSelectedSlotIndex());
      if (this.f_36570272) {
         this.f_36570272 = false;
         if (flag && guiListEntry instanceof C_20444150) {
            this.f_75001155.m_32776688(this.f_13037795.getSelectedSlotIndex());
            this.f_75001155.m_50190931();
            this.f_13037795.m_57685626(-1);
            this.f_13037795.loadInternetServers(this.f_75001155);
         }

         super.f_78495264.m_52715402(this);
      } else if (this.f_59487328) {
         this.f_59487328 = false;
         if (flag) {
            this.m_65424217(this.f_46188459);
         } else {
            super.f_78495264.m_52715402(this);
         }
      } else if (this.f_05683061) {
         this.f_05683061 = false;
         if (flag) {
            this.f_75001155.m_09560277(this.f_46188459);
            this.f_75001155.m_50190931();
            this.f_13037795.m_57685626(-1);
            this.f_13037795.loadInternetServers(this.f_75001155);
         }

         super.f_78495264.m_52715402(this);
      } else if (this.f_53316931) {
         this.f_53316931 = false;
         if (flag && guiListEntry instanceof C_20444150) {
            C_91543234 serverData = ((C_20444150)guiListEntry).m_00596203();
            serverData.f_20279990 = this.f_46188459.f_20279990;
            serverData.f_01631523 = this.f_46188459.f_01631523;
            serverData.m_27590981(this.f_46188459);
            this.f_75001155.m_50190931();
            this.f_13037795.loadInternetServers(this.f_75001155);
         }

         super.f_78495264.m_52715402(this);
      }
   }

   @Inject(method = "m_05721067(ZI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$confirmResult$9(boolean flag, int n, CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$confirmResult(flag, n);
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$addButtons() {
      super.f_78519977
         .add(
            this.f_94108137 = new C_85125467(
               7, super.f_05230747 / 2 - 154, super.f_07021018 - 28, 74, 20, C_38554624.m_54126296("selectServer.edit")
            )
         );
      super.f_78519977
         .add(
            this.f_51001148 = new C_85125467(
               2, super.f_05230747 / 2 - 76, super.f_07021018 - 28, 74, 20, C_38554624.m_54126296("selectServer.delete")
            )
         );
      super.f_78519977
         .add(
            this.f_93646157 = new C_85125467(
               1, super.f_05230747 / 2 - 154, super.f_07021018 - 52, 100, 20, C_38554624.m_54126296("selectServer.select")
            )
         );
      super.f_78519977
         .add(new C_85125467(4, super.f_05230747 / 2 - 50, super.f_07021018 - 52, 100, 20, C_38554624.m_54126296("selectServer.direct")));
      super.f_78519977
         .add(new C_85125467(3, super.f_05230747 / 2 + 4 + 50, super.f_07021018 - 52, 100, 20, C_38554624.m_54126296("selectServer.add")));
      super.f_78519977
         .add(new C_85125467(8, super.f_05230747 / 2 + 2, super.f_07021018 - 28, 74, 20, C_38554624.m_54126296("selectServer.refresh")));
      super.f_78519977.add(new C_85125467(0, super.f_05230747 / 2 + 80, super.f_07021018 - 28, 74, 20, C_38554624.m_54126296("gui.cancel")));
      super.f_78519977.add(new C_85125467(-1338, super.f_05230747 / 2 + 80, 6, 74, 20, "Mark banned"));
      this.m_30754230(this.f_13037795.getSelectedSlotIndex());
   }

   @Inject(method = "m_50586450()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$addButtons$10(CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$addButtons();
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$connect(C_91543234 serverData) {
      super.f_78495264.m_52715402(new C_43496149(this, super.f_78495264, serverData));
   }

   @Inject(method = "m_65424217(Lnet/minecraft/unmapped/C_91543234;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$connect$11(C_91543234 value, CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$connect(value);
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$removed() {
      Keyboard.enableRepeatEvents(false);
      if (this.f_77192328 != null) {
         this.f_77192328.interrupt();
         this.f_77192328 = null;
      }

      this.f_38623274.m_04045546();
   }

   @Inject(method = "m_47002234()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$removed$12(CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$removed();
      ci.cancel();
   }

   public void augustus$patch$MultiplayerScreen$refresh() {
      super.f_78495264.m_52715402(new C_84978437(this.parentScreen));
   }

   @Inject(method = "m_15625112()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$refresh$13(CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$refresh();
      ci.cancel();
   }

   public C_84401788 augustus$patch$MultiplayerScreen$getServerListPinger() {
      return this.f_38623274;
   }

   @Inject(method = "m_34750337()Lnet/minecraft/unmapped/C_84401788;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getServerListPinger$14(CallbackInfoReturnable cir) {
      C_84401788 value = this.augustus$patch$MultiplayerScreen$getServerListPinger();
      cir.setReturnValue(value);
   }

   public void augustus$patch$MultiplayerScreen$keyPressed(char typedChar, int keyCode) throws IOException {
      int selectedSlotIndex = this.f_13037795.getSelectedSlotIndex();
      C_14718929 guiListEntry = selectedSlotIndex < 0 ? null : this.f_13037795.m_35436980(selectedSlotIndex);
      if (keyCode >= 2 && keyCode <= 10) {
         int n = keyCode - 2;
         if (n < this.f_13037795.m_87897431()) {
            this.m_30754230(n);
         }
      }

      if (keyCode == 63) {
         this.m_15625112();
      } else if (selectedSlotIndex >= 0) {
         if (keyCode == 200) {
            if (C_84978437.m_31868779()) {
               if (selectedSlotIndex > 0 && guiListEntry instanceof C_20444150) {
                  this.f_75001155.m_88851313(selectedSlotIndex, selectedSlotIndex - 1);
                  this.m_30754230(this.f_13037795.getSelectedSlotIndex() - 1);
                  this.f_13037795.m_65760331(-this.f_13037795.m_54872759());
                  this.f_13037795.loadInternetServers(this.f_75001155);
               }
            } else if (selectedSlotIndex > 0) {
               this.m_30754230(this.f_13037795.getSelectedSlotIndex() - 1);
               this.f_13037795.m_65760331(-this.f_13037795.m_54872759());
               if (this.f_13037795.m_35436980(this.f_13037795.getSelectedSlotIndex()) instanceof C_81192936 && this.f_13037795.getSelectedSlotIndex() > 0) {
                  this.m_30754230(this.f_13037795.m_87897431() - 1);
                  this.f_13037795.m_65760331(-this.f_13037795.m_54872759());
               }
            }
         } else if (keyCode == 208) {
            if (C_84978437.m_31868779()) {
               if (selectedSlotIndex < this.f_75001155.m_39715249() - 1) {
                  this.f_75001155.m_88851313(selectedSlotIndex, selectedSlotIndex + 1);
                  this.m_30754230(selectedSlotIndex + 1);
                  this.f_13037795.m_65760331(this.f_13037795.m_54872759());
                  this.f_13037795.loadInternetServers(this.f_75001155);
               }
            } else if (selectedSlotIndex < this.f_13037795.m_87897431() - 1) {
               this.m_30754230(this.f_13037795.getSelectedSlotIndex() + 1);
               this.f_13037795.m_65760331(this.f_13037795.m_54872759());
               if (this.f_13037795.m_35436980(this.f_13037795.getSelectedSlotIndex()) instanceof C_81192936
                  && this.f_13037795.getSelectedSlotIndex() < this.f_13037795.m_87897431() - 1) {
                  this.m_30754230(this.f_13037795.m_87897431() + 1);
                  this.f_13037795.m_65760331(this.f_13037795.m_54872759());
               }
            }
         } else if (keyCode != 28 && keyCode != 156) {
            super.m_29116903(typedChar, keyCode);
         } else {
            this.m_30778170((C_85125467)super.f_78519977.get(2));
         }
      } else {
         super.m_29116903(typedChar, keyCode);
      }
   }

   @Inject(method = "m_29116903(CI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$keyPressed$15(char c, int n, CallbackInfo ci) {
      try {
         this.augustus$patch$MultiplayerScreen$keyPressed(c, n);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }

   public boolean augustus$patch$MultiplayerScreen$canMoveDown(C_20444150 serverListEntryNormal, int n) {
      return n < this.f_75001155.m_39715249() - 1;
   }

   @Inject(method = "m_70885255(Lnet/minecraft/unmapped/C_20444150;I)Z", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$canMoveDown$16(C_20444150 value, int n, CallbackInfoReturnable cir) {
      Boolean result = this.augustus$patch$MultiplayerScreen$canMoveDown(value, n);
      cir.setReturnValue(result);
   }

   public void augustus$patch$MultiplayerScreen$mouseReleased(int mouseX, int mouseY, int state) {
      super.m_47537840(mouseX, mouseY, state);
      this.f_13037795.m_33824159(mouseX, mouseY, state);
   }

   @Inject(method = "m_47537840(III)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mouseReleased$17(int n, int n2, int n3, CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$mouseReleased(n, n2, n3);
      ci.cancel();
   }

   public C_57884255 augustus$patch$MultiplayerScreen$getServerList() {
      return this.f_75001155;
   }

   @Inject(method = "m_92705736()Lnet/minecraft/unmapped/C_57884255;", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$getServerList$18(CallbackInfoReturnable cir) {
      C_57884255 value = this.augustus$patch$MultiplayerScreen$getServerList();
      cir.setReturnValue(value);
   }

   public void augustus$patch$MultiplayerScreen$setTooltip(String str) {
      this.f_36346571 = str;
   }

   @Inject(method = "m_64437595(Ljava/lang/String;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$setTooltip$19(String str, CallbackInfo ci) {
      this.augustus$patch$MultiplayerScreen$setTooltip(str);
      ci.cancel();
   }
}
