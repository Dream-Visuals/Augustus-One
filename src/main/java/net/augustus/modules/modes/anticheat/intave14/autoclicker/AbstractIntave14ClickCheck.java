package net.augustus.modules.modes.anticheat.intave14.autoclicker;

import com.google.common.util.concurrent.AtomicDouble;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.augustus.events.EventPacket;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_04694721;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_24654288.C_25850426;

public abstract class AbstractIntave14ClickCheck extends ModuleMode {
   public int violationLevel;
   private int ticksSinceClick;
   private final ArrayList recentClickDelays;
   private int clickCounter;
   private boolean diggingBlock;
   private final boolean debugMode;
   private int sampleThreshold = 0;
   private final boolean checkEnabled = true;
   private int consecutiveFastClicks;
   private boolean placingBlock;
   private final ArrayList clickIntervals;
   private final ArrayList cpsSamples;

   @Override
   public void onTick() {
   }

   private static void accumulateSquaredDiff(AtomicDouble atomicDouble, double d, Integer num) {
      atomicDouble.getAndAdd(Math.pow(num.doubleValue() - d, 2.0));
   }

   public abstract void analyzeClicks(List list);

   public double calculateMean(List<? extends Number> list) {
      return list.stream().mapToDouble(Number::doubleValue).average().orElse(0.0);
   }

   private boolean isTargetingLivingEntity() {
      return mc.f_81460813 != null && mc.f_81460813.f_92820457 == C_25850426.f_19478796 && mc.f_81460813.f_38514196 instanceof C_74425583;
   }

   public double calculateStdDev(Collection items) {
      double d = 0.0;

      for (Object obj : items) {
         d += ((Integer)obj).doubleValue();
      }

      double d2 = d / items.size();
      double d3 = 0.0;

      for (Object obj2 : items) {
         double d4 = ((Integer)obj2).doubleValue();
         d3 += (d4 - d2) * (d4 - d2);
      }

      return Math.sqrt(d3 / items.size());
   }

   @Override
   public void onServerPacket(EventPacket event) {
      if (event.getPacket() instanceof C_04694721) {
         this.violationLevel = 0;
      }
   }

   public AbstractIntave14ClickCheck(String str, AntiCheatPlayerData antiCheatPlayerData2, int n) {
      super(str, antiCheatPlayerData2);
      this.debugMode = false;
      this.clickIntervals = new ArrayList();
      this.ticksSinceClick = 0;
      this.violationLevel = 0;
      this.cpsSamples = new ArrayList();
      this.recentClickDelays = new ArrayList();
      this.consecutiveFastClicks = 0;
      this.diggingBlock = false;
      this.placingBlock = false;
      this.sampleThreshold = n;
   }

   public double calculateCps(List list) {
      return 20.0 / this.calculateMean(list);
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }
}
