package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.minecraft.client.render.model.block.BakedModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.model.ModelTransformations.Type;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;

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

   public int transformDroppedItem(ItemEntity entityItem, double d, double d2, double d3, float f, BakedModel bakedModel) {
      ItemStack entityItem2 = entityItem.getItem();
      if (entityItem2.getItem() == null) {
         return 0;
      }

      boolean isGui3d = bakedModel.isGui3d();
      int modelCount = this.getModelCount(entityItem2);
      float f2 = 0.25F;
      float f3 = -0.125F;
      if (!isGui3d) {
         f3 = -0.175F;
      }

      float f4 = bakedModel.getTransformations().get(Type.GROUND).scale.y;
      GlStateManager.translatef((float)d, (float)d2 + f3 + 0.25F * f4, (float)d3);
      if (isGui3d || mc.getEntityRenderDispatcher().options != null) {
         float f9 = ((entityItem.getAge() + f) / 20.0F + entityItem.bobOffset) * (180.0F / (float)Math.PI);
      }

      if (!isGui3d) {
         float f6 = -0.0F * (modelCount - 1) * 0.5F;
         float f7 = -0.0F * (modelCount - 1) * 0.5F;
         float f8 = -0.046875F * (modelCount - 1) * 0.5F;
         if (entityItem.onGround) {
            GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 1.0F);
         }
      }

      float f9 = 10.0F;
      if (!entityItem.onGround && this.rotate.getValue()) {
         GlStateManager.rotatef(entityItem.getAge() * f9 % 360.0F, 1.0F, 0.0F, 1.0F);
      }

      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      return modelCount;
   }

   private int getModelCount(ItemStack stack) {
      byte b = 1;
      if (stack.size > 48) {
         b = 5;
      } else if (stack.size > 32) {
         b = 4;
      } else if (stack.size > 16) {
         b = 3;
      } else if (stack.size > 1) {
         b = 2;
      }

      return b;
   }
}
