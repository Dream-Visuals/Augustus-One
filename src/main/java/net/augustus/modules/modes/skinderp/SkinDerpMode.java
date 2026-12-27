package net.augustus.modules.modes.skinderp;

import net.augustus.modules.fun.SkinDerp;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_88812351;

public abstract class SkinDerpMode extends AbstractSubMode {
   public SkinDerpMode(SkinDerp skinDerp, SettingGroup doubleValue, String str) {
      super(skinDerp, doubleValue, str);
   }

   public boolean isPartEnabled(C_88812351 enumPlayerModelParts) {
      switch (enumPlayerModelParts) {
         case f_22798232:
            return ((SkinDerp)this.parentModule).getBlinkCape().getValue();
         case f_02891954:
            return ((SkinDerp)this.parentModule).getBlinkJacket().getValue();
         case f_02177208:
            return ((SkinDerp)this.parentModule).getBlinkLeftSleeve().getValue();
         case f_08744226:
            return ((SkinDerp)this.parentModule).getBlinkRightSleeve().getValue();
         case f_13646127:
            return ((SkinDerp)this.parentModule).getBlinkLeftPants().getValue();
         case f_62305292:
            return ((SkinDerp)this.parentModule).getBlinkRightPants().getValue();
         case f_90857227:
            return ((SkinDerp)this.parentModule).getBlinkHat().getValue();
         default:
            return false;
      }
   }

   public void setModelPartEnabled(C_88812351 enumPlayerModelParts, boolean flag) {
      if (mc.f_58088711 != null) {
         mc.f_58088711.m_65571846(enumPlayerModelParts, flag);
      }
   }

   public C_88812351[] getModelParts() {
      return new C_88812351[]{
         C_88812351.f_22798232,
         C_88812351.f_02891954,
         C_88812351.f_02177208,
         C_88812351.f_08744226,
         C_88812351.f_13646127,
         C_88812351.f_62305292,
         C_88812351.f_90857227
      };
   }

   public void enableAllParts() {
      for (C_88812351 enumPlayerModelParts : this.getModelParts()) {
         this.setModelPartEnabled(enumPlayerModelParts, true);
      }
   }

   public double getDelayMs() {
      return ((SkinDerp)this.parentModule).getDelay().getValue();
   }
}
