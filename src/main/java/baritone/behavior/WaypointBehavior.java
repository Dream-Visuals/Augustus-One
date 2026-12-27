package baritone.behavior;

import baritone.Baritone;
import baritone.api.cache.IWaypoint;
import baritone.api.cache.Waypoint;
import baritone.api.cache.WaypointTag;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.event.events.BlockInteractEvent;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Helper;
import baritone.utils.BlockStateInterface;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BedBlock.Part;
import net.minecraft.block.state.BlockState;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.HoverEvent.Action;

public class WaypointBehavior extends Behavior {
   public WaypointBehavior(Baritone baritone2) {
      super(baritone2);
   }

   @Override
   public void onBlockInteract(BlockInteractEvent blockInteractEvent) {
      if ((Boolean)Baritone.settings().doBedWaypoints.value && blockInteractEvent.getType() == BlockInteractEvent.Type.USE) {
         BetterBlockPos betterBlockPos = BetterBlockPos.from(blockInteractEvent.getPos());
         BlockState state = BlockStateInterface.get(this.ctx, betterBlockPos);
         if (state.getBlock() instanceof BedBlock) {
            if (state.get(BedBlock.PART) == Part.FOOT) {
               betterBlockPos = betterBlockPos.offset2((net.minecraft.util.math.Direction)state.get(BedBlock.FACING));
            }

            if (!this.baritone
               .getWorldProvider2()
               .getCurrentWorld2()
               .getWaypoints()
               .getByTag(WaypointTag.BED)
               .stream()
               .map(obj -> ((IWaypoint)obj).getLocation())
               .filter(betterBlockPos::equals)
               .findFirst()
               .isPresent()) {
               this.baritone.getWorldProvider2().getCurrentWorld2().getWaypoints().addWaypoint(new Waypoint("bed", WaypointTag.BED, betterBlockPos));
            }
         }
      }
   }

   @Override
   public void onPlayerDeath() {
      if ((Boolean)Baritone.settings().doDeathWaypoints.value) {
         Waypoint waypoint = new Waypoint("death", WaypointTag.DEATH, this.ctx.playerFeet());
         this.baritone.getWorldProvider2().getCurrentWorld2().getWaypoints().addWaypoint(waypoint);
         LiteralText chatComponentText = new LiteralText("Death position saved.");
         chatComponentText.getStyle()
            .setColor(Formatting.WHITE)
            .setHoverEvent(new HoverEvent(Action.SHOW_TEXT, new LiteralText("Click to goto death")))
            .setClickEvent(
               new ClickEvent(
                  net.minecraft.text.ClickEvent.Action.RUN_COMMAND,
                  String.format(
                     "%s%s goto %s @ %d", IBaritoneChatControl.FORCE_COMMAND_PREFIX, "wp", waypoint.getTag().getName(), waypoint.getCreationTimestamp()
                  )
               )
            );
         Helper.HELPER.logDirect(new Text[]{chatComponentText});
      }
   }
}
