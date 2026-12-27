package baritone.process;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.process.IFarmProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BaritoneProcessHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_23330260;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42920393;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_62864401;
import net.minecraft.unmapped.C_63816781;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_75630531;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;
import net.minecraft.unmapped.C_24654288.C_25850426;
import net.minecraft.unmapped.C_28786548.C_48670619;
import net.minecraft.unmapped.C_72517745.C_16406913;

public final class FarmProcess extends BaritoneProcessHelper implements IFarmProcess {
   private boolean active;
   private List<C_32594356> locations;
   private int tickCount;
   private int range;
   private C_32594356 center;
   private static final List FARMLAND_PLANTABLE = Arrays.asList(
      C_97448347.f_65451894, C_97448347.f_32811288, C_97448347.f_76773102, C_97448347.f_04641936, C_97448347.f_36134203
   );
   private static final List PICKUP_DROPPED = Arrays.asList(
      C_97448347.f_65451894,
      C_97448347.f_34927596,
      C_98888256.m_11873116(C_53524147.f_17924149),
      C_97448347.f_32811288,
      C_97448347.f_02233584,
      C_97448347.f_76773102,
      C_98888256.m_11873116(C_53524147.f_51274940),
      C_97448347.f_04641936,
      C_97448347.f_36134203,
      C_97448347.f_31020265,
      C_97448347.f_61075165,
      C_98888256.m_11873116(C_53524147.f_48033448)
   );

   @Override
   public boolean isActive() {
      return this.active;
   }

   private boolean readyForHarvest(C_64041439 world, C_32594356 pos, C_15815210 state) {
      for (FarmCrop farmCrop : FarmCrop.values()) {
         if (farmCrop.block == state.m_41958956()) {
            return farmCrop.readyToHarvest(world, pos, state);
         }
      }

      return false;
   }

   @Override
   public PathingCommand onTick(boolean flag, boolean flag2) {
      ArrayList list = new ArrayList();

      for (FarmCrop farmCrop : FarmCrop.values()) {
         list.add(farmCrop.block);
      }

      if ((Boolean)Baritone.settings().replantCrops.value) {
         list.add(C_53524147.f_91423975);
         list.add(C_53524147.f_20454299);
         if ((Boolean)Baritone.settings().replantNetherWart.value) {
            list.add(C_53524147.f_37882916);
         }
      }

      if ((Integer)Baritone.settings().mineGoalUpdateInterval.value != 0 && this.tickCount++ % (Integer)Baritone.settings().mineGoalUpdateInterval.value == 0) {
         Baritone.getThreadPool().execute(() -> this.locations = BaritoneAPI.getProvider().getInstance3().scanChunkRadius2(this.ctx, list, 256, 10, 10));
      }

      if (this.locations == null) {
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      } else {
         ArrayList<C_32594356> list2 = new ArrayList();
         ArrayList<C_32594356> list3 = new ArrayList();
         ArrayList<C_32594356> list4 = new ArrayList();
         ArrayList<C_32594356> list5 = new ArrayList();
         ArrayList<C_32594356> list6 = new ArrayList();

         for (C_32594356 pos : this.locations) {
            if (this.range == 0
               || !(
                  this.distanceTo(new C_94584382(pos), new C_94584382(this.center.m_32364273(), this.center.m_62825721(), this.center.m_23514936()))
                     > this.range
               )) {
               C_15815210 blockState = this.ctx.world().m_77852500(pos);
               boolean flag3 = this.ctx.world().m_77852500(pos.m_61542932()).m_41958956() instanceof C_63816781;
               if (blockState.m_41958956() == C_53524147.f_91423975) {
                  if (flag3) {
                     list3.add(pos);
                  }
               } else if (blockState.m_41958956() == C_53524147.f_37882916) {
                  if (flag3) {
                     list5.add(pos);
                  }
               } else if (blockState.m_41958956() == C_53524147.f_20454299) {
                  if (blockState.m_55588988(C_23330260.f_13496868) == C_16406913.f_90388759) {
                     for (C_28786548 facing : C_48670619.f_63668067) {
                        if (this.ctx.world().m_77852500(pos.m_39481470(facing)).m_41958956() instanceof C_63816781) {
                           list6.add(pos);
                           break;
                        }
                     }
                  }
               } else if (this.readyForHarvest(this.ctx.world(), pos, blockState)) {
                  list2.add(pos);
               } else if (blockState.m_41958956() instanceof C_42920393) {
                  C_42920393 block = (C_42920393)blockState.m_41958956();
                  if (block.m_47735353(this.ctx.world(), pos, blockState, true)
                     && block.m_59309383(this.ctx.world(), this.ctx.world().f_33453426, pos, blockState)) {
                     list4.add(pos);
                  }
               }
            }
         }

         this.baritone.getInputOverrideHandler2().clearAllKeys();

         for (C_32594356 pos2 : list2) {
            Optional optional = RotationUtils.reachable(this.ctx, pos2);
            if (optional.isPresent() && flag2) {
               this.baritone.getLookBehavior2().updateTarget((Rotation)optional.get(), true);
               MovementHelper.switchToBestToolFor(this.ctx, this.ctx.world().m_77852500(pos2));
               if (this.ctx.isLookingAt(pos2)) {
                  this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_LEFT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         }

         ArrayList<C_32594356> list7 = new ArrayList(list3);
         list7.addAll(list5);

         for (C_32594356 pos3 : list7) {
            boolean flag4 = list5.contains(pos3);
            Optional optional2 = RotationUtils.reachableOffset2(
               this.ctx,
               pos3,
               new C_94584382(pos3.m_32364273() + 0.5, pos3.m_62825721() + 1, pos3.m_23514936() + 0.5),
               this.ctx.playerController().getBlockReachDistance(),
               false
            );
            if (optional2.isPresent()
               && flag2
               && this.baritone
                  .getInventoryBehavior()
                  .throwaway(
                     true,
                     flag4
                        ? stack -> stack != null && stack.m_23235460() != null && stack.m_23235460().equals(C_97448347.f_31020265)
                        : stack2 -> FARMLAND_PLANTABLE.contains(stack2.m_23235460())
                  )) {
               C_24654288 hit = RayTraceUtils.rayTraceTowards(this.ctx.player(), (Rotation)optional2.get(), this.ctx.playerController().getBlockReachDistance());
               if (hit.f_92820457 == C_25850426.f_13890456 && hit.f_72698539 == C_28786548.f_59813843) {
                  this.baritone.getLookBehavior2().updateTarget((Rotation)optional2.get(), true);
                  if (this.ctx.isLookingAt(pos3)) {
                     this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_RIGHT, true);
                  }

                  return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
               }
            }
         }

         for (C_32594356 pos4 : list6) {
            for (C_28786548 facing2 : C_48670619.f_63668067) {
               if (this.ctx.world().m_77852500(pos4.m_39481470(facing2)).m_41958956() instanceof C_63816781) {
                  C_94584382 vec = new C_94584382(pos4).m_88858529(0.5, 0.5, 0.5).m_88217972(new C_94584382(facing2.m_50026159()).scale(0.5));
                  Optional optional3 = RotationUtils.reachableOffset2(this.ctx, pos4, vec, this.ctx.playerController().getBlockReachDistance(), false);
                  if (optional3.isPresent() && flag2 && this.baritone.getInventoryBehavior().throwaway(true, stack3 -> this.isCocoa(stack3))) {
                     C_24654288 hit2 = RayTraceUtils.rayTraceTowards(
                        this.ctx.player(), (Rotation)optional3.get(), this.ctx.playerController().getBlockReachDistance()
                     );
                     if (hit2.f_92820457 == C_25850426.f_13890456 && hit2.f_72698539 == facing2) {
                        this.baritone.getLookBehavior2().updateTarget((Rotation)optional3.get(), true);
                        if (this.ctx.isLookingAt(pos4)) {
                           this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_RIGHT, true);
                        }

                        return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                     }
                  }
               }
            }
         }

         for (C_32594356 pos5 : list4) {
            Optional optional4 = RotationUtils.reachable(this.ctx, pos5);
            if (optional4.isPresent()
               && flag2
               && this.baritone
                  .getInventoryBehavior()
                  .throwaway(
                     true,
                     stack4 -> stack4 != null
                        && stack4.m_23235460() instanceof C_75630531
                        && C_62864401.m_19456178(stack4.m_21098843()) == C_62864401.f_68921487
                  )) {
               this.baritone.getLookBehavior2().updateTarget((Rotation)optional4.get(), true);
               if (this.ctx.isLookingAt(pos5)) {
                  this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_RIGHT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         }

         if (flag) {
            this.logDirect2("Farm failed");
            if ((Boolean)Baritone.settings().notificationOnFarmFail.value) {
               this.logNotification("Farm failed", true);
            }

            this.onLostControl();
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         } else {
            ArrayList<Goal> list8 = new ArrayList();

            for (C_32594356 pos6 : list2) {
               list8.add(new GoalBreak(pos6));
            }

            if (this.baritone.getInventoryBehavior().throwaway(false, stack5 -> FARMLAND_PLANTABLE.contains(stack5.m_23235460()))) {
               for (C_32594356 pos7 : list3) {
                  list8.add(new GoalBlock(pos7.m_61542932()));
               }
            }

            if (this.baritone
               .getInventoryBehavior()
               .throwaway(false, stack6 -> stack6 != null && stack6.m_23235460() != null && stack6.m_23235460().equals(C_97448347.f_31020265))) {
               for (C_32594356 pos8 : list5) {
                  list8.add(new GoalBlock(pos8.m_61542932()));
               }
            }

            if (this.baritone.getInventoryBehavior().throwaway(false, stack7 -> this.isCocoa(stack7))) {
               for (C_32594356 pos9 : list6) {
                  for (C_28786548 facing3 : C_48670619.f_63668067) {
                     if (this.ctx.world().m_77852500(pos9.m_39481470(facing3)).m_41958956() instanceof C_63816781) {
                        list8.add(new GoalGetToBlock(pos9.m_39481470(facing3)));
                     }
                  }
               }
            }

            if (this.baritone
               .getInventoryBehavior()
               .throwaway(
                  false,
                  stack8 -> stack8 != null && stack8.m_23235460() instanceof C_75630531 && C_62864401.m_19456178(stack8.m_21098843()) == C_62864401.f_68921487
               )) {
               for (C_32594356 pos10 : list4) {
                  list8.add(new GoalBlock(pos10));
               }
            }

            for (C_42232651 entity : this.ctx.world().f_97717459) {
               if (entity instanceof C_06774341 && entity.f_47825615) {
                  C_06774341 entityItem = (C_06774341)entity;
                  if (PICKUP_DROPPED.contains(entityItem.m_93160078().m_23235460()) || this.isCocoa(entityItem.m_93160078())) {
                     list8.add(new GoalBlock(new C_32594356(entity.f_78826675, entity.f_31030949 + 0.1, entity.f_97691941)));
                  }
               }
            }

            return new PathingCommand(new GoalComposite(list8.toArray(new Goal[0])), PathingCommandType.SET_GOAL_AND_PATH);
         }
      }
   }

   private boolean isCocoa(C_88708284 stack) {
      return stack != null && stack.m_23235460() instanceof C_75630531 && C_62864401.m_19456178(stack.m_21098843()) == C_62864401.f_43726474;
   }

   @Override
   public String displayName0() {
      return "Farming";
   }

   @Override
   public void farm(int n, C_32594356 pos) {
      if (pos == null) {
         this.center = this.baritone.getPlayerContext().playerFeet();
      } else {
         this.center = pos;
      }

      this.range = n;
      this.active = true;
      this.locations = null;
   }

   private float distanceTo(C_94584382 vec, C_94584382 vec2) {
      return (float)Math.sqrt(vec.m_07468360(vec2));
   }

   public FarmProcess(Baritone baritone2) {
      super(baritone2);
   }

   @Override
   public void onLostControl() {
      this.active = false;
   }

   public static class InnerEntry {
   }
}
