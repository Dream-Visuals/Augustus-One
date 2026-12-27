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
import net.minecraft.client.entity.living.player.ClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

public class WaveyCapeRenderer {
   private final PlayerRenderer playerRenderer;
   private ModelPart[] capeSegments = new ModelPart[16];
   private static final int PART_COUNT = 16;

   private void modifyPoseStackSimulation(CapePoseStack capePoseStack, ClientPlayerEntity clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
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
      if (clientPlayer.isSneaking()) {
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
      double d9 = d7;
      capePoseStack.translate(0.0, d9, d8);
      double d11 = -0.03;
      double d12 = 0.03;
      capePoseStack.translate(0.0, d12, d11);
      d7 = n * 1.0F / 16.0F;
      double d14 = n * 0 / 16;
      double d15 = d7;
      capePoseStack.translate(0.0, d15, d14);
      float f11 = -f6;
      capePoseStack.mulPose(CapeVector3f.XP.rotationDegrees(f11));
      d7 = -n * 1.0F / 16.0F;
      double d17 = -n * 0 / 16;
      double d18 = d7;
      capePoseStack.translate(0.0, d18, d17);
      double d20 = 0.03;
      double d21 = -0.03;
      capePoseStack.translate(0.0, d21, d20);
   }

   private void modifyPoseVanillaGl(ClientPlayerEntity clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      GlStateManager.translated(0.0, 0.0, 0.125);
      double d = lerp(f, clientPlayer.lastCapeX, clientPlayer.capeX) - lerp(f, clientPlayer.lastX, clientPlayer.x);
      double d2 = lerp(f, clientPlayer.lastCapeY, clientPlayer.capeY) - lerp(f, clientPlayer.lastY, clientPlayer.y);
      double d3 = lerp(f, clientPlayer.lastCapeZ, clientPlayer.capeZ) - lerp(f, clientPlayer.lastZ, clientPlayer.z);
      float f2 = clientPlayer.lastBodyYaw + clientPlayer.bodyYaw - clientPlayer.lastBodyYaw;
      double d4 = Math.sin(f2 * (float) (Math.PI / 180.0));
      double d5 = -Math.cos(f2 * (float) (Math.PI / 180.0));
      float f3 = (float)d2 * 10.0F;
      f3 = MathHelper.clamp(f3, -6.0F, 32.0F);
      float f4 = (float)(d * d4 + d3 * d5) * easeOutSine(0.0625F * n) * 100.0F;
      f4 = MathHelper.clamp(f4, 0.0F, 150.0F * easeOutSine(0.0625F * n));
      float f5 = (float)(d * d5 - d3 * d4) * 100.0F;
      f5 = MathHelper.clamp(f5, -20.0F, 20.0F);
      float f6 = (float)lerp(f, clientPlayer.lastBob, clientPlayer.bob);
      f3 = (float)(f3 + Math.sin(lerp(f, clientPlayer.lastWalkDistance, clientPlayer.walkDistance) * 6.0) * 32.0 * f6);
      if (clientPlayer.isSneaking()) {
         f3 += 25.0F;
         GlStateManager.translatef(0.0F, 0.15F, 0.0F);
      }

      float windOffset = this.getWindOffset(n, waveyCapeConfig);
      GlStateManager.rotatef(6.0F + f4 / 2.0F + f3 + windOffset, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotatef(f5 / 2.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotatef(-f5 / 2.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
   }

   private static double lerp(double start, double end, double progress) {
      return end + start * (progress - end);
   }

   private static void addBackVertex(
      BufferBuilder worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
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
      emitVertex(worldRenderer, capeMatrix4f2, f, f5, f3).texture(f10, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f3).texture(f9, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f6).texture(f9, f12).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f, f2, f6).texture(f10, f12).normal(1.0F, 0.0F, 0.0F).nextVertex();
   }

   private static void addRightVertex(
      BufferBuilder worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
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
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f6).texture(f8, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f3).texture(f9, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f3).texture(f9, f10).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f6).texture(f8, f10).normal(1.0F, 0.0F, 0.0F).nextVertex();
   }

   private static void addTopVertex(
      BufferBuilder worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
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
      emitVertex(worldRenderer, capeMatrix4f2, f, f5, f3).texture(f10, f12).normal(0.0F, 1.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f3).texture(f9, f12).normal(0.0F, 1.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f6).texture(f9, f11).normal(0.0F, 1.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f, f2, f6).texture(f10, f11).normal(0.0F, 1.0F, 0.0F).nextVertex();
   }

   private static void addBottomVertex(
      BufferBuilder worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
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
      emitVertex(worldRenderer, capeMatrix4f2, f, f5, f6).texture(f10, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f6).texture(f9, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f3).texture(f9, f12).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f, f2, f3).texture(f10, f12).normal(1.0F, 0.0F, 0.0F).nextVertex();
   }

   private static float easeOutSine(float f) {
      return (float)Math.sin(f * Math.PI / 2.0);
   }

   public void renderCape(ClientPlayerEntity clientPlayer, float f, WaveyCapeConfig waveyCapeConfig) {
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

   private void modifyPoseStack(CapePoseStack capePoseStack, ClientPlayerEntity clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      if (waveyCapeConfig.capeMovement == CapeMovementMode.BASIC_SIMULATION) {
         this.modifyPoseStackSimulation(capePoseStack, clientPlayer, f, n, waveyCapeConfig);
      } else {
         this.modifyPoseStackVanilla(capePoseStack, clientPlayer, f, n, waveyCapeConfig);
      }
   }

   private void initCapeSegments(Model modelBase) {
      this.capeSegments = new ModelPart[16];

      for (int i = 0; i < 16; i++) {
         ModelPart modelRenderer = new ModelPart(modelBase, 0, i);
         modelRenderer.setTextureSize(64, 32);
         modelRenderer.setPos(0.0F, 0.0F, 0.0F);
         this.capeSegments[i] = modelRenderer.addBox(-5.0F, i, -1.0F, 10, 1, 1);
      }
   }

   private void modifyPoseSimulationGl(ClientPlayerEntity clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      StickSimulation orCreateSimulation = WaveyCapeSimulationManager.getWaveyCapeSimulationManager().getOrCreateSimulation(clientPlayer);
      GlStateManager.translated(0.0, 0.0, 0.125);
      float f2 = ((StickPoint)orCreateSimulation.points.get(n)).getLerpX(f) - ((StickPoint)orCreateSimulation.points.get(0)).getLerpX(f);
      if (f2 > 0.0F) {
         f2 = 0.0F;
      }

      float f4 = ((StickPoint)orCreateSimulation.points.get(0)).getLerpY(f) - n - ((StickPoint)orCreateSimulation.points.get(n)).getLerpY(f);
      float f5 = 0.0F;
      if (clientPlayer.isSneaking()) {
         f5 += 25.0F;
         GlStateManager.translatef(0.0F, 0.15F, 0.0F);
      }

      float windOffset = this.getWindOffset(n, waveyCapeConfig);
      float f6 = 0.0F;
      GlStateManager.rotatef(6.0F + f5 + windOffset, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotatef(f6 / 2.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotatef(-f6 / 2.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.translatef(0.0F, f4 / 16.0F, f2 / 16.0F);
      GlStateManager.translated(0.0, 0.03, -0.03);
      GlStateManager.translatef(0.0F, n * 1.0F / 16.0F, n * 0 / 16);
      GlStateManager.translatef(0.0F, -n * 1.0F / 16.0F, -n * 0 / 16);
      GlStateManager.translated(0.0, -0.03, 0.03);
   }

   private void renderSmoothCape(ClientPlayerEntity clientPlayer, float f, WaveyCapeConfig waveyCapeConfig) {
      GL11.glShadeModel(7425);
      GlStateManager.disableCull();
      BufferBuilder worldRenderer = Tesselator.getInstance().getBuffer();
      worldRenderer.begin(7, DefaultVertexFormat.ENTITY);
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
         float f19 = f17;
         float f20 = -0.3F;
         float f21 = 0.0F;
         float f22 = f16;
         addLeftVertex(worldRenderer, pose4, capeMatrix4f, -0.3F, f22, f21, f20, f19, f18, i);
         CapeMatrix4f pose5 = capePoseStack.last().getPose();
         f16 = (i + 1) * 0.06F;
         float f24 = i * 0.06F;
         float f25 = -0.06F;
         float f27 = 0.3F;
         float f28 = 0.0F;
         float f29 = f16;
         addRightVertex(worldRenderer, pose5, capeMatrix4f, 0.3F, f29, f28, f27, f24, f25, i);
         CapeMatrix4f pose6 = capePoseStack.last().getPose();
         f16 = (i + 1) * 0.06F;
         f17 = i * 0.06F;
         float f31 = -0.06F;
         float f32 = f17;
         float f33 = -0.3F;
         float f34 = -0.06F;
         float f35 = f16;
         addBackVertex(worldRenderer, pose6, capeMatrix4f, 0.3F, f35, f34, f33, f32, f31, i);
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

      Tesselator.getInstance().end();
      GlStateManager.enableCull();
   }

   private static void addFrontVertex(
      BufferBuilder worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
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
      emitVertex(worldRenderer, capeMatrix4f2, f, f2, f3).texture(f10, f12).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f2, f3).texture(f9, f12).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f4, f5, f6).texture(f9, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f, f5, f6).texture(f10, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
   }

   private void modifyPoseGl(ClientPlayerEntity clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      if (waveyCapeConfig.capeMovement == CapeMovementMode.BASIC_SIMULATION) {
         this.modifyPoseSimulationGl(clientPlayer, f, n, waveyCapeConfig);
      } else {
         this.modifyPoseVanillaGl(clientPlayer, f, n, waveyCapeConfig);
      }
   }

   private static BufferBuilder emitVertex(BufferBuilder worldRenderer, CapeMatrix4f capeMatrix4f, float f, float f2, float f3) {
      CapeVector4f capeVector4f = new CapeVector4f(f, f2, f3, 1.0F);
      capeVector4f.transform(capeMatrix4f);
      return worldRenderer.vertex(capeVector4f.getX(), capeVector4f.getY(), capeVector4f.getZ());
   }

   private static void addLeftVertex(
      BufferBuilder worldRenderer, CapeMatrix4f capeMatrix4f, CapeMatrix4f capeMatrix4f2, float f, float f2, float f3, float f4, float f5, float f6, int n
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
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f3).texture(f9, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f, f4, f2, f6).texture(f8, f11).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f6).texture(f8, f10).normal(1.0F, 0.0F, 0.0F).nextVertex();
      emitVertex(worldRenderer, capeMatrix4f2, f4, f5, f3).texture(f9, f10).normal(1.0F, 0.0F, 0.0F).nextVertex();
   }

   public WaveyCapeRenderer(PlayerRenderer renderPlayer, Model modelBase) {
      this.playerRenderer = renderPlayer;
      this.initCapeSegments(modelBase);
   }

   private void modifyPoseStackVanilla(CapePoseStack capePoseStack, ClientPlayerEntity clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      capePoseStack.pushPose();
      double d = 0.125;
      double d2 = 0.0;
      capePoseStack.translate(0.0, d2, d);
      double d4 = lerp(f, clientPlayer.lastCapeX, clientPlayer.capeX) - lerp(f, clientPlayer.lastX, clientPlayer.x);
      double d5 = lerp(f, clientPlayer.lastCapeY, clientPlayer.capeY) - lerp(f, clientPlayer.lastY, clientPlayer.y);
      double d6 = lerp(f, clientPlayer.lastCapeZ, clientPlayer.capeZ) - lerp(f, clientPlayer.lastZ, clientPlayer.z);
      float f2 = clientPlayer.lastBodyYaw + clientPlayer.bodyYaw - clientPlayer.lastBodyYaw;
      double d7 = Math.sin(f2 * (float) (Math.PI / 180.0));
      double d8 = -Math.cos(f2 * (float) (Math.PI / 180.0));
      float f3 = (float)d5 * 10.0F;
      f3 = MathHelper.clamp(f3, -6.0F, 32.0F);
      float f4 = (float)(d4 * d7 + d6 * d8) * easeOutSine(0.0625F * n) * 100.0F;
      f4 = MathHelper.clamp(f4, 0.0F, 150.0F * easeOutSine(0.0625F * n));
      float f5 = (float)(d4 * d8 - d6 * d7) * 100.0F;
      f5 = MathHelper.clamp(f5, -20.0F, 20.0F);
      float f6 = (float)lerp(f, clientPlayer.lastBob, clientPlayer.bob);
      f3 = (float)(f3 + Math.sin(lerp(f, clientPlayer.lastWalkDistance, clientPlayer.walkDistance) * 6.0) * 32.0 * f6);
      if (clientPlayer.isSneaking()) {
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

   private void modifyPoseSimulationRotatedGl(ClientPlayerEntity clientPlayer, float f, int n, WaveyCapeConfig waveyCapeConfig) {
      StickSimulation orCreateSimulation = WaveyCapeSimulationManager.getWaveyCapeSimulationManager().getOrCreateSimulation(clientPlayer);
      GlStateManager.translated(0.0, 0.0, 0.125);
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
      if (clientPlayer.isSneaking()) {
         f6 += 25.0F;
         GlStateManager.translatef(0.0F, 0.15F, 0.0F);
      }

      float windOffset = this.getWindOffset(n, waveyCapeConfig);
      float f7 = 0.0F;
      GlStateManager.rotatef(6.0F + f6 + windOffset, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotatef(f7 / 2.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotatef(-f7 / 2.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.translatef(0.0F, f4 / 16.0F, f2 / 16.0F);
      GlStateManager.translated(0.0, 0.03, -0.03);
      GlStateManager.translatef(0.0F, n * 1.0F / 16.0F, n * 0 / 16);
      GlStateManager.rotatef(-f5, 1.0F, 0.0F, 0.0F);
      GlStateManager.translatef(0.0F, -n * 1.0F / 16.0F, -n * 0 / 16);
      GlStateManager.translated(0.0, -0.03, 0.03);
   }

   private void renderBlockyCape(ClientPlayerEntity clientPlayer, float f, WaveyCapeConfig waveyCapeConfig) {
      for (int i = 0; i < 16; i++) {
         ModelPart modelRenderer = this.capeSegments[i];
         GlStateManager.pushMatrix();
         this.modifyPoseGl(clientPlayer, f, i, waveyCapeConfig);
         modelRenderer.render(0.0625F);
         GlStateManager.popMatrix();
      }
   }
}
