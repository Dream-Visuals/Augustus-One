package net.augustus.events;

import de.florianmichael.dietrichevents2.CancellableEvent;
import net.augustus.events.listeners.PotionParticleListener;
import net.minecraft.unmapped.C_42232651;

public class EventPotionParticle extends CancellableEvent<PotionParticleListener> {
   private C_42232651 entity;
   public static final int ID = 65;

   public static void reset(EventPotionParticle event, C_42232651 entity2) {
      event.reset(entity2);
   }

   public void call(PotionParticleListener listener) {
      listener.onPotionParticle(this);
   }

   private void reset(C_42232651 entity2) {
      this.entity = entity2;
      this.setCancelled(false);
   }

   public C_42232651 getEntity() {
      return this.entity;
   }
}
