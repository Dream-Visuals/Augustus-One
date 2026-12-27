package net.augustus.modules.modes.anticheat.autoclicker;

import java.util.ArrayList;
import java.util.Arrays;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.ChatUtil;
import net.augustus.utils.math.MathStatisticsUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket.Action;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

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
   public void onClientPacket(Packet packet) {
      if (packet instanceof PlayerMoveC2SPacket) {
         this.ticksSinceDigStart++;
      }

      if (packet instanceof PlayerHandActionC2SPacket) {
         PlayerHandActionC2SPacket packet2 = (PlayerHandActionC2SPacket)packet;
         if (packet2.getAction() == Action.START_DESTROY_BLOCK) {
            this.ticksSinceDigStart = 0;
            return;
         }

         if (packet2.getAction() == Action.ABORT_DESTROY_BLOCK) {
            BlockPos position = packet2.getPos();
            Direction facing = packet2.getFace();
            if (mc.crosshairTarget != null && position.equals(mc.crosshairTarget.getPos()) && !facing.equals(mc.crosshairTarget.face)) {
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
