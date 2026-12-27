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
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class MovementTraverse extends Movement {
   private boolean wasTheBridgeBlockAlwaysThere = true;

   public MovementTraverse(IBaritone baritone2, BetterBlockPos betterBlockPos, BetterBlockPos betterBlockPos2) {
      super(baritone2, betterBlockPos, betterBlockPos2, new BetterBlockPos[]{betterBlockPos2.up2(), betterBlockPos2}, betterBlockPos2.down2());
   }

   @Override
   public MovementState updateState(MovementState movementState) {
      super.updateState(movementState);
      BlockState state = BlockStateInterface.get(this.ctx, this.positionsToBreak[0]);
      BlockState state2 = BlockStateInterface.get(this.ctx, this.positionsToBreak[1]);
      if (movementState.getStatus() != MovementStatus.RUNNING) {
         if (!(Boolean)Baritone.settings().walkWhileBreaking.value) {
            return movementState;
         }

         if (movementState.getStatus() != MovementStatus.PREPPING) {
            return movementState;
         }

         if (MovementHelper.avoidWalkingInto(state.getBlock())) {
            return movementState;
         }

         if (MovementHelper.avoidWalkingInto(state2.getBlock())) {
            return movementState;
         }

         if (Math.max(Math.abs(this.ctx.player().x - (this.dest.getX() + 0.5)), Math.abs(this.ctx.player().z - (this.dest.getZ() + 0.5))) < 0.83) {
            return movementState;
         }

         if (!movementState.getTarget().getRotation().isPresent()) {
            return movementState;
         }

         float yaw = RotationUtils.calcRotationFromVec3d(
               this.ctx.playerHead(), VecUtils.calculateBlockCenter(this.ctx.world(), this.dest), this.ctx.playerRotations()
            )
            .getYaw();
         float pitch = ((Rotation)movementState.getTarget().getRotation().get()).getPitch();
         if (state.getBlock().isCube() || state.getBlock() instanceof AirBlock && (state2.getBlock().isCube() || state2.getBlock() instanceof AirBlock)) {
            pitch = 26.0F;
         }

         return movementState.setTarget(new MovementTarget(new Rotation(yaw, pitch), true)).setInput(Input.MOVE_FORWARD, true).setInput(Input.SPRINT, true);
      } else {
         movementState.setInput(Input.SNEAK, false);
         Block block = BlockStateInterface.get(this.ctx, this.src.down2()).getBlock();
         boolean flag = block == Blocks.LADDER || block == Blocks.VINE;
         if (state.getBlock() instanceof DoorBlock || state2.getBlock() instanceof DoorBlock) {
            boolean flag2 = state.getBlock() instanceof DoorBlock && !MovementHelper.isDoorPassable(this.ctx, this.src, this.dest)
               || state2.getBlock() instanceof DoorBlock && !MovementHelper.isDoorPassable(this.ctx, this.dest, this.src);
            boolean flag3 = !Blocks.IRON_DOOR.equals(state.getBlock()) && !Blocks.IRON_DOOR.equals(state2.getBlock());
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

         if (state.getBlock() instanceof FenceGateBlock || state2.getBlock() instanceof FenceGateBlock) {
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
         if (betterBlockPos2.getY() != this.dest.getY() && !flag) {
            this.logDebug("Wrong Y coordinate");
            return betterBlockPos2.getY() < this.dest.getY() ? movementState.setInput(Input.JUMP, true) : movementState;
         }

         if (flag4) {
            if (betterBlockPos2.equals(this.dest)) {
               return movementState.setStatus(MovementStatus.SUCCESS);
            }

            if (!(Boolean)Baritone.settings().overshootTraverse.value
               || !betterBlockPos2.equals(this.dest.add(this.getDirection()))
                  && !betterBlockPos2.equals(this.dest.add(this.getDirection()).add(this.getDirection()))) {
               Block block2 = BlockStateInterface.get(this.ctx, this.src).getBlock();
               Block block3 = BlockStateInterface.get(this.ctx, this.src.up2()).getBlock();
               double y2 = this.src.y2;
               if (!(this.ctx.player().y > y2 + 0.1)
                  || this.ctx.player().onGround
                  || block2 != Blocks.VINE && block2 != Blocks.LADDER && block3 != Blocks.VINE && block3 != Blocks.LADDER) {
                  BlockPos pos = this.dest.subtract(this.src).add(this.dest);
                  Block block4 = BlockStateInterface.get(this.ctx, pos).getBlock();
                  Block block5 = BlockStateInterface.get(this.ctx, pos.up()).getBlock();
                  if (this.wasTheBridgeBlockAlwaysThere
                     && (!MovementHelper.isLiquid(this.ctx, betterBlockPos2) || (Boolean)Baritone.settings().sprintInWater.value)
                     && (!MovementHelper.avoidWalkingInto(block4) || MovementHelper.isWater(block4))
                     && !MovementHelper.avoidWalkingInto(block5)) {
                     movementState.setInput(Input.SPRINT, true);
                  }

                  BlockState state3 = BlockStateInterface.get(this.ctx, this.dest.down2());
                  Object obj = this.positionsToBreak[0];
                  if (betterBlockPos2.getY() != this.dest.getY() && flag && (state3.getBlock() == Blocks.VINE || state3.getBlock() == Blocks.LADDER)) {
                     obj = state3.getBlock() == Blocks.VINE
                        ? MovementPillar.getAgainst(new CalculationContext(this.baritone), this.dest.down2())
                        : this.dest.offset2(((net.minecraft.util.math.Direction)state3.get(LadderBlock.FACING)).getOpposite());
                     if (obj == null) {
                        this.logDirect2("Unable to climb vines. Consider disabling allowVines.");
                        return movementState.setStatus(MovementStatus.UNREACHABLE);
                     }
                  }

                  MovementHelper.moveTowards(this.ctx, movementState, (BlockPos)obj);
                  return movementState;
               } else {
                  return movementState;
               }
            } else {
               return movementState.setStatus(MovementStatus.SUCCESS);
            }
         } else {
            this.wasTheBridgeBlockAlwaysThere = false;
            Block block6 = BlockStateInterface.get(this.ctx, betterBlockPos2.down()).getBlock();
            if ((block6.equals(Blocks.SOUL_SAND) || block6 instanceof SlabBlock)
               && Math.max(Math.abs(this.dest.getX() + 0.5 - this.ctx.player().x), Math.abs(this.dest.getZ() + 0.5 - this.ctx.player().z)) < 0.85) {
               MovementHelper.moveTowards(this.ctx, movementState, this.dest);
               return movementState.setInput(Input.MOVE_FORWARD, false).setInput(Input.MOVE_BACK, true);
            }

            double d3 = Math.max(Math.abs(this.ctx.player().x - (this.dest.getX() + 0.5)), Math.abs(this.ctx.player().z - (this.dest.getZ() + 0.5)));
            PlaceResult placeResult = MovementHelper.attemptToPlaceABlock(movementState, this.baritone, this.dest.down2(), false, true);
            if ((placeResult == PlaceResult.READY_TO_PLACE || d3 < 0.6) && !(Boolean)Baritone.settings().assumeSafeWalk.value) {
               movementState.setInput(Input.SNEAK, true);
            }

            switch (placeResult) {
               case READY_TO_PLACE:
                  if (this.ctx.player().isSneaking() || (Boolean)Baritone.settings().assumeSafeWalk.value) {
                     movementState.setInput(Input.CLICK_RIGHT, true);
                  }

                  return movementState;
               case ATTEMPTING:
                  if (d3 > 0.83) {
                     float yaw2 = RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.dest), this.ctx.playerRotations())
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
                     double d4 = (this.dest.getX() + this.src.getX() + 1.0) * 0.5;
                     double d5 = (this.dest.getY() + this.src.getY() - 1.0) * 0.5;
                     double d6 = (this.dest.getZ() + this.src.getZ() + 1.0) * 0.5;
                     BetterBlockPos betterBlockPos3 = this.src.down2();
                     Rotation rotation = RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), new Vec3d(d4, d5, d6), this.ctx.playerRotations());
                     float pitch2 = rotation.getPitch();
                     if (Math.max(Math.abs(this.ctx.player().x - d4), Math.abs(this.ctx.player().z - d6)) < 0.29) {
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

   public static double cost(CalculationContext calculationContext, int n, int n2, int n3, int n4, int n5) {
      BlockState state = calculationContext.get(n4, n2 + 1, n5);
      BlockState state2 = calculationContext.get(n4, n2, n5);
      BlockState state3 = calculationContext.get(n4, n2 - 1, n5);
      BlockState state4 = calculationContext.get(n, n2 - 1, n3);
      Block block = state4.getBlock();
      boolean flag = MovementHelper.mustBeSolidToWalkOn(calculationContext, n, n2 - 1, n3, state4);
      if (MovementHelper.canWalkOn2(calculationContext, n4, n2 - 1, n5, state3)) {
         double d = 4.63284688441047;
         boolean flag2 = false;
         if (!MovementHelper.isWater(state.getBlock()) && !MovementHelper.isWater(state2.getBlock())) {
            if (state3.getBlock() == Blocks.SOUL_SAND) {
               d += 2.316423442205235;
            } else if (state3.getBlock() == Blocks.WATER) {
               d += calculationContext.walkOnWaterOnePenalty;
            }

            if (block == Blocks.SOUL_SAND) {
               d += 2.316423442205235;
            }
         } else {
            d = calculationContext.waterWalkSpeed;
            flag2 = true;
         }

         double miningDurationTicks = MovementHelper.getMiningDurationTicks(calculationContext, n4, n2, n5, state2, false);
         if (miningDurationTicks >= 1000000.0) {
            return 1000000.0;
         }

         double miningDurationTicks2 = MovementHelper.getMiningDurationTicks(calculationContext, n4, n2 + 1, n5, state, true);
         if (miningDurationTicks == 0.0 && miningDurationTicks2 == 0.0) {
            if (!flag2 && calculationContext.canSprint) {
               d *= 0.7692444761225944;
            }

            return d;
         } else {
            if (block == Blocks.LADDER || block == Blocks.VINE) {
               miningDurationTicks *= 5.0;
               miningDurationTicks2 *= 5.0;
            }

            return d + miningDurationTicks + miningDurationTicks2;
         }
      } else if (block != Blocks.LADDER && block != Blocks.VINE) {
         if (!MovementHelper.isReplaceable(n4, n2 - 1, n5, state3, calculationContext.bsi)) {
            return 1000000.0;
         }

         boolean flag3 = MovementHelper.isWater(state.getBlock()) || MovementHelper.isWater(state2.getBlock());
         if (MovementHelper.isWater(state3.getBlock()) && flag3) {
            return 1000000.0;
         }

         double d2 = calculationContext.costOfPlacingAt(n4, n2 - 1, n5, state3);
         if (d2 >= 1000000.0) {
            return 1000000.0;
         }

         double miningDurationTicks3 = MovementHelper.getMiningDurationTicks(calculationContext, n4, n2, n5, state2, false);
         if (miningDurationTicks3 >= 1000000.0) {
            return 1000000.0;
         }

         double miningDurationTicks4 = MovementHelper.getMiningDurationTicks(calculationContext, n4, n2 + 1, n5, state, true);
         double d3 = flag3 ? calculationContext.waterWalkSpeed : 4.63284688441047;

         for (int j = 0; j < 5; j++) {
            int n6 = n4 + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[j].getOffsetX();
            int n7 = n2 - 1 + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[j].getOffsetY();
            int n8 = n5 + HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[j].getOffsetZ();
            if ((n6 != n || n8 != n3) && MovementHelper.canPlaceAgainst(calculationContext.bsi, n6, n7, n8)) {
               return d3 + d2 + miningDurationTicks3 + miningDurationTicks4;
            }
         }

         if (block == Blocks.SOUL_SAND || block instanceof SlabBlock && !((SlabBlock)block).isDouble()) {
            return 1000000.0;
         }

         if (!flag) {
            return 1000000.0;
         }

         Block block2 = calculationContext.getBlock(n, n2, n3);
         if ((block2 == Blocks.LILY_PAD || block2 == Blocks.CARPET) && block instanceof LiquidBlock) {
            return 1000000.0;
         }

         d3 *= 3.3207692307692307;
         return d3 + d2 + miningDurationTicks3 + miningDurationTicks4;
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
         Block block = BlockStateInterface.getBlock(this.ctx, this.src.down2());
         if (block == Blocks.LADDER || block == Blocks.VINE) {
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
