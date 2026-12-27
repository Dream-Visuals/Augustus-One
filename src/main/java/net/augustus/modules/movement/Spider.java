package net.augustus.modules.movement;

import java.awt.Color;
import java.util.function.BiFunction;
import net.augustus.events.EventMotion;
import net.augustus.events.listeners.MotionListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.modes.spider.BoundingBoxSpiderMode;
import net.augustus.modules.modes.spider.JumpSpiderMode;
import net.augustus.modules.modes.spider.MotionSpiderMode;
import net.augustus.modules.modes.spider.PositionSpiderMode;
import net.augustus.modules.modes.spider.VerusSpiderMode;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.ModeSetting;

public class Spider extends Module implements TickListener, MotionListener {
   public final ModeSetting mode;
   public final DoubleValue timer;

   public Spider() {
      super("Spider", "Spinne", new Color(168, 127, 50), Categorys.MOVEMENT);
      BiFunction[] biFunctions = new BiFunction[]{
         MotionSpiderMode.factory(), JumpSpiderMode.factory(), PositionSpiderMode.factory(), VerusSpiderMode.factory(), BoundingBoxSpiderMode.factory()
      };
      this.mode = new ModeSetting(this, "Mode", "Jump", biFunctions);
      this.timer = new DoubleValue(this, "Timer", 1.0, 0.1, 2.0, 2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      mc.getTimer().f_18308006 = 1.0F;
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(18);
   }

   @Override
   public void onPreMotion(EventMotion event) {
      if (this.canClimbWall()) {
         mc.getTimer().f_18308006 = (float)Math.max(0.1, this.timer.getValue());
      } else {
         mc.getTimer().f_18308006 = 1.0F;
      }
   }

   @Override
   public void onTick() {
      this.setSuffix(this.mode.getSelectedValue());
   }

   private boolean canClimbWall() {
      return mc.f_28396371 != null && mc.f_28396371.f_76585361 && !mc.f_28396371.m_05676876() && !mc.f_28396371.m_26067036() && !mc.f_28396371.m_16897760();
   }
}
