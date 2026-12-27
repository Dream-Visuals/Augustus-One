package net.augustus.modules.modes.anticheat.eagle;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket.Action;

public class EagleCEdgeDeviationCheck extends ModuleMode {
   private final StatisticalSampleBuffer edgeOffsetBuffer = new StatisticalSampleBuffer(20);
   private double lastSneakPosX;
   private double lastSneakPosZ;
   private static final String b = "std: ";

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerMovementActionC2SPacket && ((PlayerMovementActionC2SPacket)packet).getAction() == Action.START_SNEAKING) {
         double d = Math.abs((int)Math.round(mc.player.x) - mc.player.x);
         double d2 = Math.abs((int)Math.round(mc.player.z) - mc.player.z);
         double d3 = Math.abs(mc.player.x - this.lastSneakPosX);
         double d4 = Math.abs(mc.player.z - this.lastSneakPosZ);
         if (d3 > 0.9 && d4 < 0.2) {
            this.edgeOffsetBuffer.add(d);
         } else if (d4 > 0.9 && d3 < 0.2) {
            this.edgeOffsetBuffer.add(d2);
         }

         if (this.edgeOffsetBuffer.isFull()) {
            double d5 = this.edgeOffsetBuffer.stdDev();
            if (d5 < 0.015) {
               this.sendAlert("std: " + d5);
               this.edgeOffsetBuffer.clear();
            }
         }

         this.lastSneakPosX = mc.player.x;
         this.lastSneakPosZ = mc.player.z;
      }
   }

   public EagleCEdgeDeviationCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onTick() {
   }
}
