package baritone.utils;

import baritone.api.utils.IPlayerContext;
import net.augustus.events.EventClick;
import net.augustus.events.EventManager;
import net.augustus.events.listeners.ClickListener;
import net.augustus.modules.player.AutoTool;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_87711245;
import net.minecraft.unmapped.C_24654288.C_25850426;

public final class BlockBreakHelper implements ClickListener {
   private final IPlayerContext ctx;
   private Minecraft mc = Minecraft.m_20213497();
   private boolean didBreakLastTick;
   private int lastBreakTick;

   public void stopBreakingBlock() {
      this.didBreakLastTick = false;
   }

   public BlockBreakHelper(IPlayerContext playerContext) {
      this.ctx = playerContext;
      EventManager.getEventBus().subscribe(7, this);
   }

   public void tick(boolean flag) {
      C_24654288 hit = this.ctx.objectMouseOver();
      boolean flag2 = hit != null && hit.f_92820457 == C_25850426.f_13890456;
      AutoTool.forceToolSwitch = this.didBreakLastTick = flag && flag2;
   }

   @Override
   public void onClick(EventClick event) {
      boolean didBreakLastTick2 = this.didBreakLastTick;
      if (this.mc.f_17639899.f_02920086 || this.lastBreakTick > this.mc.f_28396371.f_41909716 - 2 || this.lastBreakTick < this.mc.f_28396371.f_41909716 - 4) {
         if (didBreakLastTick2) {
            event.setOverrideBlockBreak(true);
            event.setBreakingBlock(true);
            this.lastBreakTick = this.mc.f_28396371.f_41909716;
         }

         if (didBreakLastTick2 && !(this.mc.f_70816363 instanceof C_87711245)) {
            this.mc.f_12143847 = 0;
            event.setForceBreakBlock(true);
         }
      }
   }
}
