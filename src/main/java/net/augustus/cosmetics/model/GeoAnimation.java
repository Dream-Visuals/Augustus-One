package net.augustus.cosmetics.model;

import java.util.ArrayList;
import java.util.List;

public class GeoAnimation {
   public List<GeoBoneAnimation> boneAnimations;
   public String animationName;
   public List<GeoEventKeyFrame> customInstructionKeyframes;
   public boolean loop = true;
   public List<GeoParticleEventKeyFrame> particleKeyFrames;
   public List<GeoEventKeyFrame> soundKeyFrames = new ArrayList();
   public Double animationLength;

   public GeoAnimation() {
      this.particleKeyFrames = new ArrayList();
      this.customInstructionKeyframes = new ArrayList();
   }
}
