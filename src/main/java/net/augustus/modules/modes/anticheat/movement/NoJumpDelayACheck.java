package net.augustus.modules.modes.anticheat.movement;

import net.augustus.events.EventPacket;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.math.DoubleSampleWindow;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;
import net.minecraft.network.packet.s2c.play.PlayerMoveS2CPacket;

public class NoJumpDelayACheck extends ModuleMode {
   private int airTicks;
   private DoubleSampleWindow jumpDelaySamples;
   private int groundTicks;
   private int minJumpTicks;
   private int consecutiveZeroDelayJumps = 0;
   private boolean awaitingTeleportConfirm = false;
   private int ticksSinceJump = 0;

   public NoJumpDelayACheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.airTicks = 0;
      this.groundTicks = 0;
      this.minJumpTicks = 1;
      this.jumpDelaySamples = new DoubleSampleWindow(80);
   }

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerMoveC2SPacket && !this.awaitingTeleportConfirm) {
      }

      if (packet instanceof PositionAndAngles && !((PositionAndAngles)packet).getOnGround()) {
         this.awaitingTeleportConfirm = false;
      }
   }

   @Override
   public void onServerPacket(EventPacket event) {
      if (null instanceof PlayerMoveS2CPacket) {
         this.awaitingTeleportConfirm = true;
      }
   }
}
