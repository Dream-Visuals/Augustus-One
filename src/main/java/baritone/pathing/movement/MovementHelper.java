package baritone.pathing.movement;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.ActionCosts;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.precompute.Ternary;
import baritone.utils.BlockStateInterface;
import baritone.utils.ToolSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.EndPortalBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.LilyPadBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.DoublePlantBlock.Variant;
import net.minecraft.block.SlabBlock.Half;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Direction.Plane;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public interface MovementHelper extends Helper, ActionCosts {
   static boolean isGatePassable(IPlayerContext playerContext, BlockPos pos, BlockPos pos2) {
      if (pos2.equals(pos)) {
         return false;
      }

      BlockState state = BlockStateInterface.get(playerContext, pos);
      return !(state.getBlock() instanceof FenceGateBlock) ? true : ((Boolean)state.get(FenceGateBlock.OPEN));
   }

   static boolean isWater(Block block) {
      return block == Blocks.FLOWING_WATER || block == Blocks.WATER;
   }

   static boolean isDoorPassable(BlockPos pos, BlockState state, BlockPos pos2, BooleanProperty propertyBool) {
      if (pos2.equals(pos)) {
         return false;
      }

      Axis axis = ((net.minecraft.util.math.Direction)state.get(DirectionProperty.of("facing", Plane.HORIZONTAL))).getAxis();
      boolean value = (Boolean)state.get(propertyBool);
      Axis axis2;
      if (!pos2.north().equals(pos) && !pos2.south().equals(pos)) {
         if (!pos2.east().equals(pos) && !pos2.west().equals(pos)) {
            return true;
         }

         axis2 = Axis.X;
      } else {
         axis2 = Axis.Z;
      }

      return axis == axis2 == value;
   }

   @Deprecated
   static boolean isReplacable(int n, int n2, int n3, BlockState state, BlockStateInterface blockStateInterface) {
      return isReplaceable(n, n2, n3, state, blockStateInterface);
   }

   static boolean mustBeSolidToWalkOn(CalculationContext calculationContext, int n, int n2, int n3, BlockState state) {
      Block block = state.getBlock();
      if (block != Blocks.LADDER && block != Blocks.VINE) {
         if (block instanceof LiquidBlock) {
            if (calculationContext.assumeWalkOnWater) {
               return false;
            }

            if (calculationContext.getBlock(n, n2 + 1, n3) instanceof LiquidBlock) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static Ternary fullyPassableState(BlockState state) {
      Block block = state.getBlock();
      if (block == Blocks.AIR) {
         return Ternary.YES;
      }

      if (block != Blocks.FIRE
         && block != Blocks.TRIPWIRE
         && block != Blocks.WEB
         && block != Blocks.VINE
         && block != Blocks.LADDER
         && block != Blocks.COCOA
         && !(block instanceof DoorBlock)
         && !(block instanceof FenceGateBlock)
         && !(block instanceof SnowLayerBlock)
         && !(block instanceof LiquidBlock)
         && !(block instanceof TrapdoorBlock)
         && !(block instanceof EndPortalBlock)
         && !(block instanceof SkullBlock)) {
         try {
            return block.canWalkThrough(null, null) ? Ternary.YES : Ternary.NO;
         } catch (Throwable e) {
            System.out.println("The block " + state.getBlock().getName() + " requires a special case due to the exception " + e.getMessage());
            return Ternary.MAYBE;
         }
      } else {
         return Ternary.NO;
      }
   }

   static boolean canWalkOn(IPlayerContext playerContext, BetterBlockPos betterBlockPos, BlockState state) {
      return canWalkOn(new BlockStateInterface(playerContext), betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, state);
   }

   static boolean canWalkOn2(IPlayerContext playerContext, BetterBlockPos betterBlockPos) {
      return canWalkOn(new BlockStateInterface(playerContext), betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2);
   }

   static boolean canWalkOn(BlockStateInterface blockStateInterface, int n, int n2, int n3, BlockState state) {
      Ternary ternary = canWalkOnState(state);
      if (ternary == Ternary.YES) {
         return true;
      } else {
         return ternary == Ternary.NO ? false : canWalkOnPosition(blockStateInterface, n, n2, n3, state);
      }
   }

   static void switchToBestToolFor(IPlayerContext playerContext, BlockState state, ToolSet toolSet, boolean flag) {
      if ((Boolean)Baritone.settings().autoTool.value && !(Boolean)Baritone.settings().assumeExternalAutoTool.value) {
         playerContext.player().inventory.selectedSlot = toolSet.getBestSlot(state.getBlock(), flag);
      }
   }

   static boolean canWalkOn2(CalculationContext calculationContext, int n, int n2, int n3) {
      return canWalkOn2(calculationContext, n, n2, n3, calculationContext.get(n, n2, n3));
   }

   static boolean canPlaceAgainst2(BlockStateInterface blockStateInterface, BlockPos pos) {
      return canPlaceAgainst(blockStateInterface, pos.getX(), pos.getY(), pos.getZ());
   }

   static boolean isWater(IPlayerContext playerContext, BlockPos pos) {
      return isWater(BlockStateInterface.getBlock(playerContext, pos));
   }

   static boolean canWalkThroughPosition(BlockStateInterface blockStateInterface, int n, int n2, int n3, BlockState state) {
      Block block = state.getBlock();
      if (block == Blocks.CARPET) {
         return canWalkOn(blockStateInterface, n, n2 - 1, n3);
      }

      if (block instanceof SnowLayerBlock) {
         if (!blockStateInterface.worldContainsLoadedChunk(n, n3)) {
            return true;
         } else {
            return ((Integer)state.get(SnowLayerBlock.LAYERS)) >= 3 ? false : canWalkOn(blockStateInterface, n, n2 - 1, n3);
         }
      } else {
         if (!(block instanceof LiquidBlock)) {
            return block.canWalkThrough(blockStateInterface.access, blockStateInterface.isPassableBlockPos.set(n, n2, n3));
         }

         if (isFlowing(n, n2, n3, state, blockStateInterface)) {
            return false;
         }

         if ((Boolean)Baritone.settings().assumeWalkOnWater.value) {
            return false;
         }

         BlockState state2 = blockStateInterface.get0(n, n2 + 1, n3);
         return !(state2.getBlock() instanceof LiquidBlock) && !(state2.getBlock() instanceof LilyPadBlock)
            ? block == Blocks.WATER || block == Blocks.FLOWING_WATER
            : false;
      }
   }

   static boolean avoidAdjacent(BlockStateInterface blockStateInterface, int n, int n2, int n3, boolean flag) {
      BlockState state = blockStateInterface.get0(n, n2, n3);
      Block block = state.getBlock();
      if (!flag
         && block instanceof FallingBlock
         && (Boolean)Baritone.settings().avoidUpdatingFallingBlocks.value
         && FallingBlock.canFallThrough(blockStateInterface.get0(n, n2 - 1, n3))) {
         return true;
      }

      if (block instanceof LiquidBlock) {
         if (!flag && !(Boolean)Baritone.settings().strictLiquidCheck.value) {
            int value = (Integer)state.get(LiquidBlock.LEVEL);
            return value == 0 ? true : !(blockStateInterface.get0(n, n2 - 1, n3).getBlock() instanceof LiquidBlock);
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   static boolean canWalkOn(IPlayerContext playerContext, BlockPos pos) {
      return canWalkOn(new BlockStateInterface(playerContext), pos.getX(), pos.getY(), pos.getZ());
   }

   static double getMiningDurationTicks(CalculationContext calculationContext, int n, int n2, int n3, boolean flag) {
      return getMiningDurationTicks(calculationContext, n, n2, n3, calculationContext.get(n, n2, n3), flag);
   }

   static boolean isReplaceable(int n, int n2, int n3, BlockState state, BlockStateInterface blockStateInterface) {
      Block block = state.getBlock();
      if (block == Blocks.AIR || isWater(block)) {
         return true;
      }

      if (block instanceof SnowLayerBlock) {
         return !blockStateInterface.worldContainsLoadedChunk(n, n3) ? true : ((Integer)state.get(SnowLayerBlock.LAYERS)) == 1;
      }

      if (!(block instanceof DoublePlantBlock)) {
         return state.getBlock().getMaterial().isReplaceable();
      }

      Variant value = (Variant)state.get(DoublePlantBlock.VARIANT);
      return value == Variant.FERN || value == Variant.GRASS;
   }

   static Ternary canWalkThroughState(BlockState state) {
      Block block = state.getBlock();
      if (block == Blocks.AIR) {
         return Ternary.YES;
      }

      if (block != Blocks.FIRE
         && block != Blocks.TRIPWIRE
         && block != Blocks.WEB
         && block != Blocks.END_PORTAL
         && block != Blocks.COCOA
         && !(block instanceof SkullBlock)
         && !(block instanceof TrapdoorBlock)) {
         if (((List)Baritone.settings().blocksToAvoid.value).contains(block)) {
            return Ternary.NO;
         }

         if (block instanceof DoorBlock || block instanceof FenceGateBlock) {
            return block == Blocks.IRON_DOOR ? Ternary.NO : Ternary.YES;
         }

         if (block == Blocks.CARPET) {
            return Ternary.MAYBE;
         }

         if (block instanceof SnowLayerBlock) {
            return Ternary.MAYBE;
         }

         if (block instanceof LiquidBlock) {
            return ((Integer)state.get(LiquidBlock.LEVEL)) != 0 ? Ternary.NO : Ternary.MAYBE;
         }

         if (block instanceof CauldronBlock) {
            return Ternary.NO;
         }

         try {
            return block.canWalkThrough(null, null) ? Ternary.YES : Ternary.NO;
         } catch (Throwable e) {
            System.out.println("The block " + state.getBlock().getName() + " requires a special case due to the exception " + e.getMessage());
            return Ternary.MAYBE;
         }
      } else {
         return Ternary.NO;
      }
   }

   static boolean isFlowing(int n, int n2, int n3, BlockState state, BlockStateInterface blockStateInterface) {
      if (!(state.getBlock() instanceof LiquidBlock)) {
         return false;
      } else {
         return ((Integer)state.get(LiquidBlock.LEVEL)) != 0
            ? true
            : possiblyFlowing(blockStateInterface.get0(n + 1, n2, n3))
               || possiblyFlowing(blockStateInterface.get0(n - 1, n2, n3))
               || possiblyFlowing(blockStateInterface.get0(n, n2, n3 + 1))
               || possiblyFlowing(blockStateInterface.get0(n, n2, n3 - 1));
      }
   }

   static boolean isTransparent(Block block) {
      return block == Blocks.AIR || block == Blocks.FLOWING_LAVA || block == Blocks.FLOWING_WATER || block == Blocks.WATER;
   }

   static boolean fullyPassable(CalculationContext calculationContext, int n, int n2, int n3) {
      return fullyPassable(calculationContext, n, n2, n3, calculationContext.get(n, n2, n3));
   }

   static boolean avoidWalkingInto(Block block) {
      return block instanceof LiquidBlock || block == Blocks.CACTUS || block == Blocks.FIRE || block == Blocks.END_PORTAL || block == Blocks.WEB;
   }

   static boolean isDoorPassable(IPlayerContext playerContext, BlockPos pos, BlockPos pos2) {
      if (pos2.equals(pos)) {
         return false;
      }

      BlockState state = BlockStateInterface.get(playerContext, pos);
      return !(state.getBlock() instanceof DoorBlock) ? true : isDoorPassable(pos, state, pos2, DoorBlock.OPEN);
   }

   static boolean canWalkThrough(CalculationContext calculationContext, int n, int n2, int n3) {
      return calculationContext.precomputedData.canWalkThrough(calculationContext.bsi, n, n2, n3, calculationContext.get(n, n2, n3));
   }

   static boolean canWalkOn2(CalculationContext calculationContext, int n, int n2, int n3, BlockState state) {
      return calculationContext.precomputedData.canWalkOn(calculationContext.bsi, n, n2, n3, state);
   }

   static boolean canWalkOnPosition(BlockStateInterface blockStateInterface, int n, int n2, int n3, BlockState state) {
      Block block = state.getBlock();
      if (!isWater(block)) {
         return isLava(block) && !isFlowing(n, n2, n3, state, blockStateInterface) && (Boolean)Baritone.settings().assumeWalkOnLava.value;
      } else {
         Block block2 = blockStateInterface.get0(n, n2 + 1, n3).getBlock();
         if (block2 != Blocks.LILY_PAD && block2 != Blocks.CARPET) {
            return !isFlowing(n, n2, n3, state, blockStateInterface) && block != Blocks.FLOWING_WATER
               ? isWater(block2) ^ (Boolean)Baritone.settings().assumeWalkOnWater.value
               : isWater(block2) && !(Boolean)Baritone.settings().assumeWalkOnWater.value;
         } else {
            return true;
         }
      }
   }

   static void moveTowards(IPlayerContext playerContext, MovementState movementState, BlockPos pos) {
      movementState.setTarget(
            new MovementTarget(
               RotationUtils.calcRotationFromVec3d(playerContext.playerHead(), VecUtils.getBlockPosCenter(pos), playerContext.playerRotations())
                  .withPitch(playerContext.playerRotations().getPitch()),
               false
            )
         )
         .setInput(Input.MOVE_FORWARD, true);
   }

   static void switchToBestToolFor(IPlayerContext playerContext, BlockState state) {
      switchToBestToolFor(playerContext, state, new ToolSet(playerContext.player()), (Boolean)BaritoneAPI.getSettings().preferSilkTouch.value);
   }

   static boolean canPlaceAgainst(BlockStateInterface blockStateInterface, int n, int n2, int n3) {
      return canPlaceAgainst(blockStateInterface, n, n2, n3, blockStateInterface.get0(n, n2, n3));
   }

   static boolean fullyPassablePosition(BlockStateInterface blockStateInterface, int n, int n2, int n3, BlockState state) {
      return state.getBlock().canWalkThrough(blockStateInterface.access, blockStateInterface.isPassableBlockPos.set(n, n2, n3));
   }

   static boolean possiblyFlowing(BlockState state) {
      return state.getBlock() instanceof LiquidBlock && ((Integer)state.get(LiquidBlock.LEVEL)) != 0;
   }

   static double getMiningDurationTicks(CalculationContext calculationContext, int n, int n2, int n3, BlockState state, boolean flag) {
      Block block = state.getBlock();
      if (!canWalkThrough2(calculationContext, n, n2, n3, state)) {
         if (block instanceof LiquidBlock) {
            return 1000000.0;
         }

         double d = calculationContext.breakCostMultiplierAt(n, n2, n3, state);
         if (d >= 1000000.0) {
            return 1000000.0;
         }

         if (avoidBreaking(calculationContext.bsi, n, n2, n3, state)) {
            return 1000000.0;
         }

         double strVsBlock = calculationContext.toolSet.getStrVsBlock(state);
         if (strVsBlock <= 0.0) {
            return 1000000.0;
         }

         double d2 = 1.0 / strVsBlock;
         d2 += calculationContext.breakBlockAdditionalCost;
         d2 *= d;
         if (flag) {
            BlockState state2 = calculationContext.get(n, n2 + 1, n3);
            if (state2.getBlock() instanceof FallingBlock) {
               d2 += getMiningDurationTicks(calculationContext, n, n2 + 1, n3, state2, true);
            }
         }

         return d2;
      } else {
         return 0.0;
      }
   }

   static boolean canPlaceAgainst(IPlayerContext playerContext, BlockPos pos) {
      return canPlaceAgainst2(new BlockStateInterface(playerContext), pos);
   }

   static boolean canWalkThrough2(BlockStateInterface blockStateInterface, int n, int n2, int n3) {
      return canWalkThrough(blockStateInterface, n, n2, n3, blockStateInterface.get0(n, n2, n3));
   }

   static boolean isLiquid(IPlayerContext playerContext, BlockPos pos) {
      return BlockStateInterface.getBlock(playerContext, pos) instanceof LiquidBlock;
   }

   static Ternary canWalkOnState(BlockState state) {
      Block block = state.getBlock();
      if (state.getBlock().blocksAmbientLight()) {
         return Ternary.YES;
      }

      if (block != Blocks.LADDER && (block != Blocks.VINE || !(Boolean)Baritone.settings().allowVines.value)) {
         if (block == Blocks.FARMLAND) {
            return Ternary.YES;
         } else if (block == Blocks.ENDER_CHEST || block == Blocks.CHEST || block == Blocks.TRAPPED_CHEST) {
            return Ternary.YES;
         } else if (block == Blocks.GLASS || block == Blocks.STAINED_GLASS) {
            return Ternary.YES;
         } else if (block instanceof StairsBlock) {
            return Ternary.YES;
         } else if (isWater(block)) {
            return Ternary.MAYBE;
         } else if (isLava(block) && (Boolean)Baritone.settings().assumeWalkOnLava.value) {
            return Ternary.MAYBE;
         } else if (!(block instanceof SlabBlock)) {
            return Ternary.NO;
         } else if ((Boolean)Baritone.settings().allowWalkOnBottomSlab.value) {
            return Ternary.YES;
         } else if (((SlabBlock)block).isDouble()) {
            return Ternary.YES;
         } else {
            return state.get(SlabBlock.HALF) != Half.BOTTOM ? Ternary.YES : Ternary.NO;
         }
      } else {
         return Ternary.YES;
      }
   }

   static PlaceResult attemptToPlaceABlock(MovementState movementState, IBaritone baritone, BlockPos pos, boolean flag, boolean flag2) {
      IPlayerContext playerContext = baritone.getPlayerContext();
      Optional optional = RotationUtils.reachable2(playerContext, pos, flag2);
      boolean flag3 = false;
      if (optional.isPresent()) {
         movementState.setTarget(new MovementTarget((Rotation)optional.get(), true));
         flag3 = true;
      }

      int n = 0;

      while (true) {
         label83: {
            if (n < 5) {
               BlockPos pos2 = pos.offset(Movement.HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[n]);
               if (!canPlaceAgainst(playerContext, pos2)) {
                  break label83;
               }

               if (!((Baritone)baritone).getInventoryBehavior().throwaway(false, pos.getX(), pos.getY(), pos.getZ())) {
                  Helper.HELPER.logDebug("bb pls get me some blocks. dirt, netherrack, cobble");
                  movementState.setStatus(MovementStatus.UNREACHABLE);
                  return PlaceResult.NO_OPTION;
               }

               double d = (pos.getX() + pos2.getX() + 1.0) * 0.5;
               double d2 = (pos.getY() + pos2.getY() + 0.5) * 0.5;
               double d3 = (pos.getZ() + pos2.getZ() + 1.0) * 0.5;
               Rotation rotation = RotationUtils.calcRotationFromVec3d(
                  flag2 ? RayTraceUtils.inferSneakingEyePosition(playerContext.player()) : playerContext.playerHead(),
                  new Vec3d(d, d2, d3),
                  playerContext.playerRotations()
               );
               Rotation rotation2 = baritone.getLookBehavior().getAimProcessor().peekRotation(rotation);
               HitResult hit = RayTraceUtils.rayTraceTowards(playerContext.player(), rotation2, playerContext.playerController().getBlockReachDistance(), flag2);
               if (hit == null || hit.type != Type.BLOCK || !hit.getPos().equals(pos2) || !hit.getPos().offset(hit.face).equals(pos)) {
                  break label83;
               }

               movementState.setTarget(new MovementTarget(rotation, true));
               flag3 = true;
               if (flag) {
                  break label83;
               }
            }

            if (playerContext.getSelectedBlock().isPresent()) {
               BlockPos pos3 = (BlockPos)playerContext.getSelectedBlock().get();
               Direction sideHit = playerContext.objectMouseOver().face;
               if (pos3.equals(pos) || canPlaceAgainst(playerContext, pos3) && pos3.offset(sideHit).equals(pos)) {
                  if (flag2) {
                     movementState.setInput(Input.SNEAK, true);
                  }

                  ((Baritone)baritone).getInventoryBehavior().throwaway(true, pos.getX(), pos.getY(), pos.getZ());
                  return PlaceResult.READY_TO_PLACE;
               }
            }

            if (flag3) {
               if (flag2) {
                  movementState.setInput(Input.SNEAK, true);
               }

               ((Baritone)baritone).getInventoryBehavior().throwaway(true, pos.getX(), pos.getY(), pos.getZ());
               return PlaceResult.ATTEMPTING;
            }

            return PlaceResult.NO_OPTION;
         }

         n++;
      }
   }

   static boolean canWalkThrough2(CalculationContext calculationContext, int n, int n2, int n3, BlockState state) {
      return calculationContext.precomputedData.canWalkThrough(calculationContext.bsi, n, n2, n3, state);
   }

   static boolean canWalkThrough(BlockStateInterface blockStateInterface, int n, int n2, int n3, BlockState state) {
      Ternary ternary = canWalkThroughState(state);
      if (ternary == Ternary.YES) {
         return true;
      } else {
         return ternary == Ternary.NO ? false : canWalkThroughPosition(blockStateInterface, n, n2, n3, state);
      }
   }

   static boolean isLava(Block block) {
      return block == Blocks.FLOWING_LAVA || block == Blocks.LAVA;
   }

   static boolean fullyPassable(CalculationContext calculationContext, int n, int n2, int n3, BlockState state) {
      return calculationContext.precomputedData.fullyPassable(calculationContext.bsi, n, n2, n3, state);
   }

   static boolean isBottomSlab(BlockState state) {
      return state.getBlock() instanceof SlabBlock && !((SlabBlock)state.getBlock()).isDouble() && state.get(SlabBlock.HALF) == Half.BOTTOM;
   }

   static boolean fullyPassable(IPlayerContext playerContext, BlockPos pos) {
      BlockState blockState = playerContext.world().getBlockState(pos);
      Ternary ternary = fullyPassableState(blockState);
      if (ternary == Ternary.YES) {
         return true;
      } else {
         return ternary == Ternary.NO ? false : fullyPassablePosition(new BlockStateInterface(playerContext), pos.getX(), pos.getY(), pos.getZ(), blockState);
      }
   }

   static boolean canPlaceAgainst(BlockStateInterface blockStateInterface, int n, int n2, int n3, BlockState state) {
      return !blockStateInterface.worldBorder.canPlaceAt(n, n3)
         ? false
         : state.getBlock().blocksAmbientLight() || state.getBlock().isOpaque() || state.getBlock() == Blocks.GLASS || state.getBlock() == Blocks.STAINED_GLASS;
   }

   static boolean canWalkThrough(IPlayerContext playerContext, BetterBlockPos betterBlockPos) {
      return canWalkThrough2(new BlockStateInterface(playerContext), betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2);
   }

   static boolean avoidBreaking(BlockStateInterface blockStateInterface, int n, int n2, int n3, BlockState state) {
      if (!blockStateInterface.worldBorder.canPlaceAt(n, n3)) {
         return true;
      }

      Block block = state.getBlock();
      return ((List)Baritone.settings().blocksToDisallowBreaking.value).contains(block)
         || block == Blocks.ICE
         || block instanceof InfestedBlock
         || avoidAdjacent(blockStateInterface, n, n2 + 1, n3, true)
         || avoidAdjacent(blockStateInterface, n + 1, n2, n3, false)
         || avoidAdjacent(blockStateInterface, n - 1, n2, n3, false)
         || avoidAdjacent(blockStateInterface, n, n2, n3 + 1, false)
         || avoidAdjacent(blockStateInterface, n, n2, n3 - 1, false);
   }

   static boolean canWalkOn(BlockStateInterface blockStateInterface, int n, int n2, int n3) {
      return canWalkOn(blockStateInterface, n, n2, n3, blockStateInterface.get0(n, n2, n3));
   }
}
