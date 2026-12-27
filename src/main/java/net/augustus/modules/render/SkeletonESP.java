package net.augustus.modules.render;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.AbstractSkeletonRenderer;
import net.augustus.render.BipedSkeletonRenderer;
import net.augustus.render.EndermanSkeletonRenderer;
import net.augustus.render.IronGolemSkeletonRenderer;
import net.augustus.render.RenderUtil;
import net.augustus.render.VillagerSkeletonRenderer;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_06682593;
import net.minecraft.unmapped.C_07878706;
import net.minecraft.unmapped.C_11961040;
import net.minecraft.unmapped.C_12448252;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37649976;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45792724;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_81412501;
import net.minecraft.unmapped.C_82280655;
import org.lwjgl.opengl.GL11;

public class SkeletonESP extends Module implements RenderListener {
   private final TargetSelectionSettings entities = new TargetSelectionSettings(this, TargetFilterPresets.createRenderFilterWithSelf())
      .withTargetsDisplayName("Entities");
   private final DoubleValue headLengthAdd = new DoubleValue(this, "HeadLengthAdd", 0.2, -1.0, 1.0, 3);
   private final DoubleValue armLengthAdd = new DoubleValue(this, "ArmLengthAdd", -0.1, -1.0, 1.0, 3);
   private final DoubleValue legLengthAdd = new DoubleValue(this, "LegLengthAdd", -0.1, -1.0, 1.0, 3);
   private final DoubleValue lineWidth = new DoubleValue(this, "LineWidth", 2.0, 0.1, 10.0, 2);
   private final ColorSetting color2 = new ColorSetting(this, "Color", Color.white);
   private final BooleanValue hurtColorBoolean = (BooleanValue)new BooleanValue(this, "HurtColorBoolean", false).withDisplayName("HurtColor");
   private final ColorSetting hurtColor;
   public final BooleanValue markMurderer;
   public final BooleanValue customMurdererAlpha;
   public final DoubleValue murdererAlpha;
   private final BlurShadowSettings blurShadowSettings;
   private final BooleanValue shadowColorBoolean;
   private final ColorSetting shadowColor;
   private final BooleanValue hurtShadowColorBoolean;
   private final ColorSetting hurtShadowColor;
   private final Map skeletonRenderers;

   public SkeletonESP() {
      super("SkeletonESP", "SkelettESP", new Color(235, 183, 52), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "HurtColor", Color.white);
      final BooleanValue hurtColorBoolean2 = this.hurtColorBoolean;
      this.hurtColor = (ColorSetting)colorSetting.withVisibility(() -> hurtColorBoolean2.getValue());
      this.markMurderer = new BooleanValue(this, "MarkMurderer", true);
      BooleanValue booleanValue3 = new BooleanValue(this, "Custom Murderer Alpha", false);
      final BooleanValue markMurderer2 = this.markMurderer;
      this.customMurdererAlpha = (BooleanValue)booleanValue3.withVisibility(() -> markMurderer2.getValue());
      this.murdererAlpha = new DoubleValue(this, "Murderer Alpha", 65.0, 0.0, 255.0, 0).visibleWhen(() -> this.isMurdererAlphaVisible());
      this.blurShadowSettings = new BlurShadowSettings(this).disableBlurByDefault();
      this.shadowColorBoolean = (BooleanValue)((BooleanValue)new BooleanValue(this, "ShadowColorBoolean", false).withDisplayName("ShadowColor"))
         .withVisibility(() -> this.isShadowColorVisible());
      ColorSetting colorSetting2 = new ColorSetting(this, "ShadowColor", Color.white);
      SettingVisibilityCondition condition5 = () -> this.shadowColorBoolean.isVisible() && this.shadowColorBoolean.getValue();
      this.shadowColor = (ColorSetting)colorSetting2.withVisibility(condition5);
      BooleanValue booleanValue8 = (BooleanValue)new BooleanValue(this, "HurtShadowColorBoolean", false).withDisplayName("HurtShadowColor");
      ColorSetting shadowColor2 = this.shadowColor;
      this.hurtShadowColorBoolean = (BooleanValue)booleanValue8.withVisibility(() -> shadowColor2.isVisible());
      ColorSetting colorSetting4 = new ColorSetting(this, "HurtShadowColor", Color.white);
      SettingVisibilityCondition condition7 = () -> this.shadowColor.isVisible() && this.hurtShadowColorBoolean.getValue();
      this.hurtShadowColor = (ColorSetting)colorSetting4.withVisibility(condition7);
      this.skeletonRenderers = new HashMap();
      this.skeletonRenderers.put(C_82280655.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(C_06682593.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(C_07878706.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(C_37649976.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(C_81412501.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(C_12448252.class, new EndermanSkeletonRenderer());
      this.skeletonRenderers.put(C_11961040.class, new IronGolemSkeletonRenderer());
      this.skeletonRenderers.put(C_45792724.class, new VillagerSkeletonRenderer());
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderSkeletonsPass(partialTicks, shaderRenderPass));
      RenderUtil.end3DRender();
   }

   private int renderEntitySkeleton(C_74425583 entity, C_36076665 modelBase, ShaderRenderPass shaderRenderPass, int n) {
      if (entity.m_40164672()) {
         C_37925375.m_36201038(0.0F, 0.2F, 0.0F);
      }

      AbstractSkeletonRenderer skeletonRenderer = (AbstractSkeletonRenderer)this.skeletonRenderers.get(modelBase.getClass());
      if (skeletonRenderer != null) {
         int n2 = entity.f_51635995 != 0 && this.hurtColorBoolean.getValue() ? this.hurtColor.getColorInt(n) : this.color2.getColorInt(n);
         if (this.markMurderer.getValue() && ClientManagers.moduleManager.murdererFinder.isMurderer(entity.m_98997855())) {
            int n3;
            if (this.customMurdererAlpha.getValue()) {
               n3 = (int)this.murdererAlpha.getValue(true);
            } else {
               n3 = ColorUtil.getAlpha(n2);
            }

            n2 = ColorUtil.packRgba(255, 0, 0, n3);
         }

         n++;
         if (shaderRenderPass != ShaderRenderPass.SHADOW) {
            RenderUtil.setGlColor(ColorUtil.resolvePassColor(shaderRenderPass, n2));
         } else if (this.blurShadowSettings.isShadowActive() && this.shadowColorBoolean.getValue()) {
            RenderUtil.setGlColor(
               entity.f_51635995 != 0 && this.hurtShadowColorBoolean.getValue() ? this.hurtShadowColor.getColorInt(n) : this.shadowColor.getColorInt(n)
            );
         } else {
            RenderUtil.setGlColor(ColorUtil.resolvePassColor(shaderRenderPass, n2));
         }

         GL11.glLineWidth((float)this.lineWidth.getValue());
         skeletonRenderer.renderSkeleton(modelBase, this.headLengthAdd.getValue(), this.armLengthAdd.getValue(), this.legLengthAdd.getValue());
      }

      return n;
   }

   private void renderAllSkeletons(ShaderRenderPass shaderRenderPass, float f) {
      int n = 0;

      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         C_53593123 entityRenderObject = mc.m_64046137().m_12262986(entity);
         if (entityRenderObject instanceof C_71252617 && entity instanceof C_74425583 && this.isValidTargetEntity(entity)) {
            C_74425583 entity2 = (C_74425583)entity;
            C_71252617 rendererLivingEntity = (C_71252617)entityRenderObject;
            C_36076665 mainModel = rendererLivingEntity.m_90068197();
            double d = entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * f;
            double d2 = entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * f;
            double d3 = entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * f;
            GL11.glPushMatrix();
            float[] floats = rendererLivingEntity.setupModelPose(mainModel, entity2, f, d, d2, d3);
            mainModel.m_42818616(floats[0], floats[1], floats[2], floats[3], floats[4], floats[5], entity);
            n = this.renderEntitySkeleton(entity2, mainModel, shaderRenderPass, n);
            C_37925375.m_73776498();
            GL11.glPopMatrix();
         }
      }
   }

   public boolean isValidTargetEntity(C_42232651 entity) {
      return (entity != mc.f_28396371 || mc.f_58088711.f_33865429 != 0) && this.entities.getTargetFilter().matches(entity);
   }

   private void renderSkeletonsPass(float f, ShaderRenderPass shaderRenderPass) {
      this.renderAllSkeletons(shaderRenderPass, f);
   }

   private boolean isShadowColorVisible() {
      return this.blurShadowSettings.isShadowActive() && !ClientManagers.moduleManager.shadow.customColor.getValue();
   }

   private boolean isMurdererAlphaVisible() {
      return this.markMurderer.getValue() && this.customMurdererAlpha.getValue();
   }
}
