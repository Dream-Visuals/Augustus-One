package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.StringValue;

public class NoBob extends Module implements UpdateListener {
   public final StringValue mode = new StringValue(this, "Mode", "Normal", new String[]{"Normal", "NoScreenBobbing"});

   public NoBob() {
      super("NoBob", "KeinBob", new Color(121, 232, 163), Categorys.RENDER);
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
   public void onPostUpdate() {
      if (this.mode.getSelectedValue().equals("Normal")) {
         mc.f_28396371.f_37851489 = 0.0F;
      }
   }
}
