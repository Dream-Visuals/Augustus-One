package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.DirectConnectScreenStatics;
import fr.augustusfabric.added.GuiElementStatics;
import fr.augustusfabric.compat.Ctors;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.augustus.Augustus;
import net.augustus.modules.render.ServerPinger;
import net.augustus.render.RenderUtil;
import net.augustus.ui.multiplayer.ServerListHost;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.network.DnsCacheFlusher;
import net.augustus.utils.network.IpLookupProvider;
import net.minecraft.unmapped.C_10350466;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_20444150;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_44659182;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_91543234;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.unmapped.C_49122968;
import net.augustus.utils.network.IpAsnInfo;
import net.augustus.utils.network.IpCompanyInfo;
import net.augustus.utils.network.IpLocationInfo;
import net.augustus.utils.network.IpLookupResult;

@Mixin(C_10350466.class)
public abstract class DirectConnectScreenAdded extends C_10350466 {
   protected DirectConnectScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null, (net.minecraft.unmapped.C_91543234)null);
   }

   public C_16178213 ipEdit;
   public List ipLookupLines;
   public String lastQueriedIp;
   public C_20444150 previewEntry;
   public C_91543234 serverData;
   public ServerListHost serverListHost;
   public TimeHelper timeHelper;

   public ServerPinger getServerPingerModule() {
      return Augustus.getInstance().getModuleManager().serverPinger;
   }

   public void queryServerAndIp(String str, boolean flag) {
      if (this.getServerPingerModule().serverWidgetEnabled.getValue()) {
         this.serverData.f_01631523 = str;
         this.serverData.f_94322754 = false;
         this.previewEntry = Ctors.new_ServerListEntryWidget(this.serverListHost, this.serverData);
         this.previewEntry.setOnPingComplete(this::augustusLambda$queryServerAndIp$1);
      }

      if (this.getServerPingerModule().isToggled() && this.getServerPingerModule().ipInfoEnabled.getValue() && flag && !str.isEmpty()) {
         IpLookupProvider ipLookupProvider = Arrays.stream(IpLookupProvider.values())
            .filter(this::augustusLambda$queryServerAndIp$2)
            .findFirst()
            .orElse(IpLookupProvider.INCOLUMITAS);
         CompletableFuture.supplyAsync(() -> this.augustusLambda$queryServerAndIp$3(str)).thenAccept(arg_0 -> this.augustusLambda$queryServerAndIp$5(ipLookupProvider, str, arg_0));
      }

      if (this.getServerPingerModule().playerGraphEnabled.getValue()) {
         if (!this.getServerPingerModule().keepPlayerData.getValue()) {
            this.getServerPingerModule().playerCountHistory.clear();
         }

         List orDefault = (List)this.getServerPingerModule().playerCountHistory.getOrDefault(str, new ArrayList());
         DirectConnectScreenStatics.PLAYER_COUNT_GRAPH.setSamples(orDefault);
         DirectConnectScreenStatics.PLAYER_COUNT_GRAPH.setMaxSamples((int)this.getServerPingerModule().maxEntries.getValue());
      }
   }

   public String resolveServerHost(String str) {
      try {
         C_44659182 serverAddress = C_44659182.m_16211887(str);
         return InetAddress.getByName(serverAddress.m_89278125()).getHostAddress() + ":" + serverAddress.m_64090479();
      } catch (UnknownHostException e) {
         return null;
      }
   }

   public void augustus$patch$DirectConnectScreen$tick() {
      this.ipEdit.m_85307449();
      if (this.getServerPingerModule().isToggled() && this.timeHelper.reached(this.getServerPingerModule().pingDelay.getValue())) {
         String text = this.ipEdit.m_79292215();
         boolean flag = this.lastQueriedIp == null || !this.lastQueriedIp.equals(text);
         if (this.getServerPingerModule().playerGraphEnabled.getValue() || flag) {
            this.queryServerAndIp(text, flag);
            this.lastQueriedIp = this.ipEdit.m_79292215();
         }

         this.timeHelper.reset();
      }
   }

   @Inject(method = "m_53520780()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tick$0(CallbackInfo ci) {
      this.augustus$patch$DirectConnectScreen$tick();
      ci.cancel();
   }

   public void augustus$patch$DirectConnectScreen$buttonClicked(C_85125467 button) throws IOException {
      if (button.f_89460239) {
         if (button.f_92999450 == 1) {
            this.serverListHost.confirmClicked(false, 0);
         } else if (button.f_92999450 == 0) {
            this.serverData.f_01631523 = this.ipEdit.m_79292215();
            this.serverListHost.confirmClicked(true, 0);
         } else if (button.f_92999450 == 2) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(this.resolveServerHost(this.ipEdit.m_79292215())), null);
         } else if (button.f_92999450 == 3) {
            DnsCacheFlusher.flushDns();
         }
      }
   }

   @Inject(method = "m_30778170(Lnet/minecraft/unmapped/C_85125467;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$buttonClicked$1(C_85125467 value, CallbackInfo ci) {
      try {
         this.augustus$patch$DirectConnectScreen$buttonClicked(value);
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }

   public void augustus$patch$DirectConnectScreen$mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
      super.m_23755539(mouseX, mouseY, mouseButton);
      this.ipEdit.m_27301372(mouseX, mouseY, mouseButton);
      if (this.getServerPingerModule().isToggled() && this.getServerPingerModule().serverWidgetEnabled.getValue() && this.previewEntry != null) {
         int n = super.f_05230747 / 2 - 152;
         if (mouseX >= n && mouseX <= n + 305 && mouseY >= 30 && mouseY <= 66) {
            this.queryServerAndIp(this.ipEdit.m_79292215(), true);
         }
      }
   }

   @Inject(method = "m_23755539(III)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$mouseClicked$2(int n, int n2, int n3, CallbackInfo ci) {
      try {
         this.augustus$patch$DirectConnectScreen$mouseClicked(n, n2, n3);
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }

   public void augustus$patch$DirectConnectScreen$init() {
      Keyboard.enableRepeatEvents(true);
      super.f_78519977.clear();
      super.f_78519977
         .add(new C_85125467(0, super.f_05230747 / 2 - 100, super.f_07021018 / 4 + 96 + 12, C_38554624.m_54126296("selectServer.select")));
      super.f_78519977.add(new C_85125467(1, super.f_05230747 / 2 - 100, super.f_07021018 / 4 + 120 + 12, C_38554624.m_54126296("gui.cancel")));
      super.f_78519977.add(new C_85125467(2, 5, 5, 90, 20, "Resolve SRV"));
      super.f_78519977.add(new C_85125467(3, 5, 28, 90, 20, "Flush DNS Cache"));
      this.ipEdit = new C_16178213(2, super.f_11884601, super.f_05230747 / 2 - 100, 116, 200, 20);
      this.ipEdit.m_59977312(128);
      this.ipEdit.m_15958311(true);
      this.ipEdit.m_31911570(super.f_78495264.f_58088711.f_29321489);
      ((C_85125467)super.f_78519977.get(0)).f_89460239 = !this.ipEdit.m_79292215().isEmpty() && this.ipEdit.m_79292215().split(":").length > 0;
      int n = super.f_07021018 - 80 - 5;
      DirectConnectScreenStatics.PLAYER_COUNT_GRAPH.setPosition(15, n);
      DirectConnectScreenStatics.PLAYER_COUNT_GRAPH.setMaxSamples((int)this.getServerPingerModule().maxEntries.getValue());
      this.queryServerAndIp(this.ipEdit.m_79292215(), true);
   }

   @Inject(method = "m_41805697()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$init$3(CallbackInfo ci) {
      this.augustus$patch$DirectConnectScreen$init();
      ci.cancel();
   }

   public void augustus$patch$DirectConnectScreen$render(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      GuiElementStatics.drawCenteredString(super.f_11884601, C_38554624.m_54126296("selectServer.direct"), super.f_05230747 / 2, 20, 16777215);
      this.m_62884682(super.f_11884601, C_38554624.m_54126296("addServer.enterIp"), super.f_05230747 / 2 - 100, 100, 10526880);
      this.ipEdit.m_30049367();
      super.m_93956703(mouseX, mouseY, partialTicks);
      if (this.getServerPingerModule().isToggled()) {
         if (this.getServerPingerModule().serverWidgetEnabled.getValue() && this.previewEntry != null) {
            byte b = 34;
            int n = super.f_05230747 / 2 - 152;
            this.serverListHost.setHoveringText(null);
            GL11.glPushMatrix();
            GL11.glTranslated(n, 30.0, 0.0);
            RenderUtil.drawRect(0, 0, 305, 34, this.getServerPingerModule().widgetBackgroundColor.getColorInt(0));
            this.previewEntry.m_79286027(0, 0, 0, 309, 34, mouseX - n, mouseY - 30, false);
            RenderUtil.drawRect(
               0,
               32,
               (int)(this.timeHelper.getTime() / this.getServerPingerModule().pingDelay.getValue() * 305.0),
               34,
               this.getServerPingerModule().widgetColor.getColorInt(0)
            );
            GL11.glPopMatrix();
         }

         if (this.getServerPingerModule().ipInfoEnabled.getValue() && this.ipLookupLines != null) {
            int yPosition = this.ipEdit.f_90267608;
            int n3 = super.f_05230747 / 4;
            int n4 = 15 + n3;
            RenderUtil.drawRect(15, yPosition, n4, yPosition + 220, this.getServerPingerModule().ipInfoBoxColor.getColorInt(0));
            GL11.glEnable(3089);
            RenderUtil.scissorRect(15.0F, yPosition, 15 + n3, yPosition + 220);

            for (int i = 0; i < this.ipLookupLines.size(); i++) {
               String str = (String)this.ipLookupLines.get(i);
               if (str != null) {
                  C_23014920 fontRendererObj2 = super.f_11884601;
                  int n6 = yPosition + 5 + i * 10;
                  if (str.endsWith(":")) {
                     n4 = this.getServerPingerModule().ipInfoTextColor.getColorInt(0);
                  } else {
                     n4 = -1;
                  }

                  fontRendererObj2.m_72964882(str, 20, n6, n4);
               }
            }

            GL11.glDisable(3089);
         }

         if (this.getServerPingerModule().playerGraphEnabled.getValue()) {
            DirectConnectScreenStatics.PLAYER_COUNT_GRAPH.drawGraph(mouseX, mouseY, partialTicks);
         }

         this.serverListHost.renderHoveringText(this, mouseX, mouseY);
      }
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$4(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$DirectConnectScreen$render(n, n2, f);
      ci.cancel();
   }

   public void augustus$patch$DirectConnectScreen$keyPressed(char typedChar, int keyCode) throws IOException {
      if (this.ipEdit.m_47314154(typedChar, keyCode)) {
         ((C_85125467)super.f_78519977.get(0)).f_89460239 = !this.ipEdit.m_79292215().isEmpty() && this.ipEdit.m_79292215().split(":").length > 0;
         this.timeHelper.reset();
      } else if (keyCode == 28 || keyCode == 156) {
         this.m_30778170((C_85125467)super.f_78519977.get(0));
      }

      if (keyCode == 1) {
         C_85740840 serverListHost2 = (C_85740840)this.serverListHost;
         super.f_78495264.m_52715402(serverListHost2);
      }
   }

   @Inject(method = "m_29116903(CI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$keyPressed$5(char c, int n, CallbackInfo ci) {
      try {
         this.augustus$patch$DirectConnectScreen$keyPressed(c, n);
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }

   public void augustus$patch$DirectConnectScreen$removed() {
      Keyboard.enableRepeatEvents(false);
      super.f_78495264.f_58088711.f_29321489 = this.ipEdit.m_79292215();
      super.f_78495264.f_58088711.m_18664673();
   }

   @Inject(method = "m_47002234()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$removed$6(CallbackInfo ci) {
      this.augustus$patch$DirectConnectScreen$removed();
      ci.cancel();
   }

   @Inject(method = "<init>*", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFieldsAll(CallbackInfo ci) {
      this.timeHelper = new TimeHelper();
   }

   public void augustusLambda$null$4(Object obj3, Object obj4) {
      if (obj4 != null) {
         this.ipLookupLines = null;
      } else {
         this.ipLookupLines = new ArrayList();
         this.ipLookupLines.add("Query:");
         IpLookupResult var1g = (IpLookupResult)obj3;
         this.ipLookupLines.add(var1g.ip + " (Managed by " + var1g.rir + ")");
         IpCompanyInfo company = var1g.company;
         this.ipLookupLines.add(company.domain);
         this.ipLookupLines.add("");
         this.ipLookupLines.add("Company/" + company.type + ":");
         this.ipLookupLines.add(company.name);
         this.ipLookupLines.add("");
         this.ipLookupLines.add("Network:");
         this.ipLookupLines.add(company.network);
         this.ipLookupLines.add("");
         IpAsnInfo asn = var1g.asn;
         this.ipLookupLines.add("ASN:");
         this.ipLookupLines.add(asn.asn + " (" + asn.country + ")");
         this.ipLookupLines.add("");
         this.ipLookupLines.add("ASN Route:");
         this.ipLookupLines.add(asn.route);
         this.ipLookupLines.add("");
         this.ipLookupLines.add("Net Description:");
         this.ipLookupLines.add(asn.descr);
         this.ipLookupLines.add("");
         IpLocationInfo location = var1g.location;
         this.ipLookupLines.add("Location:");
         this.ipLookupLines.add(location.country + ", " + location.state + ", " + location.city);
      }
   }

   public void augustusLambda$queryServerAndIp$1(String str, Object obj) {
      try {
         String str2 = C_49122968.m_43649046((String)((C_91543234)obj).f_90739178);
         List list = (List)this.getServerPingerModule().playerCountHistory.computeIfAbsent(str, arg_0 -> new ArrayList());
         list.add(Float.valueOf(Float.parseFloat(str2.split("/")[0])));
         DirectConnectScreenStatics.PLAYER_COUNT_GRAPH.setSamples(list);
      }
      catch (Exception exception) {
      }
   }

   public boolean augustusLambda$queryServerAndIp$2(IpLookupProvider ipLookupProvider2) {
      return ipLookupProvider2.getDisplayName().equals(this.getServerPingerModule().backend.getSelectedValue());
   }

   public String augustusLambda$queryServerAndIp$3(String str) {
      return this.resolveServerHost(str);
   }

   public void augustusLambda$queryServerAndIp$5(IpLookupProvider ipLookupProvider, String str, String str3) {
      ipLookupProvider.lookupAsync(str3 != null ? C_44659182.m_16211887((String)str3).m_89278125() : str).whenComplete((arg_0, arg_1) -> this.augustusLambda$null$4(arg_0, arg_1));
   }

}
