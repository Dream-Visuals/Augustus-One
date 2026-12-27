package baritone.pathing.movement.movements;

import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.pathing.movement.MovementTarget;
import baritone.utils.BlockStateInterface;
import baritone.utils.pathing.MutableMoveResult;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_77418302;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_94584382;

public class MovementDescend extends Movement {
   private int numTicks = 0;
   public boolean forceSafeMode = false;

   public void forceSafeMode() {
      this.forceSafeMode = true;
   }

   public boolean skipToAscend() {
      C_32594356 pos = this.dest.m_28074946(this.src.down2()).m_77833549(this.dest);
      return !MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(pos))
         && MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(pos).up2())
         && MovementHelper.canWalkThrough(this.ctx, new BetterBlockPos(pos).up2(2));
   }

   @Override
   public MovementState updateState(MovementState movementState) {
      super.updateState(movementState);
      if (movementState.getStatus() != MovementStatus.RUNNING) {
         return movementState;
      } else {
         BetterBlockPos betterBlockPos = this.ctx.playerFeet();
         C_32594356 pos = new C_32594356(
            this.dest.m_32364273() * 2 - this.src.m_32364273(), this.dest.m_62825721(), this.dest.m_23514936() * 2 - this.src.m_23514936()
         );
         if (!betterBlockPos.equals(this.dest) && !betterBlockPos.equals(pos)
            || !MovementHelper.isLiquid(this.ctx, this.dest) && !(this.ctx.player().f_31030949 - this.dest.m_62825721() < 0.5)) {
            if (this.safeMode()) {
               double d = (this.src.m_32364273() + 0.5) * 0.17 + (this.dest.m_32364273() + 0.5) * 0.83;
               double d2 = (this.src.m_23514936() + 0.5) * 0.17 + (this.dest.m_23514936() + 0.5) * 0.83;
               movementState.setTarget(
                     new MovementTarget(
                        RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), new C_94584382(d, this.dest.m_62825721(), d2), this.ctx.playerRotations())
                           .withPitch(this.ctx.playerRotations().getPitch()),
                        false
                     )
                  )
                  .setInput(Input.MOVE_FORWARD, true);
               return movementState;
            } else {
               double d3 = this.ctx.player().f_78826675 - (this.dest.m_32364273() + 0.5);
               double d4 = this.ctx.player().f_97691941 - (this.dest.m_23514936() + 0.5);
               double d5 = Math.sqrt(d3 * d3 + d4 * d4);
               double d6 = this.ctx.player().f_78826675 - (this.src.m_32364273() + 0.5);
               double d7 = this.ctx.player().f_97691941 - (this.src.m_23514936() + 0.5);
               double d8 = Math.sqrt(d6 * d6 + d7 * d7);
               if (!betterBlockPos.equals(this.dest) || d5 > 0.25) {
                  if (this.numTicks++ < 20 && d8 < 1.25) {
                     MovementHelper.moveTowards(this.ctx, movementState, pos);
                  } else {
                     MovementHelper.moveTowards(this.ctx, movementState, this.dest);
                  }
               }

               return movementState;
            }
         } else {
            return movementState.setStatus(MovementStatus.SUCCESS);
         }
      }
   }

   public MovementDescend(IBaritone baritone2, BetterBlockPos betterBlockPos, BetterBlockPos betterBlockPos2) {
      super(
         baritone2,
         betterBlockPos,
         betterBlockPos2,
         new BetterBlockPos[]{betterBlockPos2.up2(2), betterBlockPos2.up2(), betterBlockPos2},
         betterBlockPos2.down2()
      );
   }

   @Override
   public void reset() {
      super.reset();
      this.numTicks = 0;
      this.forceSafeMode = false;
   }

   public static boolean dynamicFallCost(
      CalculationContext calculationContext, int n, int n2, int n3, int n4, int n5, double d, C_15815210 state, MutableMoveResult mutableMoveResult
   ) {
      if (d != 0.0 && calculationContext.get(n4, n2 + 2, n5).m_41958956() instanceof C_77418302) {
         return false;
      } else if (!MovementHelper.canWalkThrough2(calculationContext, n4, n2 - 2, n5, state)) {
         return false;
      } else {
         double d2 = 0.0;
         int n6 = n2;
         int n7 = 3;

         while (true) {
            int n8 = n2 - n7;
            if (n8 < 0) {
               return false;
            }

            boolean flag = n7 >= calculationContext.minFallHeight;
            C_15815210 state2 = calculationContext.get(n4, n8, n5);
            int n9 = n7 - (n2 - n6);
            double d3 = 3.7062775075283763 + FALL_N_BLOCKS_COST[n9] + d + d2;
            if (flag && MovementHelper.isWater(state2.m_41958956())) {
               if (!MovementHelper.canWalkThrough2(calculationContext, n4, n8, n5, state2)) {
                  return false;
               }

               if (calculationContext.assumeWalkOnWater) {
                  return false;
               }

               if (MovementHelper.isFlowing(n4, n8, n5, state2, calculationContext.bsi)) {
                  return false;
               }

               if (!MovementHelper.canWalkOn2(calculationContext, n4, n8 - 1, n5)) {
                  return false;
               }

               mutableMoveResult.x = n4;
               mutableMoveResult.y = n8;
               mutableMoveResult.z = n5;
               mutableMoveResult.cost = d3;
               return false;
            }

            if (flag && calculationContext.allowFallIntoLava && MovementHelper.isLava(state2.m_41958956())) {
               mutableMoveResult.x = n4;
               mutableMoveResult.y = n8;
               mutableMoveResult.z = n5;
               mutableMoveResult.cost = d3;
               return false;
            }

            if (n9 > 11 || state2.m_41958956() != C_53524147.f_30632547 && state2.m_41958956() != C_53524147.f_29789050) {
               if (!MovementHelper.canWalkThrough2(calculationContext, n4, n8, n5, state2)) {
                  if (!MovementHelper.canWalkOn2(calculationContext, n4, n8, n5, state2)) {
                     return false;
                  }

                  if (MovementHelper.isBottomSlab(state2)) {
                     return false;
                  }

                  if (flag && n9 <= calculationContext.maxFallHeightNoWater + 1) {
                     mutableMoveResult.x = n4;
                     mutableMoveResult.y = n8 + 1;
                     mutableMoveResult.z = n5;
                     mutableMoveResult.cost = d3;
                     return false;
                  }

                  if (flag && calculationContext.hasWaterBucket && n9 <= calculationContext.maxFallHeightBucket + 1) {
                     mutableMoveResult.x = n4;
                     mutableMoveResult.y = n8 + 1;
                     mutableMoveResult.z = n5;
                     mutableMoveResult.cost = d3 + calculationContext.getPlaceBlockCost();
                     return true;
                  }

                  return false;
               }
            } else {
               d2 += FALL_N_BLOCKS_COST[n9 - 1];
               d2 += 6.666666666666667;
               n6 = n8;
            }

            n7++;
         }
      }
   }

   @Override
   public double calculateCost(CalculationContext calculationContext) {
      MutableMoveResult mutableMoveResult = new MutableMoveResult();
      cost(calculationContext, this.src.x2, this.src.y2, this.src.z2, this.dest.x2, this.dest.z2, mutableMoveResult);
      return mutableMoveResult.y != this.dest.y2 ? 1000000.0 : mutableMoveResult.cost;
   }

   public boolean safeMode() {
      if (this.forceSafeMode) {
         return true;
      } else {
         C_32594356 pos = this.dest.m_28074946(this.src.down2()).m_77833549(this.dest);
         if (this.skipToAscend()) {
            return true;
         } else {
            for (int j = 0; j <= 2; j++) {
               if (MovementHelper.avoidWalkingInto(BlockStateInterface.getBlock(this.ctx, pos.m_64154259(j)))) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   @Override
   public Set calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest.up2(), this.dest);
   }

   public static void cost(CalculationContext calculationContext, int n, int n2, int n3, int n4, int n5, MutableMoveResult mutableMoveResult) {
      double d = 0.0;
      C_15815210 state = calculationContext.get(n4, n2 - 1, n5);
      d += MovementHelper.getMiningDurationTicks(calculationContext, n4, n2 - 1, n5, state, false);
      if (!(d >= 1000000.0)) {
         d += MovementHelper.getMiningDurationTicks(calculationContext, n4, n2, n5, false);
         if (!(d >= 1000000.0)) {
            d += MovementHelper.getMiningDurationTicks(calculationContext, n4, n2 + 1, n5, true);
            if (!(d >= 1000000.0)) {
               C_81592558 block = calculationContext.get(n, n2 - 1, n3).m_41958956();
               if (block != C_53524147.f_29789050 && block != C_53524147.f_30632547) {
                  C_15815210 state2 = calculationContext.get(n4, n2 - 2, n5);
                  if (!MovementHelper.canWalkOn2(calculationContext, n4, n2 - 2, n5, state2)) {
                     dynamicFallCost(calculationContext, n, n2, n3, n4, n5, d, state2, mutableMoveResult);
                  } else if (state.m_41958956() != C_53524147.f_29789050 && state.m_41958956() != C_53524147.f_30632547) {
                     double d2 = 3.7062775075283763;
                     if (block == C_53524147.f_37882916) {
                        d2 *= 2.0;
                     }

                     d += d2 + Math.max(FALL_N_BLOCKS_COST[1], 0.9265693768820937);
                     mutableMoveResult.x = n4;
                     mutableMoveResult.y = n2 - 1;
                     mutableMoveResult.z = n5;
                     mutableMoveResult.cost = d;
                  }
               }
            }
         }
      }
   }
}
