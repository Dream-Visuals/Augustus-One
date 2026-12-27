package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.RenderListener;
import net.minecraft.unmapped.C_43718703;

public class EventRender extends AbstractEvent<RenderListener> {
   private float partialTicks;
   public static final int ID = 32;
   private RenderPassType passType;
   private C_43718703 scaledResolution;

   private void reset(float f, C_43718703 sr, RenderPassType renderPassType) {
      this.partialTicks = f;
      this.passType = renderPassType;
      this.scaledResolution = sr;
   }

   public static void reset(EventRender event, float f, C_43718703 sr, RenderPassType renderPassType) {
      event.reset(f, sr, renderPassType);
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public void call(RenderListener listener) {
      switch (this.passType) {
         case RENDER3D:
            listener.onRender3D(this.partialTicks);
            break;
         case RENDER2D_PRE:
            C_43718703 scaledResolution2 = this.scaledResolution;
            listener.onRender2DPre(this.partialTicks, scaledResolution2);
            break;
         case RENDER2D_POST:
            C_43718703 scaledResolution3 = this.scaledResolution;
            listener.onRender2DPost(this.partialTicks, scaledResolution3);
      }
   }
}
