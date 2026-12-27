package fr.augustusfabric.mixin.added;

import java.util.function.Consumer;
import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_29058632;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;

@Mixin(C_16178213.class)
public abstract class TextFieldWidgetAdded extends C_16178213 {
   protected TextFieldWidgetAdded() {
      super((int)0, (net.minecraft.unmapped.C_23014920)null, (int)0, (int)0, (int)0, (int)0);
   }

   @Shadow private boolean f_03252369;
   @Shadow private java.lang.String f_07858179;
   @Shadow @Final private net.minecraft.unmapped.C_23014920 f_08457791;
   @Shadow private boolean f_17060668;
   @Shadow private int f_24567658;
   @Shadow private int f_26530929;
   @Shadow private int f_29487991;
   @Shadow @Final private int f_30184164;
   @Shadow private boolean f_45058509;
   @Shadow private int f_60767391;
   @Shadow private int f_60857706;
   @Shadow @Final private int f_63065497;
   @Shadow private int f_97792682;
   @Shadow protected abstract void m_12129503(int n, int n2, int n3, int n4);

   public Consumer textChangeListener;

   public void drawTextBoxWithShadowOption(boolean flag) {
      if (this.m_83140144()) {
         if (this.m_77000577()) {
            C_16178213.m_57734177(
               this.f_62122459 - 1, this.f_90267608 - 1, this.f_62122459 + this.f_63065497 + 1, this.f_90267608 + this.f_30184164 + 1, -6250336
            );
            C_16178213.m_57734177(this.f_62122459, this.f_90267608, this.f_62122459 + this.f_63065497, this.f_90267608 + this.f_30184164, -16777216);
         }

         int n = this.f_45058509 ? this.f_60857706 : this.f_29487991;
         int n2 = this.f_60767391 - this.f_26530929;
         int n3 = this.f_24567658 - this.f_26530929;
         String str = this.f_08457791.m_62332220(this.f_07858179.substring(this.f_26530929), this.m_91553814());
         boolean flag2 = n2 >= 0 && n2 <= str.length();
         boolean flag3 = this.f_03252369 && this.f_97792682 / 6 % 2 == 0 && flag2;
         int n4 = this.f_17060668 ? this.f_62122459 + 4 : this.f_62122459;
         int n5 = this.f_17060668 ? this.f_90267608 + (this.f_30184164 - 8) / 2 : this.f_90267608;
         int n6 = n4;
         if (n3 > str.length()) {
            n3 = str.length();
         }

         if (str.length() > 0) {
            String str2 = flag2 ? str.substring(0, n2) : str;
            n6 = this.f_08457791.m_11445413(str2, n4, n5, n, flag);
         }

         boolean flag4 = this.f_60767391 < this.f_07858179.length() || this.f_07858179.length() >= this.m_51924759();
         int n7 = n6;
         if (!flag2) {
            n7 = n2 > 0 ? n4 + this.f_63065497 : n4;
         } else if (flag4) {
            n7 = n6 - 1;
            n6--;
         }

         if (str.length() > 0 && flag2 && n2 < str.length()) {
            n6 = this.f_08457791.m_11445413(str.substring(n2), n6, n5, n, flag);
         }

         if (flag3) {
            if (flag4) {
               C_29058632.m_57734177(n7, n5 - 1, n7 + 1, n5 + 1 + this.f_08457791.f_30706543, -3092272);
            } else {
               this.f_08457791.m_11445413("_", n7, n5, n, flag);
            }
         }

         if (n3 != n2) {
            this.m_12129503(n7, n5 - 1, n4 + this.f_08457791.m_09235706(str.substring(0, n3)) - 1, n5 + 1 + this.f_08457791.f_30706543);
         }
      }
   }

   public int getHeight() {
      return this.f_30184164;
   }

   public int getNthWordFromPosWS(int n, int n2, boolean flag) {
      int n3 = n2;
      boolean flag2 = n < 0;
      int n4 = Math.abs(n);

      for (int i = 0; i < n4; i++) {
         if (!flag2) {
            int length = this.f_07858179.length();
            n3 = this.f_07858179.indexOf(32, n3);
            if (n3 == -1) {
               n3 = length;
            } else {
               while (flag && n3 < length && this.f_07858179.charAt(n3) == ' ') {
                  n3++;
               }
            }
         } else {
            while (flag && n3 > 0 && this.f_07858179.charAt(n3 - 1) == ' ') {
               n3--;
            }

            while (n3 > 0 && this.f_07858179.charAt(n3 - 1) != ' ') {
               n3--;
            }
         }
      }

      return n3;
   }

   public void setTextChangeListener(Consumer consumer) {
      this.textChangeListener = consumer;
   }
}
