package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.EventItemPos;
import net.augustus.events.listeners.ItemPosListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.minecraft.item.ItemStack;
import net.minecraft.item.NetworkSyncedItem;

public class CustomItemPos extends Module implements ItemPosListener {
   public final DoubleValue x = new DoubleValue(this, "X", 0.13, -1.0, 1.0, 2);
   public final DoubleValue y = new DoubleValue(this, "Y", 0.13, -1.0, 1.0, 2);
   public final DoubleValue z = new DoubleValue(this, "Z", 0.04, -1.0, 1.0, 2);
   public final DoubleValue blockX = new DoubleValue(this, "BlockX", -0.27, -1.0, 1.0, 2);
   public final DoubleValue blockY = new DoubleValue(this, "BlockY", -0.04, -1.0, 1.0, 2);
   public final DoubleValue blockZ = new DoubleValue(this, "BlockZ", 0.0, -1.0, 1.0, 2);
   public final DoubleValue scale = new DoubleValue(this, "Scale", 0.2, 0.0, 2.0, 2);
   public final BooleanValue leftHand = new BooleanValue(this, "LeftHand", false);

   public CustomItemPos() {
      super("CustomItemPos", "KundenspeziefischeObjektPos", new Color(42, 145, 95), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(13);
   }

   @Override
   public void onItemPos(EventItemPos event) {
      ItemStack currentItem = mc.player.inventory.getSelectedItem();
      if (currentItem == null || !(currentItem.getItem() instanceof NetworkSyncedItem)) {
         event.setPosX(this.x.getValue());
         event.setPosY(this.y.getValue());
         event.setPosZ(this.z.getValue());
         event.setBlockX(this.blockX.getValue());
         event.setBlockY(this.blockY.getValue());
         event.setBlockZ(this.blockZ.getValue());
         event.setScale(this.scale.getValue());
      }
   }
}
