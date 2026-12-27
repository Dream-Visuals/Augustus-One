package fr.augustusfabric.compat.optifine;

/** État de mélange OpenGL (équivalent simple de celui d'OptiFine). */
public class GlBlendState {
	private boolean enabled;
	private int srcFactor, dstFactor, srcFactorAlpha, dstFactorAlpha;
	private boolean separate;

	public GlBlendState() { this(false, 1, 0); }
	public GlBlendState(boolean enabled, int src, int dst) { this(enabled, src, dst, src, dst); this.separate = false; }
	public GlBlendState(boolean enabled, int src, int dst, int srcA, int dstA) { setState(enabled, src, dst, srcA, dstA); }

	public void setState(boolean enabled, int src, int dst, int srcA, int dstA) {
		this.enabled = enabled; this.srcFactor = src; this.dstFactor = dst; this.srcFactorAlpha = srcA; this.dstFactorAlpha = dstA;
		this.separate = src != srcA || dst != dstA;
	}
	public void setState(GlBlendState o) { setState(o.enabled, o.srcFactor, o.dstFactor, o.srcFactorAlpha, o.dstFactorAlpha); this.separate = o.separate; }
	public boolean isEnabled() { return enabled; }
	public boolean isSeparate() { return separate; }
	public int getSrcFactor() { return srcFactor; }
	public int getDstFactor() { return dstFactor; }
	public int getSrcFactorAlpha() { return srcFactorAlpha; }
	public int getDstFactorAlpha() { return dstFactorAlpha; }
}
