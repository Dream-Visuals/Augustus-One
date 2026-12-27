package net.augustus.modules.modes.noweb;

import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.EventUpdate;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.modules.movement.NoWeb;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89915781;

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
      if (event.getBlock() instanceof C_89915781) {
         C_32594356 blockPos = event.getBlockPos();
         event.setBoundingBox(
            new C_82690114(
               blockPos.m_32364273(),
               blockPos.m_62825721(),
               blockPos.m_23514936(),
               blockPos.m_32364273() + 1,
               blockPos.m_62825721() + 1,
               blockPos.m_23514936() + 1
            )
         );
      }
   }
}
