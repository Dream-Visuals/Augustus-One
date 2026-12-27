package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.utils.BetterBlockPos;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.unmapped.C_63816781;

public class SurfaceCommand extends Command {
   @Override
   public Stream tabComplete(String str, IArgConsumer argConsumer) {
      return Stream.empty();
   }

   @Override
   public String getShortDesc() {
      return "Used to get out of caves, mines, ...";
   }

   @Override
   public void execute(String str, IArgConsumer argConsumer) throws CommandException {
      BetterBlockPos betterBlockPos = this.ctx.playerFeet();
      int actualHeight = this.ctx.world().m_20389902();
      if (betterBlockPos.m_62825721() > -1 && this.ctx.world().m_77852500(betterBlockPos.up2()).m_41958956() instanceof C_63816781) {
         this.logDirect2("Already at surface");
      } else {
         int n = Math.max(betterBlockPos.m_62825721(), -1);

         for (int j = n; j < actualHeight; j++) {
            BetterBlockPos betterBlockPos2 = new BetterBlockPos(betterBlockPos.m_32364273(), j, betterBlockPos.m_23514936());
            if (!(this.ctx.world().m_77852500(betterBlockPos2).m_41958956() instanceof C_63816781)
               && betterBlockPos2.m_62825721() > betterBlockPos.m_62825721()) {
               GoalBlock goalBlock = new GoalBlock(betterBlockPos2.up2());
               this.logDirect2(String.format("Going to: %s", goalBlock.toString()));
               this.baritone.getCustomGoalProcess().setGoalAndPath(goalBlock);
               return;
            }
         }

         this.logDirect2("No higher location found");
      }
   }

   @Override
   public List getLongDesc() {
      return Arrays.asList(
         "The surface/top command tells Baritone to head towards the closest surface-like area.",
         "",
         "This can be the surface or the highest available air space, depending on circumstances.",
         "",
         "Usage:",
         "> surface - Used to get out of caves, mines, ...",
         "> top - Used to get out of caves, mines, ..."
      );
   }

   public SurfaceCommand(IBaritone baritone2) {
      super(baritone2, new String[]{"surface", "top"});
   }
}
