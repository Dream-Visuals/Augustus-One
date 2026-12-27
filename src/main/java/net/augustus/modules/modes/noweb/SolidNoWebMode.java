package net.augustus.modules.modes.noweb;

import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventUpdate;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.modules.movement.NoWeb;
import net.augustus.settings.SettingGroup;
import net.minecraft.block.CobwebBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class SolidNoWebMode extends AbstractNoWebMode implements BlockBoundingBoxListener {
   public SolidNoWebMode(NoWeb noWeb, SettingGroup doubleValue) {
      super(noWeb, doubleValue, "Solid");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription(3);
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate(EventUpdate event) {
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (event.getBlock() instanceof CobwebBlock) {
         BlockPos blockPos = event.getBlockPos();
         event.setBoundingBox(new Box(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos.getX() + 1, blockPos.getY() + 1, blockPos.getZ() + 1));
      }
   }
}
