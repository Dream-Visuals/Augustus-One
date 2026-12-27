package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;

public class Child extends Module implements OrientCameraListener {
   public final BooleanValue editEyeHeight = new BooleanValue(this, "EditEyeHeight", true);
   public final BooleanValue removeCapes = new BooleanValue(this, "RemoveCapes", true);

   public Child() {
      super("Child", "Kind", new Color(52, 217, 148), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(24, 3);
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (this.editEyeHeight.getValue()) {
         event.setEyeHeight(0.85F);
      }
   }
}
