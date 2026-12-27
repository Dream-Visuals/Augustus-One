package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.minecraft.unmapped.C_94584382;

public class CustomCamera extends Module implements OrientCameraListener, TickListener {
   public final DoubleValue customHeight = new DoubleValue(this, "CustomHeight", 0.0, -5.0, 10.0, 2);
   public final DoubleValue customHeightF5 = new DoubleValue(this, "CustomHeightF5", 0.0, -5.0, 10.0, 2);
   public final DoubleValue customX = new DoubleValue(this, "CustomX", 0.0, -5.0, 5.0, 2);
   public final DoubleValue customXF5 = new DoubleValue(this, "CustomXF5", 0.0, -5.0, 5.0, 2);
   public final DoubleValue customZ = new DoubleValue(this, "CustomZ", 0.0, -5.0, 5.0, 2);
   public final DoubleValue customZF5 = new DoubleValue(this, "CustomZF5", 0.0, -5.0, 5.0, 2);
   public final DoubleValue customThirdPersonDistance = new DoubleValue(this, "CustomThirdPersonDistance", 4.0, 0.0, 30.0, 1);

   public CustomCamera() {
      super("CustomCamera", "EinstellbareKamera", new Color(105, 66, 245), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (mc.f_19113424 != null) {
         mc.f_19113424.f_87636299 = 4.0F;
      }
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(24, 11);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      mc.f_19113424.f_87636299 = (float)this.customThirdPersonDistance.getValue();
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      if (mc.f_58088711.f_33865429 == 1) {
         event.setEyeHeight((float)(event.getEyeHeight() + this.customHeightF5.getValue()));
         event.setOffset(new C_94584382(this.customXF5.getValue(), 0.0, this.customZF5.getValue()));
      } else if (mc.f_58088711.f_33865429 == 0) {
         event.setEyeHeight((float)(event.getEyeHeight() + this.customHeight.getValue()));
         event.setOffset(new C_94584382(this.customX.getValue(), 0.0, this.customZ.getValue()));
      }
   }
}
