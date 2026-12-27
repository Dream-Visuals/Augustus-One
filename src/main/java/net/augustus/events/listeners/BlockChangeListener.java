package net.augustus.events.listeners;

import net.augustus.events.EventBlockChange;
import net.augustus.events.EventManager;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;

public interface BlockChangeListener {
   static void onBlockChange(int n, int n2, int n3, C_15815210 state, C_32594356 pos) {
      EventManager.getEventBus().post(55, new EventBlockChange(n, n2, n3, state, pos));
   }

   void onBlockChange(EventBlockChange eventBlockChange);
}
