package net.augustus.modules.modes.targetesp;

import net.augustus.modules.render.TargetESP;
import net.augustus.render.RenderUtil;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_74425583;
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
   public void renderTargetEsp(C_74425583 entity) {
      BlurShadowManager.enableOneShotPass(
         ((TargetESP)this.parentModule).blurShadowSettings.isBlurActive(), ((TargetESP)this.parentModule).blurShadowSettings.isShadowActive()
      );
      BlurShadowManager.submitRenderTask(true, shaderRenderPass -> this.renderSigmaRing(entity, shaderRenderPass));
   }

   public void renderSigmaRing(C_74425583 entity, ShaderRenderPass shaderRenderPass) {
      float f = (float)(entity.f_09368719 + (entity.f_78826675 - entity.f_09368719) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosX());
      float f2 = (float)(entity.f_93723721 + (entity.f_31030949 - entity.f_93723721) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosY());
      float f3 = (float)(entity.f_84066837 + (entity.f_97691941 - entity.f_84066837) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosZ());
      C_37925375.m_55305366();
      C_37925375.m_94088189();
      C_37925375.m_12614319(770, 771);
      C_37925375.m_52015173();
      C_37925375.m_34926523();
      GL11.glLineWidth(3.0F);
      C_37925375.m_10475227(7425);
      C_37925375.m_96682108();
      double d = Math.max(0.01, entity.f_89295741 * 1.2 + this.additionalRadius.getValue());
      float f4 = (float)Math.sin(System.currentTimeMillis() / (400.0 / this.speed.getValue()));
      double d2 = C_45510667.m_07556073(this.length.getValue(), 0.0, 10.0);
      C_37925375.m_36201038(0.0F, f4, 0.0F);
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
      C_37925375.m_65692258();
      C_37925375.m_10475227(7424);
      C_37925375.m_15324905();
      C_37925375.m_33736929();
      C_37925375.m_72824863();
      C_37925375.m_46595713();
      GL11.glLineWidth(1.0F);
      C_37925375.m_23590488();
   }

   private void applyRingVertexColor(C_74425583 entity, int n, ShaderRenderPass shaderRenderPass) {
      int targetColor = this.getTargetColor(entity);
      RenderUtil.setGlColor(
         ((TargetESP)this.parentModule).blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, targetColor))
      );
   }
}
