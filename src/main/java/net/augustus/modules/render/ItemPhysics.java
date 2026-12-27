package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_83604618.C_68196853;

public class ItemPhysics extends Module {
   public final BooleanValue rotate = new BooleanValue(this, "Rotate", true);

   public ItemPhysics() {
      super("ItemPhysics", "ArtikelPhysiken", new Color(65, 224, 145), Categorys.RENDER);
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

   public int transformDroppedItem(C_06774341 entityItem, double d, double d2, double d3, float f, C_41102159 bakedModel) {
      C_88708284 entityItem2 = entityItem.m_93160078();
      if (entityItem2.m_23235460() == null) {
         return 0;
      } else {
         boolean isGui3d = bakedModel.m_39719062();
         int modelCount = this.getModelCount(entityItem2);
         float f2 = 0.25F;
         float f3 = -0.125F;
         if (!isGui3d) {
            f3 = -0.175F;
         }

         float f4 = bakedModel.m_61455214().m_94436588(C_68196853.f_47230211).f_92987942.y;
         C_37925375.m_36201038((float)d, (float)d2 + f3 + 0.25F * f4, (float)d3);
         if (isGui3d || mc.m_64046137().f_55506873 != null) {
            float f9 = ((entityItem.m_53005721() + f) / 20.0F + entityItem.f_66400805) * (180.0F / (float)Math.PI);
         }

         if (!isGui3d) {
            float f6 = -0.0F * (modelCount - 1) * 0.5F;
            float f7 = -0.0F * (modelCount - 1) * 0.5F;
            float f8 = -0.046875F * (modelCount - 1) * 0.5F;
            if (entityItem.f_47825615) {
               C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 1.0F);
            }
         }

         float f9 = 10.0F;
         if (!entityItem.f_47825615 && this.rotate.getValue()) {
            C_37925375.m_51248307(entityItem.m_53005721() * f9 % 360.0F, 1.0F, 0.0F, 1.0F);
         }

         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         return modelCount;
      }
   }

   private int getModelCount(C_88708284 stack) {
      byte b = 1;
      if (stack.f_60602012 > 48) {
         b = 5;
      } else if (stack.f_60602012 > 32) {
         b = 4;
      } else if (stack.f_60602012 > 16) {
         b = 3;
      } else if (stack.f_60602012 > 1) {
         b = 2;
      }

      return b;
   }
}
