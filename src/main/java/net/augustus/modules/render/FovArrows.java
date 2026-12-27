package net.augustus.modules.render;

import java.awt.Color;
import net.augustus.Augustus;
import net.augustus.ClientManagers;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.utils.combat.CombatTargetUtil;
import net.augustus.utils.render.ColorUtil;
import net.augustus.utils.render.ShaderRenderPass;
import net.augustus.utils.rotation.RotationUtil;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.FrustumCuller;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class FovArrows extends Module {
   private final DoubleValue maxTargetDistance = new DoubleValue(this, "MaxTargetDistance", 20.0, 1.0, 30.0, 0);
   private final DoubleValue crossHairDistance = new DoubleValue(this, "CrossHairDistance", 30.0, 0.0, 50.0, 0);
   private final BooleanValue displayOnlyArrowsForTargetsThatAreNotInMyViewfrustum = new BooleanValue(
      this, "Display only arrows for targets that are not in my viewfrustum", true
   );
   private final BooleanValue useMinRotationDistance = new BooleanValue(this, "UseMinRotationDistance", true);
   private final DoubleValue minRotationDistance;
   private final BooleanValue horizontalOnly;
   private final DoubleValue scale;
   private final ColorSetting color2;
   private final BooleanValue distAlpha;
   private final BooleanValue distColor;
   private final BooleanValue renderNames;
   private final BooleanValue outline;
   private final BooleanValue differentOutlineColor;
   private final ColorSetting outlineColor;
   public final BlurShadowSettings blurShadowSettings;
   private final java.util.ArrayList targetPlayers;
   private final FrustumCuller frustum;

   public FovArrows() {
      super("FovArrows", "SichtfeldPfeile", new Color(124, 83, 245), Categorys.RENDER);
      DoubleValue minRotationDistanceSetting = new DoubleValue(this, "MinRotationDistance", 0.0, 0.0, 180.0, 0);
      BooleanValue useMinRotationDistance2 = this.useMinRotationDistance;
      BooleanValue booleanValue = useMinRotationDistance2;
      this.minRotationDistance = minRotationDistanceSetting.visibleWhen(() -> booleanValue.getValue());
      this.horizontalOnly = new BooleanValue(this, "Horizontal only", true);
      this.scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 2);
      this.color2 = new ColorSetting(this, "Color", Color.red);
      this.distAlpha = new BooleanValue(this, "DistAlpha", true);
      this.distColor = new BooleanValue(this, "DistColor", true);
      this.renderNames = new BooleanValue(this, "RenderNames", false);
      this.outline = new BooleanValue(this, "Outline", true);
      BooleanValue booleanValue2 = new BooleanValue(this, "DifferentOutlineColor", true);
      useMinRotationDistance2 = this.outline;
      BooleanValue booleanValue3 = useMinRotationDistance2;
      this.differentOutlineColor = (BooleanValue)booleanValue2.withVisibility(() -> booleanValue3.getValue());
      this.outlineColor = (ColorSetting)new ColorSetting(this, "OutlineColor", Color.black).withVisibility(() -> this.isOutlineColorVisible());
      this.blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black).disableBlurByDefault();
      this.targetPlayers = new java.util.ArrayList();
      this.frustum = new FrustumCuller();
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      this.targetPlayers.clear();
   }

   @Override
   public void updateEventSubscriptions() {
   }

   public void renderArrowsPass(ShaderRenderPass shaderRenderPass) {
      int n = 0;
      if (mc.player != null) {
         double value = this.minRotationDistance.getValue();
         double value2 = this.minRotationDistance.getValue();
         value2 *= value2;

         for (PlayerEntity player : (Iterable<PlayerEntity>)(Iterable)this.targetPlayers) {
            float f = (float)(player.prevX + (player.x - player.prevX) * mc.getTimer().partialTick);
            float f2 = (float)(player.prevY + (player.y - player.prevY) * mc.getTimer().partialTick);
            float f3 = (float)(player.prevZ + (player.z - player.prevZ) * mc.getTimer().partialTick);
            double d;
            if (this.horizontalOnly.getValue()) {
               double d2 = RotationUtil.getInterpolatedAngleDiffToPos(f, f2, f3, Augustus.getInstance().getYawPitchHelper().realYaw, mc.player.pitch)[0];
               if (this.useMinRotationDistance.getValue() && Math.abs(d2) < value) {
                  continue;
               }

               d = (d2 - 90.0) / 180.0 * Math.PI;
               d = Math.atan2(Math.sin(d), -Math.cos(d));
            } else {
               float[] interpolatedAngleDiffToPos = RotationUtil.getInterpolatedAngleDiffToPos(
                  f, f2, f3, Augustus.getInstance().getYawPitchHelper().realYaw, mc.player.pitch
               );
               if (this.useMinRotationDistance.getValue()
                  && interpolatedAngleDiffToPos[0] * interpolatedAngleDiffToPos[0] + interpolatedAngleDiffToPos[1] * interpolatedAngleDiffToPos[1] < value2) {
                  continue;
               }

               d = Math.atan2(interpolatedAngleDiffToPos[1], -interpolatedAngleDiffToPos[0]);
            }

            Window sr = new Window(mc);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(1.0F / sr.getScale(), 1.0F / sr.getScale(), 1.0F);
            GlStateManager.scaled(this.scale.getValue(), this.scale.getValue(), 1.0);
            sr = new Window(mc.width * (1.0 / this.scale.getValue()), mc.height * (1.0 / this.scale.getValue()), (int)this.scale.getValue());
            float f4 = (float)(sr.getWidth() / 2 + this.crossHairDistance.getValue() * Math.cos(d));
            float f5 = (float)(sr.getHeight() / 2 + this.crossHairDistance.getValue() * Math.sin(d));
            if (this.renderNames.getValue()) {
               GlStateManager.scaled(0.5, 0.5, 1.0);
               mc.textRenderer
                  .drawStringUnfiltered(
                     player.getName(),
                     (f4 - mc.textRenderer.getWidth(player.getName()) / 4.0F) * 2.0F,
                     (f5 + 8.0F) * 2.0F,
                     this.blurShadowSettings.resolvePassColor(shaderRenderPass, -1)
                  );
               GlStateManager.scalef(2.0F, 2.0F, 1.0F);
            }

            GlStateManager.translatef(f4, f5, 5.0F);
            GlStateManager.rotatef((float)(d / Math.PI * 180.0) - 90.0F, 0.0F, 0.0F, 1.0F);
            GlStateManager.translatef(-f4, -f5, 5.0F);
            int colorInt = this.color2.getColorInt(n);
            double d3 = 255.0 / MathHelper.clamp(this.maxTargetDistance.getValue(), 0.0, 255.0);
            if (this.distAlpha.getValue()) {
               colorInt = ColorUtil.withAlpha(colorInt, (int)(255.0 - Math.min(mc.player.distanceTo(player) * d3, 255.0)));
            }

            if (this.distColor.getValue()) {
               float[] floats2 = ColorUtil.toHsb(colorInt);
               float f8 = 30.0F / MathHelper.clamp((float)this.maxTargetDistance.getValue() - 6.0F, 0.0F, 255.0F);
               int n2 = Color.HSBtoRGB(
                  (float)(
                     0.01141552511
                        * (MathHelper.clamp(mc.player.getDistanceToEntityBox(player) - 6.0F, 0.0F, (float)(this.maxTargetDistance.getValue() - 6.0)) * f8)
                  ),
                  floats2[1],
                  floats2[2]
               );
               colorInt = ColorUtil.withAlpha(n2, ColorUtil.getAlpha(colorInt));
            }

            colorInt = this.blurShadowSettings.resolvePassColor(shaderRenderPass, colorInt);
            RenderUtil.drawFilledTriangle(f4, f5, 10.0F, colorInt);
            if (this.outline.getValue()) {
               GL11.glLineWidth(1.0F);
               if (this.differentOutlineColor.getValue()) {
                  colorInt = this.outlineColor.getColorInt(n);
               }

               colorInt = this.blurShadowSettings.resolvePassColor(shaderRenderPass, colorInt);
               int n3 = this.differentOutlineColor.getValue() ? ColorUtil.withAlpha(colorInt, 255) : colorInt;
               RenderUtil.drawOutlinedTriangle(f4, f5, 10.0F, n3);
               GL11.glLineWidth(1.0F);
            }

            GlStateManager.popMatrix();
            n++;
         }

         GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void updateTargetPlayers() {
      this.frustum.prepare(mc.getCamera().x, mc.getCamera().y, mc.getCamera().z);
      this.targetPlayers.clear();
      if (mc.player != null) {
         boolean value = this.displayOnlyArrowsForTargetsThatAreNotInMyViewfrustum.getValue();

         for (Entity entity : (Iterable<Entity>)(Iterable)mc.world.entities) {
            if (entity instanceof PlayerEntity
               && !(entity instanceof LocalClientPlayerEntity)
               && CombatTargetUtil.isValidTarget(entity, true, false, false, false, false, true, false, false, false)) {
               PlayerEntity player = (PlayerEntity)entity;
               if (this.isValidArrowTarget(player)
                  && (!value || !this.frustum.isVisible(player.getShape()))
                  && mc.player.getDistanceToEntityBox(player) < this.maxTargetDistance.getValue()) {
                  this.targetPlayers.add(player);
               }
            }
         }
      }
   }

   public boolean isValidArrowTarget(PlayerEntity player) {
      return !ClientManagers.moduleManager.antiBot.isBot(player)
         && (!ClientManagers.moduleManager.midClick.isFriend(player) || ClientManagers.moduleManager.midClick.autoUnfriendTriggered)
         && (!ClientManagers.moduleManager.teams.isTeammate(player) || !ClientManagers.moduleManager.teams.isToggled());
   }

   private boolean isOutlineColorVisible() {
      return this.differentOutlineColor.getValue() && this.outline.getValue();
   }
}
