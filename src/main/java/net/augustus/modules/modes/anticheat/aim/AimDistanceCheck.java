package net.augustus.modules.modes.anticheat.aim;

import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.augustus.utils.TimeHelper;
import net.augustus.utils.math.DoubleSampleWindow;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_74425583;

public class AimDistanceCheck extends ModuleMode {
   private int ticksSinceAttack = 0;
   private int violationCount;
   private final TimeHelper timeHelper;
   private final DoubleSampleWindow distanceSamples = new DoubleSampleWindow(25);
   private C_74425583 lastTarget;

   @Override
   public void onTick() {
   }

   public AimDistanceCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.timeHelper = new TimeHelper();
      this.violationCount = 0;
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }
}
