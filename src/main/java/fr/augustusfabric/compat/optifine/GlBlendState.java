package fr.augustusfabric.compat.optifine;

public class GlBlendState {
   private boolean enabled;
   private int srcFactor;
   private int dstFactor;
   private int srcFactorAlpha;
   private int dstFactorAlpha;
   private boolean separate;

   public GlBlendState() {
      this(false, 1, 0);
   }

   public GlBlendState(boolean enabled, int src, int dst) {
      this(enabled, src, dst, src, dst);
      this.separate = false;
   }

   public GlBlendState(boolean enabled, int src, int dst, int srcA, int dstA) {
      this.setState(enabled, src, dst, srcA, dstA);
   }

   public void setState(boolean enabled, int src, int dst, int srcA, int dstA) {
      this.enabled = enabled;
      this.srcFactor = src;
      this.dstFactor = dst;
      this.srcFactorAlpha = srcA;
      this.dstFactorAlpha = dstA;
      this.separate = src != srcA || dst != dstA;
   }

   public void setState(GlBlendState o) {
      this.setState(o.enabled, o.srcFactor, o.dstFactor, o.srcFactorAlpha, o.dstFactorAlpha);
      this.separate = o.separate;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isSeparate() {
      return this.separate;
   }

   public int getSrcFactor() {
      return this.srcFactor;
   }

   public int getDstFactor() {
      return this.dstFactor;
   }

   public int getSrcFactorAlpha() {
      return this.srcFactorAlpha;
   }

   public int getDstFactorAlpha() {
      return this.dstFactorAlpha;
   }
}
