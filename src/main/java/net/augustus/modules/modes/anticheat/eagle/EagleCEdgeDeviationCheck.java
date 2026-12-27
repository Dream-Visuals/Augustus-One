package net.augustus.modules.modes.anticheat.eagle;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.math.StatisticalSampleBuffer;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_39385348;
import net.minecraft.unmapped.C_39385348.C_47412649;

public class EagleCEdgeDeviationCheck extends ModuleMode {
   private final StatisticalSampleBuffer edgeOffsetBuffer = new StatisticalSampleBuffer(20);
   private double lastSneakPosX;
   private double lastSneakPosZ;
   private static final String b = "std: ";

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_39385348 && ((C_39385348)packet).m_16305494() == C_47412649.f_38620522) {
         double d = Math.abs((int)Math.round(mc.f_28396371.f_78826675) - mc.f_28396371.f_78826675);
         double d2 = Math.abs((int)Math.round(mc.f_28396371.f_97691941) - mc.f_28396371.f_97691941);
         double d3 = Math.abs(mc.f_28396371.f_78826675 - this.lastSneakPosX);
         double d4 = Math.abs(mc.f_28396371.f_97691941 - this.lastSneakPosZ);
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

         this.lastSneakPosX = mc.f_28396371.f_78826675;
         this.lastSneakPosZ = mc.f_28396371.f_97691941;
      }
   }

   public EagleCEdgeDeviationCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onTick() {
   }
}
