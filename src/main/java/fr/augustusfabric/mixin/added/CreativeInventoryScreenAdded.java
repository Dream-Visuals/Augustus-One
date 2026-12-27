package fr.augustusfabric.mixin.added;

import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_70699216;
import net.minecraft.unmapped.C_87042217;
import net.minecraft.unmapped.C_70699216.C_31437606;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_70699216.class)
public abstract class CreativeInventoryScreenAdded extends C_70699216 {
   @Shadow private static int f_82124519;
   protected CreativeInventoryScreenAdded() {
      super((net.minecraft.unmapped.C_40996800)null);
   }

   @Shadow private float f_22156020;
   @Shadow private net.minecraft.unmapped.C_12356698 f_30880189;
   @Shadow private boolean f_39254315;
   @Shadow private boolean f_60554615;
   @Shadow protected abstract boolean m_79817582();

   public void augustus$patch$CreativeInventoryScreen$render(int mouseX, int mouseY, float partialTicks) {
      boolean isButtonDown = MouseInputUtil.isButtonDown(0);
      int guiLeft2 = super.f_86721753;
      int guiTop2 = super.f_86953664;
      int n = guiLeft2 + 175;
      int n2 = guiTop2 + 18;
      int n3 = n + 14;
      int n4 = n2 + 112;
      if (!this.f_39254315 && isButtonDown && mouseX >= n && mouseY >= n2 && mouseX < n3 && mouseY < n4) {
         this.f_60554615 = this.m_79817582();
      }

      if (!isButtonDown) {
         this.f_60554615 = false;
      }

      this.f_39254315 = isButtonDown;
      if (this.f_60554615) {
         this.f_22156020 = (mouseY - n2 - 7.5F) / (n4 - n2 - 15.0F);
         this.f_22156020 = C_45510667.m_08389758(this.f_22156020, 0.0F, 1.0F);
         ((C_31437606)super.f_76651046).m_00840327(this.f_22156020);
      }

      super.m_93956703(mouseX, mouseY, partialTicks);

      for (C_87042217 creativeTabs : C_87042217.f_80851791) {
         if (this.m_36111284(creativeTabs, mouseX, mouseY)) {
            break;
         }
      }

      if (this.f_30880189 != null
         && f_82124519 == C_87042217.f_17740262.m_88710959()
         && this.m_03793141(this.f_30880189.f_95205544, this.f_30880189.f_40293340, 16, 16, mouseX, mouseY)) {
         this.m_56774112(C_38554624.m_54126296("inventory.binSlot"), mouseX, mouseY);
      }

      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      C_37925375.m_04437956();
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$CreativeInventoryScreen$render(n, n2, f);
      ci.cancel();
   }
}
