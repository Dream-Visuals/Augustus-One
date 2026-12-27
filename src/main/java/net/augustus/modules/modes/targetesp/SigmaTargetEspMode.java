package net.augustus.modules.modes.targetesp;

import net.augustus.modules.render.TargetESP;
import net.augustus.render.RenderUtil;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class SigmaTargetEspMode extends AbstractColoredTargetEspMode {
   private final DoubleValue speed = new DoubleValue(this.parentModule, "Speed", 1.0, 0.0, 2.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   private final DoubleValue length = new DoubleValue(this.parentModule, "Length", 1.0, 0.0, 2.0, 2, this.modeSetting).visibleWhen(() -> this.isSelected());
   private final DoubleValue additionalRadius = new DoubleValue(this.parentModule, "AdditionalRadius", 0.0, -1.0, 2.0, 2, this.modeSetting)
      .visibleWhen(() -> this.isSelected());

   public SigmaTargetEspMode(TargetESP targetESP, SettingGroup doubleValue) {
      super(targetESP, doubleValue, "Sigma");
   }

   @Override
   public void updateEventSubscriptions() {
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void renderTargetEsp(LivingEntity entity) {
      BlurShadowManager.enableOneShotPass(
         ((TargetESP)this.parentModule).blurShadowSettings.isBlurActive(), ((TargetESP)this.parentModule).blurShadowSettings.isShadowActive()
      );
      BlurShadowManager.submitRenderTask(true, shaderRenderPass -> this.renderSigmaRing(entity, shaderRenderPass));
   }

   public void renderSigmaRing(LivingEntity entity, ShaderRenderPass shaderRenderPass) {
      float f = (float)(entity.prevX + (entity.x - entity.prevX) * mc.getTimer().partialTick - mc.getEntityRenderDispatcher().getRenderPosX());
      float f2 = (float)(entity.prevY + (entity.y - entity.prevY) * mc.getTimer().partialTick - mc.getEntityRenderDispatcher().getRenderPosY());
      float f3 = (float)(entity.prevZ + (entity.z - entity.prevZ) * mc.getTimer().partialTick - mc.getEntityRenderDispatcher().getRenderPosZ());
      GlStateManager.pushMatrix();
      GlStateManager.enableBlend();
      GlStateManager.blendFunc(770, 771);
      GlStateManager.disableTexture();
      GlStateManager.disableAlphaTest();
      GL11.glLineWidth(3.0F);
      GlStateManager.shadeModel(7425);
      GlStateManager.disableCull();
      double d = Math.max(0.01, entity.width * 1.2 + this.additionalRadius.getValue());
      float f4 = (float)Math.sin(System.currentTimeMillis() / (400.0 / this.speed.getValue()));
      double d2 = MathHelper.clamp(this.length.getValue(), 0.0, 10.0);
      GlStateManager.translatef(0.0F, f4, 0.0F);
      GL11.glBegin(5);

      for (int i = 0; i < 361; i++) {
         this.applyRingVertexColor(entity, i, shaderRenderPass);
         double d3 = f + Math.cos(Math.toRadians(i)) * d;
         double d4 = f3 - Math.sin(Math.toRadians(i)) * d;
         GL11.glVertex3d(d3, f2 + 1.0F, d4);
         int targetColor = this.getTargetColor(entity);
         RenderUtil.setGlColorWithAlpha(((TargetESP)this.parentModule).blurShadowSettings.resolvePassColor(shaderRenderPass, targetColor), 0.0F);
         GL11.glVertex3d(d3, f2 + 1.0F + f4 * 0.4F * d2, d4);
      }

      GL11.glEnd();
      GL11.glBegin(2);

      for (int j = 0; j < 361; j++) {
         this.applyRingVertexColor(entity, j, shaderRenderPass);
         GL11.glVertex3d(f + Math.cos(Math.toRadians(j)) * d, f2 + 1.0F, f3 - Math.sin(Math.toRadians(j)) * d);
      }

      GL11.glEnd();
      GlStateManager.enableAlphaTest();
      GlStateManager.shadeModel(7424);
      GlStateManager.enableCull();
      GlStateManager.enableTexture();
      GlStateManager.disableBlend();
      GlStateManager.clearColor();
      GL11.glLineWidth(1.0F);
      GlStateManager.popMatrix();
   }

   private void applyRingVertexColor(LivingEntity entity, int n, ShaderRenderPass shaderRenderPass) {
      int targetColor = this.getTargetColor(entity);
      RenderUtil.setGlColor(
         ((TargetESP)this.parentModule).blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, targetColor))
      );
   }
}
