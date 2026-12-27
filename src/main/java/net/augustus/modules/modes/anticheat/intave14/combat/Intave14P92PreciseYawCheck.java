package net.augustus.modules.modes.anticheat.intave14.combat;

import com.google.common.collect.Lists;
import java.util.List;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;

public class Intave14P92PreciseYawCheck extends ModuleMode {
   private final List yawDiffSamples = Lists.newArrayList();
   private final AntiCheatCheckTracker antiCheatCheckTracker;
   private final List deltaYawSamples = Lists.newArrayList();

   private double unboxDouble(Double d) {
      return d;
   }

   public Intave14P92PreciseYawCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.antiCheatCheckTracker = new AntiCheatCheckTracker(92, "precise rotation yaw", AntiCheatCategory.KILLAURA);
   }

   @Override
   public void onTick() {
   }

   private double calculateAverage(List list) {
      double d = 0.0;

      for (Object obj : list) {
         d += (Double)obj;
      }

      return d == 0.0 ? 0.0 : d / list.size();
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }
}
