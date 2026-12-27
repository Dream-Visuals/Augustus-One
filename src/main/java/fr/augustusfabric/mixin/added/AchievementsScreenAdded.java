package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.AchievementsScreenStatics;
import fr.augustusfabric.added.GuiElementStatics;
import net.augustus.Augustus;
import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_00535600;
import net.minecraft.unmapped.C_15891356;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95236836;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_15891356.class)
public abstract class AchievementsScreenAdded extends C_15891356 {
   protected AchievementsScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null, (net.minecraft.unmapped.C_00535600)null);
   }

   @Shadow private boolean f_77513034;

   public int imageHeight;
   public int imageWidth;
   public int scrolling;
   public int xLastScroll;
   public double xScrollO;
   public double xScrollP;
   public double xScrollTarget;
   public int yLastScroll;
   public double yScrollO;
   public double yScrollP;
   public double yScrollTarget;
   public float zoom;

   public void augustus$patch$AchievementsScreen$render(int mouseX, int mouseY, float partialTicks) {
      if (this.f_77513034) {
         this.m_34695786();
         GuiElementStatics.drawCenteredString(
            super.f_11884601, C_38554624.m_54126296("multiplayer.downloadingStats"), super.f_05230747 / 2, super.f_07021018 / 2, 16777215
         );
         GuiElementStatics.drawCenteredString(
            super.f_11884601,
            C_15891356.f_49924005[(int)(Minecraft.m_55160953() / 150L % C_15891356.f_49924005.length)],
            super.f_05230747 / 2,
            super.f_07021018 / 2 + super.f_11884601.f_30706543 * 2,
            16777215
         );
      } else {
         if (MouseInputUtil.isButtonDown(0)) {
            int n = (super.f_05230747 - this.imageWidth) / 2;
            int n2 = (super.f_07021018 - this.imageHeight) / 2;
            int n3 = n + 8;
            int n4 = n2 + 17;
            if ((this.scrolling == 0 || this.scrolling == 1) && mouseX >= n3 && mouseX < n3 + 224 && mouseY >= n4 && mouseY < n4 + 155) {
               if (this.scrolling == 0) {
                  this.scrolling = 1;
               } else {
                  this.xScrollP = this.xScrollP - (mouseX - this.xLastScroll) * this.zoom;
                  this.yScrollP = this.yScrollP - (mouseY - this.yLastScroll) * this.zoom;
                  this.xScrollTarget = this.xScrollO = this.xScrollP;
                  this.yScrollTarget = this.yScrollO = this.yScrollP;
               }

               this.xLastScroll = mouseX;
               this.yLastScroll = mouseY;
            }
         } else {
            this.scrolling = 0;
         }

         int lastDelta = Augustus.getInstance().getMouseWheelTracker().lastDelta;
         float zoom2 = this.zoom;
         if (lastDelta < 0) {
            this.zoom += 0.25F;
         } else if (lastDelta > 0) {
            this.zoom -= 0.25F;
         }

         this.zoom = C_45510667.m_08389758(this.zoom, 1.0F, 2.0F);
         if (this.zoom != zoom2) {
            float f = zoom2 - this.zoom;
            float f2 = zoom2 * this.imageWidth;
            float f3 = zoom2 * this.imageHeight;
            float f4 = this.zoom * this.imageWidth;
            float f5 = this.zoom * this.imageHeight;
            this.xScrollP -= (f4 - f2) * 0.5F;
            this.yScrollP -= (f5 - f3) * 0.5F;
            this.xScrollTarget = this.xScrollO = this.xScrollP;
            this.yScrollTarget = this.yScrollO = this.yScrollP;
         }

         if (this.xScrollTarget < AchievementsScreenStatics.X_MIN) {
            this.xScrollTarget = AchievementsScreenStatics.X_MIN;
         }

         if (this.yScrollTarget < AchievementsScreenStatics.Y_MIN) {
            this.yScrollTarget = AchievementsScreenStatics.Y_MIN;
         }

         if (this.xScrollTarget >= AchievementsScreenStatics.X_MAX) {
            this.xScrollTarget = AchievementsScreenStatics.X_MAX - 1;
         }

         if (this.yScrollTarget >= AchievementsScreenStatics.Y_MAX) {
            this.yScrollTarget = AchievementsScreenStatics.Y_MAX - 1;
         }

         this.m_34695786();
         this.m_91083575(mouseX, mouseY, partialTicks);
         C_37925375.m_04437956();
         C_37925375.m_21251773();
         this.m_69003684();
         C_37925375.m_58735801();
         C_37925375.m_62426402();
      }
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$AchievementsScreen$render(n, n2, f);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_85740840;Lnet/minecraft/unmapped/C_00535600;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_85740840 value, C_00535600 value2, CallbackInfo ci) {
      this.imageWidth = 256;
      this.imageHeight = 202;
      this.zoom = 1.0F;
      this.xScrollTarget = C_95236836.f_71183985.f_57153610 * 24 - 70 - 12;
      this.yScrollTarget = C_95236836.f_71183985.f_14598764 * 24 - 70;
   }
}
