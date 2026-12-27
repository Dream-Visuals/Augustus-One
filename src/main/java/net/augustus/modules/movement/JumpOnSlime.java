package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.minecraft.block.SlimeBlock;
import net.minecraft.util.math.BlockPos;

public class JumpOnSlime extends Module implements MoveInputListener {
   private final BooleanValue inInv = new BooleanValue(this, "InInv", false);

   public JumpOnSlime() {
      super("JumpOnSlime", "SpringeAufSchleim", new Color(35, 52, 45), Categorys.MOVEMENT);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(21);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if ((mc.screen == null || this.inInv.getValue())
         && mc.player.onGround
         && mc.world.getBlockState(new BlockPos(mc.player.x, mc.player.y - 0.5, mc.player.z)).getBlock() instanceof SlimeBlock) {
         event.setJump(true);
      }
   }
}
