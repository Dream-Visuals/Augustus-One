package net.augustus.cosmetics.model;

import java.util.ArrayList;
import java.util.List;

public class GeoAnimation {
   public List boneAnimations;
   public String animationName;
   public List customInstructionKeyframes;
   public boolean loop = true;
   public List particleKeyFrames;
   public List soundKeyFrames = new ArrayList();
   public Double animationLength;

   public GeoAnimation() {
      this.particleKeyFrames = new ArrayList();
      this.customInstructionKeyframes = new ArrayList();
   }
}
