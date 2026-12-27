package net.augustus.modules.movement;

import java.awt.Color;
import net.augustus.ClientManagers;
import net.augustus.events.EventMoveInput;
import net.augustus.events.listeners.MoveInputListener;
import net.augustus.events.listeners.UpdateListener;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.settings.BooleanValue;
import net.augustus.utils.MoveUtil;

public class HeadHitter extends Module implements MoveInputListener, UpdateListener {
   private final BooleanValue onlyWhileMoving = new BooleanValue(this, "OnlyWhileMoving", true);
   private final BooleanValue onlyWhileJumping = new BooleanValue(this, "OnlyWhileJumping", true);
   private final BooleanValue notWhileSneaking = new BooleanValue(this, "NotWhileSneaking", true);
   private final BooleanValue notWhileScaffold = new BooleanValue(this, "NotWhileScaffold", false);
   private final BooleanValue inInventory = new BooleanValue(this, "InInventory", false);

   public HeadHitter() {
      super("HeadHitter", "KopfStoßer", new Color(230, 250, 175), Categorys.MOVEMENT);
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
      this.toggleEventSubscription(43);
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
      if (!event.isJump()) {
         event.setJump(this.shouldHeadHit());
      }
   }

   @Override
   public void onPreUpdate() {
      if (this.shouldHeadHit()) {
         mc.player.setJumpTicks(0);
      }
   }

   private boolean shouldHeadHit() {
      return (mc.screen == null || this.inInventory.getValue())
         && (!ClientManagers.moduleManager.scaffold.isToggled() || !this.notWhileScaffold.getValue())
         && (!mc.options.sneakKey.isPressed() || !this.notWhileSneaking.getValue())
         && (mc.options.jumpKey.isPressed() || !this.onlyWhileJumping.getValue())
         && (MoveUtil.isMoving() || !this.onlyWhileMoving.getValue())
         && mc.world.getBlockState(mc.player.x, mc.player.lastGroundY + 2.0, mc.player.z).getBlock().isOpaque();
   }
}
