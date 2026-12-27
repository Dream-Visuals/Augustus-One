package net.augustus.modules.modes.velocity;

import java.util.function.BiFunction;
import net.augustus.events.EventBlockBoundingBox;
import net.augustus.events.listeners.BlockBoundingBoxListener;
import net.augustus.modules.combat.Velocity;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.RangeSetting;
import net.augustus.settings.SettingGroup;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_82690114;

public class BoundingBoxVelocityMode extends VelocityMode implements BlockBoundingBoxListener {
   private final RangeSetting endBoundingBoxHurtTime;
   private final DoubleValue boundingBoxHeight;

   public BoundingBoxVelocityMode(Velocity velocity, SettingGroup doubleValue) {
      super(velocity, doubleValue, "BoundingBox");
      RangeSetting rangeSetting = new RangeSetting(
         this.parentModule, "EndBoundingBoxHurtTime", "StartBoundingBoxHurtTime", 0.0, 10.0, 0.0, 10.0, 0, this.modeSetting
      );
      String str = "StartHurtTime";
      this.endBoundingBoxHurtTime = rangeSetting.withBoundNames("EndHurtTime", str).withMaxFirst().visibleWhen(() -> this.isSelected());
      this.boundingBoxHeight = new DoubleValue(this.parentModule, "BoundingBoxHeight", 1.0, 0.0, 1.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(3);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new BoundingBoxVelocityMode((Velocity)obj, (SettingGroup)obj2);
   }

   @Override
   public void onBlockBoundingBox(EventBlockBoundingBox event) {
      if (this.canApplyVelocity()
         && mc.f_28396371 != null
         && !(mc.f_28396371.f_51635995 > this.endBoundingBoxHurtTime.getMaxValue())
         && !(mc.f_28396371.f_51635995 < this.endBoundingBoxHurtTime.getMinValue() + 1.0)
         && event.getBlock() instanceof C_63816781) {
         C_32594356 blockPos = event.getBlockPos();
         if (blockPos.m_62825721() == (int)mc.f_28396371.f_31030949 + 1) {
            C_82690114 box = new C_82690114(
               blockPos.m_32364273(),
               blockPos.m_62825721(),
               blockPos.m_23514936(),
               blockPos.m_32364273() + 1,
               blockPos.m_62825721() + this.boundingBoxHeight.getValue(),
               blockPos.m_23514936() + 1
            );
            event.setBoundingBox(box);
         }
      }
   }
}
