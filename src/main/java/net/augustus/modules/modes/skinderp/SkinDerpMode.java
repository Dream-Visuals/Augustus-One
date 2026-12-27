package net.augustus.modules.modes.skinderp;

import net.augustus.modules.fun.SkinDerp;
import net.augustus.modules.modes.AbstractSubMode;
import net.augustus.settings.SettingGroup;
import net.minecraft.client.render.model.PlayerModelPart;

public abstract class SkinDerpMode extends AbstractSubMode {
   public SkinDerpMode(SkinDerp skinDerp, SettingGroup doubleValue, String str) {
      super(skinDerp, doubleValue, str);
   }

   public boolean isPartEnabled(PlayerModelPart enumPlayerModelParts) {
      switch (enumPlayerModelParts) {
         case CAPE:
            return ((SkinDerp)this.parentModule).getBlinkCape().getValue();
         case JACKET:
            return ((SkinDerp)this.parentModule).getBlinkJacket().getValue();
         case LEFT_SLEEVE:
            return ((SkinDerp)this.parentModule).getBlinkLeftSleeve().getValue();
         case RIGHT_SLEEVE:
            return ((SkinDerp)this.parentModule).getBlinkRightSleeve().getValue();
         case LEFT_PANTS_LEG:
            return ((SkinDerp)this.parentModule).getBlinkLeftPants().getValue();
         case RIGHT_PANTS_LEG:
            return ((SkinDerp)this.parentModule).getBlinkRightPants().getValue();
         case HAT:
            return ((SkinDerp)this.parentModule).getBlinkHat().getValue();
         default:
            return false;
      }
   }

   public void setModelPartEnabled(PlayerModelPart enumPlayerModelParts, boolean flag) {
      if (mc.options != null) {
         mc.options.setPlayerModelPart(enumPlayerModelParts, flag);
      }
   }

   public PlayerModelPart[] getModelParts() {
      return new PlayerModelPart[]{
         PlayerModelPart.CAPE,
         PlayerModelPart.JACKET,
         PlayerModelPart.LEFT_SLEEVE,
         PlayerModelPart.RIGHT_SLEEVE,
         PlayerModelPart.LEFT_PANTS_LEG,
         PlayerModelPart.RIGHT_PANTS_LEG,
         PlayerModelPart.HAT
      };
   }

   public void enableAllParts() {
      for (PlayerModelPart enumPlayerModelParts : this.getModelParts()) {
         this.setModelPartEnabled(enumPlayerModelParts, true);
      }
   }

   public double getDelayMs() {
      return ((SkinDerp)this.parentModule).getDelay().getValue();
   }
}
