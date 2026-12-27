package net.augustus.modules.modes.anticheat.intave14.combat;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.modules.modes.anticheat.FlagCertainty;
import net.augustus.modules.modes.anticheat.HitbugFlagType;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMovementActionC2SPacket.Action;

public class Intave14P41ActionToggleCheck extends ModuleMode {
   private boolean flagEnabled = true;
   private int sneakToggleCount;
   private int sprintToggleCount;
   private AntiCheatCheckTracker antiCheatCheckTracker = new AntiCheatCheckTracker(41, "sent too many sprint/sneak toggles", AntiCheatCategory.KILLAURA);
   private static final String c = "sent too many sprint/sneak toggles";

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerMovementActionC2SPacket) {
         Action action = ((PlayerMovementActionC2SPacket)packet).getAction();
         boolean flag = action == Action.START_SPRINTING || action == Action.STOP_SPRINTING;
         boolean flag2 = action == Action.START_SNEAKING || action == Action.STOP_SNEAKING;
         if (flag || flag2) {
            if (mc.player.isSpectator()) {
               this.resetToggleCounts();
            } else {
               boolean flag3;
               if (flag) {
                  flag3 = this.sprintToggleCount++ > 0;
               } else {
                  flag3 = this.sneakToggleCount++ > 0;
               }

               if (flag3) {
                  if (this.flagEnabled) {
                     this.antiCheatCheckTracker.addViolation(1.0);
                     this.antiCheatCheckTracker.flag(FlagCertainty.PROBABLE);
                  }

                  if (flag) {
                     this.antiCheatCheckTracker.reportHitbug(HitbugFlagType.CANCEL);
                  }
               }
            }
         }
      }

      if (packet instanceof PlayerMoveC2SPacket || packet instanceof PlayerInputC2SPacket) {
         this.resetToggleCounts();
      }
   }

   public void resetToggleCounts() {
      this.sprintToggleCount = 0;
      this.sneakToggleCount = 0;
   }

   @Override
   public void onTick() {
   }

   public Intave14P41ActionToggleCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }
}
