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
import fr.augustusfabric.added.FallingBlockStatics;
import java.util.List;
import java.util.Optional;
import net.minecraft.unmapped.C_07875330;
import net.minecraft.unmapped.C_13231860;
import net.minecraft.unmapped.C_13709197;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_19120995;
import net.minecraft.unmapped.C_19265696;
import net.minecraft.unmapped.C_23969718;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_31511251;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42812253;
import net.minecraft.unmapped.C_42856767;
import net.minecraft.unmapped.C_48336468;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_60248056;
import net.minecraft.unmapped.C_65583979;
import net.minecraft.unmapped.C_69512333;
import net.minecraft.unmapped.C_69835601;
import net.minecraft.unmapped.C_77418302;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_89496465;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_28786548.C_08529626;
import net.minecraft.unmapped.C_28786548.C_48670619;
import net.minecraft.unmapped.C_60248056.C_85190492;
import net.minecraft.unmapped.C_65583979.C_50682869;

public interface MovementHelper extends Helper, ActionCosts {
   static boolean isGatePassable(IPlayerContext playerContext, C_32594356 pos, C_32594356 pos2) {
      if (pos2.equals(pos)) {
         return false;
      } else {
         C_15815210 state = BlockStateInterface.get(playerContext, pos);
         return !(state.m_41958956() instanceof C_19120995) ? true : (Boolean)state.m_55588988(C_19120995.f_55541995);
      }
   }

   static boolean isWater(C_81592558 block) {
      return block == C_53524147.f_05793737 || block == C_53524147.f_21368115;
   }

   static boolean isDoorPassable(C_32594356 pos, C_15815210 state, C_32594356 pos2, C_48336468 propertyBool) {
      if (pos2.equals(pos)) {
         return false;
      } else {
         C_08529626 axis = ((C_28786548)state.m_55588988(C_69512333.m_36516085("facing", C_48670619.f_63668067))).m_25426570();
         boolean value = (Boolean)state.m_55588988(propertyBool);
         C_08529626 axis2;
         if (!pos2.m_10876766().equals(pos) && !pos2.m_76976825().equals(pos)) {
            if (!pos2.m_15177183().equals(pos) && !pos2.m_27527718().equals(pos)) {
               return true;
            }

            axis2 = C_08529626.f_01109032;
         } else {
            axis2 = C_08529626.f_96017453;
         }

         return axis == axis2 == value;
      }
   }

   @Deprecated
   static boolean isReplacable(int n, int n2, int n3, C_15815210 state, BlockStateInterface blockStateInterface) {
      return isReplaceable(n, n2, n3, state, blockStateInterface);
   }

   static boolean mustBeSolidToWalkOn(CalculationContext calculationContext, int n, int n2, int n3, C_15815210 state) {
      C_81592558 block = state.m_41958956();
      if (block != C_53524147.f_29789050 && block != C_53524147.f_30632547) {
         if (block instanceof C_13709197) {
            if (calculationContext.assumeWalkOnWater) {
               return false;
            }

            if (calculationContext.getBlock(n, n2 + 1, n3) instanceof C_13709197) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static Ternary fullyPassableState(C_15815210 state) {
      C_81592558 block = state.m_41958956();
      if (block == C_53524147.f_11276734) {
         return Ternary.YES;
      } else if (block != C_53524147.f_31212988
         && block != C_53524147.f_66166915
         && block != C_53524147.f_45012908
         && block != C_53524147.f_30632547
         && block != C_53524147.f_29789050
         && block != C_53524147.f_62113962
         && !(block instanceof C_23969718)
         && !(block instanceof C_19120995)
         && !(block instanceof C_19265696)
         && !(block instanceof C_13709197)
         && !(block instanceof C_69835601)
         && !(block instanceof C_31511251)
         && !(block instanceof C_42812253)) {
         try {
            return block.m_93785535(null, null) ? Ternary.YES : Ternary.NO;
         } catch (Throwable e) {
            System.out.println("The block " + state.m_41958956().m_72526337() + " requires a special case due to the exception " + e.getMessage());
            return Ternary.MAYBE;
         }
      } else {
         return Ternary.NO;
      }
   }

   static boolean canWalkOn(IPlayerContext playerContext, BetterBlockPos betterBlockPos, C_15815210 state) {
      return canWalkOn(new BlockStateInterface(playerContext), betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2, state);
   }

   static boolean canWalkOn2(IPlayerContext playerContext, BetterBlockPos betterBlockPos) {
      return canWalkOn(new BlockStateInterface(playerContext), betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2);
   }

   static boolean canWalkOn(BlockStateInterface blockStateInterface, int n, int n2, int n3, C_15815210 state) {
      Ternary ternary = canWalkOnState(state);
      if (ternary == Ternary.YES) {
         return true;
      } else {
         return ternary == Ternary.NO ? false : canWalkOnPosition(blockStateInterface, n, n2, n3, state);
      }
   }

   static void switchToBestToolFor(IPlayerContext playerContext, C_15815210 state, ToolSet toolSet, boolean flag) {
      if ((Boolean)Baritone.settings().autoTool.value && !(Boolean)Baritone.settings().assumeExternalAutoTool.value) {
         playerContext.player().f_29439708.f_13682807 = toolSet.getBestSlot(state.m_41958956(), flag);
      }
   }

   static boolean canWalkOn2(CalculationContext calculationContext, int n, int n2, int n3) {
      return canWalkOn2(calculationContext, n, n2, n3, calculationContext.get(n, n2, n3));
   }

   static boolean canPlaceAgainst2(BlockStateInterface blockStateInterface, C_32594356 pos) {
      return canPlaceAgainst(blockStateInterface, pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   static boolean isWater(IPlayerContext playerContext, C_32594356 pos) {
      return isWater(BlockStateInterface.getBlock(playerContext, pos));
   }

   static boolean canWalkThroughPosition(BlockStateInterface blockStateInterface, int n, int n2, int n3, C_15815210 state) {
      C_81592558 block = state.m_41958956();
      if (block == C_53524147.f_57376697) {
         return canWalkOn(blockStateInterface, n, n2 - 1, n3);
      } else if (block instanceof C_19265696) {
         if (!blockStateInterface.worldContainsLoadedChunk(n, n3)) {
            return true;
         } else {
            return state.m_55588988(C_19265696.f_50237665) >= 3 ? false : canWalkOn(blockStateInterface, n, n2 - 1, n3);
         }
      } else if (!(block instanceof C_13709197)) {
         return block.m_93785535(blockStateInterface.access, blockStateInterface.isPassableBlockPos.m_53471696(n, n2, n3));
      } else if (isFlowing(n, n2, n3, state, blockStateInterface)) {
         return false;
      } else if ((Boolean)Baritone.settings().assumeWalkOnWater.value) {
         return false;
      } else {
         C_15815210 state2 = blockStateInterface.get0(n, n2 + 1, n3);
         return !(state2.m_41958956() instanceof C_13709197) && !(state2.m_41958956() instanceof C_07875330)
            ? block == C_53524147.f_21368115 || block == C_53524147.f_05793737
            : false;
      }
   }

   static boolean avoidAdjacent(BlockStateInterface blockStateInterface, int n, int n2, int n3, boolean flag) {
      C_15815210 state = blockStateInterface.get0(n, n2, n3);
      C_81592558 block = state.m_41958956();
      if (!flag
         && block instanceof C_77418302
         && (Boolean)Baritone.settings().avoidUpdatingFallingBlocks.value
         && FallingBlockStatics.canFallThrough(blockStateInterface.get0(n, n2 - 1, n3))) {
         return true;
      } else if (block instanceof C_13709197) {
         if (!flag && !(Boolean)Baritone.settings().strictLiquidCheck.value) {
            int value = (Integer)state.m_55588988(C_13709197.f_64120905);
            return value == 0 ? true : !(blockStateInterface.get0(n, n2 - 1, n3).m_41958956() instanceof C_13709197);
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   static boolean canWalkOn(IPlayerContext playerContext, C_32594356 pos) {
      return canWalkOn(new BlockStateInterface(playerContext), pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
   }

   static double getMiningDurationTicks(CalculationContext calculationContext, int n, int n2, int n3, boolean flag) {
      return getMiningDurationTicks(calculationContext, n, n2, n3, calculationContext.get(n, n2, n3), flag);
   }

   static boolean isReplaceable(int n, int n2, int n3, C_15815210 state, BlockStateInterface blockStateInterface) {
      C_81592558 block = state.m_41958956();
      if (block == C_53524147.f_11276734 || isWater(block)) {
         return true;
      } else if (block instanceof C_19265696) {
         return !blockStateInterface.worldContainsLoadedChunk(n, n3) ? true : (Integer)state.m_55588988(C_19265696.f_50237665) == 1;
      } else if (!(block instanceof C_65583979)) {
         return state.m_41958956().m_80029306().m_12141751();
      } else {
         C_50682869 value = (C_50682869)state.m_55588988(C_65583979.f_72258637);
         return value == C_50682869.f_15880463 || value == C_50682869.f_51179741;
      }
   }

   static Ternary canWalkThroughState(C_15815210 state) {
      C_81592558 block = state.m_41958956();
      if (block == C_53524147.f_11276734) {
         return Ternary.YES;
      } else if (block != C_53524147.f_31212988
         && block != C_53524147.f_66166915
         && block != C_53524147.f_45012908
         && block != C_53524147.f_70574719
         && block != C_53524147.f_62113962
         && !(block instanceof C_42812253)
         && !(block instanceof C_69835601)) {
         if (((List)Baritone.settings().blocksToAvoid.value).contains(block)) {
            return Ternary.NO;
         } else if (block instanceof C_23969718 || block instanceof C_19120995) {
            return block == C_53524147.f_71446375 ? Ternary.NO : Ternary.YES;
         } else if (block == C_53524147.f_57376697) {
            return Ternary.MAYBE;
         } else if (block instanceof C_19265696) {
            return Ternary.MAYBE;
         } else if (block instanceof C_13709197) {
            return state.m_55588988(C_13709197.f_64120905) != 0 ? Ternary.NO : Ternary.MAYBE;
         } else if (block instanceof C_89496465) {
            return Ternary.NO;
         } else {
            try {
               return block.m_93785535(null, null) ? Ternary.YES : Ternary.NO;
            } catch (Throwable e) {
               System.out.println("The block " + state.m_41958956().m_72526337() + " requires a special case due to the exception " + e.getMessage());
               return Ternary.MAYBE;
            }
         }
      } else {
         return Ternary.NO;
      }
   }

   static boolean isFlowing(int n, int n2, int n3, C_15815210 state, BlockStateInterface blockStateInterface) {
      if (!(state.m_41958956() instanceof C_13709197)) {
         return false;
      } else {
         return state.m_55588988(C_13709197.f_64120905) != 0
            ? true
            : possiblyFlowing(blockStateInterface.get0(n + 1, n2, n3))
               || possiblyFlowing(blockStateInterface.get0(n - 1, n2, n3))
               || possiblyFlowing(blockStateInterface.get0(n, n2, n3 + 1))
               || possiblyFlowing(blockStateInterface.get0(n, n2, n3 - 1));
      }
   }

   static boolean isTransparent(C_81592558 block) {
      return block == C_53524147.f_11276734 || block == C_53524147.f_64157935 || block == C_53524147.f_05793737 || block == C_53524147.f_21368115;
   }

   static boolean fullyPassable(CalculationContext calculationContext, int n, int n2, int n3) {
      return fullyPassable(calculationContext, n, n2, n3, calculationContext.get(n, n2, n3));
   }

   static boolean avoidWalkingInto(C_81592558 block) {
      return block instanceof C_13709197
         || block == C_53524147.f_48033448
         || block == C_53524147.f_31212988
         || block == C_53524147.f_70574719
         || block == C_53524147.f_45012908;
   }

   static boolean isDoorPassable(IPlayerContext playerContext, C_32594356 pos, C_32594356 pos2) {
      if (pos2.equals(pos)) {
         return false;
      } else {
         C_15815210 state = BlockStateInterface.get(playerContext, pos);
         return !(state.m_41958956() instanceof C_23969718) ? true : isDoorPassable(pos, state, pos2, C_23969718.f_54670962);
      }
   }

   static boolean canWalkThrough(CalculationContext calculationContext, int n, int n2, int n3) {
      return calculationContext.precomputedData.canWalkThrough(calculationContext.bsi, n, n2, n3, calculationContext.get(n, n2, n3));
   }

   static boolean canWalkOn2(CalculationContext calculationContext, int n, int n2, int n3, C_15815210 state) {
      return calculationContext.precomputedData.canWalkOn(calculationContext.bsi, n, n2, n3, state);
   }

   static boolean canWalkOnPosition(BlockStateInterface blockStateInterface, int n, int n2, int n3, C_15815210 state) {
      C_81592558 block = state.m_41958956();
      if (!isWater(block)) {
         return isLava(block) && !isFlowing(n, n2, n3, state, blockStateInterface) && (Boolean)Baritone.settings().assumeWalkOnLava.value;
      } else {
         C_81592558 block2 = blockStateInterface.get0(n, n2 + 1, n3).m_41958956();
         if (block2 != C_53524147.f_36605105 && block2 != C_53524147.f_57376697) {
            return !isFlowing(n, n2, n3, state, blockStateInterface) && block != C_53524147.f_05793737
               ? isWater(block2) ^ (Boolean)Baritone.settings().assumeWalkOnWater.value
               : isWater(block2) && !(Boolean)Baritone.settings().assumeWalkOnWater.value;
         } else {
            return true;
         }
      }
   }

   static void moveTowards(IPlayerContext playerContext, MovementState movementState, C_32594356 pos) {
      movementState.setTarget(
            new MovementTarget(
               RotationUtils.calcRotationFromVec3d(playerContext.playerHead(), VecUtils.getBlockPosCenter(pos), playerContext.playerRotations())
                  .withPitch(playerContext.playerRotations().getPitch()),
               false
            )
         )
         .setInput(Input.MOVE_FORWARD, true);
   }

   static void switchToBestToolFor(IPlayerContext playerContext, C_15815210 state) {
      switchToBestToolFor(playerContext, state, new ToolSet(playerContext.player()), (Boolean)BaritoneAPI.getSettings().preferSilkTouch.value);
   }

   static boolean canPlaceAgainst(BlockStateInterface blockStateInterface, int n, int n2, int n3) {
      return canPlaceAgainst(blockStateInterface, n, n2, n3, blockStateInterface.get0(n, n2, n3));
   }

   static boolean fullyPassablePosition(BlockStateInterface blockStateInterface, int n, int n2, int n3, C_15815210 state) {
      return state.m_41958956().m_93785535(blockStateInterface.access, blockStateInterface.isPassableBlockPos.m_53471696(n, n2, n3));
   }

   static boolean possiblyFlowing(C_15815210 state) {
      return state.m_41958956() instanceof C_13709197 && (Integer)state.m_55588988(C_13709197.f_64120905) != 0;
   }

   static double getMiningDurationTicks(CalculationContext calculationContext, int n, int n2, int n3, C_15815210 state, boolean flag) {
      C_81592558 block = state.m_41958956();
      if (!canWalkThrough2(calculationContext, n, n2, n3, state)) {
         if (block instanceof C_13709197) {
            return 1000000.0;
         } else {
            double d = calculationContext.breakCostMultiplierAt(n, n2, n3, state);
            if (d >= 1000000.0) {
               return 1000000.0;
            } else if (avoidBreaking(calculationContext.bsi, n, n2, n3, state)) {
               return 1000000.0;
            } else {
               double strVsBlock = calculationContext.toolSet.getStrVsBlock(state);
               if (strVsBlock <= 0.0) {
                  return 1000000.0;
               } else {
                  double d2 = 1.0 / strVsBlock;
                  d2 += calculationContext.breakBlockAdditionalCost;
                  d2 *= d;
                  if (flag) {
                     C_15815210 state2 = calculationContext.get(n, n2 + 1, n3);
                     if (state2.m_41958956() instanceof C_77418302) {
                        d2 += getMiningDurationTicks(calculationContext, n, n2 + 1, n3, state2, true);
                     }
                  }

                  return d2;
               }
            }
         }
      } else {
         return 0.0;
      }
   }

   static boolean canPlaceAgainst(IPlayerContext playerContext, C_32594356 pos) {
      return canPlaceAgainst2(new BlockStateInterface(playerContext), pos);
   }

   static boolean canWalkThrough2(BlockStateInterface blockStateInterface, int n, int n2, int n3) {
      return canWalkThrough(blockStateInterface, n, n2, n3, blockStateInterface.get0(n, n2, n3));
   }

   static boolean isLiquid(IPlayerContext playerContext, C_32594356 pos) {
      return BlockStateInterface.getBlock(playerContext, pos) instanceof C_13709197;
   }

   static Ternary canWalkOnState(C_15815210 state) {
      C_81592558 block = state.m_41958956();
      if (state.m_41958956().m_70034106()) {
         return Ternary.YES;
      } else if (block != C_53524147.f_29789050 && (block != C_53524147.f_30632547 || !(Boolean)Baritone.settings().allowVines.value)) {
         if (block == C_53524147.f_91423975) {
            return Ternary.YES;
         } else if (block == C_53524147.f_11987800 || block == C_53524147.f_00206270 || block == C_53524147.f_01692748) {
            return Ternary.YES;
         } else if (block == C_53524147.f_75048302 || block == C_53524147.f_21511884) {
            return Ternary.YES;
         } else if (block instanceof C_13231860) {
            return Ternary.YES;
         } else if (isWater(block)) {
            return Ternary.MAYBE;
         } else if (isLava(block) && (Boolean)Baritone.settings().assumeWalkOnLava.value) {
            return Ternary.MAYBE;
         } else if (!(block instanceof C_60248056)) {
            return Ternary.NO;
         } else if ((Boolean)Baritone.settings().allowWalkOnBottomSlab.value) {
            return Ternary.YES;
         } else if (((C_60248056)block).m_07905513()) {
            return Ternary.YES;
         } else {
            return state.m_55588988(C_60248056.f_86254594) != C_85190492.f_93683456 ? Ternary.YES : Ternary.NO;
         }
      } else {
         return Ternary.YES;
      }
   }

   static PlaceResult attemptToPlaceABlock(MovementState movementState, IBaritone baritone, C_32594356 pos, boolean flag, boolean flag2) {
      IPlayerContext playerContext = baritone.getPlayerContext();
      Optional optional = RotationUtils.reachable2(playerContext, pos, flag2);
      boolean flag3 = false;
      if (optional.isPresent()) {
         movementState.setTarget(new MovementTarget((Rotation)optional.get(), true));
         flag3 = true;
      }

      int n = 0;

      while (true) {
         check: {
            if (n < 5) {
               C_32594356 pos2 = pos.m_39481470(Movement.HORIZONTALS_BUT_ALSO_DOWN_____SO_EVERY_DIRECTION_EXCEPT_UP[n]);
               if (!canPlaceAgainst(playerContext, pos2)) {
                  break check;
               }

               if (!((Baritone)baritone).getInventoryBehavior().throwaway(false, pos.m_32364273(), pos.m_62825721(), pos.m_23514936())) {
                  Helper.HELPER.logDebug("bb pls get me some blocks. dirt, netherrack, cobble");
                  movementState.setStatus(MovementStatus.UNREACHABLE);
                  return PlaceResult.NO_OPTION;
               }

               double d = (pos.m_32364273() + pos2.m_32364273() + 1.0) * 0.5;
               double d2 = (pos.m_62825721() + pos2.m_62825721() + 0.5) * 0.5;
               double d3 = (pos.m_23514936() + pos2.m_23514936() + 1.0) * 0.5;
               Rotation rotation = RotationUtils.calcRotationFromVec3d(
                  flag2 ? RayTraceUtils.inferSneakingEyePosition(playerContext.player()) : playerContext.playerHead(),
                  new C_94584382(d, d2, d3),
                  playerContext.playerRotations()
               );
               Rotation rotation2 = baritone.getLookBehavior().getAimProcessor().peekRotation(rotation);
               C_24654288 hit = RayTraceUtils.rayTraceTowards(
                  playerContext.player(), rotation2, playerContext.playerController().getBlockReachDistance(), flag2
               );
               if (hit == null
                  || hit.f_92820457 != C_25850426.f_13890456
                  || !hit.m_76126067().equals(pos2)
                  || !hit.m_76126067().m_39481470(hit.f_72698539).equals(pos)) {
                  break check;
               }

               movementState.setTarget(new MovementTarget(rotation, true));
               flag3 = true;
               if (flag) {
                  break check;
               }
            }

            if (playerContext.getSelectedBlock().isPresent()) {
               C_32594356 pos3 = (C_32594356)playerContext.getSelectedBlock().get();
               C_28786548 sideHit = playerContext.objectMouseOver().f_72698539;
               if (pos3.equals(pos) || canPlaceAgainst(playerContext, pos3) && pos3.m_39481470(sideHit).equals(pos)) {
                  if (flag2) {
                     movementState.setInput(Input.SNEAK, true);
                  }

                  ((Baritone)baritone).getInventoryBehavior().throwaway(true, pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
                  return PlaceResult.READY_TO_PLACE;
               }
            }

            if (flag3) {
               if (flag2) {
                  movementState.setInput(Input.SNEAK, true);
               }

               ((Baritone)baritone).getInventoryBehavior().throwaway(true, pos.m_32364273(), pos.m_62825721(), pos.m_23514936());
               return PlaceResult.ATTEMPTING;
            }

            return PlaceResult.NO_OPTION;
         }

         n++;
      }
   }

   static boolean canWalkThrough2(CalculationContext calculationContext, int n, int n2, int n3, C_15815210 state) {
      return calculationContext.precomputedData.canWalkThrough(calculationContext.bsi, n, n2, n3, state);
   }

   static boolean canWalkThrough(BlockStateInterface blockStateInterface, int n, int n2, int n3, C_15815210 state) {
      Ternary ternary = canWalkThroughState(state);
      if (ternary == Ternary.YES) {
         return true;
      } else {
         return ternary == Ternary.NO ? false : canWalkThroughPosition(blockStateInterface, n, n2, n3, state);
      }
   }

   static boolean isLava(C_81592558 block) {
      return block == C_53524147.f_64157935 || block == C_53524147.f_01150505;
   }

   static boolean fullyPassable(CalculationContext calculationContext, int n, int n2, int n3, C_15815210 state) {
      return calculationContext.precomputedData.fullyPassable(calculationContext.bsi, n, n2, n3, state);
   }

   static boolean isBottomSlab(C_15815210 state) {
      return state.m_41958956() instanceof C_60248056
         && !((C_60248056)state.m_41958956()).m_07905513()
         && state.m_55588988(C_60248056.f_86254594) == C_85190492.f_93683456;
   }

   static boolean fullyPassable(IPlayerContext playerContext, C_32594356 pos) {
      C_15815210 blockState = playerContext.world().m_77852500(pos);
      Ternary ternary = fullyPassableState(blockState);
      if (ternary == Ternary.YES) {
         return true;
      } else {
         return ternary == Ternary.NO
            ? false
            : fullyPassablePosition(new BlockStateInterface(playerContext), pos.m_32364273(), pos.m_62825721(), pos.m_23514936(), blockState);
      }
   }

   static boolean canPlaceAgainst(BlockStateInterface blockStateInterface, int n, int n2, int n3, C_15815210 state) {
      return !blockStateInterface.worldBorder.canPlaceAt(n, n3)
         ? false
         : state.m_41958956().m_70034106()
            || state.m_41958956().m_80741346()
            || state.m_41958956() == C_53524147.f_75048302
            || state.m_41958956() == C_53524147.f_21511884;
   }

   static boolean canWalkThrough(IPlayerContext playerContext, BetterBlockPos betterBlockPos) {
      return canWalkThrough2(new BlockStateInterface(playerContext), betterBlockPos.x2, betterBlockPos.y2, betterBlockPos.z2);
   }

   static boolean avoidBreaking(BlockStateInterface blockStateInterface, int n, int n2, int n3, C_15815210 state) {
      if (!blockStateInterface.worldBorder.canPlaceAt(n, n3)) {
         return true;
      } else {
         C_81592558 block = state.m_41958956();
         return ((List)Baritone.settings().blocksToDisallowBreaking.value).contains(block)
            || block == C_53524147.f_42547304
            || block instanceof C_42856767
            || avoidAdjacent(blockStateInterface, n, n2 + 1, n3, true)
            || avoidAdjacent(blockStateInterface, n + 1, n2, n3, false)
            || avoidAdjacent(blockStateInterface, n - 1, n2, n3, false)
            || avoidAdjacent(blockStateInterface, n, n2, n3 + 1, false)
            || avoidAdjacent(blockStateInterface, n, n2, n3 - 1, false);
      }
   }

   static boolean canWalkOn(BlockStateInterface blockStateInterface, int n, int n2, int n3) {
      return canWalkOn(blockStateInterface, n, n2, n3, blockStateInterface.get0(n, n2, n3));
   }
}
