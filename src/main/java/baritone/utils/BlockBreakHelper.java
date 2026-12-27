package baritone.utils;

import baritone.api.utils.IPlayerContext;
import net.augustus.events.EventClick;
import net.augustus.events.EventManager;
import net.augustus.events.listeners.ClickListener;
import net.augustus.modules.player.AutoTool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.game.inventory.InventoryMenuScreen;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult.Type;

public final class BlockBreakHelper implements ClickListener {
   private final IPlayerContext ctx;
   private Minecraft mc = Minecraft.getInstance();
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
      HitResult hit = this.ctx.objectMouseOver();
      boolean flag2 = hit != null && hit.type == Type.BLOCK;
      AutoTool.forceToolSwitch = this.didBreakLastTick = flag && flag2;
   }

   @Override
   public void onClick(EventClick event) {
      boolean didBreakLastTick2 = this.didBreakLastTick;
      if (this.mc.interactionManager.isMiningBlock || this.lastBreakTick > this.mc.player.ticks - 2 || this.lastBreakTick < this.mc.player.ticks - 4) {
         if (didBreakLastTick2) {
            event.setOverrideBlockBreak(true);
            event.setBreakingBlock(true);
            this.lastBreakTick = this.mc.player.ticks;
         }

         if (didBreakLastTick2 && !(this.mc.screen instanceof InventoryMenuScreen)) {
            this.mc.attackCooldown = 0;
            event.setForceBreakBlock(true);
         }
      }
   }
}
