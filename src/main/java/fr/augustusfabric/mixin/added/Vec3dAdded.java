package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_94584382.class)
public abstract class Vec3dAdded extends C_94584382 {
   protected Vec3dAdded() {
      super((net.minecraft.unmapped.C_93816630)null);
   }

   public C_94584382 crossProduct(double d, double d2, double d3) {
      return new C_94584382(
         this.f_95060918 * d3 - this.f_88390642 * d2, this.f_88390642 * d - this.f_96140729 * d3, this.f_96140729 * d2 - this.f_95060918 * d
      );
   }

   public double distanceTo(double d, double d2, double d3) {
      return C_45510667.m_14578936(this.squareDistanceTo(d, d2, d3));
   }

   public double distanceToXZ(C_94584382 vec) {
      double d = vec.f_96140729 - this.f_96140729;
      double d2 = vec.f_88390642 - this.f_88390642;
      return C_45510667.m_14578936(d * d + d2 * d2);
   }

   public double horizontalLength() {
      return Math.sqrt(this.f_96140729 * this.f_96140729 + this.f_88390642 * this.f_88390642);
   }

   public double lengthSquared() {
      return this.f_96140729 * this.f_96140729 + this.f_95060918 * this.f_95060918 + this.f_88390642 * this.f_88390642;
   }

   public C_94584382 lerp(C_94584382 vec, double d) {
      return new C_94584382(
         this.f_96140729 + (vec.f_96140729 - this.f_96140729) * d,
         this.f_95060918 + (vec.f_95060918 - this.f_95060918) * d,
         this.f_88390642 + (vec.f_88390642 - this.f_88390642) * d
      );
   }

   public C_94584382 scale(double d) {
      return new C_94584382(this.f_96140729 * d, this.f_95060918 * d, this.f_88390642 * d);
   }

   public double squareDistanceTo(double d, double d2, double d3) {
      double d4 = d - this.f_96140729;
      double d5 = d2 - this.f_95060918;
      double d6 = d3 - this.f_88390642;
      return d4 * d4 + d5 * d5 + d6 * d6;
   }
}
