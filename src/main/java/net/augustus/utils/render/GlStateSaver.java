package net.augustus.utils.render;

import fr.augustusfabric.added.GlStateManagerStatics;
import fr.augustusfabric.compat.optifine.Config;
import fr.augustusfabric.compat.optifine.Shaders;
import net.minecraft.unmapped.C_37925375;
import org.lwjgl.opengl.GL11;

public class GlStateSaver {
   private boolean savedRescaleNormal;
   private boolean savedBlend;
   private boolean savedFog;
   private boolean savedLineSmooth;
   private boolean savedDepth;
   private boolean savedColorLogic;
   private boolean savedNormalize;
   private boolean savedLighting;
   private int savedLightMask;
   private boolean savedAlpha;
   private boolean savedTexture2D;
   private boolean savedColorMaterial;
   private boolean savedCull;
   private boolean savedPolygonOffset;

   public void setCull(boolean cull) {
      this.savedCull = GlStateManagerStatics.isCullEnabled();
      if (cull) {
         C_37925375.m_15324905();
      } else {
         C_37925375.m_96682108();
      }
   }

   public void setDepth(boolean depth) {
      this.savedDepth = GlStateManagerStatics.isDepthEnabled();
      if (depth) {
         C_37925375.m_62426402();
      } else {
         C_37925375.m_21251773();
      }
   }

   public void restoreBlend() {
      if (this.savedBlend) {
         C_37925375.m_94088189();
      } else {
         C_37925375.m_72824863();
      }
   }

   public void restorePolygonOffset() {
      if (this.savedPolygonOffset) {
         C_37925375.m_23346504();
      } else {
         C_37925375.m_78776460();
      }
   }

   public void restoreTexture2D() {
      if (this.savedTexture2D) {
         C_37925375.m_33736929();
         if (Config.isShaderPackLoaded()) {
            Shaders.enableTexture2D();
         }
      } else {
         C_37925375.m_52015173();
         if (Config.isShaderPackLoaded()) {
            Shaders.disableTexture2D();
         }
      }
   }

   public void restoreAlpha() {
      if (this.savedAlpha) {
         C_37925375.m_65692258();
      } else {
         C_37925375.m_34926523();
      }
   }

   public void setLighting(boolean lighting) {
      this.savedLighting = GlStateManagerStatics.isLightingEnabled();
      if (lighting) {
         C_37925375.m_58735801();
      } else {
         C_37925375.m_04437956();
      }
   }

   public void restoreCull() {
      if (this.savedCull) {
         C_37925375.m_15324905();
      } else {
         C_37925375.m_96682108();
      }
   }

   public void setAlpha(boolean alpha) {
      this.savedAlpha = GlStateManagerStatics.isAlphaEnabled();
      if (alpha) {
         C_37925375.m_65692258();
      } else {
         C_37925375.m_34926523();
      }
   }

   public void setTexture2D(boolean texture2D) {
      this.savedTexture2D = GlStateManagerStatics.isTexture2DEnabled();
      if (texture2D) {
         C_37925375.m_33736929();
         if (Config.isShaderPackLoaded()) {
            Shaders.enableTexture2D();
         }
      } else {
         C_37925375.m_52015173();
         if (Config.isShaderPackLoaded()) {
            Shaders.disableTexture2D();
         }
      }
   }

   public void restoreLighting() {
      if (this.savedLighting) {
         C_37925375.m_58735801();
      } else {
         C_37925375.m_04437956();
      }
   }

   private GlStateSaver() {
   }

   public void restoreDepth() {
      if (this.savedDepth) {
         C_37925375.m_62426402();
      } else {
         C_37925375.m_21251773();
      }
   }

   public void setFog(boolean fog) {
      this.savedFog = GlStateManagerStatics.isFogEnabled();
      if (fog) {
         C_37925375.m_95177463();
      } else {
         C_37925375.m_31619385();
      }
   }

   public void restoreFog() {
      if (this.savedFog) {
         C_37925375.m_95177463();
      } else {
         C_37925375.m_31619385();
      }
   }

   public void restoreNormalize() {
      if (this.savedNormalize) {
         C_37925375.m_48861109();
      } else {
         C_37925375.m_94175814();
      }
   }

   public void setPolygonOffset(boolean polygonOffset) {
      this.savedPolygonOffset = GlStateManagerStatics.isPolygonOffsetEnabled();
      if (polygonOffset) {
         C_37925375.m_23346504();
      } else {
         C_37925375.m_78776460();
      }
   }

   public void restoreColorMaterial() {
      if (this.savedColorMaterial) {
         C_37925375.m_60522809();
      } else {
         C_37925375.m_71790378();
      }
   }

   public void restoreLight(int n2) {
      if ((this.savedLightMask & 1 << n2) != 0) {
         C_37925375.m_39744458(n2);
      } else {
         C_37925375.m_33324377(n2);
      }
   }

   public void setNormalize(boolean normalize) {
      this.savedNormalize = GlStateManagerStatics.isNormalizeEnabled();
      if (normalize) {
         C_37925375.m_48861109();
      } else {
         C_37925375.m_94175814();
      }
   }

   public void setColorLogic(boolean colorLogic) {
      this.savedColorLogic = GlStateManagerStatics.isColorLogicEnabled();
      if (colorLogic) {
         C_37925375.m_59888575();
      } else {
         C_37925375.m_39598186();
      }
   }

   public void restoreColorLogic() {
      if (this.savedColorLogic) {
         C_37925375.m_59888575();
      } else {
         C_37925375.m_39598186();
      }
   }

   public void restoreLineSmooth() {
      if (this.savedLineSmooth) {
         GL11.glEnable(2848);
      } else {
         GL11.glDisable(2848);
      }
   }

   public void setBlend(boolean blend) {
      this.savedBlend = GlStateManagerStatics.isBlendEnabled();
      if (blend) {
         C_37925375.m_94088189();
      } else {
         C_37925375.m_72824863();
      }
   }

   public void setLight(int n, boolean flag) {
      if (GlStateManagerStatics.isLightEnabled(n)) {
         this.savedLightMask |= 1 << n;
      } else {
         this.savedLightMask &= ~(1 << n);
      }

      if (flag) {
         C_37925375.m_39744458(n);
      } else {
         C_37925375.m_33324377(n);
      }
   }

   public void setRescaleNormal(boolean rescaleNormal) {
      this.savedRescaleNormal = GlStateManagerStatics.isRescaleNormalEnabled();
      if (rescaleNormal) {
         C_37925375.m_64123799();
      } else {
         C_37925375.m_73776498();
      }
   }

   public void restoreRescaleNormal() {
      if (this.savedRescaleNormal) {
         C_37925375.m_64123799();
      } else {
         C_37925375.m_73776498();
      }
   }

   public void setColorMaterial(boolean colorMaterial) {
      this.savedColorMaterial = GlStateManagerStatics.isColorMaterialEnabled();
      if (colorMaterial) {
         C_37925375.m_60522809();
      } else {
         C_37925375.m_71790378();
      }
   }

   public static GlStateSaver create() {
      return new GlStateSaver();
   }

   public void setLineSmooth(boolean lineSmooth) {
      this.savedLineSmooth = GL11.glIsEnabled(2848);
      if (lineSmooth) {
         GL11.glEnable(2848);
      } else {
         GL11.glDisable(2848);
      }
   }
}
