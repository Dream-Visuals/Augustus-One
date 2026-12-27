package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.RangeSetting;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.unmapped.C_72377497;
import net.minecraft.unmapped.C_85740840;

public class AutoRespawn extends Module implements TickListener {
   private final TimeHelper deathScreenTimer = new TimeHelper();
   private final TimeHelper respawnCooldownTimer = new TimeHelper();
   public final RangeSetting delay = new RangeSetting(this, "Delay", 1000.0, 2000.0, 0.0, 5000.0, 0);

   public AutoRespawn() {
      super("AutoRespawn", "AutomatischerRespawn", new Color(82, 222, 124), Categorys.PLAYER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      if (mc.f_70816363 instanceof C_72377497) {
         if (mc.f_28396371.f_42219270
            && this.deathScreenTimer.reached((long)DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue()))
            && this.respawnCooldownTimer.reached(10000L)) {
            mc.f_28396371.m_74340941();
            C_85740840 screen = (C_85740840)null;
            mc.m_52715402(screen);
            this.deathScreenTimer.reset();
            this.respawnCooldownTimer.reset();
         }
      } else {
         this.deathScreenTimer.reset();
      }
   }
}
