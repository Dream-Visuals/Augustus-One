package fr.augustusfabric.mixin.added;

import java.io.IOException;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_52592795;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_78163332;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_06007608.C_36868821;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_78163332.class)
public abstract class OpenToLanScreenAdded extends C_78163332 {
   protected OpenToLanScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_85740840 f_38576036;
   @Shadow private boolean f_64757076;
   @Shadow private java.lang.String f_75494754;
   @Shadow private net.minecraft.unmapped.C_85125467 f_77989823;
   @Shadow private net.minecraft.unmapped.C_85125467 f_94198722;

   public void updateDisplayNames() {
      this.f_94198722.f_35112386 = C_38554624.m_54126296("selectWorld.gameMode")
         + " "
         + C_38554624.m_54126296("selectWorld.gameMode." + this.f_75494754);
      this.f_77989823.f_35112386 = C_38554624.m_54126296("selectWorld.allowCommands") + " ";
      if (this.f_64757076) {
         this.f_77989823.f_35112386 = this.f_77989823.f_35112386 + C_38554624.m_54126296("options.on");
      } else {
         this.f_77989823.f_35112386 = this.f_77989823.f_35112386 + C_38554624.m_54126296("options.off");
      }
   }

   public void augustus$patch$OpenToLanScreen$buttonClicked(C_85125467 button) throws IOException {
      if (button.f_92999450 == 102) {
         C_85740840 lastScreen2 = this.f_38576036;
         super.f_78495264.m_52715402(lastScreen2);
      } else if (button.f_92999450 == 104) {
         if (this.f_75494754.equals("spectator")) {
            this.f_75494754 = "creative";
         } else if (this.f_75494754.equals("creative")) {
            this.f_75494754 = "adventure";
         } else if (this.f_75494754.equals("adventure")) {
            this.f_75494754 = "survival";
         } else {
            this.f_75494754 = "spectator";
         }

         this.updateDisplayNames();
      } else if (button.f_92999450 == 103) {
         this.f_64757076 = !this.f_64757076;
         this.updateDisplayNames();
      } else if (button.f_92999450 == 101) {
         C_85740840 screen = (C_85740840)null;
         super.f_78495264.m_52715402(screen);
         String str = super.f_78495264.m_37046522().m_40980978(C_36868821.m_36171853(this.f_75494754), this.f_64757076);
         Object obj;
         if (str != null) {
            obj = new C_52592795("commands.publish.started", new Object[]{str});
         } else {
            obj = new C_69136080("commands.publish.failed");
         }

         super.f_78495264.ingameGUI.m_20387035().m_01836522((C_95231345)obj);
      }
   }

   @Inject(method = "m_30778170(Lnet/minecraft/unmapped/C_85125467;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$buttonClicked$0(C_85125467 value, CallbackInfo ci) {
      try {
         this.augustus$patch$OpenToLanScreen$buttonClicked(value);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }
}
