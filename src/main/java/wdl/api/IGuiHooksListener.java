package wdl.api;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.util.math.BlockPos;

public interface IGuiHooksListener extends IWDLMod {
   boolean onEntityGuiClosed(ClientWorld var1, Entity var2, InventoryMenu var3);

   boolean onBlockGuiClosed(ClientWorld var1, BlockPos var2, InventoryMenu var3);
}
