package net.augustus.modules.modes.fastladder;

import net.augustus.events.EventLadder;
import net.augustus.events.listeners.LadderListener;
import net.augustus.modules.movement.FastLadder;
import net.augustus.settings.DoubleValue;
import net.augustus.settings.SettingGroup;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class VulcanFastLadderMode extends FastLadderMode implements LadderListener {
   public final DoubleValue vulcanMotionY = new DoubleValue(this.parentModule, "VulcanMotionY", 5.0, 0.2, 10.0, 3, this.modeSetting)
      .named("MotionY")
      .visibleWhen(() -> this.isSelected());

   public VulcanFastLadderMode(FastLadder fastLadder, SettingGroup doubleValue) {
      super(fastLadder, doubleValue, "Vulcan");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription(15);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onLadder(EventLadder event) {
      if (((FastLadder)this.parentModule).isOnClimbable()) {
         double d = 0.0;
         double i = this.vulcanMotionY.getValue() % 1.0;

         while (i <= this.vulcanMotionY.getValue() && (this.isClimbableAtYOffset(i) || this.isClimbableAtYOffset(i - 1.0))) {
            d = i++;
         }

         event.setMotionY(d);
         mc.player
            .networkHandler
            .sendPacket(new PlayerHandActionC2SPacket(Action.STOP_DESTROY_BLOCK, new BlockPos(mc.player.x, mc.player.y + 1.0, mc.player.z), Direction.DOWN));
      }
   }
}
