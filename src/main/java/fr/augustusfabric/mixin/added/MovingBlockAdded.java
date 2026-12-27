package fr.augustusfabric.mixin.added;

import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34413895;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_98403025;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(C_34413895.class)
public abstract class MovingBlockAdded extends C_34413895 {
   public boolean canBlockBeActivated(C_64041439 world, C_32594356 pos, C_15815210 state, C_40996800 player, C_28786548 facing, float f, float f2, float f3) {
      return !world.f_50876584 && world.m_40611090(pos) == null;
   }

   public C_82690114 getCollisionBoundingBox(C_64041439 world, C_15815210 state, int n, int n2, int n3) {
      C_98403025 tileEntity = this.getTileEntity(world, n, n2, n3);
      if (tileEntity == null) {
         return null;
      } else {
         float progress = tileEntity.m_82390985(0.0F);
         if (tileEntity.m_65081383()) {
            progress = 1.0F - progress;
         }

         return this.getBoundingBox(world, n, n2, n3, tileEntity.m_64733453(), progress, tileEntity.m_80949805());
      }
   }

   public void setBlockBoundsBasedOnState(C_46108969 world, int n, int n2, int n3) {
      C_98403025 tileEntity = this.getTileEntity(world, n, n2, n3);
      if (tileEntity != null) {
         C_81592558 block = tileEntity.m_64733453().m_41958956();
         if (block == this || block.m_80029306() == C_89604096.f_74758574) {
            return;
         }

         float progress = tileEntity.m_82390985(0.0F);
         if (tileEntity.m_65081383()) {
            progress = 1.0F - progress;
         }

         block.setBlockBoundsBasedOnState(world, n, n2, n3);
         if (block == C_53524147.f_51100700 || block == C_53524147.f_96949669) {
            progress = 0.0F;
         }

         C_28786548 facing = tileEntity.m_80949805();
         super.f_74837862 = block.m_48635736() - facing.m_48689500() * progress;
         super.f_00542268 = block.m_87001552() - facing.m_29389506() * progress;
         super.f_37253879 = block.m_31019677() - facing.m_22521050() * progress;
         super.f_38964709 = block.m_00876361() - facing.m_48689500() * progress;
         super.f_93913410 = block.m_34246495() - facing.m_29389506() * progress;
         super.f_01628275 = block.m_61749209() - facing.m_22521050() * progress;
      }
   }

   public C_82690114 getBoundingBox(C_64041439 world, int n, int n2, int n3, C_15815210 state, float f, C_28786548 facing) {
      if (state.m_41958956() != this && state.m_41958956().m_80029306() != C_89604096.f_74758574) {
         C_82690114 collisionBoundingBox = state.m_41958956().getCollisionBoundingBox(world, state, n, n2, n3);
         if (collisionBoundingBox == null) {
            return null;
         } else {
            double minX2 = collisionBoundingBox.f_87518512;
            double minY2 = collisionBoundingBox.f_80314167;
            double minZ2 = collisionBoundingBox.f_85940458;
            double maxX2 = collisionBoundingBox.f_89130367;
            double maxY2 = collisionBoundingBox.f_98553650;
            double maxZ2 = collisionBoundingBox.f_24562106;
            if (facing.m_48689500() < 0) {
               minX2 -= facing.m_48689500() * f;
            } else {
               maxX2 -= facing.m_48689500() * f;
            }

            if (facing.m_29389506() < 0) {
               minY2 -= facing.m_29389506() * f;
            } else {
               maxY2 -= facing.m_29389506() * f;
            }

            if (facing.m_22521050() < 0) {
               minZ2 -= facing.m_22521050() * f;
            } else {
               maxZ2 -= facing.m_22521050() * f;
            }

            return new C_82690114(minX2, minY2, minZ2, maxX2, maxY2, maxZ2);
         }
      } else {
         return null;
      }
   }

   public C_98403025 getTileEntity(C_46108969 world, int n, int n2, int n3) {
      C_40735137 tileEntity = world.m_40611090(new C_32594356(n, n2, n3));
      return tileEntity instanceof C_98403025 ? (C_98403025)tileEntity : null;
   }
}
