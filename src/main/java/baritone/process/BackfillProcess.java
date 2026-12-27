package baritone.process;

import baritone.Baritone;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.Rotation;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.pathing.path.PathExecutor;
import baritone.utils.BaritoneProcessHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_93318205;
import net.minecraft.unmapped.C_15815210;

public final class BackfillProcess extends BaritoneProcessHelper {
   public HashMap<C_32594356, C_15815210> blocksToReplace = new HashMap();

   @Override
   public double priority() {
      return 5.0;
   }

   public BackfillProcess(Baritone baritone2) {
      super(baritone2);
   }

   @Override
   public boolean isActive() {
      if (this.ctx.player() != null && this.ctx.world() != null) {
         if (!(Boolean)Baritone.settings().backfill.value) {
            return false;
         } else if ((Boolean)Baritone.settings().allowParkour.value) {
            this.logDirect2("Backfill cannot be used with allowParkour true");
            Baritone.settings().backfill.value = false;
            return false;
         } else {
            for (C_32594356 pos : new ArrayList<C_32594356>(this.blocksToReplace.keySet())) {
               if (this.ctx.world().m_41814513(pos) instanceof C_93318205 || this.ctx.world().m_77852500(pos).m_41958956() != C_53524147.f_11276734) {
                  this.blocksToReplace.remove(pos);
               }
            }

            this.amIBreakingABlockHMMMMMMM();
            this.baritone.getInputOverrideHandler2().clearAllKeys();
            return !this.toFillIn().isEmpty();
         }
      } else {
         return false;
      }
   }

   public List<C_32594356> toFillIn() {
      return this.blocksToReplace
         .keySet()
         .stream()
         .filter(obj -> this.ctx.world().m_77852500((C_32594356)obj).m_41958956() == C_53524147.f_11276734)
         .filter(obj2 -> this.ctx.world().m_84267582(C_53524147.f_61331968, (C_32594356)obj2, false, C_28786548.f_59813843, null, null))
         .filter(obj3 -> !this.partOfCurrentMovement((C_32594356)obj3))
         .sorted(Comparator.comparingDouble(this.ctx.player()::m_46150961).reversed())
         .collect(Collectors.toList());
   }

   @Override
   public boolean isTemporary() {
      return true;
   }

   private void amIBreakingABlockHMMMMMMM() {
      if (this.ctx.getSelectedBlock().isPresent() && this.baritone.getPathingBehavior2().isPathing()) {
         this.blocksToReplace.put(this.ctx.getSelectedBlock().get(), this.ctx.world().m_77852500((C_32594356)this.ctx.getSelectedBlock().get()));
      }
   }

   @Override
   public void onLostControl() {
      if (this.blocksToReplace != null && !this.blocksToReplace.isEmpty()) {
         this.blocksToReplace.clear();
      }
   }

   @Override
   public String displayName0() {
      return "Backfill";
   }

   private boolean partOfCurrentMovement(C_32594356 pos) {
      PathExecutor current2 = this.baritone.getPathingBehavior2().getCurrent2();
      return current2 != null && !current2.finished() && !current2.isFailed()
         ? Arrays.asList(((Movement)current2.getPath().movements().get(current2.getPosition())).getPositionsToBreak()).contains(pos)
         : false;
   }

   @Override
   public PathingCommand onTick(boolean flag, boolean flag2) {
      if (!flag2) {
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      } else {
         this.baritone.getInputOverrideHandler2().clearAllKeys();

         for (C_32594356 pos : this.toFillIn()) {
            MovementState movementState = new MovementState();
            switch (MovementHelper.attemptToPlaceABlock(movementState, this.baritone, pos, false, false)) {
               case NO_OPTION:
                  break;
               case READY_TO_PLACE:
                  this.baritone.getInputOverrideHandler2().setInputForceState(Input.CLICK_RIGHT, true);
                  return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
               case ATTEMPTING:
                  this.baritone.getLookBehavior2().updateTarget((Rotation)movementState.getTarget().getRotation().get(), true);
                  return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
               default:
                  throw new IllegalStateException();
            }
         }

         return new PathingCommand(null, PathingCommandType.DEFER);
      }
   }
}
