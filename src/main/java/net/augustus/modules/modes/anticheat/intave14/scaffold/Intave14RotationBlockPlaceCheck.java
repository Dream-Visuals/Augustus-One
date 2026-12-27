package net.augustus.modules.modes.anticheat.intave14.scaffold;

import java.util.ArrayList;
import java.util.List;
import net.augustus.modules.ModuleMode;
import net.augustus.modules.modes.anticheat.AntiCheatCategory;
import net.augustus.modules.modes.anticheat.AntiCheatCheckTracker;
import net.augustus.modules.modes.anticheat.AntiCheatPlayerData;
import net.minecraft.unmapped.C_03562565;
import net.minecraft.unmapped.C_32594356;

public class Intave14RotationBlockPlaceCheck extends ModuleMode {
   private long lastPlaceTime = 0L;
   private final AntiCheatCheckTracker antiCheatCheckTracker;
   private final List recentPlacedBlocks;
   private long lastRotationTime = 0L;
   private final List rotationActivitySamples = new ArrayList();
   private static final String c = "high rotation activity while placing blocks";

   @Override
   public void onTick() {
   }

   public Intave14RotationBlockPlaceCheck(String str, AntiCheatPlayerData antiCheatPlayerData2) {
      super(str, antiCheatPlayerData2);
      this.recentPlacedBlocks = new ArrayList();
      this.antiCheatCheckTracker = new AntiCheatCheckTracker(1337, "high rotation activity while placing blocks", AntiCheatCategory.SCAFFOLD);
   }

   private boolean containsBlockPos(C_32594356 pos) {
      for (Object obj : this.recentPlacedBlocks) {
         if (Math.sqrt(((C_32594356)obj).m_44736775(pos.m_32364273(), pos.m_62825721(), pos.m_23514936())) == 0.0) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void onClientPacket(C_03562565 packet) {
   }
}
