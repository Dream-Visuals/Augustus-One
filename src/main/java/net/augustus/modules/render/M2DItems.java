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
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97448347;

public class M2DItems extends Module implements RenderListener, TickListener, LoadWorldListener {
   private final MultiOptionSetting items = new MultiOptionSetting(this, "Items", M2DItemsFilterOption.values());
   private final DoubleValue scale = new DoubleValue(this, "Scale", 1.0, 0.25, 4.0, 2);
   public final BooleanValue remove3DItems = new BooleanValue(this, "Remove3DItems", true);
   private final BooleanValue showStackSize = new BooleanValue(this, "ShowStackSize", false);
   private final BooleanValue background = new BooleanValue(this, "Background", false);
   private final ColorSetting backgroundColor;
   private final BlurShadowSettings background2;
   private final BooleanValue onlyAtOptifineZoom;
   private final java.util.ArrayList<C_06774341> filteredItemEntities;
   private final HashMap projectedItemCoords;

   public M2DItems() {
      super("2DItems", "2DGegenstände", new Color(66, 135, 245), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "BackgroundColor", new Color(0, 0, 0, 128));
      final BooleanValue background3 = this.background;
      this.backgroundColor = (ColorSetting)colorSetting.withVisibility(() -> background3.getValue());
      BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this, "Background");
      final BooleanValue background4 = this.background;
      this.background2 = (BlurShadowSettings)blurShadowSettings.withVisibility(() -> background4.getValue());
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
   public void onRender2DPost(float partialTicks, C_43718703 sr) {
      for (C_06774341 entityItem : this.filteredItemEntities) {
         C_94584382 vec = (C_94584382)this.projectedItemCoords.get(entityItem);
         if (vec.f_88390642 >= 0.0 && vec.f_88390642 <= 1.0) {
            float value = (float)this.scale.getValue();
            int xCoord = (int)vec.f_96140729;
            int yCoord = (int)vec.f_95060918;
            if (this.background.getValue()) {
               BlurShadowManager.enableOneShotPass(this.background2.isBlurActive(), this.background2.isShadowActive());
               BlurShadowManager.submitRenderTask(
                  false, shaderRenderPass -> this.renderItemWithBackgroundPass(xCoord, yCoord, value, entityItem, shaderRenderPass)
               );
            } else {
               this.beginItemTransform(xCoord, yCoord, value);
               C_14999373.m_28358909();
               mc.m_84598725().m_88764363(entityItem.m_93160078(), 0, 0);
               if (this.showStackSize.getValue()) {
                  mc.m_84598725().m_87954625(mc.f_21497584, entityItem.m_93160078(), 0, 0);
               }

               C_14999373.m_94129982();
               this.endItemTransform();
            }
         }
      }

      RenderUtil.resetGlColorState();
   }

   @Override
   public void onRender3D(float partialTicks) {
      this.projectedItemCoords.clear();
      C_43718703 sr = new C_43718703(mc);

      for (C_06774341 entityItem : this.filteredItemEntities) {
         C_94584382 vec = new C_94584382(
            entityItem.f_09368719 + (entityItem.f_78826675 - entityItem.f_09368719) * partialTicks - mc.m_64046137().getRenderPosX(),
            entityItem.f_93723721 + (entityItem.f_31030949 - entityItem.f_93723721) * partialTicks + 0.4 - mc.m_64046137().getRenderPosY(),
            entityItem.f_84066837 + (entityItem.f_97691941 - entityItem.f_84066837) * partialTicks - mc.m_64046137().getRenderPosZ()
         );
         this.projectedItemCoords.put(entityItem, ProjectionUtil.project3DTo2D(vec.f_96140729, vec.f_95060918, vec.f_88390642, sr));
      }
   }

   @Override
   public void onTick() {
      this.filteredItemEntities.clear();

      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         if (entity instanceof C_06774341 && ((C_06774341)entity).m_93160078() != null && this.shouldRenderItem2D(((C_06774341)entity).m_93160078())) {
            this.filteredItemEntities.add((C_06774341)entity);
         }
      }
   }

   public boolean shouldRenderItem2D(C_88708284 stack) {
      return (!this.onlyAtOptifineZoom.getValue() || mc.f_58088711.ofKeyBindZoom.m_70603120())
         && (
            M2DItemsFilterOption.BRONZE.isSelected() && stack.m_23235460().equals(C_97448347.f_63423032)
               || M2DItemsFilterOption.DIAMOND.isSelected() && stack.m_23235460().equals(C_97448347.f_74174800)
               || M2DItemsFilterOption.EMERALD.isSelected() && stack.m_23235460().equals(C_97448347.f_23360342)
               || M2DItemsFilterOption.GOLD.isSelected() && stack.m_23235460().equals(C_97448347.f_38743102)
               || M2DItemsFilterOption.IRON.isSelected() && stack.m_23235460().equals(C_97448347.f_80605201)
               || M2DItemsFilterOption.ALL.isSelected()
                  && !stack.m_23235460().equals(C_97448347.f_63423032)
                  && !stack.m_23235460().equals(C_97448347.f_74174800)
                  && !stack.m_23235460().equals(C_97448347.f_23360342)
                  && !stack.m_23235460().equals(C_97448347.f_38743102)
                  && !stack.m_23235460().equals(C_97448347.f_80605201)
         );
   }

   private void beginItemTransform(int n, int n2, float f) {
      C_37925375.m_55305366();
      C_37925375.m_72824863();
      C_37925375.m_64123799();
      C_37925375.m_55656894(770, 771, 1, 0);
      C_37925375.m_36201038(n + 8, n2 + 8, 0.0F);
      C_37925375.m_77345436(f, f, 1.0F);
      C_37925375.m_36201038(-8.0F, -8.0F, 0.0F);
   }

   private void endItemTransform() {
      C_37925375.m_73776498();
      C_37925375.m_94088189();
      C_37925375.m_04437956();
      C_37925375.m_23590488();
   }

   private void renderItemWithBackgroundPass(int n, int n2, float f, C_06774341 entityItem, ShaderRenderPass shaderRenderPass) {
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
         C_14999373.m_28358909();
         mc.m_84598725().m_88764363(entityItem.m_93160078(), 0, 0);
         if (this.showStackSize.getValue()) {
            mc.m_84598725().m_87954625(mc.f_21497584, entityItem.m_93160078(), 0, 0);
         }

         C_14999373.m_94129982();
      }

      this.endItemTransform();
   }
}
