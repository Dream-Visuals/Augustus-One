package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.RenderEntityListener;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.living.LivingEntity;

public class EventRenderEntity extends AbstractEvent<RenderEntityListener> {
   private LivingEntityRenderer renderer;
   private double y;
   private LivingEntity entity;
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

   public LivingEntity getEntity() {
      return this.entity;
   }

   public static void reset(EventRenderEntity event, LivingEntity entity2, LivingEntityRenderer rendererLivingEntity, float f, double d, double d2, double d3) {
      event.reset(entity2, rendererLivingEntity, f, d, d2, d3);
   }

   public void call(RenderEntityListener listener) {
      listener.onRenderEntity(this);
   }

   public LivingEntityRenderer getRenderer() {
      return this.renderer;
   }

   private void reset(LivingEntity entity2, LivingEntityRenderer rendererLivingEntity, float f, double d, double d2, double d3) {
      this.entity = entity2;
      this.partialTicks = f;
      this.renderer = rendererLivingEntity;
      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   public void renderEntityModel(LivingEntity entity2, LivingEntityRenderer rendererLivingEntity, double d, double d2, double d3, boolean flag) {
      if (entity2.isSneaking() && !(entity2 instanceof LocalClientPlayerEntity)) {
         d2 -= 0.125;
      }

      rendererLivingEntity.renderEntityModel(entity2, this.partialTicks, d, d2, d3, flag);
   }

   public double getZ() {
      return this.z;
   }
}
