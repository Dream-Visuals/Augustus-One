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
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.EggEntity;
import net.minecraft.entity.projectile.EnderPearlEntity;
import net.minecraft.entity.projectile.ExperienceBottleEntity;
import net.minecraft.entity.projectile.PotionEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.entity.projectile.ThrownEntity;
import net.minecraft.util.math.Vec3d;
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
      for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
         if (entity.ticks >= 0
            && !entity.onGround
            && (
               entity instanceof ArrowEntity && ProjectilesItemOption.ARROW.isSelected()
                  || entity instanceof SnowballEntity && ProjectilesItemOption.SNOW_BALL.isSelected()
                  || entity instanceof EggEntity && ProjectilesItemOption.EGG.isSelected()
                  || entity instanceof EnderPearlEntity && ProjectilesItemOption.ENDER_PEARL.isSelected()
                  || entity instanceof ExperienceBottleEntity && ProjectilesItemOption.XP_BOTTLE.isSelected()
                  || entity instanceof PotionEntity && ProjectilesItemOption.POTION.isSelected()
                  || entity instanceof ProjectileEntity && ProjectilesItemOption.FIRE_BALL.isSelected()
            )) {
            ProjectileSimulator projectileSimulator = new ProjectileSimulator();
            if (entity instanceof ThrownEntity) {
               projectileSimulator.initFromThrowable((ThrownEntity)entity);
               list.add(projectileSimulator.simulateThrowableTrajectory(300));
            } else if (entity instanceof ArrowEntity) {
               projectileSimulator.initFromArrow((ArrowEntity)entity);
               list.add(projectileSimulator.simulateArrowTrajectory(300));
            } else {
               boolean flag = true;
               int n = 0;
               double posX = entity.x;
               double posY = entity.y;
               double posZ = entity.z;
               double motionX = entity.velocityX;
               double motionY = entity.velocityY;
               double motionZ = entity.velocityZ;
               float rotationYaw = entity.yaw;
               float rotationPitch = entity.pitch;
               float prevRotationPitch = entity.lastPitch;
               float prevRotationYaw = entity.lastYaw;
               java.util.ArrayList list4 = new java.util.ArrayList();
               Object obj = null;

               while (flag) {
                  if (n > 300 || posY < d) {
                     flag = false;
                  }

                  n++;
                  if (mc.world.rayTraceBlocks(posX, posY, posZ, posX + motionX, posY + motionY, posZ + motionZ) != null) {
                     flag = false;
                  }

                  posX += motionX;
                  posY += motionY;
                  posZ += motionZ;
                  float f = 0.95F;
                  ProjectileEntity entityFireball = (ProjectileEntity)entity;
                  motionX += entityFireball.accelerationX;
                  motionY += entityFireball.accelerationY;
                  motionZ += entityFireball.accelerationZ;
                  motionX *= f;
                  motionY *= f;
                  motionZ *= f;
                  list4.add(new Vec3d(posX, posY, posZ));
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
               Vec3d vec = (Vec3d)list.get(1);
               double d = Math.min(Math.max(mc.player.distanceTo(vec.x, vec.y, vec.z), 6.0), 36.0) - 6.0;
               float[] floats = ColorUtil.toHsb(colorInt);
               colorInt = Color.HSBtoRGB((float)(0.011415525F * d), floats[1], floats[2]);
            }

            GlStateManager.blendFuncSeparate(770, 771, 1, 0);
            BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
            int n = colorInt;
            BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderTrajectoryPass(n, list, shaderRenderPass));
         }
      }
   }

   private void renderTrajectoryPass(int n, java.util.ArrayList list, ShaderRenderPass shaderRenderPass) {
      RenderUtil.setGlColor(this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n)));
      Tesselator instance = Tesselator.getInstance();
      BufferBuilder worldRenderer = instance.getBuffer();
      worldRenderer.begin(3, DefaultVertexFormat.POSITION);

      for (Vec3d vec : (Iterable<Vec3d>)(Iterable)list) {
         worldRenderer.vertex(
               (float)vec.x - mc.getEntityRenderDispatcher().getRenderPosX(),
               (float)vec.y - mc.getEntityRenderDispatcher().getRenderPosY(),
               (float)vec.z - mc.getEntityRenderDispatcher().getRenderPosZ()
            )
            .nextVertex();
      }

      instance.end();
   }
}
