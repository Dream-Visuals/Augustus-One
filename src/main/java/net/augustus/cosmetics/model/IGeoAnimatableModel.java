package net.augustus.cosmetics.model;

public interface IGeoAnimatableModel {
   String d = "Could not find bone: ";

   default IGeoBone getBone(String str) {
      IGeoBone bone = this.getAnimationProcessor().getBone(str);
      if (bone == null) {
         throw new RuntimeException("Could not find bone: " + str);
      } else {
         return bone;
      }
   }

   default void setLivingAnimations(Object obj, Integer num) {
      this.setLivingAnimations(obj, num, (GeoAnimationEvent)null);
   }

   void setLivingAnimations(Object var1, Integer var2, GeoAnimationEvent var3);

   GeoAnimation getAnimation(String var1, GeoAnimatable var2);

   void setMolangQueries(GeoAnimatable var1, double var2);

   GeoAnimationProcessor getAnimationProcessor();

   default double getCurrentTick() {
      return System.nanoTime() / 1000000L / 50.0;
   }
}
