package net.augustus.modules.player.crafter;

import net.minecraft.client.gui.screen.game.inventory.CraftingTableScreen;

public interface CraftingStep {
   boolean execute(CraftingInventoryActions var1, CraftingTableScreen var2);
}
