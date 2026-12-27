package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.PrimedTntEntity;
import net.minecraft.item.SwordItem;

public class TntBlock extends Module implements ClickListener {
   private final DoubleValue minDamageToBlock = new DoubleValue(this, "MinDamageToBlock", 0.0, 0.0, 20.0, 0);

   public TntBlock() {
      super("TntBlock", "TntBlockierung", new Color(252, 147, 91), Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(7);
   }

   @Override
   public void onClick(EventClick event) {
      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (entity instanceof PrimedTntEntity
            && entity.distanceTo(mc.player) < 8.2
            && mc.player.getDisplayItemInHand() != null
            && mc.player.getDisplayItemInHand().getItem() instanceof SwordItem) {
            PrimedTntEntity entityTNTPrimed = (PrimedTntEntity)entity;
            double d = Augustus.getInstance().getModuleManager().tntESP.calculateExplosionDamage(entityTNTPrimed);
            if (entityTNTPrimed.fuseTimer < 4 && d >= this.minDamageToBlock.getValue()) {
               event.setRightMouseDown(true);
               break;
            }
         }
      }
   }
}
