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
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.model.entity.EndermanModel;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.model.entity.IronGolemModel;
import net.minecraft.client.render.model.entity.PlayerModel;
import net.minecraft.client.render.model.entity.SkeletonModel;
import net.minecraft.client.render.model.entity.VillagerModel;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.client.render.model.entity.ZombieVillagerModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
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
      BooleanValue hurtColorBoolean2 = this.hurtColorBoolean;
      BooleanValue booleanValue2 = hurtColorBoolean2;
      this.hurtColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue2.getValue());
      this.markMurderer = new BooleanValue(this, "MarkMurderer", true);
      BooleanValue booleanValue3 = new BooleanValue(this, "Custom Murderer Alpha", false);
      hurtColorBoolean2 = this.markMurderer;
      BooleanValue booleanValue4 = hurtColorBoolean2;
      this.customMurdererAlpha = (BooleanValue)booleanValue3.withVisibility(() -> booleanValue4.getValue());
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
      this.skeletonRenderers.put(HumanoidModel.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(PlayerModel.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(SkeletonModel.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(ZombieModel.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(ZombieVillagerModel.class, new BipedSkeletonRenderer());
      this.skeletonRenderers.put(EndermanModel.class, new EndermanSkeletonRenderer());
      this.skeletonRenderers.put(IronGolemModel.class, new IronGolemSkeletonRenderer());
      this.skeletonRenderers.put(VillagerModel.class, new VillagerSkeletonRenderer());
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

   private int renderEntitySkeleton(LivingEntity entity, net.minecraft.client.render.model.Model modelBase, ShaderRenderPass shaderRenderPass, int n) {
      if (entity.isSneaking()) {
         GlStateManager.translatef(0.0F, 0.2F, 0.0F);
      }

      AbstractSkeletonRenderer skeletonRenderer = (AbstractSkeletonRenderer)this.skeletonRenderers.get(modelBase.getClass());
      if (skeletonRenderer != null) {
         int n2 = entity.damagedTimer != 0 && this.hurtColorBoolean.getValue() ? this.hurtColor.getColorInt(n) : this.color2.getColorInt(n);
         if (this.markMurderer.getValue() && ClientManagers.moduleManager.murdererFinder.isMurderer(entity.getName())) {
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
               entity.damagedTimer != 0 && this.hurtShadowColorBoolean.getValue() ? this.hurtShadowColor.getColorInt(n) : this.shadowColor.getColorInt(n)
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

      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         EntityRenderer entityRenderObject = mc.getEntityRenderDispatcher().getRenderer(entity);
         if (entityRenderObject instanceof LivingEntityRenderer && entity instanceof LivingEntity && this.isValidTargetEntity(entity)) {
            LivingEntity entity2 = (LivingEntity)entity;
            LivingEntityRenderer rendererLivingEntity = (LivingEntityRenderer)entityRenderObject;
            net.minecraft.client.render.model.Model mainModel = rendererLivingEntity.getModel();
            double d = entity.prevX + (entity.x - entity.prevX) * f;
            double d2 = entity.prevY + (entity.y - entity.prevY) * f;
            double d3 = entity.prevZ + (entity.z - entity.prevZ) * f;
            GL11.glPushMatrix();
            float[] floats = rendererLivingEntity.setupModelPose(mainModel, entity2, f, d, d2, d3);
            mainModel.setupAnimation(floats[0], floats[1], floats[2], floats[3], floats[4], floats[5], entity);
            n = this.renderEntitySkeleton(entity2, mainModel, shaderRenderPass, n);
            GlStateManager.disableRescaleNormal();
            GL11.glPopMatrix();
         }
      }
   }

   public boolean isValidTargetEntity(Entity entity) {
      return (entity != mc.player || mc.options.perspective != 0) && this.entities.getTargetFilter().matches(entity);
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
