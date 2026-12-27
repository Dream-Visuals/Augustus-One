package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.RenderEntityListener;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;

public class EventRenderEntity extends AbstractEvent<RenderEntityListener> {
   private C_71252617 renderer;
   private double y;
   private C_74425583 entity;
   private float partialTicks;
   public static final int ID = 31;
   private double x;
   private double z;

   public double getY() {
      return this.y;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public double getX() {
      return this.x;
   }

   public C_74425583 getEntity() {
      return this.entity;
   }

   public static void reset(EventRenderEntity event, C_74425583 entity2, C_71252617 rendererLivingEntity, float f, double d, double d2, double d3) {
      event.reset(entity2, rendererLivingEntity, f, d, d2, d3);
   }

   public void call(RenderEntityListener listener) {
      listener.onRenderEntity(this);
   }

   public C_71252617 getRenderer() {
      return this.renderer;
   }

   private void reset(C_74425583 entity2, C_71252617 rendererLivingEntity, float f, double d, double d2, double d3) {
      this.entity = entity2;
      this.partialTicks = f;
      this.renderer = rendererLivingEntity;
      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   public void renderEntityModel(C_74425583 entity2, C_71252617 rendererLivingEntity, double d, double d2, double d3, boolean flag) {
      if (entity2.m_40164672() && !(entity2 instanceof C_57778754)) {
         d2 -= 0.125;
      }

      rendererLivingEntity.renderEntityModel(entity2, this.partialTicks, d, d2, d3, flag);
   }

   public double getZ() {
      return this.z;
   }
}
