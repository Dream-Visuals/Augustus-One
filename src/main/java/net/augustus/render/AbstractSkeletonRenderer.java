package net.augustus.render;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.render.model.Box;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public abstract class AbstractSkeletonRenderer {
   private Model currentModel = null;
   private static final FloatBuffer MODELVIEW_MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);
   private final FloatBuffer partMatrixBuffer = BufferUtils.createFloatBuffer(16);
   private float[] vertexCoords = new float[500];
   private int vertexCoordIndex = 0;

   public void renderSkeleton(Model modelBase, double d, double d2, double d3) {
      this.currentModel = modelBase;
      this.vertexCoordIndex = 0;
      this.renderSkeletonBones((float)d, (float)d2, (float)d3);
   }

   public void renderSkeletonBones(float f, float f2, float f3) {
      this.withPartTransform(this.getHead(), 0, (modelRenderer, modelBox, list) -> this.emitHeadJoint(f, modelRenderer, modelBox, list));
      ModelPart body = this.getBody();
      SkeletonBoxConsumer skeletonBoxConsumer2 = (modelRenderer3, modelBox2, list2) -> {
         float boxCenterX = this.getBoxCenterX(modelBox2);
         float boxCenterZ = this.getBoxCenterZ(modelBox2);
         this.addTransformedVertex(boxCenterX, this.getTopY(list2), boxCenterZ);
         this.addTransformedVertex(boxCenterX, this.getBottomY(list2) + this.getBodyBottomOffset(), boxCenterZ);
         this.flushLineStrip();
      };
      this.withPartTransform(body, 0, skeletonBoxConsumer2);
      this.withPartTransform(this.getRightLeg(), 0, (modelRenderer5, modelBox3, list3) -> this.emitRightLegBone(f3, modelRenderer5, modelBox3, list3));
      this.withPartTransform(this.getBody(), 0, (modelRenderer7, modelBox4, list4) -> this.emitBodyBottomJoint(modelRenderer7, modelBox4, list4));
      this.withPartTransform(this.getLeftLeg(), 0, (modelRenderer9, modelBox5, list5) -> this.emitLeftLegBone(f3, modelRenderer9, modelBox5, list5));
      ModelPart rightArm = this.getRightArm();
      int n = this.getRightArmCubeIndex();
      this.withPartTransform(rightArm, n, (modelRenderer11, modelBox6, list6) -> this.emitRightArmBone(f2, modelRenderer11, modelBox6, list6));
      this.withPartTransform(this.getBody(), 0, (modelRenderer13, modelBox7, list7) -> this.emitBodyTopJoint(modelRenderer13, modelBox7, list7));
      ModelPart leftArm = this.getLeftArm();
      n = this.getLeftArmCubeIndex();
      SkeletonBoxConsumer skeletonBoxConsumer8 = (modelRenderer15, modelBox8, list8) -> {
         float boxCenterX2 = this.getBoxCenterX(modelBox8);
         float boxCenterZ2 = this.getBoxCenterZ(modelBox8);
         this.addTransformedVertex(boxCenterX2, this.getTopY(list8), boxCenterZ2);
         this.addTransformedVertex(boxCenterX2, this.getBottomY(list8) + f2, boxCenterZ2);
         this.flushLineStrip();
      };
      this.withPartTransform(leftArm, n, skeletonBoxConsumer8);
   }

   public void withPartTransform(ModelPart modelRenderer, int n, SkeletonBoxConsumer skeletonBoxConsumer) {
      GlStateManager.pushMatrix();
      GL11.glLoadMatrix(MODELVIEW_MATRIX_BUFFER);
      List cubeList = modelRenderer.boxes;
      double d = 0.0625;
      GlStateManager.translatef(modelRenderer.translateX, modelRenderer.translateY, modelRenderer.translateZ);
      boolean flag = modelRenderer.scaleX != 1.0F || modelRenderer.scaleY != 1.0F || modelRenderer.scaleZ != 1.0F;
      ((Buffer)this.partMatrixBuffer).clear();
      if (modelRenderer.rotationX != 0.0F || modelRenderer.rotationY != 0.0F || modelRenderer.rotationZ != 0.0F) {
         GlStateManager.translated(modelRenderer.x * d, modelRenderer.y * d, modelRenderer.z * d);
         if (modelRenderer.rotationZ != 0.0F) {
            GlStateManager.rotatef(modelRenderer.rotationZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         if (modelRenderer.rotationY != 0.0F) {
            GlStateManager.rotatef(modelRenderer.rotationY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (modelRenderer.rotationX != 0.0F) {
            GlStateManager.rotatef(modelRenderer.rotationX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (flag) {
            GlStateManager.scalef(modelRenderer.scaleX, modelRenderer.scaleY, modelRenderer.scaleZ);
         }

         GL11.glGetFloat(2982, this.partMatrixBuffer);
         if (flag) {
            GlStateManager.scalef(1.0F / modelRenderer.scaleX, 1.0F / modelRenderer.scaleY, 1.0F / modelRenderer.scaleZ);
         }

         if (modelRenderer.rotationX != 0.0F) {
            GlStateManager.rotatef(-modelRenderer.rotationX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (modelRenderer.rotationY != 0.0F) {
            GlStateManager.rotatef(-modelRenderer.rotationY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (modelRenderer.rotationZ != 0.0F) {
            GlStateManager.rotatef(-modelRenderer.rotationZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         GlStateManager.translated(-modelRenderer.x * d, -modelRenderer.y * d, -modelRenderer.z * d);
      } else if (modelRenderer.x == 0.0F && modelRenderer.y == 0.0F && modelRenderer.z == 0.0F) {
         if (flag) {
            GlStateManager.scalef(modelRenderer.scaleX, modelRenderer.scaleY, modelRenderer.scaleZ);
         }

         GL11.glGetFloat(2982, this.partMatrixBuffer);
         if (flag) {
            GlStateManager.scalef(1.0F / modelRenderer.scaleX, 1.0F / modelRenderer.scaleY, 1.0F / modelRenderer.scaleZ);
         }
      } else {
         GlStateManager.translated(modelRenderer.x * d, modelRenderer.y * d, modelRenderer.z * d);
         if (flag) {
            GlStateManager.scalef(modelRenderer.scaleX, modelRenderer.scaleY, modelRenderer.scaleZ);
         }

         GL11.glGetFloat(2982, this.partMatrixBuffer);
         if (flag) {
            GlStateManager.scalef(1.0F / modelRenderer.scaleX, 1.0F / modelRenderer.scaleY, 1.0F / modelRenderer.scaleZ);
         }

         GlStateManager.translated(-modelRenderer.x * d, -modelRenderer.y * d, -modelRenderer.z * d);
      }

      GlStateManager.translatef(-modelRenderer.translateX, -modelRenderer.translateY, -modelRenderer.translateZ);
      GlStateManager.popMatrix();
      skeletonBoxConsumer.accept(modelRenderer, (Box)cubeList.get(n), cubeList);
   }

   public void addTransformedVertex(float f, float f2, float f3) {
      if (this.vertexCoordIndex + 3 >= this.vertexCoords.length - 2) {
         this.vertexCoords = Arrays.copyOf(this.vertexCoords, this.vertexCoords.length * 2);
      }

      this.vertexCoords[this.vertexCoordIndex] = this.partMatrixBuffer.get(0) * f
         + this.partMatrixBuffer.get(4) * f2
         + this.partMatrixBuffer.get(8) * f3
         + this.partMatrixBuffer.get(12);
      this.vertexCoords[this.vertexCoordIndex + 1] = this.partMatrixBuffer.get(1) * f
         + this.partMatrixBuffer.get(5) * f2
         + this.partMatrixBuffer.get(9) * f3
         + this.partMatrixBuffer.get(13);
      this.vertexCoords[this.vertexCoordIndex + 2] = this.partMatrixBuffer.get(2) * f
         + this.partMatrixBuffer.get(6) * f2
         + this.partMatrixBuffer.get(10) * f3
         + this.partMatrixBuffer.get(14);
      this.vertexCoordIndex += 3;
   }

   public void flushLineStrip() {
      if (this.vertexCoordIndex > 0) {
         Tesselator instance = Tesselator.getInstance();
         BufferBuilder worldRenderer = instance.getBuffer();
         worldRenderer.begin(3, DefaultVertexFormat.POSITION);

         for (int i = 0; i < this.vertexCoordIndex; i += 3) {
            worldRenderer.vertex(this.vertexCoords[i], this.vertexCoords[i + 1], this.vertexCoords[i + 2]).nextVertex();
         }

         instance.end();
      }

      this.vertexCoordIndex = 0;
   }

   public float getBoxCenterX(Box modelBox) {
      float posX2 = modelBox.maxX;
      return this.midpoint(modelBox.minX, posX2) / 16.0F;
   }

   public float getBoxCenterZ(Box modelBox) {
      float posZ2 = modelBox.maxZ;
      return this.midpoint(modelBox.minZ, posZ2) / 16.0F;
   }

   public float midpoint(float f, float f2) {
      return f + (f2 - f) * 0.5F;
   }

   public float getTopY(List list) {
      return ((Box)list.get(0)).minY / 16.0F;
   }

   public float getBottomY(List list) {
      return ((Box)list.get(list.size() - 1)).maxY / 16.0F;
   }

   public static void captureModelViewMatrix() {
      GL11.glGetFloat(2982, MODELVIEW_MATRIX_BUFFER);
   }

   public final ModelPart getHead() {
      return this.getHead(this.currentModel);
   }

   public final ModelPart getBody() {
      return this.getBody(this.currentModel);
   }

   public final ModelPart getRightLeg() {
      return this.getRightLeg(this.currentModel);
   }

   public final ModelPart getLeftLeg() {
      return this.getLeftLeg(this.currentModel);
   }

   public final ModelPart getRightArm() {
      return this.getRightArm(this.currentModel);
   }

   public final ModelPart getLeftArm() {
      return this.getLeftArm(this.currentModel);
   }

   public abstract ModelPart getHead(Model var1);

   public abstract ModelPart getBody(Model var1);

   public abstract ModelPart getRightLeg(Model var1);

   public abstract ModelPart getLeftLeg(Model var1);

   public abstract ModelPart getRightArm(Model var1);

   public abstract ModelPart getLeftArm(Model var1);

   public int getRightArmCubeIndex() {
      return 0;
   }

   public int getLeftArmCubeIndex() {
      return 0;
   }

   public float getBodyBottomOffset() {
      return 0.0F;
   }

   private void emitBodyTopJoint(ModelPart modelRenderer, Box modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getTopY(list), boxCenterZ);
   }

   private void emitRightArmBone(float f, ModelPart modelRenderer, Box modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getBottomY(list) + f, boxCenterZ);
      this.addTransformedVertex(boxCenterX, this.getTopY(list), boxCenterZ);
   }

   private void emitLeftLegBone(float f, ModelPart modelRenderer, Box modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getTopY(list), boxCenterZ);
      this.addTransformedVertex(boxCenterX, this.getBottomY(list) + f, boxCenterZ);
      this.flushLineStrip();
   }

   private void emitBodyBottomJoint(ModelPart modelRenderer, Box modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getBottomY(list) + this.getBodyBottomOffset(), boxCenterZ);
   }

   private void emitRightLegBone(float f, ModelPart modelRenderer, Box modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getBottomY(list) + f, boxCenterZ);
      this.addTransformedVertex(boxCenterX, this.getTopY(list), boxCenterZ);
   }

   private void emitHeadJoint(float f, ModelPart modelRenderer, Box modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getTopY(list) + f, boxCenterZ);
   }
}
