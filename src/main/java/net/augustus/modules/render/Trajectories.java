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
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.Entity;
import net.minecraft.item.BowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.FireChargeItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SnowballItem;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;
import org.lwjgl.opengl.GL11;

public class Trajectories extends Module implements RenderListener {
   public final BooleanValue calculateColor = new BooleanValue(this, "CalculateColor", false);
   public final ColorSetting color2;
   public final DoubleValue lineWidth;
   public final BooleanValue noLine;
   public final BlurShadowSettings blurShadowSettings;
   private final MultiOptionSetting items;
   private java.util.ArrayList trajectoryPoints;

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
      ItemStack currentEquippedItem = mc.player.getItemInHand();
      HitResult hit = null;
      if (currentEquippedItem != null) {
         Item item = currentEquippedItem.getItem();
         if (item instanceof SnowballItem && TrajectoriesItemOption.SNOW_BALL.isSelected()
            || item instanceof EggItem && TrajectoriesItemOption.EGG.isSelected()
            || item instanceof BowItem && TrajectoriesItemOption.BOW.isSelected()
            || item instanceof EnderPearlItem && TrajectoriesItemOption.ENDER_PEARL.isSelected()
            || item.equals(Items.EXPERIENCE_BOTTLE) && TrajectoriesItemOption.XP_BOTTLE.isSelected()
            || item.equals(Items.POTION) && PotionItem.isSplashPotion(currentEquippedItem.getMetadata()) && TrajectoriesItemOption.POTION.isSelected()
            || item instanceof FishingRodItem && TrajectoriesItemOption.ROD.isSelected()
            || item instanceof FireChargeItem && TrajectoriesItemOption.FIREBALL.isSelected()) {
            ProjectileSimulator projectileSimulator = new ProjectileSimulator();
            projectileSimulator.initFromShooter(mc.player, currentEquippedItem);
            if (item instanceof BowItem) {
               this.trajectoryPoints = projectileSimulator.simulateArrowTrajectory(300);
            } else if (item instanceof FishingRodItem) {
               this.trajectoryPoints = projectileSimulator.simulateFishingHookTrajectory(300);
            } else if (!(item instanceof FireChargeItem)) {
               this.trajectoryPoints = projectileSimulator.simulateThrowableTrajectory(300);
            } else {
               this.trajectoryPoints = new java.util.ArrayList();
               double d = mc.player.prevX + (mc.player.x - mc.player.prevX) * mc.getTimer().partialTick;
               double d2 = mc.player.prevY + mc.player.getEyeHeight() + (mc.player.y - mc.player.prevY) * mc.getTimer().partialTick;
               double d3 = mc.player.prevZ + (mc.player.z - mc.player.prevZ) * mc.getTimer().partialTick;
               float f2 = mc.player.lastYaw + (mc.player.yaw - mc.player.lastYaw) * mc.getTimer().partialTick;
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
                        * mc.getTimer().partialTick;
               }

               d += MathHelper.cos(f2 / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
               d2 -= 0.1F;
               d3 += MathHelper.sin(f2 / 180.0F * (float) Math.PI) * 0.16F * -1.0F;
               this.trajectoryPoints.add(new Vec3d(d, d2, d3));
               HitResult hit2 = RayTraceUtil.rayTrace(partialTicks, mc.player.yaw, mc.player.pitch, 200.0, 200.0, 0.0);
               if (hit2 != null && hit2.type != Type.MISS && hit2.facePos != null) {
                  this.trajectoryPoints.add(hit2.facePos);
               } else {
                  this.trajectoryPoints.add(mc.player.getInterpolatedPos(partialTicks).add(mc.player.getRotationVector(partialTicks).scale(200.0)));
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

   public void renderTrajectory(HitResult hit) {
      RenderUtil.begin3DRender();
      GL11.glLineWidth((float)this.lineWidth.getValue() / 2.0F);
      GlStateManager.blendFuncSeparate(770, 771, 1, 0);
      int n;
      if (this.calculateColor.getValue()) {
         Vec3d vec = (Vec3d)this.trajectoryPoints.get(this.trajectoryPoints.size() - 1);
         double d = Math.min(Math.max(mc.player.distanceTo(vec.x, vec.y, vec.z), 6.0), 36.0) - 6.0;
         float[] floats = ColorUtil.toHsb(this.color2.getColorInt(0));
         n = Color.HSBtoRGB((float)(0.011415525F * d), floats[1], floats[2]);
      } else {
         n = this.color2.getColorInt(0);
      }

      BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
      int n2 = n;
      BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderTrajectoryPass(n2, hit, shaderRenderPass));
      GL11.glLineWidth(1.0F);
      GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderUtil.end3DRender();
   }

   private void renderBlockImpactMarker(BufferBuilder worldRenderer, int n, HitResult hit, Tesselator tessellator) {
      RenderUtil.setGlColorWithAlpha(n, 0.3F);
      Vec3d hitVec = hit.facePos;
      Direction sideHit = hit.face;
      float f = (float)(hitVec.x - mc.getEntityRenderDispatcher().getRenderPosX());
      float f2 = (float)(hitVec.x - mc.getEntityRenderDispatcher().getRenderPosX());
      float f3 = (float)(hitVec.y - mc.getEntityRenderDispatcher().getRenderPosY());
      float f4 = (float)(hitVec.y - mc.getEntityRenderDispatcher().getRenderPosY());
      float f5 = (float)(hitVec.z - mc.getEntityRenderDispatcher().getRenderPosZ());
      float f6 = (float)(hitVec.z - mc.getEntityRenderDispatcher().getRenderPosZ());
      if (sideHit == Direction.SOUTH) {
         f -= 0.4F;
         f2 += 0.4F;
         f3 -= 0.4F;
         f4 += 0.4F;
         f6 += 0.02F;
         f5 += 0.05F;
      } else if (sideHit == Direction.NORTH) {
         f -= 0.4F;
         f2 += 0.4F;
         f3 -= 0.4F;
         f4 += 0.4F;
         f6 -= 0.02F;
         f5 -= 0.05F;
      } else if (sideHit == Direction.EAST) {
         f2 += 0.02F;
         f += 0.05F;
         f3 -= 0.4F;
         f4 += 0.4F;
         f5 -= 0.4F;
         f6 += 0.4F;
      } else if (sideHit == Direction.WEST) {
         f2 -= 0.02F;
         f -= 0.05F;
         f3 -= 0.4F;
         f4 += 0.4F;
         f5 -= 0.4F;
         f6 += 0.4F;
      } else if (sideHit == Direction.UP) {
         f -= 0.4F;
         f2 += 0.4F;
         f4 += 0.02F;
         f3 += 0.05F;
         f5 -= 0.4F;
         f6 += 0.4F;
      } else if (sideHit == Direction.DOWN) {
         f -= 0.4F;
         f2 += 0.4F;
         f4 -= 0.02F;
         f3 -= 0.05F;
         f5 -= 0.4F;
         f6 += 0.4F;
      }

      worldRenderer.begin(7, DefaultVertexFormat.POSITION);
      worldRenderer.vertex(f, f3, f5).nextVertex();
      worldRenderer.vertex(f, f3, f6).nextVertex();
      worldRenderer.vertex(f, f4, f6).nextVertex();
      worldRenderer.vertex(f, f4, f5).nextVertex();
      worldRenderer.vertex(f, f3, f6).nextVertex();
      worldRenderer.vertex(f2, f3, f6).nextVertex();
      worldRenderer.vertex(f2, f4, f6).nextVertex();
      worldRenderer.vertex(f, f4, f6).nextVertex();
      worldRenderer.vertex(f2, f3, f6).nextVertex();
      worldRenderer.vertex(f2, f3, f5).nextVertex();
      worldRenderer.vertex(f2, f4, f5).nextVertex();
      worldRenderer.vertex(f2, f4, f6).nextVertex();
      worldRenderer.vertex(f2, f3, f5).nextVertex();
      worldRenderer.vertex(f, f3, f5).nextVertex();
      worldRenderer.vertex(f, f4, f5).nextVertex();
      worldRenderer.vertex(f2, f4, f5).nextVertex();
      worldRenderer.vertex(f, f3, f5).nextVertex();
      worldRenderer.vertex(f, f3, f6).nextVertex();
      worldRenderer.vertex(f2, f3, f6).nextVertex();
      worldRenderer.vertex(f2, f3, f5).nextVertex();
      worldRenderer.vertex(f, f4, f5).nextVertex();
      worldRenderer.vertex(f, f4, f6).nextVertex();
      worldRenderer.vertex(f2, f4, f6).nextVertex();
      worldRenderer.vertex(f2, f4, f5).nextVertex();
      worldRenderer.nextVertex();
      tessellator.end();
      GL11.glLineWidth(2.0F);
      worldRenderer.begin(3, DefaultVertexFormat.POSITION);
      worldRenderer.vertex(f, f3, f5).nextVertex();
      worldRenderer.vertex(f, f3, f6).nextVertex();
      worldRenderer.vertex(f, f4, f6).nextVertex();
      worldRenderer.vertex(f, f4, f5).nextVertex();
      worldRenderer.vertex(f, f3, f5).nextVertex();
      worldRenderer.vertex(f2, f3, f5).nextVertex();
      worldRenderer.vertex(f2, f4, f5).nextVertex();
      worldRenderer.vertex(f2, f4, f6).nextVertex();
      worldRenderer.vertex(f2, f3, f6).nextVertex();
      worldRenderer.vertex(f2, f3, f5).nextVertex();
      worldRenderer.vertex(f2, f3, f6).nextVertex();
      worldRenderer.vertex(f, f3, f6).nextVertex();
      worldRenderer.vertex(f, f4, f6).nextVertex();
      worldRenderer.vertex(f2, f4, f6).nextVertex();
      worldRenderer.vertex(f2, f4, f5).nextVertex();
      worldRenderer.vertex(f, f4, f5).nextVertex();
      worldRenderer.nextVertex();
      tessellator.end();
   }

   private void renderTrajectoryPass(int n, HitResult hit, ShaderRenderPass shaderRenderPass) {
      Tesselator instance = Tesselator.getInstance();
      BufferBuilder worldRenderer = instance.getBuffer();
      int n3 = this.blurShadowSettings.resolvePassColor(shaderRenderPass, ColorUtil.resolvePassColor(shaderRenderPass, n));
      RenderUtil.setGlColorWithAlpha(n3, 0.85F);
      if (!this.noLine.getValue()) {
         worldRenderer.begin(3, DefaultVertexFormat.POSITION);

         for (Vec3d vec : (Iterable<Vec3d>)(Iterable)this.trajectoryPoints) {
            worldRenderer.vertex(
                  (float)vec.x - mc.getEntityRenderDispatcher().getRenderPosX(),
                  (float)vec.y - mc.getEntityRenderDispatcher().getRenderPosY(),
                  (float)vec.z - mc.getEntityRenderDispatcher().getRenderPosZ()
               )
               .nextVertex();
         }

         instance.end();
      }

      if (hit != null) {
         if (hit.type == Type.ENTITY) {
            Entity entityHit = hit.entity;
            float f = (float)(entityHit.prevX + (entityHit.x - entityHit.prevX) * mc.getTimer().partialTick - mc.getEntityRenderDispatcher().getRenderPosX());
            float f2 = (float)(entityHit.prevY + (entityHit.y - entityHit.prevY) * mc.getTimer().partialTick - mc.getEntityRenderDispatcher().getRenderPosY());
            float f3 = (float)(entityHit.prevZ + (entityHit.z - entityHit.prevZ) * mc.getTimer().partialTick - mc.getEntityRenderDispatcher().getRenderPosZ());
            RenderUtil.setGlColorWithAlpha(n3, 0.3F);
            double d = entityHit.width / 1.5F;
            RenderUtil.drawRotatedEntityBox(entityHit, f, f2, f3, d, entityHit.height);
            GL11.glLineWidth(2.5F);
            RenderUtil.setGlColorWithAlpha(n3, 1.0F);
            d = entityHit.width / 1.5F;
            RenderUtil.drawRotatedEntityBoxOutline(entityHit, f, f2, f3, d, entityHit.height);
            GL11.glLineWidth(1.0F);
         } else {
            this.renderBlockImpactMarker(worldRenderer, n3, hit, instance);
         }
      }
   }
}
