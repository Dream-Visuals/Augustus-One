package baritone.selection;

import baritone.api.selection.ISelection;
import baritone.api.utils.BetterBlockPos;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_93816630;

public class Selection implements ISelection {
   private final BetterBlockPos pos1;
   private final BetterBlockPos pos2;
   private final BetterBlockPos min;
   private final BetterBlockPos max;
   private final C_93816630 size;
   private final C_82690114 aabb;

   @Override
   public ISelection contract(C_28786548 facing, int n) {
      return this.isPos2(facing) ? new Selection(this.pos1.offset2(facing, n), this.pos2) : new Selection(this.pos1, this.pos2.offset2(facing, n));
   }

   @Override
   public C_93816630 size() {
      return this.size;
   }

   @Override
   public ISelection shift(C_28786548 facing, int n) {
      return new Selection(this.pos1.offset2(facing, n), this.pos2.offset2(facing, n));
   }

   public Selection(BetterBlockPos betterBlockPos, BetterBlockPos betterBlockPos2) {
      this.pos1 = betterBlockPos;
      this.pos2 = betterBlockPos2;
      this.min = new BetterBlockPos(
         Math.min(betterBlockPos.x2, betterBlockPos2.x2), Math.min(betterBlockPos.y2, betterBlockPos2.y2), Math.min(betterBlockPos.z2, betterBlockPos2.z2)
      );
      this.max = new BetterBlockPos(
         Math.max(betterBlockPos.x2, betterBlockPos2.x2), Math.max(betterBlockPos.y2, betterBlockPos2.y2), Math.max(betterBlockPos.z2, betterBlockPos2.z2)
      );
      this.size = new C_93816630(this.max.x2 - this.min.x2 + 1, this.max.y2 - this.min.y2 + 1, this.max.z2 - this.min.z2 + 1);
      this.aabb = new C_82690114(this.min, this.max.m_78204897(1, 1, 1));
   }

   private boolean isPos2(C_28786548 facing) {
      boolean flag = facing.m_05541814().m_09775521() < 0;
      switch (facing.m_25426570()) {
         case f_01109032:
            return this.pos2.x2 > this.pos1.x2 ^ flag;
         case f_23042298:
            return this.pos2.y2 > this.pos1.y2 ^ flag;
         case f_96017453:
            return this.pos2.z2 > this.pos1.z2 ^ flag;
         default:
            throw new IllegalStateException("Bad EnumFacing$Axis");
      }
   }

   @Override
   public BetterBlockPos pos2() {
      return this.pos2;
   }

   @Override
   public ISelection expand(C_28786548 facing, int n) {
      return this.isPos2(facing) ? new Selection(this.pos1, this.pos2.offset2(facing, n)) : new Selection(this.pos1.offset2(facing, n), this.pos2);
   }

   @Override
   public C_82690114 aabb() {
      return this.aabb;
   }

   @Override
   public BetterBlockPos max() {
      return this.max;
   }

   @Override
   public BetterBlockPos min() {
      return this.min;
   }

   @Override
   public int hashCode() {
      return this.pos1.hashCode() ^ this.pos2.hashCode();
   }

   @Override
   public String toString() {
      return String.format("Selection{pos1=%s,pos2=%s}", this.pos1, this.pos2);
   }

   @Override
   public BetterBlockPos pos1() {
      return this.pos1;
   }
}
