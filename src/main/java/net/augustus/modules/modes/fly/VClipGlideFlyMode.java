package net.augustus.modules.modes.fly;

import net.augustus.events.EventMotion;
import net.augustus.events.EventMoveEntity;
import net.augustus.modules.movement.Fly;
import net.augustus.utils.MoveUtil;
import net.minecraft.unmapped.C_57778754;

public class VClipGlideFlyMode extends FlyMode {
   public VClipGlideFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      if (mc.f_28396371.f_47825615) {
         mc.f_28396371.m_70517412(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 + 10.0, mc.f_28396371.f_97691941);
      }
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.f_28396371.f_92990329.f_81168741 == 0.0F && mc.f_28396371.f_92990329.f_54482307 == 0.0F) {
         mc.f_28396371.f_35148123 *= 0.0;
         mc.f_28396371.f_24826402 *= 0.0;
         mc.f_28396371.f_21201587 *= 0.0;
      } else {
         C_57778754 thePlayer = mc.f_28396371;
         if (mc.f_28396371.f_41909716 % 40 > 30) {
            if (mc.f_28396371.f_41909716 % 40 == 35) {
               if (mc.f_28396371.f_41909716 % 80 == 70) {
                  mc.f_28396371.f_35148123 *= 0.5;
               } else {
                  mc.f_28396371.f_35148123 *= 0.2;
               }
            }
         } else {
            if (thePlayer.f_41909716 % 4 == 0) {
               mc.f_28396371.f_35148123 = 0.0;
            }

            mc.f_28396371.f_35148123 *= 0.5;
            double d = Math.sqrt(mc.f_28396371.f_24826402 * mc.f_28396371.f_24826402 + mc.f_28396371.f_21201587 * mc.f_28396371.f_21201587);
            if (d < 0.4 && d > 0.0 && mc.f_28396371.f_92990329.f_81168741 != 0.0F) {
               MoveUtil.addMotion(0.0199 + Math.random() * 0.01, false);
            }
         }
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }
}
