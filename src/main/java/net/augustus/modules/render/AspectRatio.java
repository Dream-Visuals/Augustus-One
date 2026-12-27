package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventPerspective;
import net.augustus.events.listeners.PerspectiveListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;

public class AspectRatio extends Module implements PerspectiveListener {
   private final DoubleValue aspect = new DoubleValue(this, "Aspect", 1.0, 0.0, 5.0, 2);
   private final BooleanValue hand = new BooleanValue(this, "Hand", true);

   public AspectRatio() {
      super("AspectRatio", "BildschirmVerzerrung", new Color(235, 119, 110), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(48);
   }

   @Override
   public void onPerspective(EventPerspective event) {
      if (!event.isHandPass() || this.hand.getValue()) {
         event.setAspectRatio(event.getAspectRatio() * (float)this.aspect.getValue());
      }
   }
}
