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
         mc.f_28396371.setJumpTicks(0);
      }
   }

   private boolean shouldHeadHit() {
      return (mc.f_70816363 == null || this.inInventory.getValue())
         && (!ClientManagers.moduleManager.scaffold.isToggled() || !this.notWhileScaffold.getValue())
         && (!mc.f_58088711.f_89071996.m_70603120() || !this.notWhileSneaking.getValue())
         && (mc.f_58088711.f_94470987.m_70603120() || !this.onlyWhileJumping.getValue())
         && (MoveUtil.isMoving() || !this.onlyWhileMoving.getValue())
         && mc.f_26407825.getBlockState(mc.f_28396371.f_78826675, mc.f_28396371.lastGroundY + 2.0, mc.f_28396371.f_97691941).m_41958956().m_80741346();
   }
}
