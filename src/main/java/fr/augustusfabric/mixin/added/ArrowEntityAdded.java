package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_29057998;
import net.minecraft.unmapped.C_81592558;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(C_29057998.class)
public abstract class ArrowEntityAdded extends C_29057998 {
   protected ArrowEntityAdded() {
      super((net.minecraft.unmapped.C_64041439)null);
   }

   @Shadow private int f_02161893;
   @Shadow private net.minecraft.unmapped.C_81592558 f_07207777;
   @Shadow private boolean f_40147775;
   @Shadow private int f_43756870;
   @Shadow private int f_51937436;
   @Shadow private int f_57317092;
   @Shadow private int f_61457550;

   public C_81592558 getInTile() {
      return this.f_07207777;
   }

   public int getTicksInAir() {
      return this.f_43756870;
   }

   public int getTicksInGround() {
      return this.f_02161893;
   }

   public int getXTile() {
      return this.f_51937436;
   }

   public int getYTile() {
      return this.f_61457550;
   }

   public int getZTile() {
      return this.f_57317092;
   }

   public boolean isInGround() {
      return this.f_40147775;
   }
}
