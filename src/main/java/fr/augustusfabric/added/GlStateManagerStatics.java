package fr.augustusfabric.added;

import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.GlBlendState;
import fr.augustusfabric.compat.optifine.LockCounter;
import fr.augustusfabric.compat.optifine.Shaders;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_37925375;
import org.lwjgl.opengl.GL11;

public final class GlStateManagerStatics {
   public static LockCounter blendLock = new LockCounter();
   public static GlBlendState blendLockState = new GlBlendState();
   public static boolean creatingDisplayList = false;

   public static void disableTexture2D(int n) {
      C_37925375.f_60991698[n].f_26155339.m_38415253();
   }

   public static void enableTexture2D(int n) {
      C_37925375.f_60991698[n].f_26155339.m_27328939();
   }

   public static int getActiveShadeModel() {
      return C_37925375.f_67016636;
   }

   public static int getActiveTextureUnit() {
      return C_16155876.f_46745136 + C_37925375.f_25801157;
   }

   public static int getAlphaFunc() {
      return C_37925375.f_09774559.f_68031712;
   }

   public static float getAlphaRef() {
      return C_37925375.f_09774559.f_64542369;
   }

   public static int getBlendDstFactor() {
      return C_37925375.f_11171919.f_42749517;
   }

   public static int getBlendDstFactorAlpha() {
      return C_37925375.f_11171919.f_29619159;
   }

   public static int getBlendSrcFactor() {
      return C_37925375.f_11171919.f_56118113;
   }

   public static int getBlendSrcFactorAlpha() {
      return C_37925375.f_11171919.f_02061329;
   }

   public static int getBoundTexture() {
      return C_37925375.f_60991698[C_37925375.f_25801157].f_53492606;
   }

   public static int getBoundTexture(int n) {
      return C_37925375.f_60991698[n].f_53492606;
   }

   public static int getColorLogicOp() {
      return C_37925375.f_22705972.f_71083349;
   }

   public static int getColorMaterialFace() {
      return C_37925375.f_44606157.f_86478528;
   }

   public static int getColorMaterialMode() {
      return C_37925375.f_44606157.f_30208998;
   }

   public static int getCullFaceMode() {
      return C_37925375.f_53715499.f_73313124;
   }

   public static int getDepthFunc() {
      return C_37925375.f_90299049.f_94822317;
   }

   public static float getFogDensity() {
      return C_37925375.f_18095638.f_32317828;
   }

   public static float getFogEnd() {
      return C_37925375.f_18095638.f_66458409;
   }

   public static int getFogMode() {
      return C_37925375.f_18095638.f_28040132;
   }

   public static float getFogStart() {
      return C_37925375.f_18095638.f_73301823;
   }

   public static float getPolygonOffsetFactor() {
      return C_37925375.f_21281776.f_36040579;
   }

   public static float getPolygonOffsetUnits() {
      return C_37925375.f_21281776.f_74521098;
   }

   public static boolean isAlphaEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_09774559.f_86973981);
   }

   public static boolean isBlendEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_11171919.f_71274619);
   }

   public static boolean isColorLogicEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_22705972.f_61388450);
   }

   public static boolean isColorMaterialEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_44606157.f_93046978);
   }

   public static boolean isCullEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_53715499.f_84476517);
   }

   public static boolean isDepthEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_90299049.f_23100763);
   }

   public static boolean isDepthMaskEnabled() {
      return C_37925375.f_90299049.f_34117181;
   }

   public static boolean isFogEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_18095638.f_89768867);
   }

   public static boolean isLightEnabled(int n) {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_74081068[n]);
   }

   public static boolean isLightingEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_36099229);
   }

   public static boolean isNormalizeEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_01263825);
   }

   public static boolean isPolygonOffsetEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_21281776.f_17651291);
   }

   public static boolean isRescaleNormalEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_83533820);
   }

   public static boolean isTexture2DEnabled() {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_60991698[C_37925375.f_25801157].f_26155339);
   }

   public static boolean isTexture2DEnabled(int n) {
      return GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_60991698[n].f_26155339);
   }

   public static void getBlendState(GlBlendState glBlendState) {
      if (blendLock.isLocked()) {
         glBlendState.setState(blendLockState);
      } else {
         glBlendState.setState(
            GlStateManager_GlStateStatics.getCurrentState(C_37925375.f_11171919.f_71274619),
            C_37925375.f_11171919.f_56118113,
            C_37925375.f_11171919.f_42749517,
            C_37925375.f_11171919.f_02061329,
            C_37925375.f_11171919.f_29619159
         );
      }
   }

   public static void setBlendState(GlBlendState glBlendState) {
      if (blendLock.isLocked()) {
         blendLockState.setState(glBlendState);
      } else {
         C_37925375.f_11171919.f_71274619.m_76878252(glBlendState.isEnabled());
         if (!glBlendState.isSeparate()) {
            C_37925375.m_12614319(glBlendState.getSrcFactor(), glBlendState.getDstFactor());
         } else {
            C_37925375.m_55656894(glBlendState.getSrcFactor(), glBlendState.getDstFactor(), glBlendState.getSrcFactorAlpha(), glBlendState.getDstFactorAlpha());
         }
      }
   }

   public static void callLists(IntBuffer intBuffer) {
      GL11.glCallLists(intBuffer);
      if (Config.isShaderPackLoaded() && !creatingDisplayList) {
         int countInstances = Shaders.activeProgram.getCountInstances();
         if (countInstances > 1) {
            for (int i = 1; i < countInstances; i++) {
               Shaders.uniform_instanceId.setValue(i);
               GL11.glCallLists(intBuffer);
            }

            Shaders.uniform_instanceId.setValue(0);
         }
      }
   }
}
