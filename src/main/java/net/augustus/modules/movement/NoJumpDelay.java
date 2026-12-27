package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;

public class NoJumpDelay extends Module implements UpdateListener {
   private final BooleanValue whileScaffold = new BooleanValue(this, "WhileScaffold", true);
   private final DoubleValue chance = new DoubleValue(this, "Chance", 100.0, 0.0, 100.0, 0);

   public NoJumpDelay() {
      super("NoJumpDelay", "KeineSprungVerzögerung", new Color(235, 64, 52), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(43);
   }

   @Override
   public void onPreUpdate() {
      if ((!ClientManagers.moduleManager.scaffold.isToggled() || this.whileScaffold.getValue()) && Math.random() <= this.chance.getValue() / 100.0) {
         mc.f_28396371.setJumpTicks(0);
      }
   }
}
