package net.augustus.modules.modes.anticheat.intave14.movement;

import net.augustus.events.EventPacket;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_24866764;

public class Intave14TimerCheck extends ModuleMode {
   private double timerBalance;
   private final int maxBalanceThreshold;
   private final AntiCheatCheckTracker antiCheatCheckTracker;
   private long lastRespawnTime;
   private long packetBalanceMs = 0L;
   private long lastPacketTime;
   private long lastTeleportTime = 0L;
   private long lastFlagTime;
   private final boolean debugOutput;

   @Override
   public void onServerPacket(EventPacket event) {
      C_03562565 packet = event.getPacket();
      if (packet instanceof C_04694721) {
         this.lastRespawnTime = System.currentTimeMillis();
         this.timerBalance -= 20.0;
      }

      if (packet instanceof C_24866764) {
         this.packetBalanceMs = 0L;
         this.timerBalance -= 2.0;
         this.lastTeleportTime = System.currentTimeMillis();
      }
   }

   @Override
   public void onPacketEvent(EventPacket event) {
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }

   @Override
   public void onTick() {
   }

   public Intave14TimerCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.lastRespawnTime = 0L;
      this.lastPacketTime = 0L;
      this.lastFlagTime = 0L;
      this.timerBalance = 0.0;
      this.debugOutput = false;
      this.maxBalanceThreshold = 1000;
      this.antiCheatCheckTracker = new AntiCheatCheckTracker(13, "", AntiCheatCategory.KILLAURA);
   }
}
