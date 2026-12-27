package net.augustus.modules.render;

import fr.augustusfabric.compat.Ctors;
import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventPacket;
import net.augustus.events.listeners.PacketListener;
import net.augustus.events.listeners.RenderListener;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.render.RenderUtil;
import net.augustus.settings.BlurShadowSettings;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.ColorSetting;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.augustus.utils.math.MathStatisticsUtil;
import net.augustus.utils.render.BlurShadowManager;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;

public class Line extends Module implements RenderListener, TickListener, PacketListener {
   private final SettingGroup moveLine = new SettingGroup(this, "MoveLine", true);
   public final BooleanValue activateMoveLine = (BooleanValue)new BooleanValue(this, "ActivateMoveLine", true, this.moveLine).withDisplayName("Activate");
   public final ColorSetting moveLineColor;
   public final DoubleValue lineWidth;
   public final DoubleValue lineTime;
   public final BooleanValue resetOnTeleportMoveLine;
   private final SettingGroup auraLine;
   public final BooleanValue activateAuraLine;
   public final BooleanValue displayLegitimateRotations;
   public final BooleanValue displayRotationsAtCurrentPosition;
   public final ColorSetting color2;
   public final DoubleValue auraLineWidth;
   public final DoubleValue auraLineTime;
   public final BooleanValue resetOnTeleportAuraLine;
   public BlurShadowSettings blurShadowSettings;
   private java.util.ArrayList moveLinePoints;
   public java.util.ArrayList<Long> rotationLineTimestamps;
   public java.util.ArrayList<Long> tickRotationTimestamps;
   public java.util.ArrayList rotationLineAngles;
   public java.util.ArrayList tickRotationAngles;
   public java.util.ArrayList rotationLineEyePositions;
   public java.util.ArrayList tickRotationEyePositions;
   private int lastDimensionId;
   private double[] lastExpiredMovePoint;

   public Line() {
      super("Line", "Linie", new Color(10, 20, 15), Categorys.RENDER);
      Color color3 = new Color(77, 0, 255, 255);
      SettingGroup moveLine2 = this.moveLine;
      String str2 = "Color";
      ColorSetting colorSetting = new ColorSetting(this, str2, color3, moveLine2);
      BooleanValue activateMoveLine2 = this.activateMoveLine;
      BooleanValue booleanValue2 = activateMoveLine2;
      this.moveLineColor = (ColorSetting)colorSetting.withVisibility(() -> booleanValue2.getValue());
      DoubleValue lineWidthSetting = new DoubleValue(this, "LineWidth", 2.0, 0.1, 4.0, 2, this.moveLine);
      activateMoveLine2 = this.activateMoveLine;
      BooleanValue booleanValue3 = activateMoveLine2;
      this.lineWidth = lineWidthSetting.visibleWhen(() -> booleanValue3.getValue());
      DoubleValue lineTimeSetting = new DoubleValue(this, "LineTime", 3000.0, 500.0, 20000.0, 0, this.moveLine);
      activateMoveLine2 = this.activateMoveLine;
      BooleanValue booleanValue4 = activateMoveLine2;
      this.lineTime = lineTimeSetting.visibleWhen(() -> booleanValue4.getValue());
      BooleanValue booleanValue6 = (BooleanValue)new BooleanValue(this, "ResetOnTeleportMoveLine", false, this.moveLine).withDisplayName("ResetOnTeleport");
      activateMoveLine2 = this.activateMoveLine;
      BooleanValue booleanValue7 = activateMoveLine2;
      this.resetOnTeleportMoveLine = (BooleanValue)booleanValue6.withVisibility(() -> booleanValue7.getValue());
      this.auraLine = new SettingGroup(this, "AuraLine", true);
      this.activateAuraLine = (BooleanValue)new BooleanValue(this, "ActivateAuraLine", false, this.auraLine).withDisplayName("Activate");
      BooleanValue booleanValue9 = new BooleanValue(this, "Display legitimate rotations", false, this.auraLine);
      activateMoveLine2 = this.activateAuraLine;
      BooleanValue booleanValue10 = activateMoveLine2;
      this.displayLegitimateRotations = (BooleanValue)booleanValue9.withVisibility(() -> booleanValue10.getValue());
      this.displayRotationsAtCurrentPosition = (BooleanValue)new BooleanValue(this, "Display rotations at current position", false, this.auraLine)
         .withVisibility(() -> this.isDisplayAtCurrentPosVisible());
      color3 = new Color(77, 0, 255, 255);
      moveLine2 = this.auraLine;
      str2 = "AuraColor";
      ColorSetting colorSetting3 = (ColorSetting)new ColorSetting(this, str2, color3, moveLine2).withDisplayName("Color");
      activateMoveLine2 = this.activateAuraLine;
      BooleanValue booleanValue12 = activateMoveLine2;
      this.color2 = (ColorSetting)colorSetting3.withVisibility(() -> booleanValue12.getValue());
      DoubleValue auraLineWidthSetting = new DoubleValue(this, "AuraLineWidth", 2.0, 0.1, 4.0, 2, this.auraLine).named("LineWidth");
      activateMoveLine2 = this.activateAuraLine;
      BooleanValue booleanValue13 = activateMoveLine2;
      this.auraLineWidth = auraLineWidthSetting.visibleWhen(() -> booleanValue13.getValue());
      DoubleValue auraLineTimeSetting = new DoubleValue(this, "AuraLineTime", 3000.0, 500.0, 20000.0, 0, this.auraLine).named("LineTime");
      final BooleanValue activateAuraLine2 = this.activateAuraLine;
      this.auraLineTime = auraLineTimeSetting.visibleWhen(() -> activateAuraLine2.getValue());
      BooleanValue booleanValue16 = (BooleanValue)new BooleanValue(this, "ResetOnTeleportAuraLine", false, this.auraLine).withDisplayName("ResetOnTeleport");
      final BooleanValue activateAuraLine3 = this.activateAuraLine;
      this.resetOnTeleportAuraLine = (BooleanValue)booleanValue16.withVisibility(() -> activateAuraLine3.getValue());
      this.blurShadowSettings = new BlurShadowSettings(this).withCustomShadowColor(Color.black).disableBothByDefault();
      this.moveLinePoints = new java.util.ArrayList();
      this.rotationLineTimestamps = new java.util.ArrayList();
      this.tickRotationTimestamps = new java.util.ArrayList();
      this.rotationLineAngles = new java.util.ArrayList();
      this.tickRotationAngles = new java.util.ArrayList();
      this.rotationLineEyePositions = new java.util.ArrayList();
      this.tickRotationEyePositions = new java.util.ArrayList();
      this.lastDimensionId = -100;
   }

   @Override
   public void onEnable() {
      this.moveLinePoints = new java.util.ArrayList();
   }

   @Override
   public void onDisable() {
      this.moveLinePoints.clear();
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(32);
      this.toggleEventSubscription(40);
      this.toggleEventSubscription(26);
   }

   @Override
   public void onPacketReceive(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04694721) {
         C_04694721 packet2 = (C_04694721)packet;
         if (packet2.m_61351038() != this.lastDimensionId) {
            this.lastDimensionId = packet2.m_61351038();
            this.clearAllLines();
         }
      }

      if (packet instanceof C_24866764) {
         if (this.resetOnTeleportMoveLine.getValue()) {
            this.moveLinePoints.clear();
         }

         if (this.resetOnTeleportAuraLine.getValue()) {
            this.clearAllLines();
         }
      }
   }

   @Override
   public void onRender3D(float partialTicks) {
      if (this.activateMoveLine.getValue()) {
         RenderUtil.begin3DRender();
         GL11.glLineWidth((float)this.lineWidth.getValue());
         C_37925375.m_55656894(770, 771, 1, 0);
         BlurShadowManager.enableOneShotPass(this.blurShadowSettings.isBlurActive(), this.blurShadowSettings.isShadowActive());
         BlurShadowManager.submitRenderTask(false, shaderRenderPass -> this.renderMoveLinePass(partialTicks, shaderRenderPass));
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         RenderUtil.end3DRender();
         GL11.glLineWidth(1.0F);
      }

      if (this.activateAuraLine.getValue() && this.displayLegitimateRotations.getValue()) {
         RenderUtil.begin3DRender();
         RenderUtil.setGlColor(this.moveLineColor.getColorInt(0));
         GL11.glLineWidth((float)this.lineWidth.getValue());
         C_37925375.m_55656894(770, 771, 1, 0);
         if (!this.hasKillAuraTarget()) {
            this.rotationLineTimestamps.add(System.currentTimeMillis());
            this.rotationLineAngles.add(new float[]{mc.f_28396371.f_80130373, mc.f_28396371.f_03549461});
            this.rotationLineEyePositions.add(mc.f_28396371.m_53162711(partialTicks));

            while (!this.rotationLineTimestamps.isEmpty() && System.currentTimeMillis() - this.rotationLineTimestamps.get(0) > this.auraLineTime.getValue()) {
               this.rotationLineTimestamps.remove(0);
               this.rotationLineAngles.remove(0);
               this.rotationLineEyePositions.remove(0);
            }
         }

         this.renderAuraRotationLine();
         C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
         RenderUtil.end3DRender();
         GL11.glLineWidth(1.0F);
      }
   }

   private void renderAuraRotationLine() {
      C_37925375.m_55305366();
      C_94584382 vec = new C_94584382(mc.m_64046137().getRenderPosX(), mc.m_64046137().getRenderPosY(), mc.m_64046137().getRenderPosZ());
      C_37925375.m_34926523();
      GL11.glBegin(3);
      C_37925375.m_64365553(this.color2.getRedFloat(), this.color2.getGreenFloat(), this.color2.getBlueFloat(), 1.0F);
      C_94584382 vec2 = vec.m_88858529(0.0, mc.f_28396371.m_75246573(), 0.0);

      for (int i = 0; i < this.rotationLineEyePositions.size(); i++) {
         float[] floats = (float[])this.rotationLineAngles.get(i);
         float[] floats2 = (float[])this.rotationLineAngles.get(Math.max(i - 1, 0));
         long l = (Long)this.rotationLineTimestamps.get(Math.max(i - 1, 0));
         long l2 = (Long)this.rotationLineTimestamps.get(i);
         double d = l2 - l;
         if (i > 0) {
            this.color2.getColorInt(0);
         }

         float f = C_45510667.m_64246150(-floats[0] * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f2 = C_45510667.m_61414107(-floats[0] * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f3 = -C_45510667.m_64246150(-floats[1] * (float) (Math.PI / 180.0));
         float f4 = C_45510667.m_61414107(-floats[1] * (float) (Math.PI / 180.0));
         C_94584382 vec3 = Ctors.new_Vec3d(this.displayRotationsAtCurrentPosition.getValue() ? vec2 : (C_94584382)this.rotationLineEyePositions.get(i));
         vec3.f_96140729 = vec3.f_96140729 + (f2 * f3 - vec.f_96140729);
         vec3.f_95060918 = vec3.f_95060918 + (f4 - vec.f_95060918);
         vec3.f_88390642 = vec3.f_88390642 + (f * f3 - vec.f_88390642);
         GL11.glVertex3d(vec3.f_96140729, vec3.f_95060918, vec3.f_88390642);
      }

      GL11.glEnd();
      RenderUtil.setGlColorRgba(255, 0, 0, 255);
      double d2 = 0.002;

      for (int j = 0; j < this.tickRotationAngles.size(); j++) {
         float[] floats3 = (float[])this.tickRotationAngles.get(j);
         float f5 = C_45510667.m_64246150(-floats3[0] * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f6 = C_45510667.m_61414107(-floats3[0] * (float) (Math.PI / 180.0) - (float) Math.PI);
         float f7 = -C_45510667.m_64246150(-floats3[1] * (float) (Math.PI / 180.0));
         float f8 = C_45510667.m_61414107(-floats3[1] * (float) (Math.PI / 180.0));
         C_94584382 vec4 = Ctors.new_Vec3d(this.displayRotationsAtCurrentPosition.getValue() ? vec2 : (C_94584382)this.tickRotationEyePositions.get(j));
         vec4.f_96140729 = vec4.f_96140729 + (f6 * f7 - vec.f_96140729);
         vec4.f_95060918 = vec4.f_95060918 + (f8 - vec.f_95060918);
         vec4.f_88390642 = vec4.f_88390642 + (f5 * f7 - vec.f_88390642);
         RenderUtil.drawFilledBox(
            vec4.f_96140729 - 0.002,
            vec4.f_95060918 - 0.002,
            vec4.f_88390642 - 0.002,
            vec4.f_96140729 + 0.002,
            vec4.f_95060918 + 0.002,
            vec4.f_88390642 + 0.002
         );
      }

      C_37925375.m_65692258();
      RenderUtil.setGlColorRgba(255, 255, 255, 255);
      C_37925375.m_23590488();
   }

   private boolean hasKillAuraTarget() {
      return ClientManagers.moduleManager.killAura.isToggled() && ClientManagers.moduleManager.killAura.target != null;
   }

   private boolean shouldSkipNoiseAuraSampling() {
      if (!ClientManagers.moduleManager.killAura.randomizeMode.getSelectedValue().equalsIgnoreCase("noise2")
         && ClientManagers.moduleManager.killAura.randomizeMode.getSelectedValue().equalsIgnoreCase("noise3")) {
      }

      return false;
   }

   private boolean isMovePointExpired(double d) {
      return Math.abs(d - System.currentTimeMillis()) > this.lineTime.getValue();
   }

   @Override
   public void onLateTick() {
      this.lastExpiredMovePoint = null;
      long currentTimeMs = System.currentTimeMillis();
      if (this.activateMoveLine.getValue()) {
         float f = (float)(mc.f_28396371.f_09368719 + (mc.f_28396371.f_78826675 - mc.f_28396371.f_09368719));
         float f2 = (float)(mc.f_28396371.f_93723721 + this.lineWidth.getValue() / 100.0 + (mc.f_28396371.f_31030949 - mc.f_28396371.f_93723721));
         float f3 = (float)(mc.f_28396371.f_84066837 + (mc.f_28396371.f_97691941 - mc.f_28396371.f_84066837));
         if (!this.moveLinePoints.isEmpty()) {
            double[] doubles = (double[])this.moveLinePoints.get(this.moveLinePoints.size() - 1);
            if (doubles[0] != f || doubles[1] != f2 || doubles[2] != f3) {
               this.moveLinePoints.add(new double[]{f, f2, f3, currentTimeMs});
            }
         } else {
            this.moveLinePoints.add(new double[]{f, f2, f3, currentTimeMs});
         }

         for (int i = 0; i < this.moveLinePoints.size(); i++) {
            double[] doubles2 = (double[])this.moveLinePoints.get(i);
            if (!this.isMovePointExpired(doubles2[3])) {
               break;
            }

            this.moveLinePoints.remove(i);
            i--;
            this.lastExpiredMovePoint = doubles2;
         }
      } else if (!this.moveLinePoints.isEmpty()) {
         this.moveLinePoints.clear();
         this.lastExpiredMovePoint = null;
      }

      if (this.activateAuraLine.getValue() && this.displayLegitimateRotations.getValue()) {
         float[] floats = null;
         C_94584382 vec = null;
         if (!this.shouldSkipNoiseAuraSampling()) {
            floats = new float[]{mc.f_28396371.f_80130373, mc.f_28396371.f_03549461};
            vec = mc.f_28396371.m_53162711(1.0F);
            this.tickRotationTimestamps.add(currentTimeMs);
            this.tickRotationAngles.add(floats);
            this.tickRotationEyePositions.add(vec);

            while (!this.tickRotationTimestamps.isEmpty() && currentTimeMs - this.tickRotationTimestamps.get(0) > this.auraLineTime.getValue()) {
               this.tickRotationTimestamps.remove(0);
               this.tickRotationAngles.remove(0);
               this.tickRotationEyePositions.remove(0);
            }
         }

         if (this.hasKillAuraTarget() && !this.shouldSkipNoiseAuraSampling()) {
            this.rotationLineTimestamps.add(currentTimeMs);
            this.rotationLineAngles.add(floats != null ? floats : new float[]{mc.f_28396371.f_80130373, mc.f_28396371.f_03549461});
            this.rotationLineEyePositions.add(vec != null ? vec : mc.f_28396371.m_53162711(1.0F));

            while (!this.rotationLineTimestamps.isEmpty() && currentTimeMs - this.rotationLineTimestamps.get(0) > this.auraLineTime.getValue()) {
               this.rotationLineTimestamps.remove(0);
               this.rotationLineAngles.remove(0);
               this.rotationLineEyePositions.remove(0);
            }
         }
      }
   }

   public void renderMoveLine(ShaderRenderPass shaderRenderPass, float f) {
      if (this.moveLinePoints.size() >= 2) {
         RenderUtil.setGlColor(this.blurShadowSettings.resolvePassColor(shaderRenderPass, this.moveLineColor.getColorInt(0)));
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         worldRenderer.m_90389466(3, C_90362304.f_63729920);
         if (this.lastExpiredMovePoint != null) {
            double[] doubles = (double[])this.moveLinePoints.get(0);
            double[] doubles2 = new double[]{
               MathStatisticsUtil.lerp(this.lastExpiredMovePoint[0], doubles[0], (double)f),
               MathStatisticsUtil.lerp(this.lastExpiredMovePoint[1], doubles[1], (double)f),
               MathStatisticsUtil.lerp(this.lastExpiredMovePoint[2], doubles[2], (double)f)
            };
            worldRenderer.m_07150154(
                  (float)doubles2[0] - mc.m_64046137().getRenderPosX(),
                  (float)doubles2[1] - mc.m_64046137().getRenderPosY(),
                  (float)doubles2[2] - mc.m_64046137().getRenderPosZ()
               )
               .m_27858740();
         }

         for (int i = 0; i < this.moveLinePoints.size() - 1; i++) {
            double[] doubles3 = (double[])this.moveLinePoints.get(i);
            worldRenderer.m_07150154(
                  (float)doubles3[0] - mc.m_64046137().getRenderPosX(),
                  (float)doubles3[1] - mc.m_64046137().getRenderPosY(),
                  (float)doubles3[2] - mc.m_64046137().getRenderPosZ()
               )
               .m_27858740();
         }

         double[] doubles4 = (double[])this.moveLinePoints.get(this.moveLinePoints.size() - 1);
         double[] doubles5 = (double[])this.moveLinePoints.get(this.moveLinePoints.size() - 2);
         if (mc.f_28396371.f_78826675 - mc.f_28396371.f_09368719 == 0.0
            && mc.f_28396371.f_31030949 - mc.f_28396371.f_93723721 == 0.0
            && mc.f_28396371.f_97691941 - mc.f_28396371.f_84066837 == 0.0) {
            worldRenderer.m_07150154(
                  (float)doubles4[0] - mc.m_64046137().getRenderPosX(),
                  (float)doubles4[1] - mc.m_64046137().getRenderPosY(),
                  (float)doubles4[2] - mc.m_64046137().getRenderPosZ()
               )
               .m_27858740();
         } else {
            worldRenderer.m_07150154(
                  (float)MathStatisticsUtil.lerp(doubles5[0], doubles4[0], (double)f) - mc.m_64046137().getRenderPosX(),
                  (float)MathStatisticsUtil.lerp(doubles5[1], doubles4[1], (double)f) - mc.m_64046137().getRenderPosY(),
                  (float)MathStatisticsUtil.lerp(doubles5[2], doubles4[2], (double)f) - mc.m_64046137().getRenderPosZ()
               )
               .m_27858740();
         }

         instance.m_70070273();
      }
   }

   private void clearAllLines() {
      this.tickRotationAngles.clear();
      this.tickRotationEyePositions.clear();
      this.tickRotationTimestamps.clear();
      this.rotationLineAngles.clear();
      this.rotationLineEyePositions.clear();
      this.rotationLineTimestamps.clear();
      this.lastExpiredMovePoint = null;
      this.moveLinePoints.clear();
   }

   private void renderMoveLinePass(float f, ShaderRenderPass shaderRenderPass) {
      this.renderMoveLine(shaderRenderPass, f);
   }

   private boolean isDisplayAtCurrentPosVisible() {
      return this.displayLegitimateRotations.getValue() && this.displayLegitimateRotations.isVisible();
   }
}
