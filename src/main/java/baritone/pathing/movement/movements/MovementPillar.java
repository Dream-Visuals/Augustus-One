package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.pathing.movement.MovementTarget;
import baritone.utils.BlockStateInterface;
import com.google.common.collect.ImmutableSet;
import java.util.Objects;
import java.util.Set;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_77418302;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_60248056.C_85190492;

public class MovementPillar extends Movement {
   @Override
   public double calculateCost(CalculationContext calculationContext) {
      return cost(calculationContext, this.src.x2, this.src.y2, this.src.z2);
   }

   @Override
   public Set calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest);
   }

   public static double cost(CalculationContext calculationContext, int n, int n2, int n3) {
      C_15815210 state = calculationContext.get(n, n2, n3);
      C_81592558 block = state.m_41958956();
      boolean flag = block == C_53524147.f_29789050 || block == C_53524147.f_30632547;
      C_15815210 state2 = calculationContext.get(n, n2 - 1, n3);
      if (!flag) {
         if (state2.m_41958956() == C_53524147.f_29789050 || state2.m_41958956() == C_53524147.f_30632547) {
            return 1000000.0;
         }

         if (state2.m_41958956() instanceof C_60248056
            && !((C_60248056)state2.m_41958956()).m_07905513()
            && state2.m_55588988(C_60248056.f_86254594) == C_85190492.f_93683456) {
            return 1000000.0;
         }
      }

      if (block == C_53524147.f_30632547 && !hasAgainst(calculationContext, n, n2, n3)) {
         return 1000000.0;
      } else {
         C_15815210 state3 = calculationContext.get(n, n2 + 2, n3);
         C_81592558 block2 = state3.m_41958956();
         if (block2 instanceof C_19120995) {
            return 1000000.0;
         } else {
            C_81592558 block3 = null;
            if (MovementHelper.isWater(block2) && MovementHelper.isWater(block)) {
               block3 = calculationContext.get(n, n2 + 1, n3).m_41958956();
               if (MovementHelper.isWater(block3)) {
                  return 8.51063829787234;
               }
            }

            double d = 0.0;
            if (!flag) {
               d = calculationContext.costOfPlacingAt(n, n2, n3, state);
               if (d >= 1000000.0) {
                  return 1000000.0;
               }

               if (state2.m_41958956() == C_53524147.f_11276734) {
                  d += 0.1;
               }
            }

            if (block instanceof C_13709197 || state2.m_41958956() instanceof C_13709197 && calculationContext.assumeWalkOnWater) {
               return 1000000.0;
            } else if ((block == C_53524147.f_36605105 || block == C_53524147.f_57376697) && state2.m_41958956() instanceof C_13709197) {
               return 1000000.0;
            } else {
               double miningDurationTicks = MovementHelper.getMiningDurationTicks(calculationContext, n, n2 + 2, n3, state3, true);
               if (miningDurationTicks >= 1000000.0) {
                  return 1000000.0;
               } else {
                  if (miningDurationTicks != 0.0) {
                     if (block2 != C_53524147.f_29789050 && block2 != C_53524147.f_30632547) {
                        if (calculationContext.get(n, n2 + 3, n3).m_41958956() instanceof C_77418302) {
                           if (block3 == null) {
                              block3 = calculationContext.get(n, n2 + 1, n3).m_41958956();
                           }

                           if (!(block2 instanceof C_77418302) || !(block3 instanceof C_77418302)) {
                              return 1000000.0;
                           }
                        }
                     } else {
                        miningDurationTicks = 0.0;
                     }
                  }

                  return flag ? 8.51063829787234 + miningDurationTicks * 5.0 : JUMP_ONE_BLOCK_COST + d + calculationContext.jumpPenalty + miningDurationTicks;
               }
            }
         }
      }
   }

   @Override
   public MovementState updateState(MovementState movementState) {
      super.updateState(movementState);
      if (movementState.getStatus() != MovementStatus.RUNNING) {
         return movementState;
      } else if (this.ctx.playerFeet().y2 < this.src.y2) {
         return movementState.setStatus(MovementStatus.UNREACHABLE);
      } else {
         C_15815210 state = BlockStateInterface.get(this.ctx, this.src);
         if (MovementHelper.isWater(state.m_41958956()) && MovementHelper.isWater(this.ctx, this.dest)) {
            movementState.setTarget(
               new MovementTarget(
                  RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.dest), this.ctx.playerRotations()), false
               )
            );
            C_94584382 blockPosCenter = VecUtils.getBlockPosCenter(this.dest);
            if (Math.abs(this.ctx.player().f_78826675 - blockPosCenter.f_96140729) > 0.2
               || Math.abs(this.ctx.player().f_97691941 - blockPosCenter.f_88390642) > 0.2) {
               movementState.setInput(Input.MOVE_FORWARD, true);
            }

            return this.ctx.playerFeet().equals(this.dest) ? movementState.setStatus(MovementStatus.SUCCESS) : movementState;
         } else {
            boolean flag = state.m_41958956() == C_53524147.f_29789050 || state.m_41958956() == C_53524147.f_30632547;
            boolean flag2 = state.m_41958956() == C_53524147.f_30632547;
            Rotation rotation = RotationUtils.calcRotationFromVec3d(
               this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.positionToPlace), this.ctx.playerRotations()
            );
            if (!flag) {
               movementState.setTarget(new MovementTarget(this.ctx.playerRotations().withPitch(rotation.getPitch()), true));
            }

            boolean flag3 = MovementHelper.canWalkOn2(this.ctx, this.src) || flag;
            if (flag) {
               C_32594356 pos = (C_32594356)(flag2
                  ? getAgainst(new CalculationContext(this.baritone), this.src)
                  : this.src.offset2(((C_28786548)state.m_55588988(C_22534799.f_29282944)).m_12506097()));
               if (pos == null) {
                  this.logDirect2("Unable to climb vines. Consider disabling allowVines.");
                  return movementState.setStatus(MovementStatus.UNREACHABLE);
               } else if (!this.ctx.playerFeet().equals(pos.m_61542932()) && !this.ctx.playerFeet().equals(this.dest)) {
                  if (MovementHelper.isBottomSlab(BlockStateInterface.get(this.ctx, this.src.down2()))) {
                     movementState.setInput(Input.JUMP, true);
                  }

                  MovementHelper.moveTowards(this.ctx, movementState, pos);
                  return movementState;
               } else {
                  return movementState.setStatus(MovementStatus.SUCCESS);
               }
            } else if (!((Baritone)this.baritone).getInventoryBehavior().throwaway(true, this.src.x2, this.src.y2, this.src.z2)) {
               return movementState.setStatus(MovementStatus.UNREACHABLE);
            } else {
               movementState.setInput(
                  Input.SNEAK, this.ctx.player().f_31030949 > this.dest.m_62825721() || this.ctx.player().f_31030949 < this.src.m_62825721() + 0.2
               );
               double d = this.ctx.player().f_78826675 - (this.dest.m_32364273() + 0.5);
               double d2 = this.ctx.player().f_97691941 - (this.dest.m_23514936() + 0.5);
               double d3 = Math.sqrt(d * d + d2 * d2);
               double d4 = Math.sqrt(this.ctx.player().f_24826402 * this.ctx.player().f_24826402 + this.ctx.player().f_21201587 * this.ctx.player().f_21201587);
               if (d3 > 0.17) {
                  movementState.setInput(Input.MOVE_FORWARD, true);
                  movementState.setTarget(new MovementTarget(rotation, true));
               } else if (d4 < 0.05) {
                  movementState.setInput(Input.JUMP, this.ctx.player().f_31030949 < this.dest.m_62825721());
               }

               if (!flag3) {
                  C_15815210 state2 = BlockStateInterface.get(this.ctx, this.src);
                  if (!(state2.m_41958956() instanceof C_63816781) && !state2.m_41958956().m_80029306().m_12141751()) {
                     RotationUtils.reachable3(this.ctx, this.src, this.ctx.playerController().getBlockReachDistance())
                        .map(obj -> new MovementTarget((Rotation)obj, true))
                        .ifPresent(obj2 -> movementState.setTarget((MovementTarget)obj2));
                     movementState.setInput(Input.JUMP, false);
                     movementState.setInput(Input.CLICK_LEFT, true);
                     flag3 = false;
                  } else if (this.ctx.player().m_40164672()
                     && (
                        Objects.equals(this.src.down2(), this.ctx.objectMouseOver().m_76126067())
                           || Objects.equals(this.src, this.ctx.objectMouseOver().m_76126067())
                     )
                     && this.ctx.player().f_31030949 > this.dest.m_62825721() + 0.1) {
                     movementState.setInput(Input.CLICK_RIGHT, true);
                  }
               }

               return this.ctx.playerFeet().equals(this.dest) && flag3 ? movementState.setStatus(MovementStatus.SUCCESS) : movementState;
            }
         }
      }
   }

   public static C_32594356 getAgainst(CalculationContext calculationContext, BetterBlockPos betterBlockPos) {
      if (calculationContext.get(betterBlockPos.north2()).m_41958956().m_70034106()) {
         return betterBlockPos.north2();
      } else if (calculationContext.get(betterBlockPos.south2()).m_41958956().m_70034106()) {
         return betterBlockPos.south2();
      } else if (calculationContext.get(betterBlockPos.east2()).m_41958956().m_70034106()) {
         return betterBlockPos.east2();
      } else {
         return calculationContext.get(betterBlockPos.west2()).m_41958956().m_70034106() ? betterBlockPos.west2() : null;
      }
   }

   public MovementPillar(IBaritone baritone2, BetterBlockPos betterBlockPos, BetterBlockPos betterBlockPos2) {
      super(baritone2, betterBlockPos, betterBlockPos2, new BetterBlockPos[]{betterBlockPos.up2(2)}, betterBlockPos);
   }

   @Override
   public boolean prepared(MovementState movementState) {
      if (this.ctx.playerFeet().equals(this.src) || this.ctx.playerFeet().equals(this.src.down2())) {
         C_81592558 block = BlockStateInterface.getBlock(this.ctx, this.src.down2());
         if (block == C_53524147.f_29789050 || block == C_53524147.f_30632547) {
            movementState.setInput(Input.SNEAK, true);
         }
      }

      return MovementHelper.isWater(this.ctx, this.dest.up2()) ? true : super.prepared(movementState);
   }

   public static boolean hasAgainst(CalculationContext calculationContext, int n, int n2, int n3) {
      return calculationContext.get(n + 1, n2, n3).m_41958956().m_70034106()
         || calculationContext.get(n - 1, n2, n3).m_41958956().m_70034106()
         || calculationContext.get(n, n2, n3 + 1).m_41958956().m_70034106()
         || calculationContext.get(n, n2, n3 - 1).m_41958956().m_70034106();
   }
}
