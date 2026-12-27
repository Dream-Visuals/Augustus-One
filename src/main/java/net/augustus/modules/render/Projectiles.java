package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.MultiOptionSetting;
import net.augustus.settings.options.ProjectilesItemOption;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.augustus.utils.simulation.ProjectileSimulator;
import net.minecraft.unmapped.C_05003382;
import net.minecraft.unmapped.C_29057998;
import net.minecraft.unmapped.C_31247841;
import net.minecraft.unmapped.C_34253829;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45955098;
import net.minecraft.unmapped.C_55297509;
import net.minecraft.unmapped.C_65663213;
import net.minecraft.unmapped.C_90250117;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;

public class Projectiles extends Module implements RenderListener, TickListener {
   public final ColorSetting lineColor = new ColorSetting(this, "Color", new Color(21, 121, 230, 180));
   public final BooleanValue calculateColor = new BooleanValue(this, "CalculateColor", true);
   public final DoubleValue lineWidth = new DoubleValue(this, "LineWidth", 4.0, 1.0, 12.0, 0);
   public final BlurShadowSettings blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black).disableBothByDefault();
   private final MultiOptionSetting items = new MultiOptionSetting(this, "Items", ProjectilesItemOption.values());
   private final java.util.ArrayList simulatedTrajectories = new java.util.ArrayList();

   public Projectiles() {
      super("Projectiles", "Projektile", new Color(80, 107, 91), Categorys.RENDER);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.simulatedTrajectories.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
   }

   @Override
   public void onTick() {
      this.simulatedTrajectories.clear();
      double negativeinfinity = Double.NEGATIVE_INFINITY;
      simulateLoadedProjectiles(this.simulatedTrajectories, negativeinfinity);
   }

   public static void simulateLoadedProjectiles(java.util.ArrayList list, double d) {
      for (C_42232651 entity : mc.f_26407825.f_97717459) {
         if (entity.f_41909716 >= 0
            && !entity.f_47825615
            && (
               entity instanceof C_29057998 && ProjectilesItemOption.ARROW.isSelected()
                  || entity instanceof C_31247841 && ProjectilesItemOption.SNOW_BALL.isSelected()
                  || entity instanceof C_90250117 && ProjectilesItemOption.EGG.isSelected()
                  || entity instanceof C_05003382 && ProjectilesItemOption.ENDER_PEARL.isSelected()
                  || entity instanceof C_65663213 && ProjectilesItemOption.XP_BOTTLE.isSelected()
                  || entity instanceof C_45955098 && ProjectilesItemOption.POTION.isSelected()
                  || entity instanceof C_34253829 && ProjectilesItemOption.FIRE_BALL.isSelected()
            )) {
            ProjectileSimulator projectileSimulator = new ProjectileSimulator();
            if (entity instanceof C_55297509) {
               projectileSimulator.initFromThrowable((C_55297509)entity);
               list.add(projectileSimulator.simulateThrowableTrajectory(300));
            } else if (entity instanceof C_29057998) {
               projectileSimulator.initFromArrow((C_29057998)entity);
               list.add(projectileSimulator.simulateArrowTrajectory(300));
            } else {
               boolean flag = true;
               int n = 0;
               double posX = entity.f_78826675;
               double posY = entity.f_31030949;
               double posZ = entity.f_97691941;
               double motionX = entity.f_24826402;
               double motionY = entity.f_35148123;
               double motionZ = entity.f_21201587;
               float rotationYaw = entity.f_80130373;
               float rotationPitch = entity.f_03549461;
               float prevRotationPitch = entity.f_45219594;
               float prevRotationYaw = entity.f_74900774;
               java.util.ArrayList list4 = new java.util.ArrayList();
               Object obj = null;

               while (flag) {
                  if (n > 300 || posY < d) {
                     flag = false;
                  }

                  n++;
                  if (mc.f_26407825.rayTraceBlocks(posX, posY, posZ, posX + motionX, posY + motionY, posZ + motionZ) != null) {
                     flag = false;
                  }

                  posX += motionX;
                  posY += motionY;
                  posZ += motionZ;
                  float f = 0.95F;
                  C_34253829 entityFireball = (C_34253829)entity;
                  motionX += entityFireball.f_87519826;
                  motionY += entityFireball.f_31040038;
                  motionZ += entityFireball.f_87798774;
                  motionX *= f;
                  motionY *= f;
                  motionZ *= f;
                  list4.add(new C_94584382(posX, posY, posZ));
               }

               list.add(list4);
            }
         }
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      RenderUtil.begin3DRender();
      GL11.glLineWidth((float)this.lineWidth.getValue() / 2.0F);
      this.renderTrajectories();
      GL11.glLineWidth(1.0F);
      RenderUtil.end3DRender();
   }

   public void renderTrajectories() {
      for (int i = 0; i < this.simulatedTrajectories.size(); i++) {
         java.util.ArrayList list = (java.util.ArrayList)this.simulatedTrajectories.get(i);
         if (list.size() > 1) {
            int colorInt = this.lineColor.getColorInt(0);
            if (this.calculateColor.getValue()) {
               C_94584382 vec = (C_94584382)list.get(1);
               double d = Math.min(Math.max(mc.f_28396371.m_65039111(vec.f_96140729, vec.f_95060918, vec.f_88390642), 6.0), 36.0) - 6.0;
               float[] floats = ColorUtil.toHsb(colorInt);
               colorInt = Color.HSBtoRGB((float)(0.011415525F * d), floats[1], floats[2]);
            }

            C_37925375.m_55656894(770, 771, 1, 0);
            BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
            int n = colorInt;
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderTrajectoryPass(n, list, shaderRenderPass));
         }
      }
   }

   private void renderTrajectoryPass(int n, java.util.ArrayList<C_94584382> list, ShaderRenderPass shaderRenderPass) {
      RenderUtil.setGlColor(this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n)));
      C_96603444 instance = C_96603444.m_23865043();
      C_93396801 worldRenderer = instance.m_74061400();
      worldRenderer.m_90389466(3, C_90362304.f_63729920);

      for (C_94584382 vec : list) {
         worldRenderer.m_07150154(
               (float)vec.f_96140729 - mc.m_64046137().getRenderPosX(),
               (float)vec.f_95060918 - mc.m_64046137().getRenderPosY(),
               (float)vec.f_88390642 - mc.m_64046137().getRenderPosZ()
            )
            .m_27858740();
      }

      instance.m_70070273();
   }
}
