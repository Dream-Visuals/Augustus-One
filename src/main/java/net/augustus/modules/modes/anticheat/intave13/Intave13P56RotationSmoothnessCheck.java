package net.augustus.modules.modes.anticheat.intave13;

import java.util.concurrent.ThreadLocalRandom;
import net.augustus.ClientManagers;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.TimeHelper;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Angles;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;

public class Intave13P56RotationSmoothnessCheck extends ModuleMode {
   private int violationLevel;
   private final TimeHelper timeHelper = new TimeHelper();

   public Intave13P56RotationSmoothnessCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.violationLevel = 0;
      this.visibleInGui = true;
   }

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PositionAndAngles || packet instanceof Angles) {
         float rotationYaw = mc.player.yaw;
         float rotationPitch = mc.player.pitch;
         float yaw = ClientManagers.rotationController.getPreviousRotation().yaw;
         float pitch = ClientManagers.rotationController.getPreviousRotation().pitch;
         float f = Math.abs(yaw - rotationYaw);
         float f2 = Math.abs(pitch - rotationPitch);
         double d = Math.abs((double)f);
         double d2 = Math.abs((double)f2);
         long time = this.timeHelper.getTime();
         double d3 = d + d2;
         if (d3 > 8.0 && time < 4000L) {
            this.violationLevel++;
            if (d3 > 30.0 && time < 250L) {
               this.violationLevel++;
               if (d3 > 60.0) {
                  this.violationLevel++;
               }
            }
         } else if (this.violationLevel > 0) {
            if (!(d3 < 3.0) && time <= 5000L) {
               this.violationLevel--;
            } else {
               this.violationLevel = 0;
            }
         }
      }

      if (packet instanceof PlayerInteractEntityC2SPacket) {
         this.timeHelper.reset();
      }
   }

   @Override
   public void onTick() {
      if (this.violationLevel > 12) {
         ChatUtil.sendChat("P56: Hits get canceled. Level: " + this.violationLevel);
         if (this.violationLevel > 50) {
            if (this.violationLevel >= 100 && (!ThreadLocalRandom.current().nextBoolean() || !ThreadLocalRandom.current().nextBoolean())) {
               return;
            }

            ChatUtil.sendChat("P56 (Intave13 Debug) " + mc.player.getName() + " is rotating suspiciously unsmooth | vl: " + this.violationLevel);
         }
      }
   }
}
