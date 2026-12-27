package fr.augustusfabric.mixin.added;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import fr.augustusfabric.added.GameMenuScreenStatics;
import fr.augustusfabric.compat.Ctors;
import java.io.IOException;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.ui.menu.AbstractMainMenuScreen;
import net.augustus.ui.menu.ClientTabContainerScreen;
import net.augustus.ui.multiplayer.ServerListHost;
import net.minecraft.unmapped.C_15891356;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_55401126;
import net.minecraft.unmapped.C_66796240;
import net.minecraft.unmapped.C_78163332;
import net.minecraft.unmapped.C_84401788;
import net.minecraft.unmapped.C_84978437;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88528069;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_95462098;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import wdl.WDLHooks;

@Mixin(C_55401126.class)
public abstract class GameMenuScreenAdded extends C_55401126 implements ServerListHost {
   public String hoveringText;
   public C_91543234 reconnectServerData;

   @Override
   public void setHoveringText(String str) {
      this.setTooltip(str);
   }

   @Override
   public C_84401788 getOldServerPinger() {
      return this.getServerListPinger();
   }

   @Override
   public void confirmClicked(boolean flag, int n) {
      this.m_05721067(flag, n);
   }

   public void disconnectFromWorld() {
      boolean singleplayer = super.f_78495264.m_16222516();
      super.f_78495264.f_26407825.m_99760164();
      super.f_78495264.m_85741928(null);
      if (singleplayer) {
         super.f_78495264.m_52715402(new C_95462098());
      } else {
         super.f_78495264.m_52715402(new C_84978437(new C_95462098()));
      }
   }

   public C_84401788 getServerListPinger() {
      return GameMenuScreenStatics.oldServerPinger;
   }

   public void setTooltip(String text) {
      this.hoveringText = text;
   }

   public void confirmResult(boolean result, int id) {
      if (result) {
         this.disconnectFromWorld();
         super.f_78495264
            .m_52715402(new C_43496149(new C_84978437(AbstractMainMenuScreen.createMainMenuScreen()), super.f_78495264, this.reconnectServerData));
      } else {
         super.f_78495264.m_52715402(this);
      }
   }

   @Override
   public void renderHoveringText(C_85740840 screen, int mouseX, int mouseY) {
      if (this.hoveringText != null) {
         screen.m_27390762(Lists.newArrayList(Splitter.on("\n").split(this.hoveringText)), mouseX, mouseY);
      }
   }

   public void augustus$patch$GameMenuScreen$init() {
      super.f_78519977.clear();
      int offset = -16;
      boolean hideCustomMenu = ClientManagers.moduleManager.invisMode.isToggled() && ClientManagers.moduleManager.invisMode.shouldDisableCustomEscapeMenu();
      super.f_78519977
         .add(new C_85125467(1, super.f_05230747 / 2 - 100, super.f_07021018 / 4 + 120 + offset, C_38554624.m_54126296("menu.returnToMenu")));
      if (!super.f_78495264.m_16222516()) {
         ((C_85125467)super.f_78519977.get(0)).f_35112386 = C_38554624.m_54126296("menu.disconnect");
      }

      super.f_78519977
         .add(new C_85125467(4, super.f_05230747 / 2 - 100, super.f_07021018 / 4 + 24 + offset, C_38554624.m_54126296("menu.returnToGame")));
      super.f_78519977
         .add(new C_85125467(0, super.f_05230747 / 2 - 100, super.f_07021018 / 4 + 96 + offset, 98, 20, C_38554624.m_54126296("menu.options")));
      C_85125467 lanButton;
      super.f_78519977
         .add(
            lanButton = new C_85125467(
               7, super.f_05230747 / 2 + 2, super.f_07021018 / 4 + 96 + offset, 98, 20, C_38554624.m_54126296("menu.shareToLan")
            )
         );
      super.f_78519977
         .add(
            new C_85125467(5, super.f_05230747 / 2 - 100, super.f_07021018 / 4 + 48 + offset, 98, 20, C_38554624.m_54126296("gui.achievements"))
         );
      super.f_78519977
         .add(new C_85125467(6, super.f_05230747 / 2 + 2, super.f_07021018 / 4 + 48 + offset, 98, 20, C_38554624.m_54126296("gui.stats")));
      lanButton.f_89460239 = super.f_78495264.m_10057689() && !super.f_78495264.m_37046522().m_15599393();
      if (!hideCustomMenu) {
         super.f_78519977.add(new C_85125467(1000, super.f_05230747 / 2 - 100, super.f_07021018 / 4 + 72 + offset, 98, 20, Augustus.getInstance().getName()));
         super.f_78519977
            .add(
               new C_85125467(
                  1001, super.f_05230747 / 2 + 2, super.f_07021018 / 4 + 72 + offset, 98, 20, C_38554624.m_54126296("selectServer.direct")
               )
            );
         WDLHooks.injectWDLButtons(this, super.f_78519977);
      }
   }

   @Inject(method = "m_41805697()V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$init$0(CallbackInfo ci) {
      this.augustus$patch$GameMenuScreen$init();
      ci.cancel();
   }

   public void augustus$patch$GameMenuScreen$buttonClicked(C_85125467 button) throws IOException {
      WDLHooks.handleWDLButtonClick(this, button);
      switch (button.f_92999450) {
         case 0:
            super.f_78495264.m_52715402(new C_88528069(this, super.f_78495264.f_58088711));
            break;
         case 1:
            button.f_89460239 = false;
            this.disconnectFromWorld();
            break;
         case 4:
            super.f_78495264.m_52715402(null);
            super.f_78495264.m_57091929();
            break;
         case 5:
            super.f_78495264.m_52715402(new C_15891356(this, super.f_78495264.f_28396371.m_82713258()));
            break;
         case 6:
            super.f_78495264.m_52715402(new C_66796240(this, super.f_78495264.f_28396371.m_82713258()));
            break;
         case 7:
            super.f_78495264.m_52715402(new C_78163332(this));
            break;
         case 1000:
            super.f_78495264.m_52715402(new ClientTabContainerScreen(this, 0));
            break;
         case 1001:
            super.f_78495264
               .m_52715402(
                  Ctors.new_DirectConnectScreen(
                     this, this.reconnectServerData = new C_91543234("", super.f_78495264.m_10057689() ? "" : super.f_78495264.m_73689431().f_01631523, false)
                  )
               );
      }
   }

   @Inject(method = "m_30778170(Lnet/minecraft/unmapped/C_85125467;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$buttonClicked$1(C_85125467 value, CallbackInfo ci) {
      try {
         this.augustus$patch$GameMenuScreen$buttonClicked(value);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }
}
