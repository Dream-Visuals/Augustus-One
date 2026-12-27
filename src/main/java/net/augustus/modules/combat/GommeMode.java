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
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;

public class GommeMode extends Module implements AttackEntityListener, SilentSlotListener {
   private final BooleanValue silentSlotSwitching = new BooleanValue(this, "SilentSlotSwitching", true);
   private Entity lastAttackedEntity = null;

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
      if (this.lastAttackedEntity != null && this.lastAttackedEntity instanceof LivingEntity) {
         if (((LivingEntity)this.lastAttackedEntity).damagedTimer < 6) {
            this.lastAttackedEntity = null;
         } else {
            ItemStack currentEquippedItem = mc.player.getItemInHand();
            if ((currentEquippedItem == null || currentEquippedItem.getItem() instanceof SwordItem || !mc.player.hasItemInUse())
               && !mc.interactionManager.isMiningBlock) {
               ArrayList sortedWeapons = InventoryUtil.getSortedWeapons(mc.player.playerMenu, 36);
               if (!sortedWeapons.isEmpty()) {
                  TuplePair tuplePair = (TuplePair)sortedWeapons.get(0);
                  if ((Integer)tuplePair.getSecond() - 36 != mc.player.inventory.selectedSlot) {
                     SilentSlotManager.requestSlot(this, 8, (Integer)tuplePair.getSecond() - 36, this.silentSlotSwitching.getValue());
                  }
               }
            }
         }
      }
   }
}
