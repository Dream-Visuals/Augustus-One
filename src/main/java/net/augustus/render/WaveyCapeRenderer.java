package net.augustus.render;

import net.augustus.render.cape.CapeMovementMode;
import net.augustus.render.cape.CapePoseStack;
import net.augustus.render.cape.CapeStyle;
import net.augustus.render.cape.CapeVector3f;
import net.augustus.render.cape.CapeWindMode;
import net.augustus.render.cape.WaveyCapeConfig;
import net.augustus.render.cape.WaveyCapeSimulationManager;
import net.augustus.render.waveycape.CapeMatrix4f;
import net.augustus.render.waveycape.CapeVector4f;
import net.augustus.render.waveycape.StickPoint;
import net.augustus.render.waveycape.StickSimulation;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_34859172;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.opengl.GL11;

public class WaveyCapeRenderer {
   private final C_34859172 playerRenderer;
   private C_94760802[] capeSegments = new C_94760802[16];
   private static final int PART_COUNT = 16;

   private void modifyPoseStackSimulation(CapePoseStack capePoseStack, C_23527099 clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      StickSimulation orCreateSimulation = WaveyCapeSimulationManager.getWaveyCapeSimulationManager().getOrCreateSimulation(clientPlayer);
      capePoseStack.pushPose();
      double d = 0.125;
      double d2 = 0.0;
      capePoseStack.translate(0.0, d2, d);
      float f2 = ((StickPoint)orCreateSimulation.points.get(n)).getLerpX(f) - ((StickPoint)orCreateSimulation.points.get(0)).getLerpX(f);
      if (f2 > 0.0F) {
         f2 = 0.0F;
      }

      float f4 = ((StickPoint)orCreateSimulation.points.get(0)).getLerpY(f) - n - ((StickPoint)orCreateSimulation.points.get(n)).getLerpY(f);
      float f5 = 0.0F;
      float f6 = (float)(-Math.atan2(f4, f2));
      f6 = Math.max(f6, 0.0F);
      if (f6 != 0.0F) {
         f6 = (float)(Math.PI - f6);
      }

      f6 = (float)(f6 * 57.2958);
      f6 *= 2.0F;
      float f7 = 0.0F;
      if (clientPlayer.m_40164672()) {
         f7 += 25.0F;
         double d4 = 0.0;
         double d5 = 0.15F;
         capePoseStack.translate(0.0, d5, d4);
      }

      float windOffset = this.getWindOffset(n, waveyCapeConfig);
      float f8 = 6.0F + f7 + windOffset;
      capePoseStack.mulPose(CapeVector3f.XP.rotationDegrees(f8));
      float f9 = f5 / 2.0F;
      capePoseStack.mulPose(CapeVector3f.ZP.rotationDegrees(f9));
      float f10 = 180.0F - f5 / 2.0F;
      capePoseStack.mulPose(CapeVector3f.YP.rotationDegrees(f10));
      double d7 = f4 / 16.0F;
      double d8 = f2 / 16.0F;
      capePoseStack.translate(0.0, d7, d8);
      double d11 = -0.03;
      double d12 = 0.03;
      capePoseStack.translate(0.0, d12, d11);
      d7 = n * 1.0F / 16.0F;
      double d14 = n * 0 / 16;
      capePoseStack.translate(0.0, d7, d14);
      float f11 = -f6;
      capePoseStack.mulPose(CapeVector3f.XP.rotationDegrees(f11));
      d7 = -n * 1.0F / 16.0F;
      double d17 = -n * 0 / 16;
      capePoseStack.translate(0.0, d7, d17);
      double d20 = 0.03;
      double d21 = -0.03;
      capePoseStack.translate(0.0, d21, d20);
   }

   private void modifyPoseVanillaGl(C_23527099 clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      C_37925375.m_89474766(0.0, 0.0, 0.125);
      double d = lerp(f, clientPlayer.f_99890177, clientPlayer.f_22466577) - lerp(f, clientPlayer.f_59999765, clientPlayer.f_78826675);
      double d2 = lerp(f, clientPlayer.f_62909408, clientPlayer.f_60272612) - lerp(f, clientPlayer.f_90348373, clientPlayer.f_31030949);
      double d3 = lerp(f, clientPlayer.f_49011524, clientPlayer.f_22361063) - lerp(f, clientPlayer.f_88346412, clientPlayer.f_97691941);
      float f2 = clientPlayer.f_14416847 + clientPlayer.f_21972499 - clientPlayer.f_14416847;
      double d4 = Math.sin(f2 * (float) (Math.PI / 180.0));
      double d5 = -Math.cos(f2 * (float) (Math.PI / 180.0));
      float f3 = (float)d2 * 10.0F;
      f3 = C_45510667.m_08389758(f3, -6.0F, 32.0F);
      float f4 = (float)(d * d4 + d3 * d5) * easeOutSine(0.0625F * n) * 100.0F;
      f4 = C_45510667.m_08389758(f4, 0.0F, 150.0F * easeOutSine(0.0625F * n));
      float f5 = (float)(d * d5 - d3 * d4) * 100.0F;
      f5 = C_45510667.m_08389758(f5, -20.0F, 20.0F);
      float f6 = (float)lerp(f, clientPlayer.f_50213638, clientPlayer.f_03780072);
      f3 = (float)(f3 + Math.sin(lerp(f, clientPlayer.f_47980428, clientPlayer.f_37851489) * 6.0) * 32.0 * f6);
      if (clientPlayer.m_40164672()) {
         f3 += 25.0F;
         C_37925375.m_36201038(0.0F, 0.15F, 0.0F);
      }

      float windOffset = this.getWindOffset(n, waveyCapeConfig);
      C_37925375.m_51248307(6.0F + f4 / 2.0F + f3 + windOffset, 1.0F, 0.0F, 0.0F);
      C_37925375.m_51248307(f5 / 2.0F, 0.0F, 0.0F, 1.0F);
      C_37925375.m_51248307(-f5 / 2.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
   }

   private static double lerp(double start, double end, double progress) {
      return end + start * (progress - end);
   }

   private static void addBackVertex(
      C_93396801 worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
   ) {
      if (f < f4) {
         float f7 = f;
         f = f4;
         f4 = f7;
      }

      if (f2 < f5) {
         float f8 = f2;
         f2 = f5;
         f5 = f8;
         CapeMatrix4f capeMatrix4f3 = capeMatrix4f;
         capeMatrix4f = capeMatrix4f2;
         capeMatrix4f2 = capeMatrix4f3;
      }

      float f9 = 0.015625F;
      float f10 = 0.171875F;
      float f11 = 0.03125F;
      float f12 = 0.53125F;
      float f14 = (f12 - f11) / 16.0F;
      f12 = f11 + f14 * (n + 1);
      f11 += f14 * n;
      emitVertex(worldRenderer, capeMatrix4f2, f, f5, f3).m_37170459(f10, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f3).m_37170459(f9, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f6).m_37170459(f9, f12).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f, f2, f6).m_37170459(f10, f12).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
   }

   private static void addRightVertex(
      C_93396801 worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
   ) {
      if (f < f4) {
         f4 = f;
      }

      if (f2 < f5) {
         float f7 = f2;
         f2 = f5;
         f5 = f7;
      }

      float f8 = 0.171875F;
      float f9 = 0.1875F;
      float f10 = 0.03125F;
      float f11 = 0.53125F;
      float f13 = (f11 - f10) / 16.0F;
      f11 = f10 + f13 * (n + 1);
      f10 += f13 * n;
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f6).m_37170459(f8, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f3).m_37170459(f9, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f3).m_37170459(f9, f10).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f6).m_37170459(f8, f10).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
   }

   private static void addTopVertex(
      C_93396801 worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
   ) {
      if (f < f4) {
         float f7 = f;
         f = f4;
         f4 = f7;
      }

      if (f2 < f5) {
         float f8 = f2;
         f2 = f5;
         f5 = f8;
      }

      float f9 = 0.015625F;
      float f10 = 0.171875F;
      float f11 = 0.0F;
      float f12 = 0.03125F;
      float f14 = (f12 - f11) / 16.0F;
      f12 = f11 + f14 * (n + 1);
      f11 += f14 * n;
      emitVertex(worldRenderer, capeMatrix4f2, f, f5, f3).m_37170459(f10, f12).m_53550389(0.0F, 1.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f3).m_37170459(f9, f12).m_53550389(0.0F, 1.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f6).m_37170459(f9, f11).m_53550389(0.0F, 1.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f, f2, f6).m_37170459(f10, f11).m_53550389(0.0F, 1.0F, 0.0F).m_27858740();
   }

   private static void addBottomVertex(
      C_93396801 worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
   ) {
      if (f < f4) {
         float f7 = f;
         f = f4;
         f4 = f7;
      }

      if (f2 < f5) {
         float f8 = f2;
         f2 = f5;
         f5 = f8;
      }

      float f9 = 0.171875F;
      float f10 = 0.328125F;
      float f11 = 0.0F;
      float f12 = 0.03125F;
      float f14 = (f12 - f11) / 16.0F;
      f12 = f11 + f14 * (n + 1);
      f11 += f14 * n;
      emitVertex(worldRenderer, capeMatrix4f2, f, f5, f6).m_37170459(f10, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f6).m_37170459(f9, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f3).m_37170459(f9, f12).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f, f2, f3).m_37170459(f10, f12).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
   }

   private static float easeOutSine(float f) {
      return (float)Math.sin(f * Math.PI / 2.0);
   }

   public void renderCape(C_23527099 clientPlayer, float f, WaveyCapeConfig waveyCapeConfig) {
      WaveyCapeSimulationManager manager = WaveyCapeSimulationManager.getWaveyCapeSimulationManager();
      if (waveyCapeConfig.capeMovement == CapeMovementMode.BASIC_SIMULATION) {
         manager.updateSimulation(clientPlayer, 16);
      }

      if (waveyCapeConfig.capeStyle == CapeStyle.SMOOTH) {
         this.renderSmoothCape(clientPlayer, f, waveyCapeConfig);
      } else {
         this.renderBlockyCape(clientPlayer, f, waveyCapeConfig);
      }
   }

   private void modifyPoseStack(CapePoseStack capePoseStack, C_23527099 clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      if (waveyCapeConfig.capeMovement == CapeMovementMode.BASIC_SIMULATION) {
         this.modifyPoseStackSimulation(capePoseStack, clientPlayer, f, n, waveyCapeConfig);
      } else {
         this.modifyPoseStackVanilla(capePoseStack, clientPlayer, f, n, waveyCapeConfig);
      }
   }

   private void initCapeSegments(C_36076665 modelBase) {
      this.capeSegments = new C_94760802[16];

      for (int i = 0; i < 16; i++) {
         C_94760802 modelRenderer = new C_94760802(modelBase, 0, i);
         modelRenderer.m_54451842(64, 32);
         modelRenderer.m_01183734(0.0F, 0.0F, 0.0F);
         this.capeSegments[i] = modelRenderer.m_10355419(-5.0F, i, -1.0F, 10, 1, 1);
      }
   }

   private void modifyPoseSimulationGl(C_23527099 clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      StickSimulation orCreateSimulation = WaveyCapeSimulationManager.getWaveyCapeSimulationManager().getOrCreateSimulation(clientPlayer);
      C_37925375.m_89474766(0.0, 0.0, 0.125);
      float f2 = ((StickPoint)orCreateSimulation.points.get(n)).getLerpX(f) - ((StickPoint)orCreateSimulation.points.get(0)).getLerpX(f);
      if (f2 > 0.0F) {
         f2 = 0.0F;
      }

      float f4 = ((StickPoint)orCreateSimulation.points.get(0)).getLerpY(f) - n - ((StickPoint)orCreateSimulation.points.get(n)).getLerpY(f);
      float f5 = 0.0F;
      if (clientPlayer.m_40164672()) {
         f5 += 25.0F;
         C_37925375.m_36201038(0.0F, 0.15F, 0.0F);
      }

      float windOffset = this.getWindOffset(n, waveyCapeConfig);
      float f6 = 0.0F;
      C_37925375.m_51248307(6.0F + f5 + windOffset, 1.0F, 0.0F, 0.0F);
      C_37925375.m_51248307(f6 / 2.0F, 0.0F, 0.0F, 1.0F);
      C_37925375.m_51248307(-f6 / 2.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_36201038(0.0F, f4 / 16.0F, f2 / 16.0F);
      C_37925375.m_89474766(0.0, 0.03, -0.03);
      C_37925375.m_36201038(0.0F, n * 1.0F / 16.0F, n * 0 / 16);
      C_37925375.m_36201038(0.0F, -n * 1.0F / 16.0F, -n * 0 / 16);
      C_37925375.m_89474766(0.0, -0.03, 0.03);
   }

   private void renderSmoothCape(C_23527099 clientPlayer, float f, WaveyCapeConfig waveyCapeConfig) {
      GL11.glShadeModel(7425);
      C_37925375.m_96682108();
      C_93396801 worldRenderer = C_96603444.m_23865043().m_74061400();
      worldRenderer.m_90389466(7, C_90362304.f_56603916);
      CapePoseStack capePoseStack = new CapePoseStack();
      capePoseStack.pushPose();
      CapeMatrix4f capeMatrix4f = null;

      for (int i = 0; i < 16; i++) {
         this.modifyPoseStack(capePoseStack, clientPlayer, f, i, waveyCapeConfig);
         if (capeMatrix4f == null) {
            capeMatrix4f = capePoseStack.last().getPose();
         }

         if (i == 0) {
            CapeMatrix4f pose = capePoseStack.last().getPose();
            float f2 = -0.06F;
            float f3 = 0.0F;
            float f4 = -0.3F;
            float f5 = 0.0F;
            float f6 = 0.0F;
            addTopVertex(worldRenderer, pose, capeMatrix4f, 0.3F, f6, f5, f4, f3, f2, i);
         }

         if (i == 15) {
            CapeMatrix4f pose2 = capePoseStack.last().getPose();
            CapeMatrix4f pose3 = capePoseStack.last().getPose();
            float f8 = (i + 1) * 0.06F;
            float f9 = (i + 1) * 0.06F;
            float f10 = -0.06F;
            float f12 = -0.3F;
            float f13 = 0.0F;
            addBottomVertex(worldRenderer, pose2, pose3, 0.3F, f8, f13, f12, f9, f10, i);
         }

         CapeMatrix4f pose4 = capePoseStack.last().getPose();
         float f16 = (i + 1) * 0.06F;
         float f17 = i * 0.06F;
         float f18 = -0.06F;
         float f20 = -0.3F;
         float f21 = 0.0F;
         addLeftVertex(worldRenderer, pose4, capeMatrix4f, -0.3F, f16, f21, f20, f17, f18, i);
         CapeMatrix4f pose5 = capePoseStack.last().getPose();
         f16 = (i + 1) * 0.06F;
         float f24 = i * 0.06F;
         float f25 = -0.06F;
         float f27 = 0.3F;
         float f28 = 0.0F;
         addRightVertex(worldRenderer, pose5, capeMatrix4f, 0.3F, f16, f28, f27, f24, f25, i);
         CapeMatrix4f pose6 = capePoseStack.last().getPose();
         f16 = (i + 1) * 0.06F;
         f17 = i * 0.06F;
         float f31 = -0.06F;
         float f33 = -0.3F;
         float f34 = -0.06F;
         addBackVertex(worldRenderer, pose6, capeMatrix4f, 0.3F, f16, f34, f33, f17, f31, i);
         CapeMatrix4f pose7 = capePoseStack.last().getPose();
         float f37 = (i + 1) * 0.06F;
         float f38 = i * 0.06F;
         float f39 = 0.0F;
         float f41 = -0.3F;
         float f42 = 0.0F;
         addFrontVertex(worldRenderer, capeMatrix4f, pose7, 0.3F, f37, f42, f41, f38, f39, i);
         capeMatrix4f = capePoseStack.last().getPose();
         capePoseStack.popPose();
      }

      C_96603444.m_23865043().m_70070273();
      C_37925375.m_15324905();
   }

   private static void addFrontVertex(
      C_93396801 worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
   ) {
      if (f < f4) {
         float f7 = f;
         f = f4;
         f4 = f7;
      }

      if (f2 < f5) {
         float f8 = f2;
         f2 = f5;
         f5 = f8;
         CapeMatrix4f capeMatrix4f3 = capeMatrix4f;
         capeMatrix4f = capeMatrix4f2;
         capeMatrix4f2 = capeMatrix4f3;
      }

      float f9 = 0.1875F;
      float f10 = 0.34375F;
      float f11 = 0.03125F;
      float f12 = 0.53125F;
      float f14 = (f12 - f11) / 16.0F;
      f12 = f11 + f14 * (n + 1);
      f11 += f14 * n;
      emitVertex(worldRenderer, capeMatrix4f2, f, f2, f3).m_37170459(f10, f12).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f2, f3).m_37170459(f9, f12).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f4, f5, f6).m_37170459(f9, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f, f5, f6).m_37170459(f10, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
   }

   private void modifyPoseGl(C_23527099 clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      if (waveyCapeConfig.capeMovement == CapeMovementMode.BASIC_SIMULATION) {
         this.modifyPoseSimulationGl(clientPlayer, f, n, waveyCapeConfig);
      } else {
         this.modifyPoseVanillaGl(clientPlayer, f, n, waveyCapeConfig);
      }
   }

   private static C_93396801 emitVertex(C_93396801 worldRenderer, CapeMatrix4f capeMatrix4f, float f, float f2, float f3) {
      CapeVector4f capeVector4f = new CapeVector4f(f, f2, f3, 1.0F);
      capeVector4f.transform(capeMatrix4f);
      return worldRenderer.m_07150154(capeVector4f.getX(), capeVector4f.getY(), capeVector4f.getZ());
   }

   private static void addLeftVertex(
      C_93396801 worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
   ) {
      if (f < f4) {
         f4 = f;
      }

      if (f2 < f5) {
         float f7 = f2;
         f2 = f5;
         f5 = f7;
      }

      float f8 = 0.0F;
      float f9 = 0.015625F;
      float f10 = 0.03125F;
      float f11 = 0.53125F;
      float f13 = (f11 - f10) / 16.0F;
      f11 = f10 + f13 * (n + 1);
      f10 += f13 * n;
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f3).m_37170459(f9, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f6).m_37170459(f8, f11).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f6).m_37170459(f8, f10).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f3).m_37170459(f9, f10).m_53550389(1.0F, 0.0F, 0.0F).m_27858740();
   }

   public WaveyCapeRenderer(C_34859172 renderPlayer, C_36076665 modelBase) {
      this.playerRenderer = renderPlayer;
      this.initCapeSegments(modelBase);
   }

   private void modifyPoseStackVanilla(CapePoseStack capePoseStack, C_23527099 clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      capePoseStack.pushPose();
      double d = 0.125;
      double d2 = 0.0;
      capePoseStack.translate(0.0, d2, d);
      double d4 = lerp(f, clientPlayer.f_99890177, clientPlayer.f_22466577) - lerp(f, clientPlayer.f_59999765, clientPlayer.f_78826675);
      double d5 = lerp(f, clientPlayer.f_62909408, clientPlayer.f_60272612) - lerp(f, clientPlayer.f_90348373, clientPlayer.f_31030949);
      double d6 = lerp(f, clientPlayer.f_49011524, clientPlayer.f_22361063) - lerp(f, clientPlayer.f_88346412, clientPlayer.f_97691941);
      float f2 = clientPlayer.f_14416847 + clientPlayer.f_21972499 - clientPlayer.f_14416847;
      double d7 = Math.sin(f2 * (float) (Math.PI / 180.0));
      double d8 = -Math.cos(f2 * (float) (Math.PI / 180.0));
      float f3 = (float)d5 * 10.0F;
      f3 = C_45510667.m_08389758(f3, -6.0F, 32.0F);
      float f4 = (float)(d4 * d7 + d6 * d8) * easeOutSine(0.0625F * n) * 100.0F;
      f4 = C_45510667.m_08389758(f4, 0.0F, 150.0F * easeOutSine(0.0625F * n));
      float f5 = (float)(d4 * d8 - d6 * d7) * 100.0F;
      f5 = C_45510667.m_08389758(f5, -20.0F, 20.0F);
      float f6 = (float)lerp(f, clientPlayer.f_50213638, clientPlayer.f_03780072);
      f3 = (float)(f3 + Math.sin(lerp(f, clientPlayer.f_47980428, clientPlayer.f_37851489) * 6.0) * 32.0 * f6);
      if (clientPlayer.m_40164672()) {
         f3 += 25.0F;
         double d9 = 0.0;
         double d10 = 0.15F;
         capePoseStack.translate(0.0, d10, d9);
      }

      float windOffset = this.getWindOffset(n, waveyCapeConfig);
      float f7 = 6.0F + f4 / 2.0F + f3 + windOffset;
      capePoseStack.mulPose(CapeVector3f.XP.rotationDegrees(f7));
      float f8 = f5 / 2.0F;
      capePoseStack.mulPose(CapeVector3f.ZP.rotationDegrees(f8));
      float f9 = 180.0F - f5 / 2.0F;
      capePoseStack.mulPose(CapeVector3f.YP.rotationDegrees(f9));
   }

   private float getWindOffset(int n, WaveyCapeConfig waveyCapeConfig) {
      if (waveyCapeConfig.windMode == CapeWindMode.WAVES) {
         long l = System.currentTimeMillis() / 3L % 360L;
         return (float)(Math.sin(Math.toRadians((n + 1) / 16.0F * 360.0F - (float)l)) * 3.0);
      } else {
         return 0.0F;
      }
   }

   private void modifyPoseSimulationRotatedGl(C_23527099 clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      StickSimulation orCreateSimulation = WaveyCapeSimulationManager.getWaveyCapeSimulationManager().getOrCreateSimulation(clientPlayer);
      C_37925375.m_89474766(0.0, 0.0, 0.125);
      float f2 = ((StickPoint)orCreateSimulation.points.get(n)).getLerpX(f) - ((StickPoint)orCreateSimulation.points.get(0)).getLerpX(f);
      if (f2 > 0.0F) {
         f2 = 0.0F;
      }

      float f4 = ((StickPoint)orCreateSimulation.points.get(0)).getLerpY(f) - n - ((StickPoint)orCreateSimulation.points.get(n)).getLerpY(f);
      float f5 = (float)(-Math.atan2(f4, f2));
      f5 = Math.max(f5, 0.0F);
      if (f5 != 0.0F) {
         f5 = (float)(Math.PI - f5);
      }

      f5 = (float)(f5 * 57.2958);
      f5 *= 2.0F;
      float f6 = 0.0F;
      if (clientPlayer.m_40164672()) {
         f6 += 25.0F;
         C_37925375.m_36201038(0.0F, 0.15F, 0.0F);
      }

      float windOffset = this.getWindOffset(n, waveyCapeConfig);
      float f7 = 0.0F;
      C_37925375.m_51248307(6.0F + f6 + windOffset, 1.0F, 0.0F, 0.0F);
      C_37925375.m_51248307(f7 / 2.0F, 0.0F, 0.0F, 1.0F);
      C_37925375.m_51248307(-f7 / 2.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
      C_37925375.m_36201038(0.0F, f4 / 16.0F, f2 / 16.0F);
      C_37925375.m_89474766(0.0, 0.03, -0.03);
      C_37925375.m_36201038(0.0F, n * 1.0F / 16.0F, n * 0 / 16);
      C_37925375.m_51248307(-f5, 1.0F, 0.0F, 0.0F);
      C_37925375.m_36201038(0.0F, -n * 1.0F / 16.0F, -n * 0 / 16);
      C_37925375.m_89474766(0.0, -0.03, 0.03);
   }

   private void renderBlockyCape(C_23527099 clientPlayer, float f, WaveyCapeConfig waveyCapeConfig) {
      for (int i = 0; i < 16; i++) {
         C_94760802 modelRenderer = this.capeSegments[i];
         C_37925375.m_55305366();
         this.modifyPoseGl(clientPlayer, f, i, waveyCapeConfig);
         modelRenderer.m_71968273(0.0625F);
         C_37925375.m_23590488();
      }
   }
}
