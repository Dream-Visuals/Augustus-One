package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventNightVision;
import net.augustus.events.listeners.NightVisionListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.StringValue;

public class FullBright extends Module implements NightVisionListener {
   public final StringValue mode = (StringValue)new StringValue(this, "Mode", "NightVision", new String[]{"NightVision", "Gamma"})
      .withChangeListener(() -> this.onModeChanged());
   public final BooleanValue other = (BooleanValue)new BooleanValue(this, "Other", true).withVisibility(() -> this.isOtherNightVisionVisible());
   private float savedGamma = 1.0F;

   public FullBright() {
      super("FullBright", "VolleHelligkeit", new Color(188, 213, 25), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
      this.savedGamma = mc.f_58088711.f_38408446;
      if (this.mode.getSelectedValue().equals("Gamma")) {
         mc.f_58088711.f_38408446 = 10.0F;
      }
   }

   @Override
   public void onDisable() {
      mc.f_58088711.f_38408446 = Math.min(this.savedGamma, 1.0F);
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(22);
   }

   @Override
   public void onNightVision(EventNightVision event) {
      if (!this.mode.getSelectedValue().equals("Gamma")) {
         event.setEnabled(true);
      }
   }

   @Override
   public void onFogNightVision(EventNightVision event) {
      if (!this.other.getValue()) {
         event.setEnabled(true);
      }
   }

   private boolean isOtherNightVisionVisible() {
      return this.mode.getSelectedValue().equals("NightVision");
   }

   private void onModeChanged() {
      if (this.isToggled()) {
         if (this.mode.getSelectedValue().equals("Gamma")) {
            mc.f_58088711.f_38408446 = 10.0F;
         } else if (mc.f_58088711.f_38408446 > 1.0F) {
            mc.f_58088711.f_38408446 = Math.min(this.savedGamma, 1.0F);
         }
      } else if (mc.f_58088711.f_38408446 > 1.0F) {
         mc.f_58088711.f_38408446 = Math.min(this.savedGamma, 1.0F);
      }
   }
}
