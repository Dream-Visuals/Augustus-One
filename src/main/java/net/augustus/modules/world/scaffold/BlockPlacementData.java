package net.augustus.modules.world.scaffold;

import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_94584382;

public class BlockPlacementData {
   private C_32594356 blockPos;
   private double score;
   private C_28786548 facing;
   private C_94584382 hitVec;

   public C_32594356 getBlockPos() {
      return this.blockPos;
   }

   public void setHitVec(C_94584382 vec) {
      this.hitVec = vec;
   }

   public BlockPlacementData(C_32594356 pos, C_28786548 facing2, C_94584382 vec) {
      this.blockPos = pos;
      this.facing = facing2;
      this.hitVec = vec;
   }

   public C_28786548 getFacing() {
      return this.facing;
   }

   public void setFacing(C_28786548 facing2) {
      this.facing = facing2;
   }

   public C_94584382 getHitVec() {
      return this.hitVec;
   }

   public BlockPlacementData(C_32594356 pos, C_28786548 facing2, C_94584382 vec, double d) {
      this.blockPos = pos;
      this.facing = facing2;
      this.hitVec = vec;
      this.score = d;
   }

   public double getScore() {
      return this.score;
   }

   public void setBlockPos(C_32594356 pos) {
      this.blockPos = pos;
   }
}
