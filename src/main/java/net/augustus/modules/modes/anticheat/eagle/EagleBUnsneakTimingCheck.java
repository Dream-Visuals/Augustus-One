package net.augustus.modules.modes.anticheat.eagle;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerUseC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket.Action;

public class EagleBUnsneakTimingCheck extends ModuleMode {
   private int repeatedDiffBuffer;
   private int lastUnsneakDiff;
   private int lastPlaceTick = 0;
   private int tickCounter;
   private static final String b = "diff: ";

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerMoveC2SPacket) {
         this.tickCounter++;
      }

      if (packet instanceof PlayerUseC2SPacket) {
         if (((PlayerUseC2SPacket)packet).getFace() <= 6) {
            this.lastPlaceTick = this.tickCounter;
         }
      } else if (packet instanceof PlayerMovementActionC2SPacket && ((PlayerMovementActionC2SPacket)packet).getAction() == Action.STOP_SNEAKING) {
         if (this.tickCounter - this.lastPlaceTick == this.lastUnsneakDiff) {
            if (++this.repeatedDiffBuffer >= 20) {
               this.sendAlert("diff: " + this.lastUnsneakDiff);
               this.repeatedDiffBuffer = 0;
            }
         } else {
            this.repeatedDiffBuffer = 0;
         }

         this.lastUnsneakDiff = this.tickCounter - this.lastPlaceTick;
      }
   }

   @Override
   public void onTick() {
   }

   public EagleBUnsneakTimingCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.lastUnsneakDiff = 0;
      this.repeatedDiffBuffer = 0;
      this.tickCounter = 0;
   }
}
