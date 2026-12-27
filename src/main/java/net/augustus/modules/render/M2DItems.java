package net.augustus.modules.render;

import java.awt.Color;
import java.util.HashMap;
import net.augustus.events.EventLoadWorld;
import net.augustus.events.listeners.LoadWorldListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.ProjectionUtil;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.M2DItemsFilterOption;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Vec3d;

public class M2DItems extends Module implements RenderListener, TickListener, LoadWorldListener {
   private final MultiOptionSetting items = new MultiOptionSetting(this, "Items", M2DItemsFilterOption.values());
   private final DoubleValue scale = new DoubleValue(this, "Scale", 1.0, 0.25, 4.0, 2);
   public final BooleanValue remove3DItems = new BooleanValue(this, "Remove3DItems", true);
   private final BooleanValue showStackSize = new BooleanValue(this, "ShowStackSize", false);
   private final BooleanValue background = new BooleanValue(this, "Background", false);
   private final ColorSetting backgroundColor;
   private final BlurShadowSettings background2;
   private final BooleanValue onlyAtOptifineZoom;
   private final java.util.ArrayList filteredItemEntities;
   private final HashMap projectedItemCoords;

   public M2DItems() {
      super("2DItems", "2DGegenstände", new Color(66, 135, 245), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "BackgroundColor", new Color(0, 0, 0, 128));
      BooleanValue background3 = this.background;
      BooleanValue booleanValue = background3;
      this.backgroundColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue.getValue());
      BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this, "Background");
      background3 = this.background;
      BooleanValue booleanValue2 = background3;
      this.background2 = (BlurShadowSettings)blurShadowSettings.withVisibility(() -> booleanValue2.getValue());
      this.onlyAtOptifineZoom = new BooleanValue(this, "OnlyAtOptifineZoom", false);
      this.filteredItemEntities = new java.util.ArrayList();
      this.projectedItemCoords = new HashMap();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.projectedItemCoords.clear();
      this.filteredItemEntities.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(17);
   }

   @Override
   public void onLoadWorld(EventLoadWorld event) {
      this.filteredItemEntities.clear();
      this.projectedItemCoords.clear();
   }

   @Override
   public void onRender2DPost(float partialTicks, Window sr) {
      for (ItemEntity entityItem : (Iterable<ItemEntity>)(Iterable)this.filteredItemEntities) {
         Vec3d vec = (Vec3d)this.projectedItemCoords.get(entityItem);
         if (vec.z >= 0.0 && vec.z <= 1.0) {
            float value = (float)this.scale.getValue();
            int xCoord = (int)vec.x;
            int yCoord = (int)vec.y;
            if (this.background.getValue()) {
               BlurShadowManager.enableOneShotPass(this.background2.isBlurActive(), this.background2.isShadowActive());
               BlurShadowManager.submitRenderTask(
                  false, shaderRenderPass -> this.renderItemWithBackgroundPass(xCoord, yCoord, value, entityItem, shaderRenderPass)
               );
            } else {
               this.beginItemTransform(xCoord, yCoord, value);
               Lighting.turnOnGui();
               mc.getItemRenderer().renderGuiItemModel(entityItem.getItem(), 0, 0);
               if (this.showStackSize.getValue()) {
                  mc.getItemRenderer().renderGuiItemDecoration(mc.textRenderer, entityItem.getItem(), 0, 0);
               }

               Lighting.turnOff();
               this.endItemTransform();
            }
         }
      }

      RenderUtil.resetGlColorState();
   }

   @Override
   public void onRender3D(float partialTicks) {
      this.projectedItemCoords.clear();
      Window sr = new Window(mc);

      for (ItemEntity entityItem : (Iterable<ItemEntity>)(Iterable)this.filteredItemEntities) {
         Vec3d vec = new Vec3d(
            entityItem.prevX + (entityItem.x - entityItem.prevX) * partialTicks - mc.getEntityRenderDispatcher().getRenderPosX(),
            entityItem.prevY + (entityItem.y - entityItem.prevY) * partialTicks + 0.4 - mc.getEntityRenderDispatcher().getRenderPosY(),
            entityItem.prevZ + (entityItem.z - entityItem.prevZ) * partialTicks - mc.getEntityRenderDispatcher().getRenderPosZ()
         );
         this.projectedItemCoords.put(entityItem, ProjectionUtil.project3DTo2D(vec.x, vec.y, vec.z, sr));
      }
   }

   @Override
   public void onTick() {
      this.filteredItemEntities.clear();

      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (entity instanceof ItemEntity && ((ItemEntity)entity).getItem() != null && this.shouldRenderItem2D(((ItemEntity)entity).getItem())) {
            this.filteredItemEntities.add((ItemEntity)entity);
         }
      }
   }

   public boolean shouldRenderItem2D(ItemStack stack) {
      return (!this.onlyAtOptifineZoom.getValue() || mc.options.ofKeyBindZoom.isPressed())
         && (
            M2DItemsFilterOption.BRONZE.isSelected() && stack.getItem().equals(Items.BRICK)
               || M2DItemsFilterOption.DIAMOND.isSelected() && stack.getItem().equals(Items.DIAMOND)
               || M2DItemsFilterOption.EMERALD.isSelected() && stack.getItem().equals(Items.EMERALD)
               || M2DItemsFilterOption.GOLD.isSelected() && stack.getItem().equals(Items.GOLD_INGOT)
               || M2DItemsFilterOption.IRON.isSelected() && stack.getItem().equals(Items.IRON_INGOT)
               || M2DItemsFilterOption.ALL.isSelected()
                  && !stack.getItem().equals(Items.BRICK)
                  && !stack.getItem().equals(Items.DIAMOND)
                  && !stack.getItem().equals(Items.EMERALD)
                  && !stack.getItem().equals(Items.GOLD_INGOT)
                  && !stack.getItem().equals(Items.IRON_INGOT)
         );
   }

   private void beginItemTransform(int n, int n2, float f) {
      GlStateManager.pushMatrix();
      GlStateManager.disableBlend();
      GlStateManager.enableRescaleNormal();
      GlStateManager.blendFuncSeparate(770, 771, 1, 0);
      GlStateManager.translatef(n + 8, n2 + 8, 0.0F);
      GlStateManager.scalef(f, f, 1.0F);
      GlStateManager.translatef(-8.0F, -8.0F, 0.0F);
   }

   private void endItemTransform() {
      GlStateManager.disableRescaleNormal();
      GlStateManager.enableBlend();
      GlStateManager.disableLighting();
      GlStateManager.popMatrix();
   }

   private void renderItemWithBackgroundPass(int n, int n2, float f, ItemEntity entityItem, ShaderRenderPass shaderRenderPass) {
      this.beginItemTransform(n, n2, f);
      if (shaderRenderPass == ShaderRenderPass.SHADOW) {
         RenderUtil.drawRect(
            0,
            0,
            16,
            16,
            this.background2.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, this.backgroundColor.getColorInt(0)))
         );
      } else if (shaderRenderPass == ShaderRenderPass.BLUR) {
         RenderUtil.drawRect(0, 0, 16, 16, this.backgroundColor.getColorInt(0));
      }

      if (shaderRenderPass == ShaderRenderPass.NONE) {
         RenderUtil.drawRect(0, 0, 16, 16, this.backgroundColor.getColorInt(0));
         Lighting.turnOnGui();
         mc.getItemRenderer().renderGuiItemModel(entityItem.getItem(), 0, 0);
         if (this.showStackSize.getValue()) {
            mc.getItemRenderer().renderGuiItemDecoration(mc.textRenderer, entityItem.getItem(), 0, 0);
         }

         Lighting.turnOff();
      }

      this.endItemTransform();
   }
}
