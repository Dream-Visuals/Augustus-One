package net.augustus.render;

import fr.augustusfabric.added.GlStateManagerStatics;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.augustus.utils.render.ShaderRenderPass;
import net.minecraft.unmapped.C_37925375;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class GlStateSnapshot {
   public boolean polygonOffsetEnabled;
   private float colorAlpha;
   private RenderPassTask restoreCallback;
   public float lineWidth;
   public int[] boundTextureIds;
   public boolean[] lightsEnabled = new boolean[8];
   public int colorMaterialMode;
   public boolean alphaTestEnabled;
   public int blendSrcRgb;
   public float fogStart;
   public boolean colorMaterialEnabled;
   public float pointSize;
   public int activeTextureUnit;
   public boolean rescaleNormalEnabled;
   public boolean blendEnabled;
   public int shadeModel;
   public boolean[] textureUnitsEnabled = new boolean[32];
   public boolean depthTestEnabled;
   public boolean cullEnabled;
   public int blendDstAlpha;
   public int blendDstFactor;
   public boolean depthMask;
   public int blendSrcAlpha;
   public float polygonOffsetUnits;
   public boolean lightingEnabled;
   public boolean colorLogicEnabled;
   public float fogDensity;
   public float alphaRef;
   public int colorMaterialFace;
   public boolean normalizeEnabled;
   private final FloatBuffer modelViewMatrix;
   public boolean lineSmoothEnabled;
   public boolean pointSmoothEnabled;
   public int depthFunc;
   private float colorBlue;
   private final IntBuffer viewportBuffer;
   private float colorGreen;
   public int blendDstRgb;
   public boolean fogEnabled;
   public int cullMode;
   private final FloatBuffer projectionMatrix;
   private float colorRed;
   public int fogMode;
   public int blendSrcFactor;
   public int alphaFunc;
   public int colorLogicOp;
   public float fogEnd;
   public float polygonOffsetFactor;

   private boolean matricesEqual(FloatBuffer floatBuffer, FloatBuffer floatBuffer2) {
      if (floatBuffer.capacity() != floatBuffer2.capacity()) {
         return false;
      } else {
         for (int i = 0; i < floatBuffer.capacity(); i++) {
            if (Math.abs(floatBuffer.get(i) - floatBuffer2.get(i)) > 0.001F) {
               return false;
            }
         }

         return true;
      }
   }

   public void printStateDiff(String str) {
      StringBuilder sb = new StringBuilder();
      sb.append("\n====== State Difference Check [" + str + "] ======\n");
      boolean flag = false;
      float red = C_37925375.f_82897829.f_50730622;
      if (this.floatDiffers(this.colorRed, red)) {
         sb.append(String.format("  DIFF Color Red: Snapshot=%.2f, Current=%.2f\n", this.colorRed, C_37925375.f_82897829.f_50730622));
         flag = true;
      }

      float green = C_37925375.f_82897829.f_19852135;
      if (this.floatDiffers(this.colorGreen, green)) {
         sb.append(String.format("  DIFF Color Green: Snapshot=%.2f, Current=%.2f\n", this.colorGreen, C_37925375.f_82897829.f_19852135));
         flag = true;
      }

      float blue = C_37925375.f_82897829.f_24032310;
      if (this.floatDiffers(this.colorBlue, blue)) {
         sb.append(String.format("  DIFF Color Blue: Snapshot=%.2f, Current=%.2f\n", this.colorBlue, C_37925375.f_82897829.f_24032310));
         flag = true;
      }

      float alpha = C_37925375.f_82897829.f_38592913;
      if (this.floatDiffers(this.colorAlpha, alpha)) {
         sb.append(String.format("  DIFF Color Alpha: Snapshot=%.2f, Current=%.2f\n", this.colorAlpha, C_37925375.f_82897829.f_38592913));
         flag = true;
      }

      boolean isAlphaEnabled = GlStateManagerStatics.isAlphaEnabled();
      if (this.alphaTestEnabled != isAlphaEnabled) {
         sb.append("  DIFF Alpha Enabled: Snapshot=" + this.alphaTestEnabled + ", Current=" + isAlphaEnabled + "\n");
         flag = true;
      }

      int alphaFunc2 = GlStateManagerStatics.getAlphaFunc();
      if (this.alphaFunc != alphaFunc2) {
         sb.append("  DIFF Alpha Func: Snapshot=" + this.alphaFunc + ", Current=" + alphaFunc2 + "\n");
         flag = true;
      }

      float alphaRef2 = GlStateManagerStatics.getAlphaRef();
      if (this.floatDiffers(this.alphaRef, alphaRef2)) {
         sb.append("  DIFF Alpha Ref: Snapshot=" + this.alphaRef + ", Current=" + alphaRef2 + "\n");
         flag = true;
      }

      boolean isLightingEnabled = GlStateManagerStatics.isLightingEnabled();
      if (this.lightingEnabled != isLightingEnabled) {
         sb.append("  DIFF Lighting Enabled: Snapshot=" + this.lightingEnabled + ", Current=" + isLightingEnabled + "\n");
         flag = true;
      }

      for (int i = 0; i < 8; i++) {
         boolean isLightEnabled = GlStateManagerStatics.isLightEnabled(i);
         if (this.lightsEnabled[i] != isLightEnabled) {
            sb.append("  DIFF Light[" + i + "] Enabled: Snapshot=" + this.lightsEnabled[i] + ", Current=" + isLightEnabled + "\n");
            flag = true;
         }
      }

      boolean isColorMaterialEnabled = GlStateManagerStatics.isColorMaterialEnabled();
      if (this.colorMaterialEnabled != isColorMaterialEnabled) {
         sb.append("  DIFF ColorMaterial Enabled: Snapshot=" + this.colorMaterialEnabled + ", Current=" + isColorMaterialEnabled + "\n");
         flag = true;
      }

      boolean isBlendEnabled = GlStateManagerStatics.isBlendEnabled();
      if (this.blendEnabled != isBlendEnabled) {
         sb.append("  DIFF Blend Enabled: Snapshot=" + this.blendEnabled + ", Current=" + isBlendEnabled + "\n");
         flag = true;
      }

      int blendSrcFactor2 = GlStateManagerStatics.getBlendSrcFactor();
      int blendDstFactor2 = GlStateManagerStatics.getBlendDstFactor();
      int blendSrcFactorAlpha = GlStateManagerStatics.getBlendSrcFactorAlpha();
      int blendDstFactorAlpha = GlStateManagerStatics.getBlendDstFactorAlpha();
      if (this.blendSrcRgb != blendSrcFactor2) {
         sb.append("  DIFF Blend Src RGB: Snapshot=" + this.blendSrcRgb + ", Current=" + blendSrcFactor2 + "\n");
         flag = true;
      }

      if (this.blendDstRgb != blendDstFactor2) {
         sb.append("  DIFF Blend Dst RGB: Snapshot=" + this.blendDstRgb + ", Current=" + blendDstFactor2 + "\n");
         flag = true;
      }

      if (this.blendSrcAlpha != blendSrcFactorAlpha) {
         sb.append("  DIFF Blend Src Alpha: Snapshot=" + this.blendSrcAlpha + ", Current=" + blendSrcFactorAlpha + "\n");
         flag = true;
      }

      if (this.blendDstAlpha != blendDstFactorAlpha) {
         sb.append("  DIFF Blend Dst Alpha: Snapshot=" + this.blendDstAlpha + ", Current=" + blendDstFactorAlpha + "\n");
         flag = true;
      }

      boolean isDepthEnabled = GlStateManagerStatics.isDepthEnabled();
      if (this.depthTestEnabled != isDepthEnabled) {
         sb.append("  DIFF DepthTest Enabled: Snapshot=" + this.depthTestEnabled + ", Current=" + isDepthEnabled + "\n");
         flag = true;
      }

      int depthFunc2 = GlStateManagerStatics.getDepthFunc();
      if (this.depthFunc != depthFunc2) {
         sb.append("  DIFF Depth Func: Snapshot=" + this.depthFunc + ", Current=" + depthFunc2 + "\n");
         flag = true;
      }

      boolean isDepthMaskEnabled = GlStateManagerStatics.isDepthMaskEnabled();
      if (this.depthMask != isDepthMaskEnabled) {
         sb.append("  DIFF DepthMask: Snapshot=" + this.depthMask + ", Current=" + isDepthMaskEnabled + "\n");
         flag = true;
      }

      boolean isFogEnabled = GlStateManagerStatics.isFogEnabled();
      if (this.fogEnabled != isFogEnabled) {
         sb.append("  DIFF Fog Enabled: Snapshot=" + this.fogEnabled + ", Current=" + isFogEnabled + "\n");
         flag = true;
      }

      boolean isCullEnabled = GlStateManagerStatics.isCullEnabled();
      if (this.cullEnabled != isCullEnabled) {
         sb.append("  DIFF Cull Enabled: Snapshot=" + this.cullEnabled + ", Current=" + isCullEnabled + "\n");
         flag = true;
      }

      int cullFaceMode = GlStateManagerStatics.getCullFaceMode();
      if (this.cullMode != cullFaceMode) {
         sb.append("  DIFF Cull Mode: Snapshot=" + this.cullMode + ", Current=" + cullFaceMode + "\n");
         flag = true;
      }

      for (int j = 0; j < 8; j++) {
         boolean isTexture2DEnabled = GlStateManagerStatics.isTexture2DEnabled(j);
         if (this.textureUnitsEnabled[j] != isTexture2DEnabled) {
            sb.append("  DIFF TextureUnit[" + j + "] Enabled: Snapshot=" + this.textureUnitsEnabled[j] + ", Current=" + isTexture2DEnabled + "\n");
            flag = true;
         }

         int boundTexture = GlStateManagerStatics.getBoundTexture(j);
         if (this.boundTextureIds[j] != boundTexture) {
            sb.append("  DIFF TextureUnit[" + j + "] Bound ID: Snapshot=" + this.boundTextureIds[j] + ", Current=" + boundTexture + "\n");
            flag = true;
         }
      }

      int activeTextureUnit2 = GlStateManagerStatics.getActiveTextureUnit();
      if (this.activeTextureUnit != activeTextureUnit2) {
         sb.append("  DIFF Active Texture Unit: Snapshot=" + this.activeTextureUnit + ", Current=" + activeTextureUnit2 + "\n");
         flag = true;
      }

      float f = GL11.glGetFloat(2849);
      if (this.floatDiffers(this.lineWidth, f)) {
         sb.append("  DIFF Line Width: Snapshot=" + this.lineWidth + ", Current=" + f + "\n");
         flag = true;
      }

      FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(2982, floatBuffer);
      if (!this.matricesEqual(this.modelViewMatrix, floatBuffer)) {
         sb.append("  DIFF ModelView Matrix has changed.\n");
         flag = true;
      }

      FloatBuffer floatBuffer2 = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(2983, floatBuffer2);
      if (!this.matricesEqual(this.projectionMatrix, floatBuffer2)) {
         sb.append("  DIFF Projection Matrix has changed.\n");
         flag = true;
      }

      if (!flag) {
         sb.append("  No differences found (State matches Snapshot).\n");
      }

      sb.append("==================================================\n");
      System.out.println(sb.toString());
   }

   public void capture(RenderPassTask renderPassTask) {
      this.restoreCallback = renderPassTask;
      this.colorRed = C_37925375.f_82897829.f_50730622;
      this.colorGreen = C_37925375.f_82897829.f_19852135;
      this.colorBlue = C_37925375.f_82897829.f_24032310;
      this.colorAlpha = C_37925375.f_82897829.f_38592913;
      int n = GL11.glGetInteger(2976);
      this.alphaTestEnabled = GlStateManagerStatics.isAlphaEnabled();
      this.alphaFunc = GlStateManagerStatics.getAlphaFunc();
      this.alphaRef = GlStateManagerStatics.getAlphaRef();
      this.lightingEnabled = GlStateManagerStatics.isLightingEnabled();

      for (int i = 0; i < 8; i++) {
         this.lightsEnabled[i] = GlStateManagerStatics.isLightEnabled(i);
      }

      this.colorMaterialEnabled = GlStateManagerStatics.isColorMaterialEnabled();
      this.colorMaterialFace = GlStateManagerStatics.getColorMaterialFace();
      this.colorMaterialMode = GlStateManagerStatics.getColorMaterialMode();
      this.blendEnabled = GlStateManagerStatics.isBlendEnabled();
      this.blendSrcFactor = GlStateManagerStatics.getBlendSrcFactor();
      this.blendDstFactor = GlStateManagerStatics.getBlendDstFactor();
      this.blendSrcRgb = GlStateManagerStatics.getBlendSrcFactor();
      this.blendDstRgb = GlStateManagerStatics.getBlendDstFactor();
      this.blendSrcAlpha = GlStateManagerStatics.getBlendSrcFactorAlpha();
      this.blendDstAlpha = GlStateManagerStatics.getBlendDstFactorAlpha();
      this.depthTestEnabled = GlStateManagerStatics.isDepthEnabled();
      this.depthFunc = GlStateManagerStatics.getDepthFunc();
      this.depthMask = GlStateManagerStatics.isDepthMaskEnabled();
      this.fogEnabled = GlStateManagerStatics.isFogEnabled();
      this.fogMode = GlStateManagerStatics.getFogMode();
      this.fogDensity = GlStateManagerStatics.getFogDensity();
      this.fogStart = GlStateManagerStatics.getFogStart();
      this.fogEnd = GlStateManagerStatics.getFogEnd();
      this.cullEnabled = GlStateManagerStatics.isCullEnabled();
      this.cullMode = GlStateManagerStatics.getCullFaceMode();
      this.polygonOffsetEnabled = GlStateManagerStatics.isPolygonOffsetEnabled();
      this.polygonOffsetFactor = GlStateManagerStatics.getPolygonOffsetFactor();
      this.polygonOffsetUnits = GlStateManagerStatics.getPolygonOffsetUnits();
      this.colorLogicEnabled = GlStateManagerStatics.isColorLogicEnabled();
      this.colorLogicOp = GlStateManagerStatics.getColorLogicOp();
      this.normalizeEnabled = GlStateManagerStatics.isNormalizeEnabled();
      this.rescaleNormalEnabled = GlStateManagerStatics.isRescaleNormalEnabled();
      this.shadeModel = GlStateManagerStatics.getActiveShadeModel();

      for (int j = 0; j < 8; j++) {
         this.textureUnitsEnabled[j] = GlStateManagerStatics.isTexture2DEnabled(j);
         this.boundTextureIds[j] = GlStateManagerStatics.getBoundTexture(j);
      }

      this.activeTextureUnit = GlStateManagerStatics.getActiveTextureUnit();
      ((Buffer)this.modelViewMatrix).clear();
      ((Buffer)this.projectionMatrix).clear();
      GL11.glGetFloat(2982, this.modelViewMatrix);
      GL11.glGetFloat(2983, this.projectionMatrix);
      this.lineWidth = GL11.glGetFloat(2849);
      this.pointSize = GL11.glGetFloat(2833);
      this.lineSmoothEnabled = GL11.glIsEnabled(2848);
      this.pointSmoothEnabled = GL11.glIsEnabled(2832);
      GL11.glGetInteger(2978, this.viewportBuffer);
      GL11.glMatrixMode(n);
   }

   public void restore(ShaderRenderPass shaderRenderPass) {
      int n = GL11.glGetInteger(2976);
      GL11.glViewport(this.viewportBuffer.get(0), this.viewportBuffer.get(1), this.viewportBuffer.get(2), this.viewportBuffer.get(3));
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glLoadMatrix(this.projectionMatrix);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glLoadMatrix(this.modelViewMatrix);
      GL11.glMatrixMode(n);
      C_37925375.m_46595713();
      C_37925375.m_64365553(this.colorRed, this.colorGreen, this.colorBlue, this.colorAlpha);
      if (this.alphaTestEnabled) {
         C_37925375.m_65692258();
      } else {
         C_37925375.m_34926523();
      }

      C_37925375.m_65380947(this.alphaFunc, this.alphaRef);
      if (this.lightingEnabled) {
         C_37925375.m_58735801();
      } else {
         C_37925375.m_04437956();
      }

      for (int i = 0; i < 8; i++) {
         if (this.lightsEnabled[i]) {
            C_37925375.m_39744458(i);
         } else {
            C_37925375.m_33324377(i);
         }
      }

      if (this.colorMaterialEnabled) {
         C_37925375.m_60522809();
      } else {
         C_37925375.m_71790378();
      }

      C_37925375.m_36138394(this.colorMaterialFace, this.colorMaterialMode);
      if (this.blendEnabled) {
         C_37925375.m_94088189();
      } else {
         C_37925375.m_72824863();
      }

      C_37925375.m_55656894(this.blendSrcRgb, this.blendDstRgb, this.blendSrcAlpha, this.blendDstAlpha);
      if (this.depthTestEnabled) {
         C_37925375.m_62426402();
      } else {
         C_37925375.m_21251773();
      }

      C_37925375.m_85656715(this.depthFunc);
      C_37925375.m_94091499(this.depthMask);
      if (this.fogEnabled) {
         C_37925375.m_95177463();
      } else {
         C_37925375.m_31619385();
      }

      C_37925375.m_53945506(this.fogMode);
      C_37925375.m_42286697(this.fogDensity);
      C_37925375.m_66720540(this.fogStart);
      C_37925375.m_72576272(this.fogEnd);
      if (this.cullEnabled) {
         C_37925375.m_15324905();
      } else {
         C_37925375.m_96682108();
      }

      C_37925375.m_87800947(this.cullMode);
      if (this.polygonOffsetEnabled) {
         C_37925375.m_23346504();
      } else {
         C_37925375.m_78776460();
      }

      C_37925375.m_46775712(this.polygonOffsetFactor, this.polygonOffsetUnits);
      if (this.colorLogicEnabled) {
         C_37925375.m_59888575();
      } else {
         C_37925375.m_39598186();
      }

      C_37925375.m_53319513(this.colorLogicOp);
      if (this.normalizeEnabled) {
         C_37925375.m_48861109();
      } else {
         C_37925375.m_94175814();
      }

      if (this.rescaleNormalEnabled) {
         C_37925375.m_64123799();
      } else {
         C_37925375.m_73776498();
      }

      C_37925375.m_10475227(this.shadeModel);

      for (int j = 0; j < 8; j++) {
         if (this.textureUnitsEnabled[j]) {
            GlStateManagerStatics.enableTexture2D(j);
         } else {
            GlStateManagerStatics.disableTexture2D(j);
         }

         C_37925375.m_20466433(this.boundTextureIds[j]);
      }

      C_37925375.m_79158255(this.activeTextureUnit);
      GL11.glLineWidth(this.lineWidth);
      GL11.glPointSize(this.pointSize);
      if (this.lineSmoothEnabled) {
         GL11.glEnable(2848);
      } else {
         GL11.glDisable(2848);
      }

      if (this.pointSmoothEnabled) {
         GL11.glEnable(2832);
      } else {
         GL11.glDisable(2832);
      }

      if (this.restoreCallback != null) {
         this.restoreCallback.execute(shaderRenderPass);
      }
   }

   public GlStateSnapshot() {
      this.boundTextureIds = new int[32];
      this.modelViewMatrix = BufferUtils.createFloatBuffer(16);
      this.projectionMatrix = BufferUtils.createFloatBuffer(16);
      this.viewportBuffer = BufferUtils.createIntBuffer(16);
   }

   public static void dumpCurrentGlState(String str) {
      StringBuilder sb = new StringBuilder();
      sb.append("\n▓▓▓▓▓▓ GL STATE DUMP [" + str + "] ▓▓▓▓▓▓\n");
      sb.append(" [General]\n");
      sb.append(
         String.format(
            "  Color: R=%.2f, G=%.2f, B=%.2f, A=%.2f\n",
            C_37925375.f_82897829.f_50730622,
            C_37925375.f_82897829.f_19852135,
            C_37925375.f_82897829.f_24032310,
            C_37925375.f_82897829.f_38592913
         )
      );
      sb.append(
         String.format(
            "  Alpha Test: %b (Func: %d, Ref: %.2f)\n",
            GlStateManagerStatics.isAlphaEnabled(),
            GlStateManagerStatics.getAlphaFunc(),
            GlStateManagerStatics.getAlphaRef()
         )
      );
      sb.append(
         String.format(
            "  Blend: %b (Src: %d, Dst: %d, SrcAlpha: %d, DstAlpha: %d)\n",
            GlStateManagerStatics.isBlendEnabled(),
            GlStateManagerStatics.getBlendSrcFactor(),
            GlStateManagerStatics.getBlendDstFactor(),
            GlStateManagerStatics.getBlendSrcFactorAlpha(),
            GlStateManagerStatics.getBlendDstFactorAlpha()
         )
      );
      sb.append(" [Depth & Geometry]\n");
      sb.append(
         String.format(
            "  Depth Test: %b (Func: %d, Mask: %b)\n",
            GlStateManagerStatics.isDepthEnabled(),
            GlStateManagerStatics.getDepthFunc(),
            GlStateManagerStatics.isDepthMaskEnabled()
         )
      );
      sb.append(String.format("  Cull Face: %b (Mode: %d)\n", GlStateManagerStatics.isCullEnabled(), GlStateManagerStatics.getCullFaceMode()));
      sb.append(
         String.format(
            "  Polygon Offset: %b (Factor: %.2f, Units: %.2f)\n",
            GlStateManagerStatics.isPolygonOffsetEnabled(),
            GlStateManagerStatics.getPolygonOffsetFactor(),
            GlStateManagerStatics.getPolygonOffsetUnits()
         )
      );
      sb.append(
         String.format(
            "  Fog: %b (Mode: %d, Density: %.2f, Start: %.2f, End: %.2f)\n",
            GlStateManagerStatics.isFogEnabled(),
            GlStateManagerStatics.getFogMode(),
            GlStateManagerStatics.getFogDensity(),
            GlStateManagerStatics.getFogStart(),
            GlStateManagerStatics.getFogEnd()
         )
      );
      sb.append(" [Lighting]\n");
      sb.append(String.format("  Lighting Enabled: %b\n", GlStateManagerStatics.isLightingEnabled()));
      sb.append(
         String.format(
            "  Color Material: %b (Face: %d, Mode: %d)\n",
            GlStateManagerStatics.isColorMaterialEnabled(),
            GlStateManagerStatics.getColorMaterialFace(),
            GlStateManagerStatics.getColorMaterialMode()
         )
      );
      sb.append(String.format("  Shade Model: %d\n", GlStateManagerStatics.getActiveShadeModel()));
      sb.append("  Lights: ");

      for (int i = 0; i < 8; i++) {
         if (GlStateManagerStatics.isLightEnabled(i)) {
            sb.append("[").append(i).append(":ON] ");
         }
      }

      sb.append("\n");
      sb.append(" [Textures]\n");
      sb.append("  Active Unit: ").append(GlStateManagerStatics.getActiveTextureUnit()).append("\n");
      boolean flag = false;

      for (int j = 0; j < 8; j++) {
         boolean isTexture2DEnabled = GlStateManagerStatics.isTexture2DEnabled(j);
         int boundTexture = GlStateManagerStatics.getBoundTexture(j);
         if (isTexture2DEnabled || boundTexture != 0) {
            sb.append(String.format("  Unit %d: Enabled=%-5b BoundID=%d\n", j, isTexture2DEnabled, boundTexture));
            flag = true;
         }
      }

      if (!flag) {
         sb.append("  (No textures enabled or bound)\n");
      }

      sb.append(" [Misc]\n");
      sb.append(String.format("  Line: Width=%.2f, Smooth=%b\n", GL11.glGetFloat(2849), GL11.glIsEnabled(2848)));
      sb.append(String.format("  Point: Size=%.2f, Smooth=%b\n", GL11.glGetFloat(2833), GL11.glIsEnabled(2832)));
      sb.append(String.format("  Color Logic: %b (Op: %d)\n", GlStateManagerStatics.isColorLogicEnabled(), GlStateManagerStatics.getColorLogicOp()));
      sb.append(
         String.format("  Normalize: %b, RescaleNormal: %b\n", GlStateManagerStatics.isNormalizeEnabled(), GlStateManagerStatics.isRescaleNormalEnabled())
      );
      IntBuffer intBuffer = BufferUtils.createIntBuffer(16);
      GL11.glGetInteger(2978, intBuffer);
      sb.append(String.format(" [Viewport] X=%d, Y=%d, W=%d, H=%d\n", intBuffer.get(0), intBuffer.get(1), intBuffer.get(2), intBuffer.get(3)));
      sb.append("▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓\n");
      System.out.println(sb.toString());
   }

   private boolean floatDiffers(float f, float f2) {
      return Math.abs(f - f2) > 0.001F;
   }

   public static void checkGlStateDesync(String str) {
      StringBuilder sb = new StringBuilder();
      sb.append("\n====== GL State Desync Check [" + str + "] ======\n");
      boolean flag = false;
      boolean isTexture2DEnabled = GlStateManagerStatics.isTexture2DEnabled();
      boolean flag2 = GL11.glIsEnabled(3553);
      if (isTexture2DEnabled != flag2) {
         sb.append("  DESYNC Texture2D: GlStateManager=" + isTexture2DEnabled + " GL11=" + flag2 + "\n");
         flag = true;
      }

      int boundTexture = GlStateManagerStatics.getBoundTexture();
      int n = GL11.glGetInteger(32873);
      if (boundTexture != n) {
         sb.append("  DESYNC BoundTexture: GlStateManager=" + boundTexture + " GL11=" + n + "\n");
         flag = true;
      }

      boolean isBlendEnabled = GlStateManagerStatics.isBlendEnabled();
      boolean flag3 = GL11.glIsEnabled(3042);
      if (isBlendEnabled != flag3) {
         sb.append("  DESYNC Blend: GlStateManager=" + isBlendEnabled + " GL11=" + flag3 + "\n");
         flag = true;
      }

      int n2 = GL11.glGetInteger(3041);
      int n3 = GL11.glGetInteger(3040);
      int blendSrcFactor2 = GlStateManagerStatics.getBlendSrcFactor();
      int blendDstFactor2 = GlStateManagerStatics.getBlendDstFactor();
      if (blendSrcFactor2 != n2 || blendDstFactor2 != n3) {
         sb.append("  DESYNC BlendFunc: GlStateManager src=" + blendSrcFactor2 + " dst=" + blendDstFactor2 + " GL11 src=" + n2 + " dst=" + n3 + "\n");
         flag = true;
      }

      int blendSrcFactor3 = GlStateManagerStatics.getBlendSrcFactor();
      int blendDstFactor3 = GlStateManagerStatics.getBlendDstFactor();
      int blendSrcFactorAlpha = GlStateManagerStatics.getBlendSrcFactorAlpha();
      int blendDstFactorAlpha = GlStateManagerStatics.getBlendDstFactorAlpha();
      int n4 = GL11.glGetInteger(32969);
      int n5 = GL11.glGetInteger(32968);
      int n6 = GL11.glGetInteger(32971);
      int n7 = GL11.glGetInteger(32970);
      if (blendSrcFactor3 != n4 || blendDstFactor3 != n5 || blendSrcFactorAlpha != n6 || blendDstFactorAlpha != n7) {
         sb.append(
            "  DESYNC BlendFunc try: GlStateManager src="
               + blendSrcFactor2
               + " dst="
               + blendDstFactor2
               + " alphaSrc="
               + blendSrcFactorAlpha
               + " alphaDst="
               + blendDstFactorAlpha
               + " GL11 src="
               + n2
               + " dst="
               + n3
               + " alphaSrc="
               + n6
               + " alphaDst="
               + n7
               + "\n"
         );
         flag = true;
      }

      boolean isAlphaEnabled = GlStateManagerStatics.isAlphaEnabled();
      boolean flag4 = GL11.glIsEnabled(3008);
      if (isAlphaEnabled != flag4) {
         sb.append("  DESYNC AlphaTest: GlStateManager=" + isAlphaEnabled + " GL11=" + flag4 + "\n");
         flag = true;
      }

      int alphaFunc2 = GlStateManagerStatics.getAlphaFunc();
      float alphaRef2 = GlStateManagerStatics.getAlphaRef();
      int n8 = GL11.glGetInteger(3009);
      float f = GL11.glGetFloat(3010);
      if (alphaFunc2 != n8 || Math.abs(alphaRef2 - f) > 0.001F) {
         sb.append("  DESYNC AlphaFunc: GlStateManager func=" + alphaFunc2 + " ref=" + alphaRef2 + " GL11 func=" + n8 + " ref=" + f + "\n");
         flag = true;
      }

      boolean isDepthEnabled = GlStateManagerStatics.isDepthEnabled();
      boolean flag5 = GL11.glIsEnabled(2929);
      if (isDepthEnabled != flag5) {
         sb.append("  DESYNC DepthTest: GlStateManager=" + isDepthEnabled + " GL11=" + flag5 + "\n");
         flag = true;
      }

      int depthFunc2 = GlStateManagerStatics.getDepthFunc();
      int n9 = GL11.glGetInteger(2932);
      if (depthFunc2 != n9) {
         sb.append("  DESYNC DepthFunc: GlStateManager=" + depthFunc2 + " GL11=" + n9 + "\n");
         flag = true;
      }

      boolean isDepthMaskEnabled = GlStateManagerStatics.isDepthMaskEnabled();
      boolean flag6 = GL11.glGetBoolean(2930);
      if (isDepthMaskEnabled != flag6) {
         sb.append("  DESYNC DepthMask: GlStateManager=" + isDepthMaskEnabled + " GL11=" + flag6 + "\n");
         flag = true;
      }

      boolean isLightingEnabled = GlStateManagerStatics.isLightingEnabled();
      boolean flag7 = GL11.glIsEnabled(2896);
      if (isLightingEnabled != flag7) {
         sb.append("  DESYNC Lighting: GlStateManager=" + isLightingEnabled + " GL11=" + flag7 + "\n");
         flag = true;
      }

      boolean isCullEnabled = GlStateManagerStatics.isCullEnabled();
      boolean flag8 = GL11.glIsEnabled(2884);
      if (isCullEnabled != flag8) {
         sb.append("  DESYNC CullFace: GlStateManager=" + isCullEnabled + " GL11=" + flag8 + "\n");
         flag = true;
      }

      boolean isFogEnabled = GlStateManagerStatics.isFogEnabled();
      boolean flag9 = GL11.glIsEnabled(2912);
      if (isFogEnabled != flag9) {
         sb.append("  DESYNC Fog: GlStateManager=" + isFogEnabled + " GL11=" + flag9 + "\n");
         flag = true;
      }

      boolean isColorMaterialEnabled = GlStateManagerStatics.isColorMaterialEnabled();
      boolean flag10 = GL11.glIsEnabled(2903);
      if (isColorMaterialEnabled != flag10) {
         sb.append("  DESYNC ColorMaterial: GlStateManager=" + isColorMaterialEnabled + " GL11=" + flag10 + "\n");
         flag = true;
      }

      boolean isNormalizeEnabled = GlStateManagerStatics.isNormalizeEnabled();
      boolean flag11 = GL11.glIsEnabled(2977);
      if (isNormalizeEnabled != flag11) {
         sb.append("  DESYNC Normalize: GlStateManager=" + isNormalizeEnabled + " GL11=" + flag11 + "\n");
         flag = true;
      }

      boolean isColorLogicEnabled = GlStateManagerStatics.isColorLogicEnabled();
      boolean flag12 = GL11.glIsEnabled(3058);
      if (isColorLogicEnabled != flag12) {
         sb.append("  DESYNC ColorLogicOp: GlStateManager=" + isColorLogicEnabled + " GL11=" + flag12 + "\n");
         flag = true;
      }

      boolean isPolygonOffsetEnabled = GlStateManagerStatics.isPolygonOffsetEnabled();
      boolean flag13 = GL11.glIsEnabled(32823);
      if (isPolygonOffsetEnabled != flag13) {
         sb.append("  DESYNC PolygonOffset: GlStateManager=" + isPolygonOffsetEnabled + " GL11=" + flag13 + "\n");
         flag = true;
      }

      FloatBuffer floatBuffer = BufferUtils.createFloatBuffer(16);
      GL11.glGetFloat(2816, floatBuffer);
      float f2 = floatBuffer.get(0);
      float f3 = floatBuffer.get(1);
      float f4 = floatBuffer.get(2);
      float f5 = floatBuffer.get(3);
      float red = C_37925375.f_82897829.f_50730622;
      float green = C_37925375.f_82897829.f_19852135;
      float blue = C_37925375.f_82897829.f_24032310;
      float alpha = C_37925375.f_82897829.f_38592913;
      if (red >= 0.0F
         && green >= 0.0F
         && blue >= 0.0F
         && alpha >= 0.0F
         && (Math.abs(red - f2) > 0.01F || Math.abs(green - f3) > 0.01F || Math.abs(blue - f4) > 0.01F || Math.abs(alpha - f5) > 0.01F)) {
         sb.append(
            String.format("  DESYNC Color: GlStateManager=(%.2f, %.2f, %.2f, %.2f) GL11=(%.2f, %.2f, %.2f, %.2f)\n", red, green, blue, alpha, f2, f3, f4, f5)
         );
         flag = true;
      }

      if (!flag) {
         sb.append("  No desync detected.\n");
      }

      sb.append("================================================\n");
      System.out.println(sb.toString());
   }
}
