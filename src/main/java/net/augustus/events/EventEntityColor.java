package net.augustus.events;

import de.florianmichael.dietrichevents2.AbstractEvent;
import net.augustus.events.listeners.EntityColorListener;
import net.augustus.utils.render.ColorUtil;
import net.minecraft.entity.living.LivingEntity;

public class EventEntityColor extends AbstractEvent<EntityColorListener> {
   public static final int ID = 10;
   private float red;
   private float alpha;
   private boolean overrideColor = false;
   private float blue;
   private LivingEntity entity;
   private float green;

   public void setGreen(float f) {
      this.green = f;
   }

   public float getAlpha() {
      return this.alpha;
   }

   public void setBlue(float f) {
      this.blue = f;
   }

   public float getBlue() {
      return this.blue;
   }

   private void reset(LivingEntity entity2, float f, float f2, float f3, float f4) {
      this.red = f;
      this.green = f2;
      this.blue = f3;
      this.alpha = f4;
      this.entity = entity2;
      this.overrideColor = false;
   }

   public float getGreen() {
      return this.green;
   }

   public void setEntity(LivingEntity entity2) {
      this.entity = entity2;
   }

   public void setRed(float f) {
      this.red = f;
   }

   public void call(EntityColorListener listener) {
      listener.onEntityColor(this);
   }

   public float getRed() {
      return this.red;
   }

   public LivingEntity getEntity() {
      return this.entity;
   }

   public boolean isOverrideColor() {
      return this.overrideColor;
   }

   public void setOverrideColor(boolean flag) {
      this.overrideColor = flag;
   }

   public void setAlpha(float f) {
      this.alpha = f;
   }

   public static void reset(EventEntityColor event, LivingEntity entity2, float f, float f2, float f3, float f4) {
      event.reset(entity2, f, f2, f3, f4);
   }

   public void setColor(int color) {
      this.red = ColorUtil.getRedFloat(color);
      this.green = ColorUtil.getGreenFloat(color);
      this.blue = ColorUtil.getBlueFloat(color);
      this.alpha = ColorUtil.getAlphaFloat(color);
   }
}
