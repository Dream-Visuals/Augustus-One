package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_69835601;
import net.minecraft.unmapped.C_82690114;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_69835601.class)
public abstract class TrapdoorBlockAdded extends C_69835601 {
   protected TrapdoorBlockAdded() {
      super((net.minecraft.unmapped.C_89604096)null);
   }

   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return true;
   }

   public C_24654288 collisionRayTrace(C_64041439 world, int n, int n2, int n3, double d, double d2, double d3, double d4, double d5, double d6) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      return super.collisionRayTrace(world, n, n2, n3, d, d2, d3, d4, d5, d6);
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      this.setBlockBoundsBasedOnState(world, n, n2, n3);
      return super.getCollisionBoundingBox(world, state, n, n2, n3);
   }

   public boolean isPassable(C_46108969 world, int n, int n2, int n3) {
      return !(Boolean)((WorldViewAdded)world).getBlockState2(n, n2, n3).m_55588988(C_69835601.f_25653593);
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      this.m_14084353(((WorldViewAdded)world).getBlockState2(n, n2, n3));
   }
}
