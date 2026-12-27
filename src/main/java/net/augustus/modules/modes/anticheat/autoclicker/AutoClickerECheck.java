package net.augustus.modules.modes.anticheat.autoclicker;

import java.util.ArrayList;
import java.util.Arrays;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.MathStatisticsUtil;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_20099658;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_98608386;
import net.minecraft.unmapped.C_98608386.C_61305662;

public class AutoClickerECheck extends ModuleMode {
   private int ticksSinceDigStart = 0;
   private final ArrayList digDurationSamples = new ArrayList();

   public AutoClickerECheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
   }

   @Override
   public void onTick() {
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
      if (packet instanceof C_20099658) {
         this.ticksSinceDigStart++;
      }

      if (packet instanceof C_98608386) {
         C_98608386 packet2 = (C_98608386)packet;
         if (packet2.m_94032130() == C_61305662.f_00180718) {
            this.ticksSinceDigStart = 0;
            return;
         }

         if (packet2.m_94032130() == C_61305662.f_77610326) {
            C_32594356 position = packet2.m_92482729();
            C_28786548 facing = packet2.m_91614300();
            if (mc.f_81460813 != null && position.equals(mc.f_81460813.m_76126067()) && !facing.equals(mc.f_81460813.f_72698539)) {
               this.digDurationSamples.add(this.ticksSinceDigStart);
               if (this.digDurationSamples.size() > 40) {
                  double d = MathStatisticsUtil.stdDevInt(this.digDurationSamples);
                  System.out.println(d);
                  if (d < 0.325) {
                     ChatUtil.sendChat("AutoClickerE: " + String.format("D: %s", d) + "  " + (1.325 - d));
                     ChatUtil.sendChat(Arrays.toString(this.digDurationSamples.toArray()));
                  }

                  this.digDurationSamples.clear();
               }
            }

            this.ticksSinceDigStart = 0;
         }
      }
   }
}
