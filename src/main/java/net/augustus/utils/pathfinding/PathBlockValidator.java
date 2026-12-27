package net.augustus.utils.pathfinding;

import net.minecraft.unmapped.C_03091284;
import net.minecraft.unmapped.C_13231860;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19265696;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_31511251;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42812253;
import net.minecraft.unmapped.C_44922783;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_69835601;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82146372;
import net.minecraft.unmapped.C_82690114;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_93816630;

public class PathBlockValidator {
   public static boolean canStandAt(
      C_64041439 world,
      int n,
      int n2,
      int n3,
      C_15815210 state,
      C_14917579 chunk,
      PathfinderResultRef pathfinderResultRef,
      PathfinderResultRef pathfinderResultRef2,
      int n4,
      int n5,
      int n6,
      boolean flag,
      boolean flag2,
      boolean flag3
   ) {
      boolean isBlockPassable = isBlockPassable(world, n, n2, n3, state, n4, n5, n6, 1.0, flag, flag3);
      if (!isBlockPassable) {
         C_81592558 block = state.m_41958956();
         if (block instanceof C_13231860) {
            if (n4 == Integer.MAX_VALUE) {
               return true;
            }

            if (AStarPathFinder.isStandingGroundCached(pathfinderResultRef, pathfinderResultRef2, n4, n5, n6, flag, flag2, world.getBlockState2(n4, n5, n6))) {
               C_93816630 directionVec = ((C_28786548)state.m_55588988(C_13231860.f_22052834)).m_50026159();
               int n7 = n - n4;
               int n8 = n2 - n5;
               int n9 = n3 - n6;
               if ((
                     directionVec.m_62825721() == n8
                        ? (directionVec.m_23514936() == n9 ? directionVec.m_32364273() - n7 : directionVec.m_23514936() - n9)
                        : directionVec.m_62825721() - n8
                  )
                  == 0) {
                  isBlockPassable = true;
               }
            }
         }

         if (block instanceof C_19265696) {
            isBlockPassable = (Integer)state.m_55588988(C_19265696.f_50237665) < 5;
         }
      }

      return isBlockPassable && isBlockPassable(world, n, n2 + 1, n3, chunk.getBlockState(n, n2 + 1, n3), n4, n5 + 1, n6, 0.8, flag, flag3);
   }

   public static boolean isFlowingLiquid(C_15815210 state) {
      return state.m_41958956() instanceof C_13709197 && (Integer)state.m_55588988(C_13709197.f_64120905) != 0;
   }

   public static boolean canPassThroughTwoTall(
      C_64041439 world, int n, int n2, int n3, C_15815210 state, int n4, int n5, int n6, boolean flag, boolean flag2, boolean flag3, boolean flag4
   ) {
      boolean isBlockPassable = isBlockPassable(world, n, n2, n3, state, n4, n5, n6, 1.0, flag2, flag3, flag4);
      if (!isBlockPassable) {
         C_81592558 block = state.m_41958956();
         if (block instanceof C_13231860) {
            if (n4 == Integer.MAX_VALUE) {
               return true;
            }

            if (flag) {
               C_93816630 directionVec = ((C_28786548)state.m_55588988(C_13231860.f_22052834)).m_50026159();
               int n7 = n - n4;
               int n8 = n2 - n5;
               int n9 = n3 - n6;
               if ((
                     directionVec.m_62825721() == n8
                        ? (directionVec.m_23514936() == n9 ? directionVec.m_32364273() - n7 : directionVec.m_23514936() - n9)
                        : directionVec.m_62825721() - n8
                  )
                  == 0) {
                  isBlockPassable = true;
               }
            }
         } else if (block instanceof C_19265696) {
            isBlockPassable = (Integer)state.m_55588988(C_19265696.f_50237665) < 5;
         }
      }

      return isBlockPassable && isBlockPassable(world, n, n2 + 1, n3, world.getBlockState2(n, n2 + 1, n3), n4, n5 + 1, n6, 0.8, flag2, flag3, flag4);
   }

   public static boolean isBlockPassable(
      C_64041439 world, int n, int n2, int n3, C_15815210 state, int n4, int n5, int n6, double d, boolean flag, boolean flag2, boolean flag3
   ) {
      C_81592558 block = state.m_41958956();
      if (block == C_53524147.f_11276734) {
         return true;
      } else if (d == 0.8 && block instanceof C_82146372) {
         return false;
      } else if (!(block instanceof C_69835601) && !(block instanceof C_23969718)) {
         if (block == C_53524147.f_45012908) {
            return !flag3;
         } else if (block == C_53524147.f_31212988
            || block == C_53524147.f_66166915
            || block == C_53524147.f_62113962
            || block instanceof C_31511251
            || block instanceof C_42812253) {
            return false;
         } else if (flag3 && block instanceof C_13709197) {
            return false;
         } else if (block == C_53524147.f_29789050) {
            C_93816630 directionVec = ((C_28786548)state.m_55588988(C_22534799.f_29282944)).m_50026159();
            return Math.signum((float)directionVec.m_32364273()) != Math.signum((float)(n - n4))
               || Math.signum((float)directionVec.m_23514936()) != Math.signum((float)(n3 - n6));
         } else {
            return block.isPassable(world, n, n2, n3) || block.m_80029306() == C_89604096.f_70482856;
         }
      } else if (flag2) {
         return false;
      } else if (n4 == Integer.MAX_VALUE) {
         return true;
      } else {
         C_82690114 collisionBoundingBox = state.m_41958956().getCollisionBoundingBox(world, state, n, n2, n3);
         C_82690114 box = new C_82690114(n4 + 0.5 - 0.3, n5 + d == 1.0 ? 0.0626F : 0.0, n6 + 0.5 - 0.3, n4 + 0.5 + 0.3, n5 + d, n6 + 0.5 + 0.3);
         return collisionBoundingBox.m_02398608(box, (n - n4) * 2) == (n - n4) * 2 && collisionBoundingBox.m_03668526(box, (n3 - n6) * 2) == (n3 - n6) * 2;
      }
   }

   public static boolean isStandableBlock(C_46108969 world, int n, int n2, int n3, boolean flag, boolean flag2, C_15815210 state) {
      C_81592558 block = state.m_41958956();
      if (block == C_53524147.f_11276734) {
         return false;
      } else if (block.m_64429939()) {
         return true;
      } else if (block == C_53524147.f_29789050) {
         return true;
      } else if (block == C_53524147.f_91423975) {
         return true;
      } else if (block == C_53524147.f_11987800 || block == C_53524147.f_00206270 || block == C_53524147.f_01692748) {
         return true;
      } else if (block instanceof C_69835601) {
         return !(Boolean)state.m_55588988(C_69835601.f_25653593);
      } else if (!isWater(block)) {
         if (block.m_80029306() == C_89604096.f_60100127
            || block == C_53524147.f_21795054
            || block.m_80029306() == C_89604096.f_13130403
            || block == C_53524147.f_48033448) {
            return true;
         } else if (block instanceof C_44922783) {
            return true;
         } else if (block instanceof C_60248056) {
            return true;
         } else {
            return block instanceof C_03091284 ? true : block instanceof C_13231860;
         }
      } else {
         C_81592558 block2 = world.getBlockState2(n, n2 + 1, n3).m_41958956();
         if (block2 == C_53524147.f_36605105 || block2 == C_53524147.f_57376697) {
            return true;
         } else if (flag2) {
            return isWater(block2);
         } else {
            return !hasAdjacentFlowingLiquid(n, n2, n3, state, world) && block != C_53524147.f_05793737 ? isWater(block2) ^ flag : isWater(block2) && !flag;
         }
      }
   }

   public static boolean isBlockPassable(
      C_64041439 world, int n, int n2, int n3, C_15815210 state, int n4, int n5, int n6, double d, boolean flag, boolean flag2
   ) {
      return isBlockPassable(world, n, n2, n3, state, n4, n5, n6, d, flag, flag2, false);
   }

   public static boolean isLiquidAt(C_64041439 world, C_32594356 pos) {
      return world.m_77852500(pos) instanceof C_13709197;
   }

   public static boolean isLava(C_81592558 block) {
      return block == C_53524147.f_64157935 || block == C_53524147.f_01150505;
   }

   public static boolean isStandableBlock(C_46108969 world, int n, int n2, int n3, boolean flag, boolean flag2) {
      return isStandableBlock(world, n, n2, n3, flag, flag2, world.getBlockState2(n, n2, n3));
   }

   public static boolean isWater(C_81592558 block) {
      return block == C_53524147.f_05793737 || block == C_53524147.f_21368115;
   }

   public static boolean hasAdjacentFlowingLiquid(int n, int n2, int n3, C_15815210 state, C_46108969 world) {
      if (!(state.m_41958956() instanceof C_13709197)) {
         return false;
      } else {
         return state.m_55588988(C_13709197.f_64120905) != 0
            ? true
            : isFlowingLiquid(world.getBlockState2(n + 1, n2, n3))
               || isFlowingLiquid(world.getBlockState2(n - 1, n2, n3))
               || isFlowingLiquid(world.getBlockState2(n, n2, n3 + 1))
               || isFlowingLiquid(world.getBlockState2(n, n2, n3 - 1));
      }
   }

   public static boolean canPassThroughCorner(
      C_64041439 world, int n, int n2, int n3, int n4, int n5, int n6, boolean flag, boolean flag2, boolean flag3, boolean flag4
   ) {
      return canPassThroughTwoTall(world, n, n2, n3, world.getBlockState2(n, n2, n3), n4, n5, n6, flag, flag2, flag3, flag4);
   }
}
