package net.augustus.modules.modes.jesus;

import net.augustus.events.EventLiquidJump;
import net.augustus.events.EventSwim;
import net.augustus.events.listeners.LiquidJumpListener;
import net.augustus.events.listeners.SwimListener;
import net.augustus.modules.movement.Jesus;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_94584382;

public class Swim113JesusMode extends AbstractJesusMode implements SwimListener, LiquidJumpListener {
   public Swim113JesusMode(Jesus jesus, SettingGroup doubleValue) {
      super(jesus, doubleValue, "1.13");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(38);
      this.toggleEventSubscription(67);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onSwim(EventSwim event) {
      if (this.shouldApplyJesus()) {
         event.cancel();
         boolean flag = mc.f_28396371.f_35148123 <= 0.0;
         double posY = mc.f_28396371.f_31030949;
         float f = mc.f_28396371.m_27780286() ? 0.9F : 0.8F;
         float f2 = 0.02F;
         float depthStriderModifier = C_47465897.m_04992863(mc.f_28396371);
         if (depthStriderModifier > 3.0F) {
            depthStriderModifier = 3.0F;
         }

         if (!mc.f_28396371.f_47825615) {
            depthStriderModifier *= 0.5F;
         }

         if (depthStriderModifier > 0.0F) {
            f += (0.54600006F - f) * depthStriderModifier / 3.0F;
            f2 += (mc.f_28396371.m_77759738() - f2) * depthStriderModifier / 3.0F;
         }

         this.applyRelativeMovement(f2, new C_94584382(event.getStrafe(), 0.0, event.getForward()));
         mc.f_28396371.m_15512507(mc.f_28396371.f_24826402, mc.f_28396371.f_35148123, mc.f_28396371.f_21201587);
         C_94584382 vec2 = new C_94584382(mc.f_28396371.f_24826402, mc.f_28396371.f_35148123, mc.f_28396371.f_21201587);
         if (mc.f_28396371.f_76585361 && mc.f_28396371.m_05676876()) {
            vec2 = new C_94584382(vec2.f_96140729, 0.2, vec2.f_88390642);
         }

         mc.f_28396371.f_24826402 = vec2.f_96140729 * f;
         mc.f_28396371.f_35148123 = vec2.f_95060918 * 0.8F;
         mc.f_28396371.f_21201587 = vec2.f_88390642 * f;
         C_94584382 vec3 = new C_94584382(mc.f_28396371.f_24826402, mc.f_28396371.f_35148123, mc.f_28396371.f_21201587);
         C_94584382 vec4 = this.applyFluidFallingMovement(0.08F, flag, vec3);
         mc.f_28396371.f_24826402 = vec4.f_96140729;
         mc.f_28396371.f_35148123 = vec4.f_95060918;
         mc.f_28396371.f_21201587 = vec4.f_88390642;
         if (mc.f_28396371.f_76585361
            && mc.f_28396371.m_96655813(mc.f_28396371.f_24826402, mc.f_28396371.f_35148123 + 0.6F - mc.f_28396371.f_31030949 + posY, mc.f_28396371.f_21201587)) {
            mc.f_28396371.f_35148123 = 0.3F;
         }
      }
   }

   public void applyRelativeMovement(float f, C_94584382 vec) {
      C_94584382 inputVector = getInputVector(vec, f, mc.f_28396371.f_80130373);
      mc.f_28396371.f_24826402 = mc.f_28396371.f_24826402 + inputVector.f_96140729;
      mc.f_28396371.f_35148123 = mc.f_28396371.f_35148123 + inputVector.f_95060918;
      mc.f_28396371.f_21201587 = mc.f_28396371.f_21201587 + inputVector.f_88390642;
   }

   private static C_94584382 getInputVector(C_94584382 vec, float f, float f2) {
      double d = vec.lengthSquared();
      if (d < 1.0E-7) {
         return new C_94584382(0.0, 0.0, 0.0);
      } else {
         C_94584382 vec2 = (d > 1.0 ? vec.m_46481716() : vec).scale(f);
         float f3 = C_45510667.m_61414107(f2 * (float) (Math.PI / 180.0));
         float f4 = C_45510667.m_64246150(f2 * (float) (Math.PI / 180.0));
         return new C_94584382(vec2.f_96140729 * f4 - vec2.f_88390642 * f3, vec2.f_95060918, vec2.f_88390642 * f4 + vec2.f_96140729 * f3);
      }
   }

   public C_94584382 applyFluidFallingMovement(double d, boolean flag, C_94584382 vec) {
      if (mc.f_28396371.m_27780286()) {
         return vec;
      } else {
         double d2;
         if (flag && Math.abs(vec.f_95060918 - 0.005) >= 0.003 && Math.abs(vec.f_95060918 - d / 16.0) < 0.003) {
            d2 = -0.003;
         } else {
            d2 = vec.f_95060918 - d / 16.0;
         }

         return new C_94584382(vec.f_96140729, d2, vec.f_88390642);
      }
   }

   @Override
   public void onLiquidJump(EventLiquidJump event) {
      event.setWaterMotionY(0.04F);
   }
}
