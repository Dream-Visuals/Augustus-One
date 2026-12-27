package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_16178213;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_63401380;
import net.minecraft.unmapped.C_66111194;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_98399068;
import net.minecraft.unmapped.C_55422757.C_88672367;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(C_66111194.class)
public abstract class CustomizeWorldScreenAdded extends C_66111194 {
   protected CustomizeWorldScreenAdded() {
      super((net.minecraft.unmapped.C_85740840)null, (java.lang.String)null);
   }

   public C_88672367 defaultSettings;
   public C_85125467 defaults;
   public C_63401380 list;
   public C_88672367 settings;
   public boolean settingsModified;

   public String getFormattedValue(int n, float f) {
      switch (n) {
         case 100:
         case 101:
         case 102:
         case 103:
         case 104:
         case 107:
         case 108:
         case 110:
         case 111:
         case 132:
         case 133:
         case 134:
         case 135:
         case 136:
         case 139:
         case 140:
         case 142:
         case 143:
            return String.format("%5.3f", f);
         case 105:
         case 106:
         case 109:
         case 112:
         case 113:
         case 114:
         case 115:
         case 137:
         case 138:
         case 141:
         case 144:
         case 145:
         case 146:
         case 147:
            return String.format("%2.3f", f);
         case 116:
         case 117:
         case 118:
         case 119:
         case 120:
         case 121:
         case 122:
         case 123:
         case 124:
         case 125:
         case 126:
         case 127:
         case 128:
         case 129:
         case 130:
         case 131:
         case 148:
         case 149:
         case 150:
         case 151:
         case 152:
         case 153:
         case 154:
         case 155:
         case 156:
         case 157:
         case 158:
         case 159:
         case 160:
         case 161:
         default:
            return String.format("%d", (int)f);
         case 162:
            if (f < 0.0F) {
               return C_38554624.m_54126296("gui.all");
            } else if ((int)f >= C_28105876.f_13553440.f_37435859) {
               C_28105876 biomeGenBase = C_28105876.m_86806873()[(int)f + 2];
               return biomeGenBase != null ? biomeGenBase.f_53376351 : "?";
            } else {
               C_28105876 biomeGenBase2 = C_28105876.m_86806873()[(int)f];
               return biomeGenBase2 != null ? biomeGenBase2.f_53376351 : "?";
            }
      }
   }

   public void setSettingsModified(boolean flag) {
      this.settingsModified = flag;
      this.defaults.f_89460239 = flag;
   }

   public void setEntryValue(int n, String str) {
      float f = 0.0F;

      try {
         f = Float.parseFloat(str);
      } catch (NumberFormatException e) {
      }

      float f2 = 0.0F;
      switch (n) {
         case 132:
            f2 = this.settings.f_23599350 = C_45510667.m_08389758(f, 1.0F, 5000.0F);
            break;
         case 133:
            f2 = this.settings.f_40954572 = C_45510667.m_08389758(f, 1.0F, 5000.0F);
            break;
         case 134:
            f2 = this.settings.f_70843227 = C_45510667.m_08389758(f, 1.0F, 5000.0F);
            break;
         case 135:
            f2 = this.settings.f_81396418 = C_45510667.m_08389758(f, 1.0F, 2000.0F);
            break;
         case 136:
            f2 = this.settings.f_11174115 = C_45510667.m_08389758(f, 1.0F, 2000.0F);
            break;
         case 137:
            f2 = this.settings.f_49827381 = C_45510667.m_08389758(f, 0.01F, 20.0F);
            break;
         case 138:
            f2 = this.settings.f_14581394 = C_45510667.m_08389758(f, 1.0F, 25.0F);
            break;
         case 139:
            f2 = this.settings.f_73397830 = C_45510667.m_08389758(f, 1.0F, 6000.0F);
            break;
         case 140:
            f2 = this.settings.f_05278656 = C_45510667.m_08389758(f, 1.0F, 6000.0F);
            break;
         case 141:
            f2 = this.settings.f_44780494 = C_45510667.m_08389758(f, 0.01F, 50.0F);
            break;
         case 142:
            f2 = this.settings.f_16487384 = C_45510667.m_08389758(f, 1.0F, 5000.0F);
            break;
         case 143:
            f2 = this.settings.f_65810298 = C_45510667.m_08389758(f, 1.0F, 5000.0F);
            break;
         case 144:
            f2 = this.settings.f_92016472 = C_45510667.m_08389758(f, 1.0F, 20.0F);
            break;
         case 145:
            f2 = this.settings.f_21563727 = C_45510667.m_08389758(f, 0.0F, 20.0F);
            break;
         case 146:
            f2 = this.settings.f_94141189 = C_45510667.m_08389758(f, 1.0F, 20.0F);
            break;
         case 147:
            f2 = this.settings.f_49922056 = C_45510667.m_08389758(f, 0.0F, 20.0F);
      }

      if (f2 != f && f != 0.0F) {
         ((C_16178213)this.list.getComponent(n)).m_31911570(this.getFormattedValue(n, f2));
      }

      ((C_98399068)this.list.getComponent(n - 132 + 100)).setSliderValue(f2, false);
      if (!this.settings.equals(this.defaultSettings)) {
         this.setSettingsModified(true);
      }
   }

   @Inject(method = "<init>(Lnet/minecraft/unmapped/C_85740840;Ljava/lang/String;)V", at = @At("CTOR_HEAD"), require = 0)
   private void augustus$initFields$0(C_85740840 value, String str, CallbackInfo ci) {
      this.settingsModified = false;
      this.defaultSettings = new C_88672367();
   }
}
