package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.ConnectScreenStatics;
import fr.augustusfabric.added.cls.client.multiplayer.GuiConnecting$WorkerTask;
import java.io.IOException;
import net.augustus.ui.multiplayer.ConnectionStatus;
import net.augustus.utils.render.BlurShadowManager;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.unmapped.C_37925375;
import net.augustus.ClientManagers;
import net.augustus.render.RenderUtil;
import net.augustus.utils.render.ShaderRenderPass;

@Mixin(C_43496149.class)
public abstract class ConnectScreenAdded extends C_43496149 {
   @Shadow @Final private static java.util.concurrent.atomic.AtomicInteger f_46670047;
   protected ConnectScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null, (net.minecraft.client.Minecraft)null, (net.minecraft.unmapped.C_91543234)null);
   }

   public void augustus$patch$ConnectScreen$render(int mouseX, int mouseY, float partialTicks) {
      this.m_34695786();
      int n = (ConnectionStatus.values().length + 1) * super.f_11884601.f_30706543 + 2;
      int n2 = super.f_07021018 / 4 + 110 - n;
      BlurShadowManager.enableOneShotPass(true, false);
      BlurShadowManager.submitRenderTask(false, arg_0 -> this.augustusLambda$drawScreen$0(n2, n, arg_0));
      int n3 = 0;

      for (ConnectionStatus connectionStatus : (Iterable<ConnectionStatus>)ConnectScreenStatics.CONNECTION_STATUSES) {
         this.m_62884682(
            super.f_11884601,
            C_49122968.f_40250287 + connectionStatus.getMessage(),
            super.f_05230747 / 2 - 100 + 1 + 3,
            n2 + n3 * super.f_11884601.f_30706543 + 2 + 3,
            -1
         );
         n3++;
      }

      String str;
      switch ((int)(Minecraft.m_55160953() / 300L % 4L)) {
         case 0:
         case 2:
         default:
            str = "_";
            break;
         case 1:
         case 3:
            str = "";
      }

      if (!ConnectScreenStatics.CONNECTION_STATUSES.contains(ConnectionStatus.SUCCESS)) {
         this.m_62884682(super.f_11884601, str, super.f_05230747 / 2 - 100 + 1 + 3, n2 + n3 * super.f_11884601.f_30706543 + 2 + 3, -1);
      }

      super.m_93956703(mouseX, mouseY, partialTicks);
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$ConnectScreen$render(n, n2, f);
      ci.cancel();
   }

   public void augustus$patch$ConnectScreen$connect(String str, int n) {
      ConnectScreenStatics.lastServerIp = str;
      ConnectScreenStatics.lastServerPort = n;
      C_43496149.f_75497574.info("Connecting to " + str + ", " + n);
      new GuiConnecting$WorkerTask(this, "Server Connector #" + f_46670047.incrementAndGet(), str, n).start();
   }

   @Inject(method = "m_61185264(Ljava/lang/String;I)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$connect$1(String str, int n, CallbackInfo ci) {
      this.augustus$patch$ConnectScreen$connect(str, n);
      ci.cancel();
   }

   public void augustus$patch$ConnectScreen$tick() {
      if (this.f_43637456 != null) {
         if (this.f_43637456.m_89401393()) {
            this.f_43637456.m_81049378();
         } else {
            this.f_43637456.m_64465424();
         }
      }
   }

   @Inject(method = "m_53520780()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$tick$2(CallbackInfo ci) {
      this.augustus$patch$ConnectScreen$tick();
      ci.cancel();
   }

   public void augustus$patch$ConnectScreen$keyPressed(char typedChar, int keyCode) throws IOException {
   }

   @Inject(method = "m_29116903(CI)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$keyPressed$3(char c, int n, CallbackInfo ci) {
      try {
         this.augustus$patch$ConnectScreen$keyPressed(c, n);
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }

   public void augustus$patch$ConnectScreen$init() {
      super.f_78519977.clear();
      super.f_78519977.add(new C_85125467(0, super.f_05230747 / 2 - 100, super.f_07021018 / 4 + 120 + 12, C_38554624.m_54126296("gui.cancel")));
   }

   @Inject(method = "m_41805697()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$init$4(CallbackInfo ci) {
      this.augustus$patch$ConnectScreen$init();
      ci.cancel();
   }

   public void augustus$patch$ConnectScreen$buttonClicked(C_85125467 button) throws IOException {
      if (button.f_92999450 == 0) {
         this.f_94639439 = true;
         if (this.f_43637456 != null) {
            this.f_43637456.m_13595665(new C_69136080("Aborted"));
         }

         C_85740840 previousGuiScreen2 = this.f_47581238;
         super.f_78495264.m_52715402(previousGuiScreen2);
      }
   }

   @Inject(method = "m_30778170(Lnet/minecraft/unmapped/C_85125467;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$buttonClicked$5(C_85125467 value, CallbackInfo ci) {
      try {
         this.augustus$patch$ConnectScreen$buttonClicked(value);
         } catch (IOException exception) {
            throw new RuntimeException(exception);
         }
      ci.cancel();
   }

   public void augustusLambda$drawScreen$0(int n2, int n, ShaderRenderPass shaderRenderPass) {
      if (ClientManagers.moduleManager.clientSettings.roundedButtons.getValue()) {
         RenderUtil.drawRoundedRect((float)((float)this.f_05230747 / 2.0f - 100.0f), (float)n2, (float)((float)this.f_05230747 / 2.0f + 100.0f), (float)(n2 + n), (float)((float)ClientManagers.moduleManager.clientSettings.roundFactor.getValue()), (int)1, (int)Integer.MIN_VALUE);
         C_37925375.m_94088189();
      } else {
         RenderUtil.drawRect((int)(this.f_05230747 / 2 - 100), (int)n2, (int)(this.f_05230747 / 2 + 100), (int)(n2 + n), (int)Integer.MIN_VALUE);
      }
   }

}
