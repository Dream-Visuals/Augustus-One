package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.MoveUtil;
import net.augustus.utils.world.BlockUtil;
import net.minecraft.util.math.BlockPos;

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
         if (mc.player.damagedTimer > 0
            && mc.player.velocityY <= 0.0
            && (
               BlockUtil.hasCollisionBox(new BlockPos(mc.player.x, mc.player.y - 1.0, mc.player.z))
                  || BlockUtil.hasCollisionBox(new BlockPos(mc.player.x, mc.player.y - 2.0, mc.player.z))
            )) {
            mc.player.velocityY = -10.0;
         }

         if (mc.player.damagedTimer == 5 && this.strafeCounter++ % 2 == 0) {
            MoveUtil.setSpeed(0.15F);
         }
      }
   }
}
