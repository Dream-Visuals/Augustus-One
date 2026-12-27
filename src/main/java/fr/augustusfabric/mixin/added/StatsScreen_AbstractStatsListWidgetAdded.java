package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.StatsScreenStatics;
import java.util.Collections;
import net.augustus.utils.input.MouseInputUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_66796240;
import net.minecraft.unmapped.C_70106630;
import net.minecraft.unmapped.C_96603444;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.unmapped.C_66796240$C_03318703")
public abstract class StatsScreen_AbstractStatsListWidgetAdded {
   @Shadow private java.util.Comparator f_19337623;
   @Shadow private java.util.List f_35759436;
   @Shadow private net.minecraft.client.Minecraft f_42297045;

   public C_66796240 guiStats;
   public int headerPressed;
   public int sortColumn;
   public int sortOrder;

   public void sortByColumn(int n) {
      if (n != this.sortColumn) {
         this.sortColumn = n;
         this.sortOrder = -1;
      } else if (this.sortOrder == -1) {
         this.sortOrder = 1;
      } else {
         this.sortColumn = -1;
         this.sortOrder = 0;
      }

      Collections.sort(this.f_35759436, this.f_19337623);
   }

   public void clickedHeader(int n, int n2) {
      this.headerPressed = -1;
      if (n >= 79 && n < 115) {
         this.headerPressed = 0;
      } else if (n >= 129 && n < 165) {
         this.headerPressed = 1;
      } else if (n >= 179 && n < 215) {
         this.headerPressed = 2;
      }

      if (this.headerPressed >= 0) {
         this.sortByColumn(this.headerPressed);
         this.f_42297045.m_08508000().m_76360080(C_70106630.m_45291123(new C_22168528("gui.button.press"), 1.0F));
      }
   }

   public void augustus$patch$StatsScreen_AbstractStatsListWidget$renderHeader(int n, int n2, C_96603444 tessellator) {
      if (!MouseInputUtil.isButtonDown(0)) {
         this.headerPressed = -1;
      }

      if (this.headerPressed == 0) {
         StatsScreenStatics.invokeDrawSprite(this.guiStats, n + 115 - 18, n2 + 1, 0, 0);
      } else {
         StatsScreenStatics.invokeDrawSprite(this.guiStats, n + 115 - 18, n2 + 1, 0, 18);
      }

      if (this.headerPressed == 1) {
         StatsScreenStatics.invokeDrawSprite(this.guiStats, n + 165 - 18, n2 + 1, 0, 0);
      } else {
         StatsScreenStatics.invokeDrawSprite(this.guiStats, n + 165 - 18, n2 + 1, 0, 18);
      }

      if (this.headerPressed == 2) {
         StatsScreenStatics.invokeDrawSprite(this.guiStats, n + 215 - 18, n2 + 1, 0, 0);
      } else {
         StatsScreenStatics.invokeDrawSprite(this.guiStats, n + 215 - 18, n2 + 1, 0, 18);
      }

      if (this.sortColumn != -1) {
         short s = 79;
         byte b = 18;
         if (this.sortColumn == 1) {
            s = 129;
         } else if (this.sortColumn == 2) {
            s = 179;
         }

         if (this.sortOrder == 1) {
            b = 36;
         }

         StatsScreenStatics.invokeDrawSprite(this.guiStats, n + s, n2 + 1, b, 0);
      }
   }

   @Inject(method = "m_32293131(IILnet/minecraft/unmapped/C_96603444;)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$renderHeader$0(int n, int n2, C_96603444 value, CallbackInfo ci) {
      this.augustus$patch$StatsScreen_AbstractStatsListWidget$renderHeader(n, n2, value);
      ci.cancel();
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_66796240;Lnet/minecraft/client/Minecraft;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_66796240 value, Minecraft mc, CallbackInfo ci) {
      this.guiStats = value;
      this.headerPressed = -1;
      this.sortColumn = -1;
   }
}
