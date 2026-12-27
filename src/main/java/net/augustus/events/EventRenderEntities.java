package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.RenderEntitiesListener;
import net.minecraft.unmapped.C_93187338;

public class EventRenderEntities extends AbstractEvent<RenderEntitiesListener> {
   private double viewerPosY;
   private boolean shadersEnabled;
   private double viewerPosZ;
   private C_93187338 camera;
   private double viewerPosX;
   public static final int ID = 57;
   private float partialTicks;

   public boolean isShadersEnabled() {
      return this.shadersEnabled;
   }

   public double getViewerPosY() {
      return this.viewerPosY;
   }

   public C_93187338 getCamera() {
      return this.camera;
   }

   public void reset(C_93187338 camera2, double d, double d2, double d3, float f, boolean flag) {
      this.camera = camera2;
      this.viewerPosX = d;
      this.viewerPosY = d2;
      this.viewerPosZ = d3;
      this.partialTicks = f;
      this.shadersEnabled = flag;
   }

   public double getViewerPosZ() {
      return this.viewerPosZ;
   }

   public void call(RenderEntitiesListener listener) {
      listener.onRenderEntities(this);
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public double getViewerPosX() {
      return this.viewerPosX;
   }
}
