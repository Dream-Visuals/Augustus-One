package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.listeners.RenderListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.SettingVisibilityCondition;
import net.augustus.settings.options.TrajectoriesItemOption;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.augustus.utils.rotation.RayTraceUtil;
import net.augustus.utils.simulation.ProjectileSimulator;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_54839583;
import net.minecraft.unmapped.C_75579916;
import net.minecraft.unmapped.C_76154632;
import net.minecraft.unmapped.C_86487224;
import net.minecraft.unmapped.C_87686542;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_90405103;
import net.minecraft.unmapped.C_92086655;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_96603444;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_24654288.C_25850426;
import org.lwjgl.opengl.GL11;

public class Trajectories extends Module implements RenderListener {
   public final BooleanValue calculateColor = new BooleanValue(this, "CalculateColor", false);
   public final ColorSetting color2;
   public final DoubleValue lineWidth;
   public final BooleanValue noLine;
   public final BlurShadowSettings blurShadowSettings;
   private final MultiOptionSetting items;
   private java.util.ArrayList<C_94584382> trajectoryPoints;

   public Trajectories() {
      super("Trajectories", "Flugbahnen", new Color(29, 202, 103), Categorys.RENDER);
      ColorSetting colorSetting = new ColorSetting(this, "Color", new Color(21, 121, 230));
      SettingVisibilityCondition condition = () -> !this.calculateColor.getValue();
      this.color2 = (ColorSetting)colorSetting.withVisibility(condition);
      this.lineWidth = new DoubleValue(this, "LineWidth", 5.0, 1.0, 12.0, 0);
      this.noLine = new BooleanValue(this, "NoLine", false);
      this.blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black).disableBothByDefault();
      this.items = new MultiOptionSetting(this, "Items", TrajectoriesItemOption.values());
      this.trajectoryPoints = new java.util.ArrayList();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.trajectoryPoints.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
   }

   @Override
   public void onRender3D(float partialTicks) {
      this.trajectoryPoints.clear();
      C_88708284 currentEquippedItem = mc.f_28396371.m_01577449();
      C_24654288 hit = null;
      if (currentEquippedItem != null) {
         C_98888256 item = currentEquippedItem.m_23235460();
         if (item instanceof C_87686542 && TrajectoriesItemOption.SNOW_BALL.isSelected()
            || item instanceof C_54839583 && TrajectoriesItemOption.EGG.isSelected()
            || item instanceof C_76154632 && TrajectoriesItemOption.BOW.isSelected()
            || item instanceof C_75579916 && TrajectoriesItemOption.ENDER_PEARL.isSelected()
            || item.equals(C_97448347.f_41250069) && TrajectoriesItemOption.XP_BOTTLE.isSelected()
            || item.equals(C_97448347.f_31382395) && C_92086655.m_30601251(currentEquippedItem.m_21098843()) && TrajectoriesItemOption.POTION.isSelected()
            || item instanceof C_90405103 && TrajectoriesItemOption.ROD.isSelected()
            || item instanceof C_86487224 && TrajectoriesItemOption.FIREBALL.isSelected()) {
            ProjectileSimulator projectileSimulator = new ProjectileSimulator();
            projectileSimulator.initFromShooter(mc.f_28396371, currentEquippedItem);
            if (item instanceof C_76154632) {
               this.trajectoryPoints = projectileSimulator.simulateArrowTrajectory(300);
            } else if (item instanceof C_90405103) {
               this.trajectoryPoints = projectileSimulator.simulateFishingHookTrajectory(300);
            } else if (!(item instanceof C_86487224)) {
               this.trajectoryPoints = projectileSimulator.simulateThrowableTrajectory(300);
            } else {
               this.trajectoryPoints = new java.util.ArrayList();
               double d = mc.f_28396371.f_09368719 + (mc.f_28396371.f_78826675 - mc.f_28396371.f_09368719) * mc.getTimer().f_09102819;
               double d2 = mc.f_28396371.f_93723721
                  + mc.f_28396371.m_75246573()
                  + (mc.f_28396371.f_31030949 - mc.f_28396371.f_93723721) * mc.getTimer().f_09102819;
               double d3 = mc.f_28396371.f_84066837 + (mc.f_28396371.f_97691941 - mc.f_28396371.f_84066837) * mc.getTimer().f_09102819;
               float f2 = mc.f_28396371.f_74900774 + (mc.f_28396371.f_80130373 - mc.f_28396371.f_74900774) * mc.getTimer().f_09102819;
               boolean useControllerYaw = ClientManagers.moduleManager.bowAimbot.isToggled()
                     && ClientManagers.moduleManager.bowAimbot.getTarget() != null
                     && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.bowAimbot)
                  || ClientManagers.moduleManager.autoRod.isToggled()
                     && ClientManagers.moduleManager.autoRod.getTarget() != null
                     && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.autoRod)
                  || ClientManagers.moduleManager.autoRodNew.isToggled()
                     && ClientManagers.moduleManager.autoRodNew.getTarget() != null
                     && ClientManagers.rotationController.isOwnedBy(ClientManagers.moduleManager.autoRodNew);
               if (useControllerYaw) {
                  f2 = ClientManagers.rotationController.getPreviousRotation().yaw
                     + (ClientManagers.rotationController.getCurrentRotation().yaw - ClientManagers.rotationController.getPreviousRotation().yaw)
                        * mc.getTimer().f_09102819;
               }

               d += C_45510667.m_64246150(f2 / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
               d2 -= 0.1F;
               d3 += C_45510667.m_61414107(f2 / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
               this.trajectoryPoints.add(new C_94584382(d, d2, d3));
               C_24654288 hit2 = RayTraceUtil.rayTrace(partialTicks, mc.f_28396371.f_80130373, mc.f_28396371.f_03549461, 200.0, 200.0, 0.0);
               if (hit2 != null && hit2.f_92820457 != C_25850426.f_05942551 && hit2.f_94083482 != null) {
                  this.trajectoryPoints.add(hit2.f_94083482);
               } else {
                  this.trajectoryPoints.add(mc.f_28396371.getInterpolatedPos(partialTicks).m_88217972(mc.f_28396371.m_95361306(partialTicks).scale(200.0)));
               }

               projectileSimulator = null;
               hit = hit2;
            }

            if (projectileSimulator != null) {
               hit = projectileSimulator.getHitResult();
            }

            if (this.trajectoryPoints.size() > 1) {
               this.renderTrajectory(hit);
            }
         }
      }
   }

   public void renderTrajectory(C_24654288 hit) {
      RenderUtil.begin3DRender();
      GL11.glLineWidth((float)this.lineWidth.getValue() / 2.0F);
      C_37925375.m_55656894(770, 771, 1, 0);
      int n;
      if (this.calculateColor.getValue()) {
         C_94584382 vec = (C_94584382)this.trajectoryPoints.get(this.trajectoryPoints.size() - 1);
         double d = Math.min(Math.max(mc.f_28396371.m_65039111(vec.f_96140729, vec.f_95060918, vec.f_88390642), 6.0), 36.0) - 6.0;
         float[] floats = ColorUtil.toHsb(this.color2.getColorInt(0));
         n = Color.HSBtoRGB((float)(0.011415525F * d), floats[1], floats[2]);
      } else {
         n = this.color2.getColorInt(0);
      }

      BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
      int n2 = n;
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderTrajectoryPass(n2, hit, shaderRenderPass));
      GL11.glLineWidth(1.0F);
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      RenderUtil.end3DRender();
   }

   private void renderBlockImpactMarker(C_93396801 worldRenderer, int n, C_24654288 hit, C_96603444 tessellator) {
      RenderUtil.setGlColorWithAlpha(n, 0.3F);
      C_94584382 hitVec = hit.f_94083482;
      C_28786548 sideHit = hit.f_72698539;
      float f = (float)(hitVec.f_96140729 - mc.m_64046137().getRenderPosX());
      float f2 = (float)(hitVec.f_96140729 - mc.m_64046137().getRenderPosX());
      float f3 = (float)(hitVec.f_95060918 - mc.m_64046137().getRenderPosY());
      float f4 = (float)(hitVec.f_95060918 - mc.m_64046137().getRenderPosY());
      float f5 = (float)(hitVec.f_88390642 - mc.m_64046137().getRenderPosZ());
      float f6 = (float)(hitVec.f_88390642 - mc.m_64046137().getRenderPosZ());
      if (sideHit == C_28786548.f_69435489) {
         f -= 0.4F;
         f2 += 0.4F;
         f3 -= 0.4F;
         f4 += 0.4F;
         f6 += 0.02F;
         f5 += 0.05F;
      } else if (sideHit == C_28786548.f_85894169) {
         f -= 0.4F;
         f2 += 0.4F;
         f3 -= 0.4F;
         f4 += 0.4F;
         f6 -= 0.02F;
         f5 -= 0.05F;
      } else if (sideHit == C_28786548.f_13837784) {
         f2 += 0.02F;
         f += 0.05F;
         f3 -= 0.4F;
         f4 += 0.4F;
         f5 -= 0.4F;
         f6 += 0.4F;
      } else if (sideHit == C_28786548.f_22873477) {
         f2 -= 0.02F;
         f -= 0.05F;
         f3 -= 0.4F;
         f4 += 0.4F;
         f5 -= 0.4F;
         f6 += 0.4F;
      } else if (sideHit == C_28786548.f_59813843) {
         f -= 0.4F;
         f2 += 0.4F;
         f4 += 0.02F;
         f3 += 0.05F;
         f5 -= 0.4F;
         f6 += 0.4F;
      } else if (sideHit == C_28786548.f_49145803) {
         f -= 0.4F;
         f2 += 0.4F;
         f4 -= 0.02F;
         f3 -= 0.05F;
         f5 -= 0.4F;
         f6 += 0.4F;
      }

      worldRenderer.m_90389466(7, C_90362304.f_63729920);
      worldRenderer.m_07150154(f, f3, f5).m_27858740();
      worldRenderer.m_07150154(f, f3, f6).m_27858740();
      worldRenderer.m_07150154(f, f4, f6).m_27858740();
      worldRenderer.m_07150154(f, f4, f5).m_27858740();
      worldRenderer.m_07150154(f, f3, f6).m_27858740();
      worldRenderer.m_07150154(f2, f3, f6).m_27858740();
      worldRenderer.m_07150154(f2, f4, f6).m_27858740();
      worldRenderer.m_07150154(f, f4, f6).m_27858740();
      worldRenderer.m_07150154(f2, f3, f6).m_27858740();
      worldRenderer.m_07150154(f2, f3, f5).m_27858740();
      worldRenderer.m_07150154(f2, f4, f5).m_27858740();
      worldRenderer.m_07150154(f2, f4, f6).m_27858740();
      worldRenderer.m_07150154(f2, f3, f5).m_27858740();
      worldRenderer.m_07150154(f, f3, f5).m_27858740();
      worldRenderer.m_07150154(f, f4, f5).m_27858740();
      worldRenderer.m_07150154(f2, f4, f5).m_27858740();
      worldRenderer.m_07150154(f, f3, f5).m_27858740();
      worldRenderer.m_07150154(f, f3, f6).m_27858740();
      worldRenderer.m_07150154(f2, f3, f6).m_27858740();
      worldRenderer.m_07150154(f2, f3, f5).m_27858740();
      worldRenderer.m_07150154(f, f4, f5).m_27858740();
      worldRenderer.m_07150154(f, f4, f6).m_27858740();
      worldRenderer.m_07150154(f2, f4, f6).m_27858740();
      worldRenderer.m_07150154(f2, f4, f5).m_27858740();
      worldRenderer.m_27858740();
      tessellator.m_70070273();
      GL11.glLineWidth(2.0F);
      worldRenderer.m_90389466(3, C_90362304.f_63729920);
      worldRenderer.m_07150154(f, f3, f5).m_27858740();
      worldRenderer.m_07150154(f, f3, f6).m_27858740();
      worldRenderer.m_07150154(f, f4, f6).m_27858740();
      worldRenderer.m_07150154(f, f4, f5).m_27858740();
      worldRenderer.m_07150154(f, f3, f5).m_27858740();
      worldRenderer.m_07150154(f2, f3, f5).m_27858740();
      worldRenderer.m_07150154(f2, f4, f5).m_27858740();
      worldRenderer.m_07150154(f2, f4, f6).m_27858740();
      worldRenderer.m_07150154(f2, f3, f6).m_27858740();
      worldRenderer.m_07150154(f2, f3, f5).m_27858740();
      worldRenderer.m_07150154(f2, f3, f6).m_27858740();
      worldRenderer.m_07150154(f, f3, f6).m_27858740();
      worldRenderer.m_07150154(f, f4, f6).m_27858740();
      worldRenderer.m_07150154(f2, f4, f6).m_27858740();
      worldRenderer.m_07150154(f2, f4, f5).m_27858740();
      worldRenderer.m_07150154(f, f4, f5).m_27858740();
      worldRenderer.m_27858740();
      tessellator.m_70070273();
   }

   private void renderTrajectoryPass(int n, C_24654288 hit, ShaderRenderPass shaderRenderPass) {
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      int n3 = this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n));
      RenderUtil.setGlColorWithAlpha(n3, 0.85F);
      if (!this.noLine.getValue()) {
         worldRenderer.m_90389466(3, C_90362304.f_63729920);

         for (C_94584382 vec : this.trajectoryPoints) {
            worldRenderer.m_07150154(
                  (float)vec.f_96140729 - mc.m_64046137().getRenderPosX(),
                  (float)vec.f_95060918 - mc.m_64046137().getRenderPosY(),
                  (float)vec.f_88390642 - mc.m_64046137().getRenderPosZ()
               )
               .m_27858740();
         }

         instance.m_70070273();
      }

      if (hit != null) {
         if (hit.f_92820457 == C_25850426.f_19478796) {
            C_42232651 entityHit = hit.f_38514196;
            float f = (float)(entityHit.f_09368719 + (entityHit.f_78826675 - entityHit.f_09368719) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosX());
            float f2 = (float)(
               entityHit.f_93723721 + (entityHit.f_31030949 - entityHit.f_93723721) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosY()
            );
            float f3 = (float)(
               entityHit.f_84066837 + (entityHit.f_97691941 - entityHit.f_84066837) * mc.getTimer().f_09102819 - mc.m_64046137().getRenderPosZ()
            );
            RenderUtil.setGlColorWithAlpha(n3, 0.3F);
            double d = entityHit.f_89295741 / 1.5F;
            RenderUtil.drawRotatedEntityBox(entityHit, f, f2, f3, d, entityHit.f_80245663);
            GL11.glLineWidth(2.5F);
            RenderUtil.setGlColorWithAlpha(n3, 1.0F);
            d = entityHit.f_89295741 / 1.5F;
            RenderUtil.drawRotatedEntityBoxOutline(entityHit, f, f2, f3, d, entityHit.f_80245663);
            GL11.glLineWidth(1.0F);
         } else {
            this.renderBlockImpactMarker(worldRenderer, n3, hit, instance);
         }
      }
   }
}
