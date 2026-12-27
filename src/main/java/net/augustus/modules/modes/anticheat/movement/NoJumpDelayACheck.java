package net.augustus.modules.modes.anticheat.movement;

import net.augustus.events.EventPacket;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.math.DoubleSampleWindow;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_24866764;
import net.minecraft.unmapped.C_20099658.C_12465969;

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
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_20099658 && !this.awaitingTeleportConfirm) {
      }

      if (packet instanceof C_12465969 && !((C_12465969)packet).m_65644426()) {
         this.awaitingTeleportConfirm = false;
      }
   }

   @Override
   public void onServerPacket(EventPacket event) {
      if (null instanceof C_24866764) {
         this.awaitingTeleportConfirm = true;
      }
   }
}
