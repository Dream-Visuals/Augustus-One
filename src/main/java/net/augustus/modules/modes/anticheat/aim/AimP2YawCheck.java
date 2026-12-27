package net.augustus.modules.modes.anticheat.aim;

import java.util.ArrayList;
import net.augustus.ClientManagers;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.math.NumberFormatUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Angles;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndAngles;

public class AimP2YawCheck extends ModuleMode {
   private final ArrayList yawDiffHistory;
   private float violationBuffer = 0.0F;
   private float lastYaw;

   public AimP2YawCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.yawDiffHistory = new ArrayList();
      this.lastYaw = 0.0F;
      this.visibleInGui = true;
   }

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(Packet packet) {
      if (packet instanceof PositionAndAngles || packet instanceof Angles) {
         if (NumberFormatUtil.angleDistance(ClientManagers.rotationController.getPreviousRotation().yaw, this.lastYaw) > 0.5
            && this.isMotionAboveThreshold(0.04)
            && this.antiCheatPlayerData.getTargetEntity() != null) {
            double d2 = 0.04;
            if (this.isPlayerMovingFasterThan(this.antiCheatPlayerData, d2)) {
               float f = NumberFormatUtil.angleDistance(this.antiCheatPlayerData.getYawToTarget(), ClientManagers.rotationController.getPreviousRotation().yaw);
               this.yawDiffHistory.add(f);

               while (this.yawDiffHistory.size() > 16) {
                  this.yawDiffHistory.remove(0);
               }

               double d3 = this.averageDoubles(this.yawDiffHistory);
               if (f < 1.0F) {
                  this.violationBuffer++;
                  if (this.violationBuffer > 8.0F) {
                     this.sendAlert("Too precise Yaw (single)! YawDiff: " + f);
                     this.violationBuffer = 0.0F;
                  }
               } else {
                  this.violationBuffer -= 0.3F;
               }

               if (this.yawDiffHistory.size() >= 15 && d3 < 1.5) {
                  this.violationBuffer++;
                  this.sendAlert("Too precise Yaw (avg)! YawDiff: " + d3);
                  this.yawDiffHistory.clear();
                  this.violationBuffer = 0.0F;
               }
            }
         }

         this.lastYaw = ClientManagers.rotationController.getPreviousRotation().yaw;
      }
   }
}
