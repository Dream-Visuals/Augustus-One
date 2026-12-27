package net.augustus.modules.movement;

import java.awt.Color;
import java.util.OptionalInt;
import net.augustus.events.EventClick;
import net.augustus.events.listeners.ClickListener;
import net.augustus.events.listeners.SilentSlotListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.utils.player.ContainerSlotQuery;
import net.minecraft.unmapped.C_97448347;

public class BowBoost extends Module implements TickListener, SilentSlotListener, ClickListener {
   public BowBoost() {
      super("BowBoost", "BogenBeschleunigung", new Color(200, 217, 227), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEarlyTick() {
   }

   @Override
   public void onPostSilentSlot() {
   }

   @Override
   public void onClick(EventClick event) {
   }

   private int findBowSlot() {
      ContainerSlotQuery containerSlotQuery = ContainerSlotQuery.of(mc.f_28396371.f_67740326);
      containerSlotQuery = containerSlotQuery.fromSlot(36);
      OptionalInt optionalInt = containerSlotQuery.filterItemExact(C_97448347.f_09748618).findFirstSlotIndex();
      return optionalInt.isPresent() ? optionalInt.getAsInt() : -1;
   }

   public boolean hasArrows() {
      return ContainerSlotQuery.of(mc.f_28396371.f_67740326).hasAnyOfItem(C_97448347.f_33874951);
   }
}
