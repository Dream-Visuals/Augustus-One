package net.augustus.modules.render;

import fr.augustusfabric.compat.Ctors;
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
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_60973827;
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
   private final java.util.ArrayList<C_40996800> targetPlayers;
   private final C_60973827 frustum;

   public FovArrows() {
      super("FovArrows", "SichtfeldPfeile", new Color(124, 83, 245), Categorys.RENDER);
      DoubleValue minRotationDistanceSetting = new DoubleValue(this, "MinRotationDistance", 0.0, 0.0, 180.0, 0);
      final BooleanValue useMinRotationDistance2 = this.useMinRotationDistance;
      this.minRotationDistance = minRotationDistanceSetting.visibleWhen(() -> useMinRotationDistance2.getValue());
      this.horizontalOnly = new BooleanValue(this, "Horizontal only", true);
      this.scale = new DoubleValue(this, "Scale", 2.0, 1.0, 4.0, 2);
      this.color2 = new ColorSetting(this, "Color", Color.red);
      this.distAlpha = new BooleanValue(this, "DistAlpha", true);
      this.distColor = new BooleanValue(this, "DistColor", true);
      this.renderNames = new BooleanValue(this, "RenderNames", false);
      this.outline = new BooleanValue(this, "Outline", true);
      BooleanValue booleanValue2 = new BooleanValue(this, "DifferentOutlineColor", true);
      final BooleanValue outline2 = this.outline;
      this.differentOutlineColor = (BooleanValue)booleanValue2.withVisibility(() -> outline2.getValue());
      this.outlineColor = (ColorSetting)new ColorSetting(this, "OutlineColor", Color.black).withVisibility(() -> this.isOutlineColorVisible());
      this.blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black).disableBlurByDefault();
      this.targetPlayers = new java.util.ArrayList();
      this.frustum = new C_60973827();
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
      if (mc.f_28396371 != null) {
         double value = this.minRotationDistance.getValue();
         double value2 = this.minRotationDistance.getValue();
         value2 *= value2;

         for (C_40996800 player : this.targetPlayers) {
            float f = (float)(player.f_09368719 + (player.f_78826675 - player.f_09368719) * mc.getTimer().f_09102819);
            float f2 = (float)(player.f_93723721 + (player.f_31030949 - player.f_93723721) * mc.getTimer().f_09102819);
            float f3 = (float)(player.f_84066837 + (player.f_97691941 - player.f_84066837) * mc.getTimer().f_09102819);
            double d;
            if (this.horizontalOnly.getValue()) {
               double d2 = RotationUtil.getInterpolatedAngleDiffToPos(f, f2, f3, Augustus.getInstance().getYawPitchHelper().realYaw, mc.f_28396371.f_03549461)[0];
               if (this.useMinRotationDistance.getValue() && Math.abs(d2) < value) {
                  continue;
               }

               d = (d2 - 90.0) / 180.0 * Math.PI;
               d = Math.atan2(Math.sin(d), -Math.cos(d));
            } else {
               float[] interpolatedAngleDiffToPos = RotationUtil.getInterpolatedAngleDiffToPos(
                  f, f2, f3, Augustus.getInstance().getYawPitchHelper().realYaw, mc.f_28396371.f_03549461
               );
               if (this.useMinRotationDistance.getValue()
                  && interpolatedAngleDiffToPos[0] * interpolatedAngleDiffToPos[0] + interpolatedAngleDiffToPos[1] * interpolatedAngleDiffToPos[1] < value2) {
                  continue;
               }

               d = Math.atan2(interpolatedAngleDiffToPos[1], -interpolatedAngleDiffToPos[0]);
            }

            C_43718703 sr = new C_43718703(mc);
            C_37925375.m_55305366();
            C_37925375.m_77345436(1.0F / sr.m_51467571(), 1.0F / sr.m_51467571(), 1.0F);
            C_37925375.m_55521633(this.scale.getValue(), this.scale.getValue(), 1.0);
            sr = Ctors.new_Window(mc.f_31800787 * (1.0 / this.scale.getValue()), mc.f_74192110 * (1.0 / this.scale.getValue()), (int)this.scale.getValue());
            float f4 = (float)(sr.m_39119333() / 2 + this.crossHairDistance.getValue() * Math.cos(d));
            float f5 = (float)(sr.m_16103615() / 2 + this.crossHairDistance.getValue() * Math.sin(d));
            if (this.renderNames.getValue()) {
               C_37925375.m_55521633(0.5, 0.5, 1.0);
               mc.f_21497584
                  .drawStringUnfiltered(
                     player.m_98997855(),
                     (f4 - mc.f_21497584.m_09235706(player.m_98997855()) / 4.0F) * 2.0F,
                     (f5 + 8.0F) * 2.0F,
                     this.blurShadowSettings.resolvePassColor(shaderRenderPass, -1)
                  );
               C_37925375.m_77345436(2.0F, 2.0F, 1.0F);
            }

            C_37925375.m_36201038(f4, f5, 5.0F);
            C_37925375.m_51248307((float)(d / Math.PI * 180.0) - 90.0F, 0.0F, 0.0F, 1.0F);
            C_37925375.m_36201038(-f4, -f5, 5.0F);
            int colorInt = this.color2.getColorInt(n);
            double d3 = 255.0 / C_45510667.m_07556073(this.maxTargetDistance.getValue(), 0.0, 255.0);
            if (this.distAlpha.getValue()) {
               colorInt = ColorUtil.withAlpha(colorInt, (int)(255.0 - Math.min(mc.f_28396371.m_22973163(player) * d3, 255.0)));
            }

            if (this.distColor.getValue()) {
               float[] floats2 = ColorUtil.toHsb(colorInt);
               float f8 = 30.0F / C_45510667.m_08389758((float)this.maxTargetDistance.getValue() - 6.0F, 0.0F, 255.0F);
               int n2 = Color.HSBtoRGB(
                  (float)(
                     0.01141552511
                        * (
                           C_45510667.m_08389758(mc.f_28396371.getDistanceToEntityBox(player) - 6.0F, 0.0F, (float)(this.maxTargetDistance.getValue() - 6.0))
                              * f8
                        )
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

            C_37925375.m_23590488();
            n++;
         }

         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void updateTargetPlayers() {
      this.frustum.m_17202372(mc.m_67314413().f_78826675, mc.m_67314413().f_31030949, mc.m_67314413().f_97691941);
      this.targetPlayers.clear();
      if (mc.f_28396371 != null) {
         boolean value = this.displayOnlyArrowsForTargetsThatAreNotInMyViewfrustum.getValue();

         for (C_42232651 entity : mc.f_26407825.f_97717459) {
            if (entity instanceof C_40996800
               && !(entity instanceof C_57778754)
               && CombatTargetUtil.isValidTarget(entity, true, false, false, false, false, true, false, false, false)) {
               C_40996800 player = (C_40996800)entity;
               if (this.isValidArrowTarget(player)
                  && (!value || !this.frustum.m_81792172(player.m_41837471()))
                  && mc.f_28396371.getDistanceToEntityBox(player) < this.maxTargetDistance.getValue()) {
                  this.targetPlayers.add(player);
               }
            }
         }
      }
   }

   public boolean isValidArrowTarget(C_40996800 player) {
      return !ClientManagers.moduleManager.antiBot.isBot(player)
         && (!ClientManagers.moduleManager.midClick.isFriend(player) || ClientManagers.moduleManager.midClick.autoUnfriendTriggered)
         && (!ClientManagers.moduleManager.teams.isTeammate(player) || !ClientManagers.moduleManager.teams.isToggled());
   }

   private boolean isOutlineColorVisible() {
      return this.differentOutlineColor.getValue() && this.outline.getValue();
   }
}
