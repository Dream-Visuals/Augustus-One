package fr.augustusfabric.mixin.added;

import java.io.IOException;
import net.augustus.Augustus;
import net.minecraft.unmapped.C_11164199;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_79360482;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_76792751.C_92207510;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_79360482.class)
public abstract class LanguageOptionsScreenAdded extends C_79360482 {
   protected LanguageOptionsScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null, (net.minecraft.unmapped.C_76792751)null, (net.minecraft.unmapped.C_16953354)null);
   }

   @Shadow @Final private net.minecraft.unmapped.C_76792751 f_31834727;
   @Shadow private net.minecraft.unmapped.C_79360482.C_06566467 f_48580008;

   public void removed() {
      this.m_47002234();
      super.f_78495264.ingameGUI.m_20387035().m_27568887();
   }

   public void augustus$patch$LanguageOptionsScreen$buttonClicked(C_85125467 button) throws IOException {
      if (button.f_89460239) {
         switch (button.f_92999450) {
            case 5:
               break;
            case 6:
               C_85740840 parentScreen2 = this.f_08353392;
               super.f_78495264.m_52715402(parentScreen2);
               break;
            case 100:
               if (button instanceof C_11164199) {
                  this.f_31834727.m_71501666(((C_11164199)button).m_69150396(), 1);
                  Augustus.getInstance().getModuleManager().arrayList.recalculateModuleDimensions();
                  button.f_35112386 = this.f_31834727.m_40348875(C_92207510.f_81438509);
                  C_43718703 sr = new C_43718703(super.f_78495264);
                  int scaledWidth = sr.m_39119333();
                  int scaledHeight = sr.m_16103615();
                  this.m_55923303(super.f_78495264, scaledWidth, scaledHeight);
               }
               break;
            default:
               this.f_48580008.m_40864930(button);
         }
      }
   }

   @Inject(method = "m_30778170(Lnet/minecraft/unmapped/C_85125467;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$buttonClicked$0(C_85125467 value, CallbackInfo ci) {
      try {
         this.augustus$patch$LanguageOptionsScreen$buttonClicked(value);
      } catch (IOException exception) {
         throw new RuntimeException(exception);
      }
      ci.cancel();
   }
}
