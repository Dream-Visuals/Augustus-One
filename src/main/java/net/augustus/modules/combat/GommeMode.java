package net.augustus.modules.combat;

import java.awt.Color;
import java.util.ArrayList;
import net.augustus.events.EventAttackEntity;
import net.augustus.events.listeners.AttackEntityListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.TuplePair;
import net.augustus.utils.player.InventoryUtil;
import net.augustus.utils.player.SilentSlotManager;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64104387;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_88708284;

public class GommeMode extends Module implements AttackEntityListener, SilentSlotListener {
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private C_42232651 lastAttackedEntity = null;

   public GommeMode() {
      super("GommeMode", "GommeModus", new Color(167, 85, 250), Categorys.COMBAT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(1);
      this.toggleEventSubscription(34);
   }

   @Override
   public void onAttackEntity(EventAttackEntity event) {
      this.lastAttackedEntity = event.getTarget();
   }

   @Override
   public void onPostSilentSlot() {
      if (this.lastAttackedEntity != null && this.lastAttackedEntity instanceof C_74425583) {
         if (((C_74425583)this.lastAttackedEntity).f_51635995 < 6) {
            this.lastAttackedEntity = null;
         } else {
            C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
            if ((currentEquippedItem == null || currentEquippedItem.m_23235460() instanceof C_64104387 || !mc.f_28396371.m_14571956())
               && !mc.f_17639899.f_02920086) {
               ArrayList sortedWeapons = InventoryUtil.getSortedWeapons(mc.f_28396371.f_67740326, 36);
               if (!sortedWeapons.isEmpty()) {
                  TuplePair tuplePair = (TuplePair)sortedWeapons.get(0);
                  if ((Integer)tuplePair.getSecond() - 36 != mc.f_28396371.f_29439708.f_13682807) {
                     SilentSlotManager.requestSlot(this, 8, (Integer)tuplePair.getSecond() - 36, this.silentSlotSwitching.getValue());
                  }
               }
            }
         }
      }
   }
}
