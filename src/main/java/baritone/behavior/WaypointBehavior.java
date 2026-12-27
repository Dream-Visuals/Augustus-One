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
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_47749898;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_63482794;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_75957563;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_47749898.C_56863378;
import net.minecraft.unmapped.C_63482794.C_03200280;
import net.minecraft.unmapped.C_75957563.C_68309369;

public class WaypointBehavior extends Behavior {
   public WaypointBehavior(Baritone baritone2) {
      super(baritone2);
   }

   @Override
   public void onBlockInteract(BlockInteractEvent blockInteractEvent) {
      if ((Boolean)Baritone.settings().doBedWaypoints.value && blockInteractEvent.getType() == BlockInteractEvent.Type.USE) {
         BetterBlockPos betterBlockPos = BetterBlockPos.from(blockInteractEvent.getPos());
         C_15815210 state = BlockStateInterface.get(this.ctx, betterBlockPos);
         if (state.m_41958956() instanceof C_75957563) {
            if (state.m_55588988(C_75957563.f_65057992) == C_68309369.f_03685706) {
               betterBlockPos = betterBlockPos.offset2((C_28786548)state.m_55588988(C_75957563.f_68133861));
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
         C_69136080 chatComponentText = new C_69136080("Death position saved.");
         chatComponentText.m_07293437()
            .m_28212849(C_49122968.f_39651411)
            .m_34059425(new C_47749898(C_56863378.f_02587035, new C_69136080("Click to goto death")))
            .m_77998104(
               new C_63482794(
                  C_03200280.f_01872002,
                  String.format(
                     "%s%s goto %s @ %d", IBaritoneChatControl.FORCE_COMMAND_PREFIX, "wp", waypoint.getTag().getName(), waypoint.getCreationTimestamp()
                  )
               )
            );
         Helper.HELPER.logDirect(new C_95231345[]{chatComponentText});
      }
   }
}
