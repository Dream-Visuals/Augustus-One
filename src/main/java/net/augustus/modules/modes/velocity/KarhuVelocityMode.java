package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.unmapped.C_32594356;

public class KarhuVelocityMode extends VelocityMode implements UpdateListener {
   private int strafeCounter = 0;

   public KarhuVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "Karhu");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new KarhuVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onPreUpdate() {
      if (this.canApplyVelocity()) {
         if (mc.f_28396371.f_51635995 > 0
            && mc.f_28396371.f_35148123 <= 0.0
            && (
               BlockUtil.hasCollisionBox(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 1.0, mc.f_28396371.f_97691941))
                  || BlockUtil.hasCollisionBox(new C_32594356(mc.f_28396371.f_78826675, mc.f_28396371.f_31030949 - 2.0, mc.f_28396371.f_97691941))
            )) {
            mc.f_28396371.f_35148123 = -10.0;
         }

         if (mc.f_28396371.f_51635995 == 5 && this.strafeCounter++ % 2 == 0) {
            MoveUtil.setSpeed(0.15F);
         }
      }
   }
}
