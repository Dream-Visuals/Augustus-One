package baritone.utils;

import baritone.Baritone;
import baritone.api.utils.IPlayerContext;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_24654288.C_25850426;

public class BlockPlaceHelper {
   private final IPlayerContext ctx;
   private int rightClickTimer;

   public void tick(boolean flag) {
      if (this.rightClickTimer > 0) {
         this.rightClickTimer--;
      } else {
         C_24654288 hit = this.ctx.objectMouseOver();
         if (flag && hit != null && hit.m_76126067() != null && hit.f_92820457 == C_25850426.f_13890456) {
            this.rightClickTimer = (Integer)Baritone.settings().rightClickSpeed.value;
            if (this.ctx
               .playerController()
               .processRightClickBlock(
                  this.ctx.player(), (C_34399650)this.ctx.world(), this.ctx.player().m_01577449(), hit.m_76126067(), hit.f_72698539, hit.f_94083482
               )) {
               this.ctx.player().m_68509015();
            } else if (this.ctx.player().m_68650840().m_23235460() != null
               && !this.ctx.playerController().processRightClick(this.ctx.player(), this.ctx.world(), this.ctx.player().m_01577449())) {
            }
         }
      }
   }

   public BlockPlaceHelper(IPlayerContext playerContext) {
      this.ctx = playerContext;
   }
}
