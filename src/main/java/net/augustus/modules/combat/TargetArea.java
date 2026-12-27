package net.augustus.modules.combat;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.RangeSetting;
import net.minecraft.unmapped.C_42232651;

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

   public boolean isEntityInArea(C_42232651 entity) {
      boolean flag;
      if (entity.f_78826675 >= this.x.getMinValue()) {
         if (!(entity.f_78826675 <= this.x.getMaxValue()) || !(entity.f_31030949 >= this.y.getMinValue())) {
            flag = false;
         } else if (!(entity.f_31030949 <= this.y.getMaxValue()) || !(entity.f_97691941 >= this.z.getMinValue())) {
            flag = false;
         } else if (entity.f_97691941 <= this.z.getMaxValue()) {
            flag = true;
         } else {
            flag = false;
         }
      } else {
         flag = false;
      }

      return this.reverse.getValue() != flag;
   }
}
