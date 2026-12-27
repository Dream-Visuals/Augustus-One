package fr.augustusfabric.mixin.added;

import fr.augustusfabric.added.BoxStatics;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_94584382;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_82690114.class)
public abstract class BoxAdded extends C_82690114 {
   protected BoxAdded() {
      super((net.minecraft.unmapped.C_32594356)null, (net.minecraft.unmapped.C_32594356)null);
   }

   public C_24654288 calculateInterceptFast(double d, double d2, double d3, double d4, double d5, double d6) {
      double d7 = d4 - d;
      double d8 = d5 - d2;
      double d9 = d6 - d3;
      double d10 = 0.0;
      double d11 = 0.0;
      double d12 = 0.0;
      boolean flag = false;
      double d13 = 0.0;
      double d14 = 0.0;
      double d15 = 0.0;
      boolean flag2 = false;
      double d16 = 0.0;
      double d17 = 0.0;
      double d18 = 0.0;
      boolean flag3 = false;
      double d19 = 0.0;
      double d20 = 0.0;
      double d21 = 0.0;
      boolean flag4 = false;
      double d22 = 0.0;
      double d23 = 0.0;
      double d24 = 0.0;
      boolean flag5 = false;
      double d25 = 0.0;
      double d26 = 0.0;
      double d27 = 0.0;
      boolean flag6 = false;
      if (d7 * d7 >= 1.0E-7F) {
         double d28 = (this.f_87518512 - d) / d7;
         if (d28 >= 0.0 && d28 <= 1.0) {
            d10 = d + d7 * d28;
            d11 = d2 + d8 * d28;
            d12 = d3 + d9 * d28;
            if (d11 >= this.f_80314167 && d11 <= this.f_98553650 && d12 >= this.f_85940458 && d12 <= this.f_24562106) {
               flag = true;
            }
         }
      }

      if (d7 * d7 >= 1.0E-7F) {
         double d29 = (this.f_89130367 - d) / d7;
         if (d29 >= 0.0 && d29 <= 1.0) {
            d13 = d + d7 * d29;
            d14 = d2 + d8 * d29;
            d15 = d3 + d9 * d29;
            if (d14 >= this.f_80314167 && d14 <= this.f_98553650 && d15 >= this.f_85940458 && d15 <= this.f_24562106) {
               flag2 = true;
            }
         }
      }

      if (d8 * d8 >= 1.0E-7F) {
         double d30 = (this.f_80314167 - d2) / d8;
         if (d30 >= 0.0 && d30 <= 1.0) {
            d16 = d + d7 * d30;
            d17 = d2 + d8 * d30;
            d18 = d3 + d9 * d30;
            if (d16 >= this.f_87518512 && d16 <= this.f_89130367 && d18 >= this.f_85940458 && d18 <= this.f_24562106) {
               flag3 = true;
            }
         }
      }

      if (d8 * d8 >= 1.0E-7F) {
         double d31 = (this.f_98553650 - d2) / d8;
         if (d31 >= 0.0 && d31 <= 1.0) {
            d19 = d + d7 * d31;
            d20 = d2 + d8 * d31;
            d21 = d3 + d9 * d31;
            if (d19 >= this.f_87518512 && d19 <= this.f_89130367 && d21 >= this.f_85940458 && d21 <= this.f_24562106) {
               flag4 = true;
            }
         }
      }

      if (d9 * d9 >= 1.0E-7F) {
         double d32 = (this.f_85940458 - d3) / d9;
         if (d32 >= 0.0 && d32 <= 1.0) {
            d22 = d + d7 * d32;
            d23 = d2 + d8 * d32;
            d24 = d3 + d9 * d32;
            if (d22 >= this.f_87518512 && d22 <= this.f_89130367 && d23 >= this.f_80314167 && d23 <= this.f_98553650) {
               flag5 = true;
            }
         }
      }

      if (d9 * d9 >= 1.0E-7F) {
         double d33 = (this.f_24562106 - d3) / d9;
         if (d33 >= 0.0 && d33 <= 1.0) {
            d25 = d + d7 * d33;
            d26 = d2 + d8 * d33;
            d27 = d3 + d9 * d33;
            if (d25 >= this.f_87518512 && d25 <= this.f_89130367 && d26 >= this.f_80314167 && d26 <= this.f_98553650) {
               flag6 = true;
            }
         }
      }

      double d34 = 0.0;
      double d35 = 0.0;
      double d36 = 0.0;
      double maxvalue = Double.MAX_VALUE;
      C_28786548 facing = null;
      if (flag) {
         double d37 = BoxStatics.squareDistance(d, d2, d3, d10, d11, d12);
         if (d37 < maxvalue) {
            maxvalue = d37;
            d34 = d10;
            d35 = d11;
            d36 = d12;
            facing = C_28786548.f_22873477;
         }
      }

      if (flag2) {
         double d38 = BoxStatics.squareDistance(d, d2, d3, d13, d14, d15);
         if (d38 < maxvalue) {
            maxvalue = d38;
            d34 = d13;
            d35 = d14;
            d36 = d15;
            facing = C_28786548.f_13837784;
         }
      }

      if (flag3) {
         double d39 = BoxStatics.squareDistance(d, d2, d3, d16, d17, d18);
         if (d39 < maxvalue) {
            maxvalue = d39;
            d34 = d16;
            d35 = d17;
            d36 = d18;
            facing = C_28786548.f_49145803;
         }
      }

      if (flag4) {
         double d40 = BoxStatics.squareDistance(d, d2, d3, d19, d20, d21);
         if (d40 < maxvalue) {
            maxvalue = d40;
            d34 = d19;
            d35 = d20;
            d36 = d21;
            facing = C_28786548.f_59813843;
         }
      }

      if (flag5) {
         double d41 = BoxStatics.squareDistance(d, d2, d3, d22, d23, d24);
         if (d41 < maxvalue) {
            maxvalue = d41;
            d34 = d22;
            d35 = d23;
            d36 = d24;
            facing = C_28786548.f_85894169;
         }
      }

      if (flag6 && BoxStatics.squareDistance(d, d2, d3, d25, d26, d27) < maxvalue) {
         d34 = d25;
         d35 = d26;
         d36 = d27;
         facing = C_28786548.f_69435489;
      }

      return facing == null ? null : new C_24654288(new C_94584382(d34, d35, d36), facing);
   }

   public C_94584382 getCenter() {
      return new C_94584382(
         this.f_87518512 + (this.f_89130367 - this.f_87518512) * 0.5,
         this.f_80314167 + (this.f_98553650 - this.f_80314167) * 0.5,
         this.f_85940458 + (this.f_24562106 - this.f_85940458) * 0.5
      );
   }

   public boolean intersectsWith(double d, double d2, double d3, double d4, double d5, double d6) {
      return this.f_87518512 < d4 && this.f_89130367 > d && this.f_80314167 < d5 && this.f_98553650 > d2 && this.f_85940458 < d6 && this.f_24562106 > d3;
   }

   public boolean intersectsWith(C_94584382 vec, C_94584382 vec2) {
      return this.intersectsWith(
         Math.min(vec.f_96140729, vec2.f_96140729),
         Math.min(vec.f_95060918, vec2.f_95060918),
         Math.min(vec.f_88390642, vec2.f_88390642),
         Math.max(vec.f_96140729, vec2.f_96140729),
         Math.max(vec.f_95060918, vec2.f_95060918),
         Math.max(vec.f_88390642, vec2.f_88390642)
      );
   }

   public boolean isVecInside(double d, double d2, double d3) {
      return d > this.f_87518512 && d < this.f_89130367 && d2 > this.f_80314167 && d2 < this.f_98553650 && d3 > this.f_85940458 && d3 < this.f_24562106;
   }
}
