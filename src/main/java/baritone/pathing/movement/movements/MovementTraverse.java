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
import baritone.pathing.movement.PlaceResult;
import baritone.utils.BlockStateInterface;
import com.google.common.collect.ImmutableSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_22534799;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_94584382;

public class MovementTraverse extends Movement {
   private boolean wasTheBridgeBlockAlwaysThere = true;

   public MovementTraverse(IBaritone baritone2, BetterBlockPos betterBlockPos, BetterBlockPos betterBlockPos2) {
      super(baritone2, betterBlockPos, betterBlockPos2, new BetterBlockPos[]{betterBlockPos2.up2(), betterBlockPos2}, betterBlockPos2.down2());
   }

   @Override
   public MovementState updateState(MovementState movementState) {
      super.updateState(movementState);
      C_15815210 state = BlockStateInterface.get(this.ctx, this.positionsToBreak[0]);
      C_15815210 state2 = BlockStateInterface.get(this.ctx, this.positionsToBreak[1]);
      if (movementState.getStatus() != MovementStatus.RUNNING) {
         if (!(Boolean)Baritone.settings().walkWhileBreaking.value) {
            return movementState;
         } else if (movementState.getStatus() != MovementStatus.PREPPING) {
            return movementState;
         } else if (MovementHelper.avoidWalkingInto(state.m_41958956())) {
            return movementState;
         } else if (MovementHelper.avoidWalkingInto(state2.m_41958956())) {
            return movementState;
         } else if (Math.max(
               Math.abs(this.ctx.player().f_78826675 - (this.dest.m_32364273() + 0.5)), Math.abs(this.ctx.player().f_97691941 - (this.dest.m_23514936() + 0.5))
            )
            < 0.83) {
            return movementState;
         } else if (!movementState.getTarget().getRotation().isPresent()) {
            return movementState;
         } else {
            float yaw = RotationUtils.calcRotationFromVec3d(
                  this.ctx.playerHead(), VecUtils.calculateBlockCenter(this.ctx.world(), this.dest), this.ctx.playerRotations()
               )
               .getYaw();
            float pitch = ((Rotation)movementState.getTarget().getRotation().get()).getPitch();
            if (state.m_41958956().m_76696200()
               || state.m_41958956() instanceof C_63816781 && (state2.m_41958956().m_76696200() || state2.m_41958956() instanceof C_63816781)) {
               pitch = 26.0F;
            }

            return movementState.setTarget(new MovementTarget(new Rotation(yaw, pitch), true)).setInput(Input.MOVE_FORWARD, true).setInput(Input.SPRINT, true);
         }
      } else {
         movementState.setInput(Input.SNEAK, false);
         C_81592558 block = BlockStateInterface.get(this.ctx, this.src.down2()).m_41958956();
         boolean flag = block == C_53524147.f_29789050 || block == C_53524147.f_30632547;
         if (state.m_41958956() instanceof C_23969718 || state2.m_41958956() instanceof C_23969718) {
            boolean flag2 = state.m_41958956() instanceof C_23969718 && !MovementHelper.isDoorPassable(this.ctx, this.src, this.dest)
               || state2.m_41958956() instanceof C_23969718 && !MovementHelper.isDoorPassable(this.ctx, this.dest, this.src);
            boolean flag3 = !C_53524147.f_71446375.equals(state.m_41958956()) && !C_53524147.f_71446375.equals(state2.m_41958956());
            if (flag2 && flag3) {
               return movementState.setTarget(
                     new MovementTarget(
                        RotationUtils.calcRotationFromVec3d(
                           this.ctx.playerHead(), VecUtils.calculateBlockCenter(this.ctx.world(), this.positionsToBreak[0]), this.ctx.playerRotations()
                        ),
                        true
                     )
                  )
                  .setInput(Input.CLICK_RIGHT, true);
            }
         }

         if (state.m_41958956() instanceof C_19120995 || state2.m_41958956() instanceof C_19120995) {
            BetterBlockPos betterBlockPos = !MovementHelper.isGatePassable(this.ctx, this.positionsToBreak[0], this.src.up2())
               ? this.positionsToBreak[0]
               : (!MovementHelper.isGatePassable(this.ctx, this.positionsToBreak[1], this.src) ? this.positionsToBreak[1] : null);
            if (betterBlockPos != null) {
               Optional optional = RotationUtils.reachable(this.ctx, betterBlockPos);
               if (optional.isPresent()) {
                  return movementState.setTarget(new MovementTarget((Rotation)optional.get(), true)).setInput(Input.CLICK_RIGHT, true);
               }
            }
         }

         boolean flag4 = MovementHelper.canWalkOn2(this.ctx, this.positionToPlace) || flag;
         BetterBlockPos betterBlockPos2 = this.ctx.playerFeet();
         if (betterBlockPos2.m_62825721() != this.dest.m_62825721() && !flag) {
            this.logDebug("Wrong Y coordinate");
            return betterBlockPos2.m_62825721() < this.dest.m_62825721() ? movementState.setInput(Input.JUMP, true) : movementState;
         } else if (flag4) {
            if (betterBlockPos2.equals(this.dest)) {
               return movementState.setStatus(MovementStatus.SUCCESS);
            } else if (!(Boolean)Baritone.settings().overshootTraverse.value
               || !betterBlockPos2.equals(this.dest.m_77833549(this.getDirection()))
                  && !betterBlockPos2.equals(this.dest.m_77833549(this.getDirection()).m_77833549(this.getDirection()))) {
               C_81592558 block2 = BlockStateInterface.get(this.ctx, this.src).m_41958956();
               C_81592558 block3 = BlockStateInterface.get(this.ctx, this.src.up2()).m_41958956();
               double y2 = this.src.y2;
               if (!(this.ctx.player().f_31030949 > y2 + 0.1)
                  || this.ctx.player().f_47825615
                  || block2 != C_53524147.f_30632547 && block2 != C_53524147.f_29789050 && block3 != C_53524147.f_30632547 && block3 != C_53524147.f_29789050) {
                  C_32594356 pos = this.dest.m_28074946(this.src).m_77833549(this.dest);
                  C_81592558 block4 = BlockStateInterface.get(this.ctx, pos).m_41958956();
                  C_81592558 block5 = BlockStateInterface.get(this.ctx, pos.m_61542932()).m_41958956();
                  if (this.wasTheBridgeBlockAlwaysThere
                     && (!MovementHelper.isLiquid(this.ctx, betterBlockPos2) || (Boolean)Baritone.settings().sprintInWater.value)
                     && (!MovementHelper.avoidWalkingInto(block4) || MovementHelper.isWater(block4))
                     && !MovementHelper.avoidWalkingInto(block5)) {
                     movementState.setInput(Input.SPRINT, true);
                  }

                  C_15815210 state3 = BlockStateInterface.get(this.ctx, this.dest.down2());
                  Object obj = this.positionsToBreak[0];
                  if (betterBlockPos2.m_62825721() != this.dest.m_62825721()
                     && flag
                     && (state3.m_41958956() == C_53524147.f_30632547 || state3.m_41958956() == C_53524147.f_29789050)) {
                     obj = state3.m_41958956() == C_53524147.f_30632547
                        ? MovementPillar.getAgainst(new CalculationContext(this.baritone), this.dest.down2())
                        : this.dest.offset2(((C_28786548)state3.m_55588988(C_22534799.f_29282944)).m_12506097());
                     if (obj == null) {
                        this.logDirect2("Unable to climb vines. Consider disabling allowVines.");
                        return movementState.setStatus(MovementStatus.UNREACHABLE);
                     }
                  }

                  MovementHelper.moveTowards(this.ctx, movementState, (C_32594356)obj);
                  return movementState;
               } else {
                  return movementState;
               }
            } else {
               return movementState.setStatus(MovementStatus.SUCCESS);
            }
         } else {
            this.wasTheBridgeBlockAlwaysThere = false;
            C_81592558 block6 = BlockStateInterface.get(this.ctx, betterBlockPos2.m_23145905()).m_41958956();
            if ((block6.equals(C_53524147.f_37882916) || block6 instanceof C_60248056)
               && Math.max(
                     Math.abs(this.dest.m_32364273() + 0.5 - this.ctx.player().f_78826675),
                     Math.abs(this.dest.m_23514936() + 0.5 - this.ctx.player().f_97691941)
                  )
                  < 0.85) {
               MovementHelper.moveTowards(this.ctx, movementState, this.dest);
               return movementState.setInput(Input.MOVE_FORWARD, false).setInput(Input.MOVE_BACK, true);
            } else {
               double d3 = Math.max(
                  Math.abs(this.ctx.player().f_78826675 - (this.dest.m_32364273() + 0.5)),
                  Math.abs(this.ctx.player().f_97691941 - (this.dest.m_23514936() + 0.5))
               );
               PlaceResult placeResult = MovementHelper.attemptToPlaceABlock(movementState, this.baritone, this.dest.down2(), false, true);
               if ((placeResult == PlaceResult.READY_TO_PLACE || d3 < 0.6) && !(Boolean)Baritone.settings().assumeSafeWalk.value) {
                  movementState.setInput(Input.SNEAK, true);
               }

               switch (placeResult) {
                  case READY_TO_PLACE:
                     if (this.ctx.player().m_40164672() || (Boolean)Baritone.settings().assumeSafeWalk.value) {
                        movementState.setInput(Input.CLICK_RIGHT, true);
                     }

                     return movementState;
                  case ATTEMPTING:
                     if (d3 > 0.83) {
                        float yaw2 = RotationUtils.calcRotationFromVec3d(
                              this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.dest), this.ctx.playerRotations()
                           )
                           .getYaw();
                        if (Math.abs(movementState.getTarget().rotation.getYaw() - yaw2) < 0.1) {
                           return movementState.setInput(Input.MOVE_FORWARD, true);
                        }
                     } else if (this.ctx.playerRotations().isReallyCloseTo(movementState.getTarget().rotation)) {
                        return movementState.setInput(Input.CLICK_LEFT, true);
                     }

                     return movementState;
                  default:
                     if (betterBlockPos2.equals(this.dest)) {
                        double d4 = (this.dest.m_32364273() + this.src.m_32364273() + 1.0) * 0.5;
                        double d5 = (this.dest.m_62825721() + this.src.m_62825721() - 1.0) * 0.5;
                        double d6 = (this.dest.m_23514936() + this.src.m_23514936() + 1.0) * 0.5;
                        BetterBlockPos betterBlockPos3 = this.src.down2();
                        Rotation rotation = RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), new C_94584382(d4, d5, d6), this.ctx.playerRotations());
                        float pitch2 = rotation.getPitch();
                        if (Math.max(Math.abs(this.ctx.player().f_78826675 - d4), Math.abs(this.ctx.player().f_97691941 - d6)) < 0.29) {
                           float yaw3 = RotationUtils.calcRotationFromVec3d(
                                 VecUtils.getBlockPosCenter(this.dest), this.ctx.playerHead(), this.ctx.playerRotations()
                              )
                              .getYaw();
                           movementState.setTarget(new MovementTarget(new Rotation(yaw3, pitch2), true));
                           movementState.setInput(Input.MOVE_BACK, true);
                        } else {
                           movementState.setTarget(new MovementTarget(rotation, true));
                        }

                        if (this.ctx.isLookingAt(betterBlockPos3)) {
                           return movementState.setInput(Input.CLICK_RIGHT, true);
                        } else {
                           if (this.ctx.playerRotations().isReallyCloseTo(movementState.getTarget().rotation)) {
                              movementState.setInput(Input.CLICK_LEFT, true);
                           }

                           return movementState;
                        }
                     } else {
                        MovementHelper.moveTowards(this.ctx, movementState, this.positionsToBreak[0]);
                        return movementState;
                     }
               }
            }
         }
      }
   }

   public static double cost(CalculationContext calculationContext, int n, int n2, int n3, int n4, int n5) {
      C_15815210 state = calculationContext.get(n4, n2 + 1, n5);
      C_15815210 state2 = calculationContext.get(n4, n2, n5);
      C_15815210 state3 = calculationContext.get(n4, n2 - 1, n5);
      C_15815210 state4 = calculationContext.get(n, n2 - 1, n3);
      C_81592558 block = state4.m_41958956();
      boolean flag = MovementHelper.mustBeSolidToWalkOn(calculationContext, n, n2 - 1, n3, state4);
      if (MovementHelper.canWalkOn2(calculationContext, n4, n2 - 1, n5, state3)) {
         double d = 4.63284688441047;
         boolean flag2 = false;
         if (!MovementHelper.isWater(state.m_41958956()) && !MovementHelper.isWater(state2.m_41958956())) {
            if (state3.m_41958956() == C_53524147.f_37882916) {
               d += 2.316423442205235;
            } else if (state3.m_41958956() == C_53524147.f_21368115) {
               d += calculationContext.walkOnWaterOnePenalty;
            }

            if (block == C_53524147.f_37882916) {
               d += 2.316423442205235;
            }
         } else {
            d = calculationContext.waterWalkSpeed;
            flag2 = true;
         }

         double miningDurationTicks = MovementHelper.getMiningDurationTicks(calculationContext, n4, n2, n5, state2, false);
         if (miningDurationTicks >= 1000000.0) {
            return 1000000.0;
         } else {
            double miningDurationTicks2 = MovementHelper.getMiningDurationTicks(calculationContext, n4, n2 + 1, n5, state, true);
            if (miningDurationTicks == 0.0 && miningDurationTicks2 == 0.0) {
               if (!flag2 && calculationContext.canSprint) {
                  d *= 0.7692444761225944;
               }

               return d;
            } else {
               if (block == C_53524147.f_29789050 || block == C_53524147.f_30632547) {
                  miningDurationTicks *= 5.0;
                  miningDurationTicks2 *= 5.0;
               }

               return d + miningDurationTicks + miningDurationTicks2;
            }
         }
      } else if (block != C_53524147.f_29789050 && block != C_53524147.f_30632547) {
         if (!MovementHelper.isReplaceable(n4, n2 - 1, n5, state3, calculationContext.bsi)) {
            return 1000000.0;
         } else {
            boolean flag3 = MovementHelper.isWater(state.m_41958956()) || MovementHelper.isWater(state2.m_41958956());
            if (MovementHelper.isWater(state3.m_41958956()) && flag3) {
               return 1000000.0;
            } else {
               double d2 = calculationContext.costOfPlacingAt(n4, n2 - 1, n5, state3);
               if (d2 >= 1000000.0) {
                  return 1000000.0;
               } else {
                  double miningDurationTicks3 = MovementHelper.getMiningDurationTicks(calculationContext, n4, n2, n5, state2, false);
                  if (miningDurationTicks3 >= 1000000.0) {
                     return 1000000.0;
                  } else {
                     double miningDurationTicks4 = MovementHelper.getMiningDurationTicks(calculationContext, n4, n2 + 1, n5, state, true);
                     double d3 = flag3 ? calculationContext.waterWalkSpeed : 4.63284688441047;

                     for (int j = 0; j < 5; j++) {
                        int n6 = n4 + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[j].m_48689500();
                        int n7 = n2 - 1 + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[j].m_29389506();
                        int n8 = n5 + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[j].m_22521050();
                        if ((n6 != n || n8 != n3) && MovementHelper.canPlaceAgainst(calculationContext.bsi, n6, n7, n8)) {
                           return d3 + d2 + miningDurationTicks3 + miningDurationTicks4;
                        }
                     }

                     if (block == C_53524147.f_37882916 || block instanceof C_60248056 && !((C_60248056)block).m_07905513()) {
                        return 1000000.0;
                     } else if (!flag) {
                        return 1000000.0;
                     } else {
                        C_81592558 block2 = calculationContext.getBlock(n, n2, n3);
                        if ((block2 == C_53524147.f_36605105 || block2 == C_53524147.f_57376697) && block instanceof C_13709197) {
                           return 1000000.0;
                        } else {
                           d3 *= 3.3207692307692307;
                           return d3 + d2 + miningDurationTicks3 + miningDurationTicks4;
                        }
                     }
                  }
               }
            }
         }
      } else {
         return 1000000.0;
      }
   }

   @Override
   public boolean safeToCancel(MovementState movementState) {
      return movementState.getStatus() != MovementStatus.RUNNING || MovementHelper.canWalkOn2(this.ctx, this.dest.down2());
   }

   @Override
   public boolean prepared(MovementState movementState) {
      if (this.ctx.playerFeet().equals(this.src) || this.ctx.playerFeet().equals(this.src.down2())) {
         C_81592558 block = BlockStateInterface.getBlock(this.ctx, this.src.down2());
         if (block == C_53524147.f_29789050 || block == C_53524147.f_30632547) {
            movementState.setInput(Input.SNEAK, true);
         }
      }

      return super.prepared(movementState);
   }

   @Override
   public Set calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest);
   }

   @Override
   public void reset() {
      super.reset();
      this.wasTheBridgeBlockAlwaysThere = true;
   }

   @Override
   public double calculateCost(CalculationContext calculationContext) {
      return cost(calculationContext, this.src.x2, this.src.y2, this.src.z2, this.dest.x2, this.dest.z2);
   }
}
