package net.augustus.modules.modes.spider;

import java.util.function.BiFunction;
import net.augustus.events.listeners.TickListener;
import net.augustus.modules.movement.Spider;
import net.augustus.settings.BooleanValue;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public class JumpSpiderMode extends AbstractSpiderMode implements TickListener {
   public final DoubleValue motionToJump = new DoubleValue(this.parentModule, "MotionToJump", -0.2, -0.42, 0.42, 2, this.modeSetting)
      .visibleWhen(() -> this.isSelected());
   public final BooleanValue customMotionAtJump = (BooleanValue)new BooleanValue(this.parentModule, "CustomMotionAtJump", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());
   public final DoubleValue jumpMotion = new DoubleValue(this.parentModule, "JumpMotion", 0.42, 0.0, 2.0, 3, this.modeSetting)
      .visibleWhen(() -> this.isJumpMotionVisible());
   public final BooleanValue groundPacket = (BooleanValue)new BooleanValue(this.parentModule, "GroundPacket", false, this.modeSetting)
      .withVisibility(() -> this.isSelected());

   public JumpSpiderMode(Spider spider, SettingGroup doubleValue) {
      super(spider, doubleValue, "Jump");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(40);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new JumpSpiderMode((Spider)obj, (SettingGroup)obj2);
   }

   @Override
   public void onTick() {
      if (this.canClimbWall()) {
         if (mc.player.onGround) {
            mc.player.jump();
         } else if (!(mc.player.velocityY >= this.motionToJump.getValue())) {
            if (this.customMotionAtJump.getValue()) {
               mc.player.velocityY = this.jumpMotion.getValue();
            } else {
               mc.player.jump();
            }

            if (this.groundPacket.getValue()) {
               mc.player.networkHandler.addToSendQueueUnchecked(new PlayerMoveC2SPacket(true));
            }
         }
      }
   }

   private boolean isJumpMotionVisible() {
      return this.isSelected() && this.customMotionAtJump.getValue();
   }
}
