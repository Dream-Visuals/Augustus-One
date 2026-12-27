package baritone.process;

import baritone.Baritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.pathing.goals.GoalRunAway;
import baritone.api.pathing.goals.GoalTwoBlocks;
import baritone.api.process.IGetToBlockProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BlockOptionalMeta;
import baritone.api.utils.BlockOptionalMetaLookup;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.utils.BaritoneProcessHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.unmapped.C_09553359;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_81592558;

public final class GetToBlockProcess extends BaritoneProcessHelper implements IGetToBlockProcess {
   private BlockOptionalMeta gettingTo;
   private List<C_32594356> knownLocations;
   private List blacklist;
   private C_32594356 start;
   private int tickCount = 0;
   private int arrivalTickCount = 0;

   private boolean walkIntoBlock(C_81592558 block) {
      return !(Boolean)Baritone.settings().enterPortal.value ? false : block == C_53524147.f_30578792;
   }

   private boolean rightClickOnArrival(C_81592558 block) {
      return !(Boolean)Baritone.settings().rightClickContainerOnArrival.value
         ? false
         : block == C_53524147.f_99351527
            || block == C_53524147.f_59963875
            || block == C_53524147.f_97410861
            || block == C_53524147.f_11987800
            || block == C_53524147.f_00206270
            || block == C_53524147.f_01692748;
   }

   @Override
   public boolean isActive() {
      return this.gettingTo != null;
   }

   @Override
   public synchronized PathingCommand onTick(boolean flag, boolean flag2) {
      if (this.knownLocations == null) {
         this.rescan(new ArrayList(), new GetToBlockCalculationContext(this, false));
      }

      if (this.knownLocations.isEmpty()) {
         if ((Boolean)Baritone.settings().exploreForBlocks.value && !flag) {
            return new PathingCommand(
               new GetToBlockProcess.DefaultGoalRunAway(this, 1.0, new C_32594356[]{this.start}), PathingCommandType.FORCE_REVALIDATE_GOAL_AND_PATH
            );
         } else {
            this.logDirect2("No known locations of " + this.gettingTo + ", canceling GetToBlock");
            if (flag2) {
               this.onLostControl();
            }

            return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
         }
      } else {
         GoalComposite goalComposite = new GoalComposite(
            this.knownLocations
               .stream()
               .map(
                  obj -> {
                     if (this.walkIntoBlock(this.gettingTo.getBlock())) {
                        return new GoalTwoBlocks((C_32594356)obj);
                     } else {
                        return this.blockOnTopMustBeRemoved(this.gettingTo.getBlock())
                              && this.baritone.bsi.get0(((C_32594356)obj).m_61542932()).m_41958956().m_70034106()
                           ? new GoalBlock(((C_32594356)obj).m_61542932())
                           : new GoalGetToBlock((C_32594356)obj);
                     }
                  }
               )
               .toArray(size -> new Goal[size])
         );
         if (flag) {
            if ((Boolean)Baritone.settings().blacklistClosestOnFailure.value) {
               this.logDirect2("Unable to find any path to " + this.gettingTo + ", blacklisting presumably unreachable closest instances...");
               this.blacklistClosest();
               return this.onTick(false, flag2);
            } else {
               this.logDirect2("Unable to find any path to " + this.gettingTo + ", canceling GetToBlock");
               if (flag2) {
                  this.onLostControl();
               }

               return new PathingCommand(goalComposite, PathingCommandType.CANCEL_AND_SET_GOAL);
            }
         } else {
            int value = (Integer)Baritone.settings().mineGoalUpdateInterval.value;
            if (value != 0 && this.tickCount++ % value == 0) {
               ArrayList list = new ArrayList(this.knownLocations);
               GetToBlockCalculationContext context = new GetToBlockCalculationContext(this, true);
               Baritone.getThreadPool().execute(() -> this.rescan(list, context));
            }

            if (goalComposite.isInGoal(this.ctx.playerFeet()) && goalComposite.isInGoal(this.baritone.getPathingBehavior2().pathStart()) && flag2) {
               if (!this.rightClickOnArrival(this.gettingTo.getBlock())) {
                  this.onLostControl();
                  return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
               }

               if (this.rightClick()) {
                  this.onLostControl();
                  return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
               }
            }

            return new PathingCommand(goalComposite, PathingCommandType.REVALIDATE_GOAL_AND_PATH);
         }
      }
   }

   @Override
   public synchronized void onLostControl() {
      this.gettingTo = null;
      this.knownLocations = null;
      this.start = null;
      this.blacklist = null;
      this.baritone.getInputOverrideHandler2().clearAllKeys();
   }

   @Override
   public synchronized boolean blacklistClosest() {
      ArrayList<C_32594356> list = new ArrayList();
      this.knownLocations.stream().min(Comparator.comparingDouble(obj -> this.ctx.player().m_46150961((C_32594356)obj))).ifPresent(list::add);

      expand:
      while (true) {
         for (C_32594356 pos : this.knownLocations) {
            for (C_32594356 pos2 : list) {
               if (this.areAdjacent(pos, pos2)) {
                  list.add(pos);
                  this.knownLocations.remove(pos);
                  continue expand;
               }
            }
         }

         switch (list.size()) {
            default:
               this.logDebug("Blacklisting unreachable locations " + list);
               this.blacklist.addAll(list);
               return !list.isEmpty();
         }
      }
   }

   public static Baritone getBaritone(GetToBlockProcess getToBlockProcess) {
      return getToBlockProcess.baritone;
   }

   @Override
   public void getToBlock(BlockOptionalMeta blockOptionalMeta) {
      this.onLostControl();
      this.gettingTo = blockOptionalMeta;
      this.start = this.ctx.playerFeet();
      this.blacklist = new ArrayList();
      this.arrivalTickCount = 0;
      this.rescan(new ArrayList(), new GetToBlockCalculationContext(this, false));
   }

   public GetToBlockProcess(Baritone baritone2) {
      super(baritone2);
   }

   private synchronized void rescan(List list, CalculationContext calculationContext) {
      List list2 = MineProcess.searchWorld(
         calculationContext, new BlockOptionalMetaLookup(new BlockOptionalMeta[]{this.gettingTo}), 64, list, this.blacklist, Collections.emptyList()
      );
      list2.removeIf(this.blacklist::contains);
      this.knownLocations = list2;
   }

   private boolean areAdjacent(C_32594356 pos, C_32594356 pos2) {
      return Math.abs(pos.m_32364273() - pos2.m_32364273()) + Math.abs(pos.m_62825721() - pos2.m_62825721()) + Math.abs(pos.m_23514936() - pos2.m_23514936())
         == 1;
   }

   @Override
   public String displayName0() {
      return this.knownLocations.isEmpty()
         ? "Exploring randomly to find " + this.gettingTo + ", no known locations"
         : "Get To " + this.gettingTo + ", " + this.knownLocations.size() + " known locations";
   }

   private boolean blockOnTopMustBeRemoved(C_81592558 block) {
      return !this.rightClickOnArrival(block) ? false : block == C_53524147.f_11987800 || block == C_53524147.f_00206270 || block == C_53524147.f_01692748;
   }

   private boolean rightClick() {
      for (C_32594356 pos : this.knownLocations) {
         Optional optional = RotationUtils.reachable3(this.ctx, pos, this.ctx.playerController().getBlockReachDistance());
         if (optional.isPresent()) {
            this.baritone.getLookBehavior2().updateTarget((Rotation)optional.get(), true);
            if (this.knownLocations.contains(this.ctx.getSelectedBlock().orElse(null))) {
               this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_RIGHT, true);
               System.out.println(this.ctx.player().f_25936683);
               if (!(this.ctx.player().f_25936683 instanceof C_09553359)) {
                  return true;
               }
            }

            if (this.arrivalTickCount++ > 20) {
               this.logDirect2("Right click timed out");
               return true;
            }

            return false;
         }
      }

      this.logDirect2("Arrived but failed to right click open");
      return true;
   }

   public static class DefaultGoalRunAway extends GoalRunAway {
      public final GetToBlockProcess getToBlockProcess;

      public DefaultGoalRunAway(GetToBlockProcess getToBlockProcess2, double d, C_32594356[] posArr) {
         super(d, posArr);
         this.getToBlockProcess = getToBlockProcess2;
      }

      @Override
      public boolean isInGoal(int n, int n2, int n3) {
         return false;
      }

      @Override
      public double heuristic() {
         return Double.NEGATIVE_INFINITY;
      }
   }
}
