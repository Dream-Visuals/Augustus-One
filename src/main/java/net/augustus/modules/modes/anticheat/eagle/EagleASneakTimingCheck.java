package net.augustus.modules.modes.anticheat.eagle;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket.Action;

public class EagleASneakTimingCheck extends ModuleMode {
   private int zeroTickBuffer;
   private int lastPlaceTick = 0;
   private int tickCounter;
   private static final String b = "diff: ";

   @Override
   public void onTick() {
   }

   public EagleASneakTimingCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.zeroTickBuffer = 0;
      this.tickCounter = 0;
   }

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerMoveC2SPacket) {
         this.tickCounter++;
      }

      if (packet instanceof PlayerUseC2SPacket) {
         if (((PlayerUseC2SPacket)packet).getFace() <= 6) {
            this.lastPlaceTick = this.tickCounter;
         }
      } else if (packet instanceof PlayerMovementActionC2SPacket && ((PlayerMovementActionC2SPacket)packet).getAction() == Action.START_SNEAKING) {
         int n = this.tickCounter - this.lastPlaceTick;
         if (n == 0) {
            if (++this.zeroTickBuffer >= 5) {
               this.sendAlert("diff: " + n);
               this.zeroTickBuffer = 0;
            }
         } else {
            this.zeroTickBuffer = 0;
         }
      }
   }
}
