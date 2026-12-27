package baritone.process;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalRunAway;
import baritone.api.pathing.goals.GoalTwoBlocks;
import baritone.api.process.IMineProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.BlockOptionalMeta;
import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.api.utils.BlockUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.cache.CachedChunk;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BaritoneProcessHelper;
import baritone.utils.BlockStateInterface;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_77418302;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_93816630;

public final class MineProcess extends BaritoneProcessHelper implements IMineProcess {
   private static final int ORE_LOCATIONS_COUNT = 64;
   private BlockOptionalMetaLookup filter;
   private List<C_32594356> knownOreLocations;
   private List blacklist;
   private Map<C_32594356, Object> anticipatedDrops;
   private C_32594356 branchPoint;
   private GoalRunAway branchPointRunaway;
   private int desiredQuantity;
   private int tickCount;

   private BlockOptionalMetaLookup selectedFilter() {
      if (this.filter == null) {
         return null;
      } else if (!(Boolean)Baritone.settings().allowBreak.value) {
         BlockOptionalMetaLookup blockOptionalMetaLookup = new BlockOptionalMetaLookup(
            (BlockOptionalMeta[])this.filter
               .blocks()
               .stream()
               .filter(obj -> ((List)Baritone.settings().allowBreakAnyway.value).contains(obj.getBlock()))
               .toArray(size -> new BlockOptionalMeta[size])
         );
         if (blockOptionalMetaLookup.blocks().isEmpty()) {
            this.logDirect2("Unable to mine when allowBreak is false and target block is not in allowBreakAnyway!");
            return null;
         } else {
            return blockOptionalMetaLookup;
         }
      } else {
         return this.filter;
      }
   }

   @Override
   public boolean isActive() {
      return this.filter != null;
   }

   @Override
   public PathingCommand onTick(boolean flag, boolean flag2) {
      if (this.desiredQuantity > 0) {
         int n = Arrays.stream(this.ctx.player().f_29439708.f_35249023).filter(stack -> this.filter.has(stack)).mapToInt(stack2 -> stack2.f_60602012).sum();
         System.out.println("Currently have " + n + " valid items");
         if (n >= this.desiredQuantity) {
            this.logDirect2("Have " + n + " valid items");
            this.cancel();
            return null;
         }
      }

      if (flag) {
         if (this.knownOreLocations.isEmpty() || !(Boolean)Baritone.settings().blacklistClosestOnFailure.value) {
            this.logDirect2("Unable to find any path to " + this.filter + ", canceling mine");
            if ((Boolean)Baritone.settings().notificationOnMineFail.value) {
               this.logNotification("Unable to find any path to " + this.filter + ", canceling mine", true);
            }

            this.cancel();
            return null;
         }

         this.logDirect2("Unable to find any path to " + this.filter + ", blacklisting presumably unreachable closest instance...");
         if ((Boolean)Baritone.settings().notificationOnMineFail.value) {
            this.logNotification("Unable to find any path to " + this.filter + ", blacklisting presumably unreachable closest instance...", true);
         }

         this.knownOreLocations.stream().min(Comparator.comparingDouble(this.ctx.player()::m_46150961)).ifPresent(this.blacklist::add);
         this.knownOreLocations.removeIf(this.blacklist::contains);
      }

      this.updateLoucaSystem();
      int value = (Integer)Baritone.settings().mineGoalUpdateInterval.value;
      ArrayList<C_32594356> list = new ArrayList<>(this.knownOreLocations);
      if (value != 0 && this.tickCount++ % value == 0) {
         CalculationContext calculationContext = new CalculationContext(this.baritone, true);
         Baritone.getThreadPool().execute(() -> this.rescan(list, calculationContext));
      }

      if ((Boolean)Baritone.settings().legitMine.value && !this.addNearby()) {
         this.cancel();
         return null;
      } else {
         Optional optional = list.stream()
            .filter(pos -> pos.m_32364273() == this.ctx.playerFeet().m_32364273() && pos.m_23514936() == this.ctx.playerFeet().m_23514936())
            .filter(pos2 -> pos2.m_62825721() >= this.ctx.playerFeet().m_62825721())
            .filter(pos3 -> !(BlockStateInterface.get(this.ctx, pos3).m_41958956() instanceof C_63816781))
            .min(Comparator.comparingDouble(this.ctx.player()::m_46150961));
         this.baritone.getInputOverrideHandler2().clearAllKeys();
         if (optional.isPresent() && this.ctx.player().f_47825615) {
            C_32594356 pos4 = (C_32594356)optional.get();
            C_15815210 state = this.baritone.bsi.get0(pos4);
            if (!MovementHelper.avoidBreaking(this.baritone.bsi, pos4.m_32364273(), pos4.m_62825721(), pos4.m_23514936(), state)) {
               Optional optional2 = RotationUtils.reachable(this.ctx, pos4);
               if (optional2.isPresent() && flag2) {
                  this.baritone.getLookBehavior2().updateTarget((Rotation)optional2.get(), true);
                  MovementHelper.switchToBestToolFor(this.ctx, this.ctx.world().m_77852500(pos4));
                  if (this.ctx.isLookingAt(pos4) || this.ctx.playerRotations().isReallyCloseTo((Rotation)optional2.get())) {
                     this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_LEFT, true);
                  }

                  return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
               }
            }
         }

         PathingCommand pathingCommand = this.updateGoal();
         if (pathingCommand == null) {
            this.cancel();
            return null;
         } else {
            return pathingCommand;
         }
      }
   }

   private Goal coalesce(C_32594356 pos, List list, CalculationContext calculationContext) {
      boolean flag = !(this.baritone.bsi.get0(pos.m_61542932()).m_41958956() instanceof C_77418302);
      if (!(Boolean)Baritone.settings().forceInternalMining.value) {
         return (Goal)(flag ? new GoalThreeBlocks(pos) : new GoalTwoBlocks(pos));
      } else {
         boolean flag2 = this.internalMiningGoal(pos.m_61542932(), calculationContext, list);
         boolean flag3 = this.internalMiningGoal(pos.m_23145905(), calculationContext, list);
         boolean flag4 = this.internalMiningGoal(pos.m_95494876(2), calculationContext, list);
         if (flag2 == flag3) {
            return (Goal)(flag4 && flag ? new GoalThreeBlocks(pos) : new GoalTwoBlocks(pos));
         } else if (flag2) {
            return new GoalBlock(pos);
         } else {
            return (Goal)(flag4 && flag ? new GoalTwoBlocks(pos.m_23145905()) : new GoalBlock(pos.m_23145905()));
         }
      }
   }

   private boolean addNearby() {
      List list = this.droppedItemsScan();
      this.knownOreLocations.addAll(list);
      BetterBlockPos betterBlockPos = this.ctx.playerFeet();
      BlockStateInterface blockStateInterface = new BlockStateInterface(this.ctx);
      BlockOptionalMetaLookup blockOptionalMetaLookup = this.selectedFilter();
      if (blockOptionalMetaLookup == null) {
         return false;
      } else {
         byte b = 10;
         double d = 20.0;

         for (int j = betterBlockPos.m_32364273() - b; j <= betterBlockPos.m_32364273() + b; j++) {
            for (int k = betterBlockPos.m_62825721() - b; k <= betterBlockPos.m_62825721() + b; k++) {
               for (int m = betterBlockPos.m_23514936() - b; m <= betterBlockPos.m_23514936() + b; m++) {
                  if (blockOptionalMetaLookup.has3(blockStateInterface.get0(j, k, m))) {
                     C_32594356 pos = new C_32594356(j, k, m);
                     if ((Boolean)Baritone.settings().legitMineIncludeDiagonals.value
                           && this.knownOreLocations.stream().anyMatch(pos2 -> pos2.m_62636919(pos) <= 2.0)
                        || RotationUtils.reachable3(this.ctx, pos, d).isPresent()) {
                        this.knownOreLocations.add(pos);
                     }
                  }
               }
            }
         }

         this.knownOreLocations = prune(new CalculationContext(this.baritone), this.knownOreLocations, blockOptionalMetaLookup, 64, this.blacklist, list);
         return true;
      }
   }

   private boolean internalMiningGoal(C_32594356 pos, CalculationContext calculationContext, List list) {
      if (list.contains(pos)) {
         return true;
      } else {
         C_15815210 state = calculationContext.bsi.get0(pos);
         return (Boolean)Baritone.settings().internalMiningAirException.value && state.m_41958956() instanceof C_63816781
            ? true
            : this.filter.has3(state) && plausibleToBreak(calculationContext, pos);
      }
   }

   private void updateLoucaSystem() {
      HashMap map = new HashMap(this.anticipatedDrops);
      this.ctx.getSelectedBlock().ifPresent(obj -> {
         if (this.knownOreLocations.contains(obj)) {
            map.put(obj, System.currentTimeMillis() + (Long)Baritone.settings().mineDropLoiterDurationMSThanksLouca.value);
         }
      });

      for (C_32594356 pos : this.anticipatedDrops.keySet()) {
         if ((Long)map.get(pos) < System.currentTimeMillis()) {
            map.remove(pos);
         }
      }

      this.anticipatedDrops = map;
   }

   public static boolean isExposed(CalculationContext calculationContext, C_32594356 pos) {
      int value = (Integer)Baritone.settings().allowOnlyExposedOresDistance.value;

      for (int j = -value; j <= value; j++) {
         for (int k = -value; k <= value; k++) {
            for (int m = -value; m <= value; m++) {
               if (Math.abs(j) + Math.abs(k) + Math.abs(m) <= value
                  && MovementHelper.isTransparent(calculationContext.getBlock(pos.m_32364273() + j, pos.m_62825721() + k, pos.m_23514936() + m))) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public static boolean plausibleToBreak(CalculationContext calculationContext, C_32594356 pos) {
      return MovementHelper.getMiningDurationTicks(
               calculationContext, pos.m_32364273(), pos.m_62825721(), pos.m_23514936(), calculationContext.bsi.get0(pos), true
            )
            >= 1000000.0
         ? false
         : calculationContext.bsi.get0(pos.m_61542932()).m_41958956() != C_53524147.f_00815087
            || calculationContext.bsi.get0(pos.m_23145905()).m_41958956() != C_53524147.f_00815087;
   }

   public MineProcess(Baritone baritone2) {
      super(baritone2);
   }

   private void rescan(List list, CalculationContext calculationContext) {
      BlockOptionalMetaLookup blockOptionalMetaLookup = this.selectedFilter();
      if (blockOptionalMetaLookup != null && !(Boolean)Baritone.settings().legitMine.value) {
         List list2 = this.droppedItemsScan();
         List list3 = searchWorld(calculationContext, blockOptionalMetaLookup, 64, list, this.blacklist, list2);
         list3.addAll(list2);
         if (list3.isEmpty() && !(Boolean)Baritone.settings().exploreForBlocks.value) {
            this.logDirect2("No locations for " + blockOptionalMetaLookup + " known, cancelling");
            if ((Boolean)Baritone.settings().notificationOnMineFail.value) {
               this.logNotification("No locations for " + blockOptionalMetaLookup + " known, cancelling", true);
            }

            this.cancel();
         } else {
            this.knownOreLocations = list3;
         }
      }
   }

   @Override
   public void mineByName(int n, String[] strings) {
      this.mine(n, new BlockOptionalMetaLookup(strings));
   }

   @Override
   public void onLostControl() {
      this.mine(0, (BlockOptionalMetaLookup)null);
   }

   private static List<C_32594356> prune(CalculationContext calculationContext, List<C_32594356> list, BlockOptionalMetaLookup blockOptionalMetaLookup, int n, List list2, List list3) {
      list3.removeIf(
         obj -> {
            for (C_32594356 pos : list) {
               if (pos.m_62636919((C_93816630)obj) <= 9.0
                  && blockOptionalMetaLookup.has3(calculationContext.get(pos.m_32364273(), pos.m_62825721(), pos.m_23514936()))
                  && plausibleToBreak(calculationContext, pos)) {
                  return true;
               }
            }

            return false;
         }
      );
      List<C_32594356> list4 = list.stream()
         .distinct()
         .filter(
            obj2 -> !calculationContext.bsi.worldContainsLoadedChunk(((C_32594356)obj2).m_32364273(), ((C_32594356)obj2).m_23514936())
               || blockOptionalMetaLookup.has3(
                  calculationContext.get(((C_32594356)obj2).m_32364273(), ((C_32594356)obj2).m_62825721(), ((C_32594356)obj2).m_23514936())
               )
               || list3.contains(obj2)
         )
         .filter(obj3 -> plausibleToBreak(calculationContext, (C_32594356)obj3))
         .filter(obj4 -> (Boolean)Baritone.settings().allowOnlyExposedOres.value ? isExposed(calculationContext, (C_32594356)obj4) : true)
         .filter(obj5 -> ((C_32594356)obj5).m_62825721() >= (Integer)Baritone.settings().minYLevelWhileMining.value)
         .filter(obj6 -> ((C_32594356)obj6).m_62825721() <= (Integer)Baritone.settings().maxYLevelWhileMining.value)
         .filter(obj7 -> !list2.contains(obj7))
         .sorted(Comparator.comparingDouble(obj8 -> calculationContext.getBaritone().getPlayerContext().player().m_46150961((C_32594356)obj8)))
         .collect(Collectors.toList());
      return list4.size() > n ? list4.subList(0, n) : list4;
   }

   public static List searchWorld(
      CalculationContext calculationContext, BlockOptionalMetaLookup blockOptionalMetaLookup, int n, List list, List list2, List list3
   ) {
      ArrayList list4 = new ArrayList();
      ArrayList list5 = new ArrayList();

      for (BlockOptionalMeta blockOptionalMeta : blockOptionalMetaLookup.blocks()) {
         C_81592558 block = blockOptionalMeta.getBlock();
         if (CachedChunk.BLOCKS_TO_KEEP_TRACK_OF.contains(block)) {
            BetterBlockPos betterBlockPos = calculationContext.baritone.getPlayerContext().playerFeet();
            list4.addAll(
               calculationContext.worldData
                  .getCachedWorld()
                  .getLocationsOf(
                     BlockUtils.blockToString(block), (Integer)Baritone.settings().maxCachedWorldScanCount.value, betterBlockPos.x2, betterBlockPos.z2, 2
                  )
            );
         } else {
            list5.add(block);
         }
      }

      List list6 = prune(calculationContext, list4, blockOptionalMetaLookup, n, list2, list3);
      if (!list5.isEmpty() || (Boolean)Baritone.settings().extendCacheOnThreshold.value && list6.size() < n) {
         list6.addAll(
            BaritoneAPI.getProvider().getInstance3().scanChunkRadius(calculationContext.getBaritone().getPlayerContext(), blockOptionalMetaLookup, n, 10, 32)
         );
      }

      list6.addAll(list);
      return prune(calculationContext, list6, blockOptionalMetaLookup, n, list2, list3);
   }

   private PathingCommand updateGoal() {
      BlockOptionalMetaLookup blockOptionalMetaLookup = this.selectedFilter();
      if (blockOptionalMetaLookup == null) {
         return null;
      } else {
         boolean value = (Boolean)Baritone.settings().legitMine.value;
         List knownOreLocations2 = this.knownOreLocations;
         if (!knownOreLocations2.isEmpty()) {
            CalculationContext calculationContext = new CalculationContext(this.baritone);
            List<C_32594356> list = prune(calculationContext, new ArrayList(knownOreLocations2), blockOptionalMetaLookup, 64, this.blacklist, this.droppedItemsScan());
            GoalComposite goalComposite = new GoalComposite(
               list.stream().map(obj -> this.coalesce((C_32594356)obj, list, calculationContext)).toArray(size -> new Goal[size])
            );
            this.knownOreLocations = list;
            return new PathingCommand(goalComposite, value ? PathingCommandType.FORCE_REVALIDATE_GOAL_AND_PATH : PathingCommandType.REVALIDATE_GOAL_AND_PATH);
         } else if (!value && !(Boolean)Baritone.settings().exploreForBlocks.value) {
            return null;
         } else {
            int value2 = (Integer)Baritone.settings().legitMineYLevel.value;
            if (this.branchPoint == null) {
               this.branchPoint = this.ctx.playerFeet();
            }

            if (this.branchPointRunaway == null) {
               this.branchPointRunaway = new MineProcess.DefaultGoalRunAway(this, 1.0, value2, new C_32594356[]{this.branchPoint});
            }

            return new PathingCommand(this.branchPointRunaway, PathingCommandType.REVALIDATE_GOAL_AND_PATH);
         }
      }
   }

   @Override
   public String displayName0() {
      return "Mine " + this.filter;
   }

   @Override
   public void mine(int n, BlockOptionalMetaLookup blockOptionalMetaLookup) {
      this.filter = blockOptionalMetaLookup;
      if (this.selectedFilter() == null) {
         this.filter = null;
      }

      this.desiredQuantity = n;
      this.knownOreLocations = new ArrayList<>();
      this.blacklist = new ArrayList();
      this.branchPoint = null;
      this.branchPointRunaway = null;
      this.anticipatedDrops = new HashMap();
      if (blockOptionalMetaLookup != null) {
         this.rescan(new ArrayList(), new CalculationContext(this.baritone));
      }
   }

   public List droppedItemsScan() {
      if (!(Boolean)Baritone.settings().mineScanDroppedItems.value) {
         return Collections.emptyList();
      } else {
         ArrayList list = new ArrayList();

         for (C_42232651 entity : this.ctx.world().f_97717459) {
            if (entity instanceof C_06774341) {
               C_06774341 entityItem = (C_06774341)entity;
               if (this.filter.has(entityItem.m_93160078())) {
                  list.add(new C_32594356(entity));
               }
            }
         }

         list.addAll(this.anticipatedDrops.keySet());
         return list;
      }
   }

   public static class DefaultGoalRunAway extends GoalRunAway {
      public final MineProcess mineProcess;

      @Override
      public double heuristic() {
         return Double.NEGATIVE_INFINITY;
      }

      @Override
      public boolean isInGoal(int n, int n2, int n3) {
         return false;
      }

      public DefaultGoalRunAway(MineProcess mineProcess2, double d, Integer num, C_32594356[] posArr) {
         super(d, num, posArr);
         this.mineProcess = mineProcess2;
      }
   }
}
