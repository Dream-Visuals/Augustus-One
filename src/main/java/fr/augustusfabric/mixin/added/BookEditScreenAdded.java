package fr.augustusfabric.mixin.added;

import com.google.common.collect.Lists;
import com.google.gson.JsonParseException;
import net.augustus.Augustus;
import net.minecraft.unmapped.C_05466191;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_76333330;
import net.minecraft.unmapped.C_88380901;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_95231345.C_25179823;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_88380901.class)
public abstract class BookEditScreenAdded extends C_88380901 {
   @Shadow @Final private static net.minecraft.unmapped.C_22168528 f_16900784;
   protected BookEditScreenAdded() {
      super((net.minecraft.unmapped.C_40996800)null, (net.minecraft.unmapped.C_88708284)null, false);
   }

   @Shadow private int f_03976790;
   @Shadow private int f_07657022;
   @Shadow private int f_16052157;
   @Shadow @Final private net.minecraft.unmapped.C_88708284 f_34353069;
   @Shadow private java.util.List f_41023038;
   @Shadow private net.minecraft.unmapped.C_79370641 f_44819358;
   @Shadow private boolean f_61893739;
   @Shadow private int f_65172688;
   @Shadow @Final private boolean f_72969639;
   @Shadow private int f_76686487;
   @Shadow private int f_90883674;
   @Shadow @Final private net.minecraft.unmapped.C_40996800 f_92668964;
   @Shadow private java.lang.String f_97494883;

   public C_95231345 getClickedComponentAt(int n, int n2) {
      if (this.f_41023038 == null) {
         return null;
      } else {
         int n3 = n - (super.f_05230747 - this.f_65172688) / 2 - 36;
         int n4 = n2 - 2 - 16 - 16;
         if (n3 >= 0 && n4 >= 0) {
            int n5 = Math.min(128 / super.f_11884601.f_30706543, this.f_41023038.size());
            if (n3 <= 116 && n4 < super.f_78495264.f_21497584.f_30706543 * n5 + n5) {
               int n6 = n4 / super.f_78495264.f_21497584.f_30706543;
               if (n6 >= 0 && n6 < this.f_41023038.size()) {
                  C_95231345 component = (C_95231345)this.f_41023038.get(n6);
                  int n7 = 0;

                  for (C_95231345 component2 : component) {
                     if (component2 instanceof C_69136080) {
                        n7 += super.f_78495264.f_21497584.m_09235706(((C_69136080)component2).m_75881589());
                        if (n7 > n3) {
                           return component2;
                        }
                     }
                  }
               }

               return null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public void augustus$patch$BookEditScreen$render(int mouseX, int mouseY, float partialTicks) {
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      super.f_78495264.m_65924382().m_69671809(f_16900784);
      int n = (super.f_05230747 - this.f_65172688) / 2;
      byte b = 2;
      this.m_66359748(n, b, 0, 0, this.f_65172688, this.f_16052157);
      if (Augustus.getInstance().getModuleManager().antiStrike.shouldHideBooks()) {
         super.m_93956703(mouseX, mouseY, partialTicks);
      } else {
         if (this.f_61893739) {
            String bookTitle2 = this.f_97494883;
            if (this.f_72969639) {
               if (this.f_76686487 / 6 % 2 == 0) {
                  bookTitle2 = bookTitle2 + "" + C_49122968.f_67020775 + "_";
               } else {
                  bookTitle2 = bookTitle2 + "" + C_49122968.f_63112394 + "_";
               }
            }

            String str = C_38554624.m_54126296("book.editTitle");
            int stringWidth = super.f_11884601.m_09235706(str);
            super.f_11884601.m_72964882(str, n + 36 + (116 - stringWidth) / 2, b + 16 + 16, 0);
            int stringWidth2 = super.f_11884601.m_09235706(bookTitle2);
            super.f_11884601.m_72964882(bookTitle2, n + 36 + (116 - stringWidth2) / 2, b + 48, 0);
            Object obj = C_38554624.m_54126296("book.byAuthor", new Object[]{this.f_92668964.m_98997855()});
            int stringWidth3 = super.f_11884601.m_09235706((String)obj);
            super.f_11884601.m_72964882(C_49122968.f_66329312.toString() + obj, n + 36 + (116 - stringWidth3) / 2, b + 48 + 10, 0);
            String str2 = C_38554624.m_54126296("book.finalizeWarning");
            super.f_11884601.m_09678249(str2, n + 36, b + 80, 116, 0);
         } else {
            String str3 = C_38554624.m_54126296("book.pageIndicator", new Object[]{this.f_90883674 + 1, this.f_07657022});
            String str4 = "";
            if (this.f_44819358 != null && this.f_90883674 >= 0 && this.f_90883674 < this.f_44819358.m_89439680()) {
               str4 = this.f_44819358.m_13831592(this.f_90883674);
            }

            if (this.f_72969639) {
               if (super.f_11884601.m_47211777()) {
                  str4 = str4 + "_";
               } else if (this.f_76686487 / 6 % 2 == 0) {
                  str4 = str4 + "" + C_49122968.f_67020775 + "_";
               } else {
                  str4 = str4 + "" + C_49122968.f_63112394 + "_";
               }
            } else if (this.f_03976790 != this.f_90883674) {
               if (C_05466191.m_30492096(this.f_34353069.m_26390291())) {
                  try {
                     C_95231345 component = C_25179823.m_70186969(str4);
                     this.f_41023038 = component != null ? C_76333330.m_07783905(component, 116, super.f_11884601, true, true) : null;
                  } catch (JsonParseException e) {
                     this.f_41023038 = null;
                  }
               } else {
                  this.f_41023038 = Lists.newArrayList(new C_69136080(C_49122968.f_10222237 + "* Invalid book tag *"));
               }

               this.f_03976790 = this.f_90883674;
            }

            int stringWidth4 = super.f_11884601.m_09235706(str3);
            super.f_11884601.m_72964882(str3, n - stringWidth4 + this.f_65172688 - 44, b + 16, 0);
            if (this.f_41023038 == null) {
               super.f_11884601.m_09678249(str4, n + 36, b + 16 + 16, 116, 0);
            } else {
               int n2 = Math.min(128 / super.f_11884601.f_30706543, this.f_41023038.size());

               for (int i = 0; i < n2; i++) {
                  C_95231345 component2 = (C_95231345)this.f_41023038.get(i);
                  super.f_11884601.m_72964882(component2.m_30058393(), n + 36, b + 16 + 16 + i * super.f_11884601.f_30706543, 0);
               }

               C_95231345 clickedComponentAt = this.getClickedComponentAt(mouseX, mouseY);
               if (clickedComponentAt != null) {
                  this.m_32216324(clickedComponentAt, mouseX, mouseY);
               }
            }
         }

         super.m_93956703(mouseX, mouseY, partialTicks);
      }
   }

   @Inject(method = "m_93956703(IIF)V", at = @At("HEAD"), cancellable = true, require = 1)
   private void augustus$replace$render$0(int n, int n2, float f, CallbackInfo ci) {
      this.augustus$patch$BookEditScreen$render(n, n2, f);
      ci.cancel();
   }
}
