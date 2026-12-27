package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RangeSetting;
import net.minecraft.entity.Entity;

public class TargetArea extends Module {
   private final RangeSetting x = (RangeSetting)new RangeSetting(this, "x", -1000.0, 1000.0, -1000.0, 1000.0, 0).markVisualOnly();
   private final RangeSetting y = (RangeSetting)new RangeSetting(this, "y", 0.0, 255.0, 0.0, 255.0, 0).markVisualOnly();
   private final RangeSetting z = (RangeSetting)new RangeSetting(this, "z", -1000.0, 1000.0, -1000.0, 1000.0, 0).markVisualOnly();
   private final BooleanValue reverse = (BooleanValue)new BooleanValue(this, "Reverse", false).markVisualOnly();

   public TargetArea() {
      super("TargetArea", "GegnerBereich", Color.red, Categorys.COMBAT);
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

   public boolean isEntityInArea(Entity entity) {
      boolean flag;
      if (entity.x >= this.x.getMinValue()) {
         if (!(entity.x <= this.x.getMaxValue()) || !(entity.y >= this.y.getMinValue())) {
            flag = false;
         } else if (!(entity.y <= this.y.getMaxValue()) || !(entity.z >= this.z.getMinValue())) {
            flag = false;
         } else if (entity.z <= this.z.getMaxValue()) {
            flag = true;
         } else {
            flag = false;
         }
      } else {
         flag = false;
      }

      boolean flag2 = flag;
      return this.reverse.getValue() != flag2;
   }
}
