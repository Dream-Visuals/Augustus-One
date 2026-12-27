package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_55297509;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_55297509.class)
public abstract class ThrownEntityAdded extends C_55297509 {
   protected ThrownEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null);
   }

   @Shadow private int f_01106712;
   @Shadow private int f_15847203;
   @Shadow private int f_16537969;
   @Shadow private int f_18722181;
   @Shadow private int f_82055448;
   @Shadow private net.minecraft.unmapped.C_81592558 f_84602641;

   public C_81592558 getInTile() {
      return this.f_84602641;
   }

   public int getTicksInAir() {
      return this.f_01106712;
   }

   public int getTicksInGround() {
      return this.f_15847203;
   }

   public int getXTile() {
      return this.f_18722181;
   }

   public int getYTile() {
      return this.f_16537969;
   }

   public int getZTile() {
      return this.f_82055448;
   }

   public boolean isInGround() {
      return this.f_59818488;
   }
}
