package net.augustus.modules.player;

import java.awt.Color;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.RangeSetting;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DefaultRandomGenerator;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.game.DeathScreen;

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
      if (mc.screen instanceof DeathScreen) {
         if (mc.player.removed
            && this.deathScreenTimer.reached(DefaultRandomGenerator.instance.nextInt(this.delay.getMinValue(), this.delay.getMaxValue()))
            && this.respawnCooldownTimer.reached(10000L)) {
            mc.player.respawn();
            Screen screen = (Screen)null;
            mc.openScreen(screen);
            this.deathScreenTimer.reset();
            this.respawnCooldownTimer.reset();
         }
      } else {
         this.deathScreenTimer.reset();
      }
   }
}
