package net.augustus.modules.modes.anticheat.intave13;

import java.util.concurrent.ThreadLocalRandom;
import net.augustus.ClientManagers;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.TimeHelper;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_94816707;
import net.minecraft.unmapped.C_20099658.C_04602016;
import net.minecraft.unmapped.C_20099658.C_12465969;

public class Intave13P56RotationSmoothnessCheck extends ModuleMode {
   private int violationLevel;
   private final TimeHelper timeHelper = new TimeHelper();

   public Intave13P56RotationSmoothnessCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.violationLevel = 0;
      this.visibleInGui = true;
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_12465969 || packet instanceof C_04602016) {
         float rotationYaw = mc.f_28396371.f_80130373;
         float rotationPitch = mc.f_28396371.f_03549461;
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

      if (packet instanceof C_94816707) {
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

            ChatUtil.sendChat("P56 (Intave13 Debug) " + mc.f_28396371.m_98997855() + " is rotating suspiciously unsmooth | vl: " + this.violationLevel);
         }
      }
   }
}
