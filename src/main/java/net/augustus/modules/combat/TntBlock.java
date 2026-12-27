package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.DoubleValue;
import net.minecraft.unmapped.C_09140510;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64104387;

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
      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         if (entity instanceof C_09140510
            && entity.m_22973163(mc.f_28396371) < 8.2
            && mc.f_28396371.m_68650840() != null
            && mc.f_28396371.m_68650840().m_23235460() instanceof C_64104387) {
            C_09140510 entityTNTPrimed = (C_09140510)entity;
            double d = Augustus.getInstance().getModuleManager().tntESP.calculateExplosionDamage(entityTNTPrimed);
            if (entityTNTPrimed.f_25392235 < 4 && d >= this.minDamageToBlock.getValue()) {
               event.setRightMouseDown(true);
               break;
            }
         }
      }
   }
}
