package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventOrientCamera;
import net.augustus.events.listeners.OrientCameraListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.StringValue;
import net.augustus.settings.TargetSelectionSettings;
import net.augustus.utils.combat.EntityTargetSelector;
import net.augustus.utils.combat.EntityTypeUtil;
import net.augustus.utils.combat.TargetFilterPresets;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import org.lwjgl.opengl.GL11;

public class Tracers extends Module implements OrientCameraListener, RenderListener, TickListener {
   public final StringValue mode = new StringValue(this, "Mode", "Feet", new String[]{"Feet", "CrossHair"});
   public final BooleanValue staticColor;
   public final ColorSetting color2;
   public final BooleanValue teamColors;
   public final DoubleValue lineWidth;
   public final BlurShadowSettings blurShadowSettings;
   private final TargetSelectionSettings entities;
   private final BooleanValue onlyAlerted;
   public final DoubleValue maximumRenderDistance;
   private boolean savedViewBobbing;
   private final java.util.ArrayList targetEntities;
   public float cameraEyeHeight;

   public Tracers() {
      super("Tracers", "Isotopenindikator", new Color(12, 58, 133), Categorys.RENDER);
      BooleanValue booleanValue = new BooleanValue(this, "StaticColor", false);
      SettingVisibilityCondition condition = () -> !ClientManagers.moduleManager.tracers.color2.isRainbowEnabled();
      this.staticColor = (BooleanValue)booleanValue.withVisibility(condition);
      this.color2 = (ColorSetting)new ColorSetting(this, "Color", new Color(21, 121, 230, 65)).withVisibility(() -> isColorVisible());
      this.teamColors = (BooleanValue)new BooleanValue(this, "TeamColors", false).withVisibility(() -> isTeamColorsVisible());
      this.lineWidth = new DoubleValue(this, "LineWidth", 6.0, 0.1, 15.0, 1);
      this.blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black).disableBothByDefault();
      this.entities = new TargetSelectionSettings(this, TargetFilterPresets.createRenderFilter()).withTargetsDisplayName("Entities");
      this.onlyAlerted = new BooleanValue(this, "OnlyAlerted", false);
      this.maximumRenderDistance = new DoubleValue(this, "MaximumRenderDistance", 500.0, 0.0, 500.0, 0);
      this.targetEntities = new java.util.ArrayList();
      this.cameraEyeHeight = 0.0F;
   }

   @Override
   public void onEnable() {
      this.savedViewBobbing = mc.options.viewBobbing;
      mc.options.viewBobbing = false;
   }

   @Override
   public void onDisable() {
      mc.options.viewBobbing = this.savedViewBobbing;
      this.targetEntities.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(24, 11);
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      this.targetEntities.clear();
      EntityTargetSelector entityTargetSelector = EntityTargetSelector.of(mc.world.entities);
      entityTargetSelector = entityTargetSelector.withTargetFilter(this.entities.getTargetFilter());
      entityTargetSelector = entityTargetSelector.maxDistance(this.maximumRenderDistance.getValue());
      entityTargetSelector = entityTargetSelector.filter(obj -> this.isAlertedOrAllowedEntity((Entity)obj));
      entityTargetSelector.forEach(obj2 -> this.targetEntities.add((LivingEntity)obj2));
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      GL11.glLineWidth((float)(this.lineWidth.getValue() / 2.0));
      BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderTracersPass(shaderRenderPass));
      RenderUtil.end3DRender();
      GL11.glLineWidth(1.0F);
   }

   @Override
   public void onOrientCamera(EventOrientCamera event) {
      this.cameraEyeHeight = event.getEyeHeight();
   }

   private void renderEntityTracer(LivingEntity entity, int n, ShaderRenderPass shaderRenderPass) {
      int n2;
      if (this.staticColor.getValue()) {
         n2 = this.color2.getColorInt(n);
      } else if (this.teamColors.getValue() && entity instanceof PlayerEntity) {
         n2 = ColorUtil.withAlpha(ColorUtil.getTeamColor((PlayerEntity)entity), 255);
      } else {
         double d = Math.min(Math.max(mc.player.distanceTo(entity), 6.0F), 36.0F) - 6.0F;
         float[] floats = ColorUtil.toHsb(this.color2.getColorInt(n));
         n2 = Color.HSBtoRGB((float)(0.011415525F * d), floats[1], floats[2]);
      }

      RenderUtil.drawTracerLine(
         entity, this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n2)), this.mode.getSelectedValue()
      );
   }

   private void renderTracersPass(ShaderRenderPass shaderRenderPass) {
      for (int i = 0; i < this.targetEntities.size(); i++) {
         this.renderEntityTracer((LivingEntity)this.targetEntities.get(i), i, shaderRenderPass);
      }
   }

   private boolean isAlertedOrAllowedEntity(Entity entity) {
      return !EntityTypeUtil.isPlayer(entity) || !this.onlyAlerted.getValue() || EntityTypeUtil.isAlertTarget(entity);
   }

   private static boolean isTeamColorsVisible() {
      return !ClientManagers.moduleManager.tracers.color2.isRainbowEnabled();
   }

   private static boolean isColorVisible() {
      return ClientManagers.moduleManager.tracers.staticColor.getValue();
   }
}
