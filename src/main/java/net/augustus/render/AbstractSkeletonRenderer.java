package net.augustus.render;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Arrays;
import java.util.List;
import net.minecraft.unmapped.C_36076665;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_67186370;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_96603444;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public abstract class AbstractSkeletonRenderer {
   private C_36076665 currentModel = null;
   private static final FloatBuffer MODELVIEW_MATRIX_BUFFER = BufferUtils.createFloatBuffer(16);
   private final FloatBuffer partMatrixBuffer = BufferUtils.createFloatBuffer(16);
   private float[] vertexCoords = new float[500];
   private int vertexCoordIndex = 0;

   public void renderSkeleton(C_36076665 modelBase, double d, double d2, double d3) {
      this.currentModel = modelBase;
      this.vertexCoordIndex = 0;
      this.renderSkeletonBones((float)d, (float)d2, (float)d3);
   }

   public void renderSkeletonBones(float f, float f2, float f3) {
      this.withPartTransform(this.getHead(), 0, (modelRenderer, modelBox, list) -> this.emitHeadJoint(f, modelRenderer, modelBox, list));
      C_94760802 body = this.getBody();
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
      C_94760802 rightArm = this.getRightArm();
      int n = this.getRightArmCubeIndex();
      this.withPartTransform(rightArm, n, (modelRenderer11, modelBox6, list6) -> this.emitRightArmBone(f2, modelRenderer11, modelBox6, list6));
      this.withPartTransform(this.getBody(), 0, (modelRenderer13, modelBox7, list7) -> this.emitBodyTopJoint(modelRenderer13, modelBox7, list7));
      C_94760802 leftArm = this.getLeftArm();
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

   public void withPartTransform(C_94760802 modelRenderer, int n, SkeletonBoxConsumer skeletonBoxConsumer) {
      C_37925375.m_55305366();
      GL11.glLoadMatrix(MODELVIEW_MATRIX_BUFFER);
      List cubeList = modelRenderer.f_14203554;
      double d = 0.0625;
      C_37925375.m_36201038(modelRenderer.f_45650245, modelRenderer.f_31509258, modelRenderer.f_92520601);
      boolean flag = modelRenderer.scaleX != 1.0F || modelRenderer.scaleY != 1.0F || modelRenderer.scaleZ != 1.0F;
      ((Buffer)this.partMatrixBuffer).clear();
      if (modelRenderer.f_15806199 != 0.0F || modelRenderer.f_79014262 != 0.0F || modelRenderer.f_52640217 != 0.0F) {
         C_37925375.m_89474766(modelRenderer.f_79022849 * d, modelRenderer.f_84162593 * d, modelRenderer.f_99846060 * d);
         if (modelRenderer.f_52640217 != 0.0F) {
            C_37925375.m_51248307(modelRenderer.f_52640217 * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         if (modelRenderer.f_79014262 != 0.0F) {
            C_37925375.m_51248307(modelRenderer.f_79014262 * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (modelRenderer.f_15806199 != 0.0F) {
            C_37925375.m_51248307(modelRenderer.f_15806199 * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (flag) {
            C_37925375.m_77345436(modelRenderer.scaleX, modelRenderer.scaleY, modelRenderer.scaleZ);
         }

         GL11.glGetFloat(2982, this.partMatrixBuffer);
         if (flag) {
            C_37925375.m_77345436(1.0F / modelRenderer.scaleX, 1.0F / modelRenderer.scaleY, 1.0F / modelRenderer.scaleZ);
         }

         if (modelRenderer.f_15806199 != 0.0F) {
            C_37925375.m_51248307(-modelRenderer.f_15806199 * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
         }

         if (modelRenderer.f_79014262 != 0.0F) {
            C_37925375.m_51248307(-modelRenderer.f_79014262 * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
         }

         if (modelRenderer.f_52640217 != 0.0F) {
            C_37925375.m_51248307(-modelRenderer.f_52640217 * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
         }

         C_37925375.m_89474766(-modelRenderer.f_79022849 * d, -modelRenderer.f_84162593 * d, -modelRenderer.f_99846060 * d);
      } else if (modelRenderer.f_79022849 == 0.0F && modelRenderer.f_84162593 == 0.0F && modelRenderer.f_99846060 == 0.0F) {
         if (flag) {
            C_37925375.m_77345436(modelRenderer.scaleX, modelRenderer.scaleY, modelRenderer.scaleZ);
         }

         GL11.glGetFloat(2982, this.partMatrixBuffer);
         if (flag) {
            C_37925375.m_77345436(1.0F / modelRenderer.scaleX, 1.0F / modelRenderer.scaleY, 1.0F / modelRenderer.scaleZ);
         }
      } else {
         C_37925375.m_89474766(modelRenderer.f_79022849 * d, modelRenderer.f_84162593 * d, modelRenderer.f_99846060 * d);
         if (flag) {
            C_37925375.m_77345436(modelRenderer.scaleX, modelRenderer.scaleY, modelRenderer.scaleZ);
         }

         GL11.glGetFloat(2982, this.partMatrixBuffer);
         if (flag) {
            C_37925375.m_77345436(1.0F / modelRenderer.scaleX, 1.0F / modelRenderer.scaleY, 1.0F / modelRenderer.scaleZ);
         }

         C_37925375.m_89474766(-modelRenderer.f_79022849 * d, -modelRenderer.f_84162593 * d, -modelRenderer.f_99846060 * d);
      }

      C_37925375.m_36201038(-modelRenderer.f_45650245, -modelRenderer.f_31509258, -modelRenderer.f_92520601);
      C_37925375.m_23590488();
      skeletonBoxConsumer.accept(modelRenderer, (C_67186370)cubeList.get(n), cubeList);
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
         C_96603444 instance = C_96603444.m_23865043();
         C_93396801 worldRenderer = instance.m_74061400();
         worldRenderer.m_90389466(3, C_90362304.f_63729920);

         for (int i = 0; i < this.vertexCoordIndex; i += 3) {
            worldRenderer.m_07150154(this.vertexCoords[i], this.vertexCoords[i + 1], this.vertexCoords[i + 2]).m_27858740();
         }

         instance.m_70070273();
      }

      this.vertexCoordIndex = 0;
   }

   public float getBoxCenterX(C_67186370 modelBox) {
      float posX2 = modelBox.f_42070855;
      return this.midpoint(modelBox.f_40644007, posX2) / 16.0F;
   }

   public float getBoxCenterZ(C_67186370 modelBox) {
      float posZ2 = modelBox.f_19931009;
      return this.midpoint(modelBox.f_44229910, posZ2) / 16.0F;
   }

   public float midpoint(float f, float f2) {
      return f + (f2 - f) * 0.5F;
   }

   public float getTopY(List list) {
      return ((C_67186370)list.get(0)).f_73985760 / 16.0F;
   }

   public float getBottomY(List list) {
      return ((C_67186370)list.get(list.size() - 1)).f_38487215 / 16.0F;
   }

   public static void captureModelViewMatrix() {
      GL11.glGetFloat(2982, MODELVIEW_MATRIX_BUFFER);
   }

   public final C_94760802 getHead() {
      return this.getHead(this.currentModel);
   }

   public final C_94760802 getBody() {
      return this.getBody(this.currentModel);
   }

   public final C_94760802 getRightLeg() {
      return this.getRightLeg(this.currentModel);
   }

   public final C_94760802 getLeftLeg() {
      return this.getLeftLeg(this.currentModel);
   }

   public final C_94760802 getRightArm() {
      return this.getRightArm(this.currentModel);
   }

   public final C_94760802 getLeftArm() {
      return this.getLeftArm(this.currentModel);
   }

   public abstract C_94760802 getHead(C_36076665 value);

   public abstract C_94760802 getBody(C_36076665 value);

   public abstract C_94760802 getRightLeg(C_36076665 value);

   public abstract C_94760802 getLeftLeg(C_36076665 value);

   public abstract C_94760802 getRightArm(C_36076665 value);

   public abstract C_94760802 getLeftArm(C_36076665 value);

   public int getRightArmCubeIndex() {
      return 0;
   }

   public int getLeftArmCubeIndex() {
      return 0;
   }

   public float getBodyBottomOffset() {
      return 0.0F;
   }

   private void emitBodyTopJoint(C_94760802 modelRenderer, C_67186370 modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getTopY(list), boxCenterZ);
   }

   private void emitRightArmBone(float f, C_94760802 modelRenderer, C_67186370 modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getBottomY(list) + f, boxCenterZ);
      this.addTransformedVertex(boxCenterX, this.getTopY(list), boxCenterZ);
   }

   private void emitLeftLegBone(float f, C_94760802 modelRenderer, C_67186370 modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getTopY(list), boxCenterZ);
      this.addTransformedVertex(boxCenterX, this.getBottomY(list) + f, boxCenterZ);
      this.flushLineStrip();
   }

   private void emitBodyBottomJoint(C_94760802 modelRenderer, C_67186370 modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getBottomY(list) + this.getBodyBottomOffset(), boxCenterZ);
   }

   private void emitRightLegBone(float f, C_94760802 modelRenderer, C_67186370 modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getBottomY(list) + f, boxCenterZ);
      this.addTransformedVertex(boxCenterX, this.getTopY(list), boxCenterZ);
   }

   private void emitHeadJoint(float f, C_94760802 modelRenderer, C_67186370 modelBox, List list) {
      float boxCenterX = this.getBoxCenterX(modelBox);
      float boxCenterZ = this.getBoxCenterZ(modelBox);
      this.addTransformedVertex(boxCenterX, this.getTopY(list) + f, boxCenterZ);
   }
}
